package com.ashadujjaman.akhor.ui.viewmodel

import android.net.Uri
import androidx.compose.ui.text.TextRange
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.ashadujjaman.akhor.data.FolioContainer
import com.ashadujjaman.akhor.data.sync.SyncOutcome
import com.ashadujjaman.akhor.domain.model.ActiveInlineStyle
import com.ashadujjaman.akhor.domain.model.BlockAlignment
import com.ashadujjaman.akhor.domain.model.BlockType
import com.ashadujjaman.akhor.domain.model.Book
import com.ashadujjaman.akhor.domain.model.ImageSize
import com.ashadujjaman.akhor.domain.model.RichBlock
import com.ashadujjaman.akhor.domain.model.RichContentUtils
import com.ashadujjaman.akhor.domain.model.RichEditorHtmlBridge
import com.ashadujjaman.akhor.domain.model.SyncStatus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

enum class SaveStatus {
    SAVED,
    SAVING,
    UNSAVED,
}

enum class EditorCloudSyncState {
    HIDDEN,
    SYNCING,
    SYNCED,
    PENDING,
    ERROR,
}

enum class EditorTargetType {
    CHAPTER,
    WRITING_ENTRY,
}

data class EditorUiState(
    val isLoading: Boolean = true,
    val targetType: EditorTargetType = EditorTargetType.CHAPTER,
    val bookId: String? = null,
    val chapterId: String? = null,
    val entryId: String? = null,
    val bookTitle: String = "",
    val isContinuousBook: Boolean = false,
    val documentTitle: String = "",
    val blocks: List<RichBlock> = listOf(RichBlock.emptyParagraph()),
    val activeBlockId: String? = null,
    val activeSelection: TextRange = TextRange.Zero,
    val activeSectionAnchorBlockId: String? = null,
    val activeSectionSelection: TextRange = TextRange.Zero,
    val activeInlineStyle: ActiveInlineStyle = ActiveInlineStyle(),
    val saveStatus: SaveStatus = SaveStatus.SAVED,
    val isCloudDocument: Boolean = false,
    val cloudSyncState: EditorCloudSyncState = EditorCloudSyncState.HIDDEN,
    val wordCount: Int = 0,
    val characterCount: Int = 0,
    val canUndo: Boolean = false,
    val canRedo: Boolean = false,
    val selectedImageBlockId: String? = null,
    val chapterNumber: Int = 1,
    val focusRequestNonce: Long = 0L,
    val externalSyncVersion: Int = 0,
)

private data class EditorSnapshot(
    val documentTitle: String,
    val blocks: List<RichBlock>,
)

class EditorViewModel(
    private val container: FolioContainer,
) : ViewModel() {

    private val _uiState = MutableStateFlow(EditorUiState())
    val uiState: StateFlow<EditorUiState> = _uiState.asStateFlow()

    private val undoStack = ArrayDeque<EditorSnapshot>()
    private val redoStack = ArrayDeque<EditorSnapshot>()
    private var autoSaveJob: Job? = null
    private var liveSyncJob: Job? = null
    private val detachedSyncScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var editRevision: Long = 0L
    private var lastUndoPushTime: Long = 0L

    fun loadChapter(bookId: String, chapterId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val prefs = container.settingsRepository.preferencesFlow.first()
            val signedInUid = prefs.authUser.uid.takeIf {
                prefs.authUser.isSignedIn && it.isNotBlank() && it != "local_user"
            }
            val book: Book? = container.bookRepository.getBookById(bookId)
            val chapter = container.chapterRepository.getChapterById(chapterId)
            if (chapter != null) {
                undoStack.clear()
                redoStack.clear()
                val isCloud = signedInUid != null && book?.userId == signedInUid
                val initialCloudState = when {
                    !isCloud -> EditorCloudSyncState.HIDDEN
                    book.syncStatus == SyncStatus.SYNCED && chapter.syncStatus == SyncStatus.SYNCED ->
                        EditorCloudSyncState.SYNCED
                    else -> EditorCloudSyncState.PENDING
                }
                val safeBlocks = if (chapter.blocks.isEmpty()) listOf(RichBlock.emptyParagraph()) else chapter.blocks
                val firstTextBlock = safeBlocks.firstOrNull { it.type.isTextBlock } ?: safeBlocks.first()
                val initialLocalSel = TextRange(firstTextBlock.text.length)
                val (anchorId, sectionSel) = deriveSectionCursor(safeBlocks, firstTextBlock.id, initialLocalSel)
                _uiState.value = EditorUiState(
                    isLoading = false,
                    targetType = EditorTargetType.CHAPTER,
                    bookId = bookId,
                    chapterId = chapterId,
                    bookTitle = book?.title ?: "",
                    isContinuousBook = book?.bookType?.isChapterBased == false,
                    documentTitle = chapter.title,
                    blocks = safeBlocks,
                    activeBlockId = firstTextBlock.id,
                    activeSelection = initialLocalSel,
                    activeSectionAnchorBlockId = anchorId,
                    activeSectionSelection = sectionSel,
                    saveStatus = SaveStatus.SAVED,
                    isCloudDocument = isCloud,
                    cloudSyncState = initialCloudState,
                    wordCount = RichContentUtils.countWords(safeBlocks),
                    characterCount = RichContentUtils.countCharacters(safeBlocks),
                    chapterNumber = chapter.chapterNumber,
                )
                container.settingsRepository.setLastEdited(bookId, chapterId)
                if (initialCloudState == EditorCloudSyncState.PENDING) {
                    launchLiveSync(editRevision)
                }
            } else {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun loadWritingEntry(entryId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val prefs = container.settingsRepository.preferencesFlow.first()
            val signedInUid = prefs.authUser.uid.takeIf {
                prefs.authUser.isSignedIn && it.isNotBlank() && it != "local_user"
            }
            val entry = container.writingEntryRepository.getEntryById(entryId)
            if (entry != null) {
                undoStack.clear()
                redoStack.clear()
                val isCloud = signedInUid != null && entry.userId == signedInUid
                val initialCloudState = when {
                    !isCloud -> EditorCloudSyncState.HIDDEN
                    entry.syncStatus == SyncStatus.SYNCED -> EditorCloudSyncState.SYNCED
                    else -> EditorCloudSyncState.PENDING
                }
                val safeBlocks = if (entry.blocks.isEmpty()) listOf(RichBlock.emptyParagraph()) else entry.blocks
                val firstTextBlock = safeBlocks.firstOrNull { it.type.isTextBlock } ?: safeBlocks.first()
                val initialLocalSel = TextRange(firstTextBlock.text.length)
                val (anchorId, sectionSel) = deriveSectionCursor(safeBlocks, firstTextBlock.id, initialLocalSel)
                _uiState.value = EditorUiState(
                    isLoading = false,
                    targetType = EditorTargetType.WRITING_ENTRY,
                    entryId = entryId,
                    bookTitle = entry.entryType.label,
                    isContinuousBook = true,
                    documentTitle = entry.title,
                    blocks = safeBlocks,
                    activeBlockId = firstTextBlock.id,
                    activeSelection = initialLocalSel,
                    activeSectionAnchorBlockId = anchorId,
                    activeSectionSelection = sectionSel,
                    saveStatus = SaveStatus.SAVED,
                    isCloudDocument = isCloud,
                    cloudSyncState = initialCloudState,
                    wordCount = RichContentUtils.countWords(safeBlocks),
                    characterCount = RichContentUtils.countCharacters(safeBlocks),
                )
                if (initialCloudState == EditorCloudSyncState.PENDING) {
                    launchLiveSync(editRevision)
                }
            } else {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun onDocumentTitleChange(newTitle: String) {
        pushUndoSnapshotIfNeeded(force = false)
        editRevision++
        _uiState.update {
            it.copy(
                documentTitle = newTitle,
                saveStatus = SaveStatus.UNSAVED,
                cloudSyncState = if (it.isCloudDocument) EditorCloudSyncState.PENDING else EditorCloudSyncState.HIDDEN,
            )
        }
        scheduleAutoSave()
    }

    fun onBlockFocused(blockId: String, selection: TextRange) {
        val blocks = _uiState.value.blocks
        val block = blocks.find { it.id == blockId } ?: return
        val style = if (block.type.isTextBlock) {
            RichContentUtils.inspectStyleAt(block.spans, selection.min, selection.max)
        } else {
            ActiveInlineStyle()
        }
        val (anchorId, sectionSel) = deriveSectionCursor(blocks, blockId, selection)
        _uiState.update {
            it.copy(
                activeBlockId = blockId,
                activeSelection = selection,
                activeSectionAnchorBlockId = anchorId,
                activeSectionSelection = sectionSel,
                activeInlineStyle = style,
                selectedImageBlockId = if (block.type == BlockType.IMAGE) blockId else null,
            )
        }
    }

    fun onBlockSelectionChange(blockId: String, selection: TextRange) {
        val blocks = _uiState.value.blocks
        val block = blocks.find { it.id == blockId } ?: return
        val style = RichContentUtils.inspectStyleAt(block.spans, selection.min, selection.max)
        val (anchorId, sectionSel) = deriveSectionCursor(blocks, blockId, selection)
        _uiState.update {
            it.copy(
                activeBlockId = blockId,
                activeSelection = selection,
                activeSectionAnchorBlockId = anchorId,
                activeSectionSelection = sectionSel,
                activeInlineStyle = style,
            )
        }
    }

    fun onRichSectionSynced(
        anchorBlockId: String,
        newRunBlocks: List<RichBlock>,
        sectionSelection: TextRange,
    ) {
        val state = _uiState.value
        val runRange = RichContentUtils.findContiguousTextSectionRange(state.blocks, anchorBlockId) ?: return
        val existingRun = state.blocks.subList(runRange.first, runRange.last + 1)
        val safeNewRun = if (newRunBlocks.isEmpty()) listOf(RichBlock.emptyParagraph()) else newRunBlocks

        val changed = existingRun.size != safeNewRun.size || existingRun != safeNewRun
        val (cursorBlock, localSel, inlineStyle) = mapSectionSelectionToActiveBlock(safeNewRun, sectionSelection)
        if (!changed) {
            _uiState.update {
                it.copy(
                    activeBlockId = cursorBlock.id,
                    activeSelection = localSel,
                    activeSectionAnchorBlockId = safeNewRun.first().id,
                    activeSectionSelection = sectionSelection,
                    activeInlineStyle = inlineStyle,
                )
            }
            return
        }

        pushUndoSnapshotIfNeeded(force = existingRun.size != safeNewRun.size)
        val updatedBlocks = buildList(state.blocks.size - existingRun.size + safeNewRun.size) {
            addAll(state.blocks.subList(0, runRange.first))
            addAll(safeNewRun)
            addAll(state.blocks.subList(runRange.last + 1, state.blocks.size))
        }
        updateBlocksState(
            newBlocks = updatedBlocks,
            activeBlockId = cursorBlock.id,
            selection = localSel,
            sectionAnchorBlockId = safeNewRun.first().id,
            sectionSelection = sectionSelection,
            activeInlineStyle = inlineStyle,
            bumpExternalSync = false,
        )
    }

    fun pasteHtmlIntoSection(
        anchorBlockId: String,
        normalizedHtml: String,
    ) {
        val state = _uiState.value
        val runRange = RichContentUtils.findContiguousTextSectionRange(state.blocks, anchorBlockId) ?: return
        val existingRun = state.blocks.subList(runRange.first, runRange.last + 1)

        val importedBlocks = RichEditorHtmlBridge.htmlToBlocks(normalizedHtml, emptyList())
            .filter { it.text.isNotEmpty() || it.type != BlockType.PARAGRAPH }
        if (importedBlocks.isEmpty()) return

        pushUndoSnapshotIfNeeded(force = true)

        val activeIdxInRun = existingRun.indexOfFirst { it.id == state.activeBlockId }
            .takeIf { it >= 0 } ?: existingRun.lastIndex
        val targetBlock = existingRun[activeIdxInRun]
        val cursorPos = state.activeSelection.end.coerceIn(0, targetBlock.text.length)

        val newRunBlocks: List<RichBlock> = if (targetBlock.text.isBlank() && existingRun.size == 1) {
            importedBlocks.mapIndexed { i, blk ->
                if (i == 0) blk.copy(id = targetBlock.id) else blk
            }
        } else {
            val (beforeBlock, afterBlock) = RichContentUtils.splitBlockAtCursor(targetBlock, cursorPos)
            buildList {
                addAll(existingRun.subList(0, activeIdxInRun))
                if (beforeBlock.text.isNotEmpty()) add(beforeBlock)
                addAll(importedBlocks)
                if (afterBlock.text.isNotEmpty()) add(afterBlock)
                addAll(existingRun.subList(activeIdxInRun + 1, existingRun.size))
            }.ifEmpty { listOf(RichBlock.emptyParagraph()) }
        }

        val updatedBlocks = buildList(state.blocks.size - existingRun.size + newRunBlocks.size) {
            addAll(state.blocks.subList(0, runRange.first))
            addAll(newRunBlocks)
            addAll(state.blocks.subList(runRange.last + 1, state.blocks.size))
        }

        val lastImported = importedBlocks.last()
        val focusBlock = updatedBlocks.find { it.id == lastImported.id } ?: newRunBlocks.last()
        val cursorSel = TextRange(focusBlock.text.length)
        val (nextAnchor, nextSecSel) = deriveSectionCursor(updatedBlocks, focusBlock.id, cursorSel)

        updateBlocksState(
            newBlocks = updatedBlocks,
            activeBlockId = focusBlock.id,
            selection = cursorSel,
            sectionAnchorBlockId = nextAnchor,
            sectionSelection = nextSecSel,
            requestFocus = true,
            bumpExternalSync = true,
        )
    }

    fun onSectionFocused(anchorBlockId: String, sectionSelection: TextRange) {
        onSectionSelectionChange(anchorBlockId, sectionSelection, clearSelectedImage = true)
    }

    fun onSectionSelectionChange(
        anchorBlockId: String,
        sectionSelection: TextRange,
        clearSelectedImage: Boolean = false,
    ) {
        val blocks = _uiState.value.blocks
        val runRange = RichContentUtils.findContiguousTextSectionRange(blocks, anchorBlockId) ?: return
        val run = blocks.subList(runRange.first, runRange.last + 1)
        val (cursorBlock, localSel, inlineStyle) = mapSectionSelectionToActiveBlock(run, sectionSelection)
        _uiState.update {
            it.copy(
                activeBlockId = cursorBlock.id,
                activeSelection = localSel,
                activeSectionAnchorBlockId = run.first().id,
                activeSectionSelection = sectionSelection,
                activeInlineStyle = inlineStyle,
                selectedImageBlockId = if (clearSelectedImage) null else it.selectedImageBlockId,
            )
        }
    }

    fun onSectionTextChange(anchorBlockId: String, newJoinedText: String, newSectionSelection: TextRange) {
        val state = _uiState.value
        val runRange = RichContentUtils.findContiguousTextSectionRange(state.blocks, anchorBlockId) ?: return
        val run = state.blocks.subList(runRange.first, runRange.last + 1)
        val oldJoinedText = run.joinToString("\n") { it.text }
        if (newJoinedText == oldJoinedText) {
            onSectionSelectionChange(anchorBlockId, newSectionSelection)
            return
        }

        val oldLineBounds = lineBoundsOf(oldJoinedText)
        val newLineBounds = lineBoundsOf(newJoinedText)
        val lineCountChanged = oldLineBounds.size != newLineBounds.size
        pushUndoSnapshotIfNeeded(force = lineCountChanged)

        // Flatten all inline spans across the contiguous text run into section coordinates
        val oldFlatSpans = mutableListOf<com.ashadujjaman.akhor.domain.model.TextSpanStyle>()
        for (i in run.indices) {
            val lineStart = oldLineBounds[i].first
            for (span in run[i].spans) {
                oldFlatSpans.add(span.copy(start = span.start + lineStart, end = span.end + lineStart))
            }
        }

        val adjustedAllSpans = RichContentUtils.adjustSpansForTextEdit(
            oldText = oldJoinedText,
            newText = newJoinedText,
            oldSpans = oldFlatSpans,
            activeStyle = state.activeInlineStyle,
        )

        val newRunBlocks: List<RichBlock> = if (!lineCountChanged) {
            run.mapIndexed { idx, oldBlock ->
                val (s, e) = newLineBounds[idx]
                oldBlock.copy(
                    text = newJoinedText.substring(s, e),
                    spans = RichContentUtils.sliceSpans(adjustedAllSpans, s, e),
                )
            }
        } else {
            var prefixLen = 0
            val minLen = minOf(oldJoinedText.length, newJoinedText.length)
            while (prefixLen < minLen && oldJoinedText[prefixLen] == newJoinedText[prefixLen]) {
                prefixLen++
            }
            var suffixLen = 0
            while (
                suffixLen < (minLen - prefixLen) &&
                oldJoinedText[oldJoinedText.length - 1 - suffixLen] == newJoinedText[newJoinedText.length - 1 - suffixLen]
            ) {
                suffixLen++
            }

            var preservedPrefix = 0
            while (preservedPrefix < run.size && oldLineBounds[preservedPrefix].second < prefixLen) {
                preservedPrefix++
            }
            var preservedSuffix = 0
            while (
                preservedSuffix < (run.size - preservedPrefix) &&
                (oldJoinedText.length - oldLineBounds[run.lastIndex - preservedSuffix].first) < suffixLen
            ) {
                preservedSuffix++
            }

            val m = newLineBounds.size
            val suffixCount = minOf(preservedSuffix, (m - preservedPrefix).coerceAtLeast(0))
            val anchorIndex = preservedPrefix.coerceIn(0, run.lastIndex)
            val anchorOldBlock = run[anchorIndex]
            val trailingType = when (anchorOldBlock.type) {
                BlockType.BULLET_LIST, BlockType.ORDERED_LIST -> {
                    val (ps, pe) = newLineBounds.getOrElse(anchorIndex) { 0 to 0 }
                    if (newJoinedText.substring(ps, pe).isBlank()) BlockType.PARAGRAPH else anchorOldBlock.type
                }
                else -> BlockType.PARAGRAPH
            }

            List(m) { lineIdx ->
                val (s, e) = newLineBounds[lineIdx]
                val lineText = newJoinedText.substring(s, e)
                val lineSpans = RichContentUtils.sliceSpans(adjustedAllSpans, s, e)
                when {
                    lineIdx < preservedPrefix -> run[lineIdx].copy(text = lineText, spans = lineSpans)
                    lineIdx >= m - suffixCount -> {
                        val origIdx = run.size - (m - lineIdx)
                        run[origIdx].copy(text = lineText, spans = lineSpans)
                    }
                    lineIdx == preservedPrefix -> anchorOldBlock.copy(text = lineText, spans = lineSpans)
                    else -> RichBlock(
                        id = UUID.randomUUID().toString(),
                        type = trailingType,
                        text = lineText,
                        spans = lineSpans,
                        alignment = anchorOldBlock.alignment,
                        fontFamilyKey = anchorOldBlock.fontFamilyKey,
                    )
                }
            }
        }

        val updatedBlocks = buildList(state.blocks.size - run.size + newRunBlocks.size) {
            addAll(state.blocks.subList(0, runRange.first))
            addAll(newRunBlocks)
            addAll(state.blocks.subList(runRange.last + 1, state.blocks.size))
        }

        val (cursorBlock, localSel, nextInlineStyle) = mapSectionSelectionToActiveBlock(newRunBlocks, newSectionSelection)
        updateBlocksState(
            newBlocks = updatedBlocks,
            activeBlockId = cursorBlock.id,
            selection = localSel,
            sectionAnchorBlockId = newRunBlocks.first().id,
            sectionSelection = newSectionSelection,
            activeInlineStyle = nextInlineStyle,
        )
    }

    fun onBlockTextChange(blockId: String, newText: String, newSelection: TextRange) {
        val state = _uiState.value
        val index = state.blocks.indexOfFirst { it.id == blockId }
        if (index < 0) return
        val oldBlock = state.blocks[index]

        // Split cleanly across any newline(s) (Enter key or multi-line paste) while preserving spans
        if (newText.contains('\n')) {
            pushUndoSnapshotIfNeeded(force = true)

            val adjustedAllSpans = RichContentUtils.adjustSpansForTextEdit(
                oldText = oldBlock.text,
                newText = newText,
                oldSpans = oldBlock.spans,
                activeStyle = state.activeInlineStyle,
            )

            val segments = mutableListOf<Pair<Int, Int>>()
            var segStart = 0
            for (i in newText.indices) {
                if (newText[i] == '\n') {
                    segments.add(segStart to i)
                    segStart = i + 1
                }
            }
            segments.add(segStart to newText.length)

            val firstRange = segments.first()
            val firstText = newText.substring(firstRange.first, firstRange.second)
            val firstSpans = RichContentUtils.sliceSpans(adjustedAllSpans, firstRange.first, firstRange.second)
            val updatedFirst = oldBlock.copy(text = firstText, spans = firstSpans)

            val trailingType = when (oldBlock.type) {
                BlockType.BULLET_LIST, BlockType.ORDERED_LIST -> {
                    if (firstText.isBlank()) BlockType.PARAGRAPH else oldBlock.type
                }
                else -> BlockType.PARAGRAPH
            }

            val createdBlocks = segments.drop(1).map { (s, e) ->
                RichBlock(
                    id = UUID.randomUUID().toString(),
                    type = trailingType,
                    text = newText.substring(s, e),
                    spans = RichContentUtils.sliceSpans(adjustedAllSpans, s, e),
                    alignment = oldBlock.alignment,
                    fontFamilyKey = oldBlock.fontFamilyKey,
                )
            }

            val lastSegStart = segments.last().first
            val lastBlock = createdBlocks.last()
            val targetCursor = (newSelection.end - lastSegStart).coerceIn(0, lastBlock.text.length)
            val targetSelection = TextRange(targetCursor)
            val nextStyle = RichContentUtils.inspectStyleAt(lastBlock.spans, targetCursor, targetCursor)

            val newBlocks = state.blocks.toMutableList().apply {
                this[index] = updatedFirst
                addAll(index + 1, createdBlocks)
            }
            updateBlocksState(
                newBlocks = newBlocks,
                activeBlockId = lastBlock.id,
                selection = targetSelection,
                activeInlineStyle = nextStyle,
                requestFocus = true,
            )
            return
        }

        pushUndoSnapshotIfNeeded(force = false)
        val adjustedSpans = RichContentUtils.adjustSpansForTextEdit(
            oldText = oldBlock.text,
            newText = newText,
            oldSpans = oldBlock.spans,
            activeStyle = state.activeInlineStyle,
        )
        val updated = oldBlock.copy(text = newText, spans = adjustedSpans)
        val newBlocks = state.blocks.toMutableList().apply { this[index] = updated }
        updateBlocksState(
            newBlocks = newBlocks,
            activeBlockId = blockId,
            selection = newSelection,
        )
    }

    fun appendParagraphAtEnd() {
        val state = _uiState.value
        pushUndoSnapshotIfNeeded(force = true)
        val newParagraph = RichBlock.emptyParagraph()
        val newBlocks = state.blocks + newParagraph
        updateBlocksState(
            newBlocks = newBlocks,
            activeBlockId = newParagraph.id,
            selection = TextRange.Zero,
            requestFocus = true,
        )
    }

    fun deleteBlockOrMergeUp(blockId: String) {
        val state = _uiState.value
        if (state.blocks.size <= 1) return
        val index = state.blocks.indexOfFirst { it.id == blockId }
        if (index < 0) return

        pushUndoSnapshotIfNeeded(force = true)
        val newBlocks = state.blocks.toMutableList()
        newBlocks.removeAt(index)
        val fallbackIdx = (index - 1).coerceAtLeast(0)
        val nextActive = newBlocks[fallbackIdx]
        updateBlocksState(
            newBlocks = newBlocks,
            activeBlockId = nextActive.id,
            selection = TextRange(nextActive.text.length),
            selectedImageId = null,
            requestFocus = nextActive.type.isTextBlock,
        )
    }

    // --- Inline Rich Formatting Controls ---

    fun toggleBold() = toggleInlineFlag(
        read = { it.bold },
        writeActive = { style, v -> style.copy(bold = v) },
        writeSpan = { span, v -> span.copy(bold = v) },
    )

    fun toggleItalic() = toggleInlineFlag(
        read = { it.italic },
        writeActive = { style, v -> style.copy(italic = v) },
        writeSpan = { span, v -> span.copy(italic = v) },
    )

    fun toggleUnderline() = toggleInlineFlag(
        read = { it.underline },
        writeActive = { style, v -> style.copy(underline = v) },
        writeSpan = { span, v -> span.copy(underline = v) },
    )

    fun toggleStrikethrough() = toggleInlineFlag(
        read = { it.strikethrough },
        writeActive = { style, v -> style.copy(strikethrough = v) },
        writeSpan = { span, v -> span.copy(strikethrough = v) },
    )

    fun setTextColor(hex: String?) {
        applyInlineFormatOverSelection(
            updateActiveStyle = { it.copy(textColorHex = hex) },
            transformSpan = { it.copy(textColorHex = hex) },
        )
    }

    fun setHighlightColor(hex: String?) {
        applyInlineFormatOverSelection(
            updateActiveStyle = { it.copy(highlightColorHex = hex) },
            transformSpan = { it.copy(highlightColorHex = hex) },
        )
    }

    private fun toggleInlineFlag(
        read: (ActiveInlineStyle) -> Boolean,
        writeActive: (ActiveInlineStyle, Boolean) -> ActiveInlineStyle,
        writeSpan: (com.ashadujjaman.akhor.domain.model.TextSpanStyle, Boolean) -> com.ashadujjaman.akhor.domain.model.TextSpanStyle,
    ) {
        val newValue = !read(_uiState.value.activeInlineStyle)
        applyInlineFormatOverSelection(
            updateActiveStyle = { writeActive(it, newValue) },
            transformSpan = { writeSpan(it, newValue) },
        )
    }

    /**
     * Applies inline formatting seamlessly across either a single active block selection
     * or a multi-paragraph selection inside the active unified text section.
     */
    private fun applyInlineFormatOverSelection(
        updateActiveStyle: (ActiveInlineStyle) -> ActiveInlineStyle,
        transformSpan: (com.ashadujjaman.akhor.domain.model.TextSpanStyle) -> com.ashadujjaman.akhor.domain.model.TextSpanStyle,
    ) {
        val state = _uiState.value
        val nextInline = updateActiveStyle(state.activeInlineStyle)
        val runRange = RichContentUtils.findContiguousTextSectionRange(
            state.blocks,
            state.activeSectionAnchorBlockId ?: state.activeBlockId,
        )
        val secSel = state.activeSectionSelection

        if (runRange != null && !secSel.collapsed) {
            pushUndoSnapshotIfNeeded(force = true)
            val newBlocks = state.blocks.toMutableList()
            val selMin = secSel.min
            val selMax = secSel.max
            var offset = 0
            for (i in runRange) {
                val block = newBlocks[i]
                val bStart = offset
                val bEnd = offset + block.text.length
                val overlapStart = maxOf(selMin, bStart)
                val overlapEnd = minOf(selMax, bEnd)
                if (overlapEnd > overlapStart) {
                    val updatedSpans = RichContentUtils.applyStyleToRange(
                        textLength = block.text.length,
                        existingSpans = block.spans,
                        rangeStart = overlapStart - bStart,
                        rangeEnd = overlapEnd - bStart,
                        transform = transformSpan,
                    )
                    newBlocks[i] = block.copy(spans = updatedSpans)
                }
                offset = bEnd + 1
            }
            updateBlocksState(
                newBlocks = newBlocks,
                sectionAnchorBlockId = state.activeSectionAnchorBlockId,
                sectionSelection = secSel,
                activeInlineStyle = nextInline,
            )
            return
        }

        val idx = state.blocks.indexOfFirst { it.id == state.activeBlockId }
        if (idx >= 0 && !state.activeSelection.collapsed) {
            pushUndoSnapshotIfNeeded(force = true)
            val block = state.blocks[idx]
            val updatedSpans = RichContentUtils.applyStyleToRange(
                textLength = block.text.length,
                existingSpans = block.spans,
                rangeStart = state.activeSelection.min,
                rangeEnd = state.activeSelection.max,
                transform = transformSpan,
            )
            val newBlocks = state.blocks.toMutableList().apply { this[idx] = block.copy(spans = updatedSpans) }
            updateBlocksState(
                newBlocks = newBlocks,
                activeInlineStyle = nextInline,
            )
        } else {
            _uiState.update { it.copy(activeInlineStyle = nextInline) }
        }
    }

    // --- Block Style, Alignment, Font, & Dividers ---

    fun setActiveBlockType(blockType: BlockType) {
        val state = _uiState.value
        val targetIndices = selectedTextBlockIndices(state)
        if (targetIndices.isEmpty()) return
        pushUndoSnapshotIfNeeded(force = true)
        val firstBlock = state.blocks[targetIndices.first()]
        val allAlreadyTarget = targetIndices.all { state.blocks[it].type == blockType }
        val resolvedTarget = if (allAlreadyTarget && blockType != BlockType.PARAGRAPH) {
            BlockType.PARAGRAPH
        } else {
            blockType
        }
        val newBlocks = state.blocks.toMutableList().apply {
            for (idx in targetIndices) {
                this[idx] = this[idx].copy(type = resolvedTarget)
            }
        }
        if (firstBlock.type.isTextBlock) {
            updateBlocksState(
                newBlocks = newBlocks,
                sectionAnchorBlockId = state.activeSectionAnchorBlockId,
                sectionSelection = state.activeSectionSelection,
            )
        }
    }

    fun setActiveBlockAlignment(alignment: BlockAlignment) {
        val state = _uiState.value
        val activeIdx = state.blocks.indexOfFirst { it.id == state.activeBlockId }
        if (activeIdx >= 0 && state.blocks[activeIdx].type == BlockType.IMAGE) {
            pushUndoSnapshotIfNeeded(force = true)
            val newBlocks = state.blocks.toMutableList().apply {
                this[activeIdx] = this[activeIdx].copy(imageAlignment = alignment)
            }
            updateBlocksState(newBlocks = newBlocks)
            return
        }

        val targetIndices = selectedTextBlockIndices(state)
        if (targetIndices.isEmpty()) return
        pushUndoSnapshotIfNeeded(force = true)
        val newBlocks = state.blocks.toMutableList().apply {
            for (idx in targetIndices) {
                this[idx] = this[idx].copy(alignment = alignment)
            }
        }
        updateBlocksState(
            newBlocks = newBlocks,
            sectionAnchorBlockId = state.activeSectionAnchorBlockId,
            sectionSelection = state.activeSectionSelection,
        )
    }

    fun setActiveBlockFontFamily(fontKey: String?) {
        val state = _uiState.value
        val targetIndices = selectedTextBlockIndices(state)
        if (targetIndices.isEmpty()) return
        pushUndoSnapshotIfNeeded(force = true)
        val newBlocks = state.blocks.toMutableList().apply {
            for (idx in targetIndices) {
                this[idx] = this[idx].copy(fontFamilyKey = fontKey)
            }
        }
        updateBlocksState(
            newBlocks = newBlocks,
            sectionAnchorBlockId = state.activeSectionAnchorBlockId,
            sectionSelection = state.activeSectionSelection,
        )
    }

    private fun selectedTextBlockIndices(state: EditorUiState): List<Int> {
        val runRange = RichContentUtils.findContiguousTextSectionRange(
            state.blocks,
            state.activeSectionAnchorBlockId ?: state.activeBlockId,
        )
        val secSel = state.activeSectionSelection
        if (runRange != null && !secSel.collapsed) {
            val selMin = secSel.min
            val selMax = secSel.max
            var offset = 0
            val touched = mutableListOf<Int>()
            for (i in runRange) {
                val bStart = offset
                val bEnd = offset + state.blocks[i].text.length
                val overlaps = maxOf(selMin, bStart) <= minOf(selMax, bEnd)
                if (overlaps) touched.add(i)
                offset = bEnd + 1
            }
            if (touched.isNotEmpty()) return touched
        }
        val idx = state.blocks.indexOfFirst { it.id == state.activeBlockId }
        return if (idx >= 0 && state.blocks[idx].type.isTextBlock) listOf(idx) else emptyList()
    }

    fun insertDividerAtCursor() {
        val state = _uiState.value
        pushUndoSnapshotIfNeeded(force = true)
        val idx = state.blocks.indexOfFirst { it.id == state.activeBlockId }
            .takeIf { it >= 0 } ?: (state.blocks.size - 1)
        val divider = RichBlock.dividerBlock()
        val trailingParagraph = RichBlock.emptyParagraph()
        val newBlocks = state.blocks.toMutableList().apply {
            add(idx + 1, divider)
            add(idx + 2, trailingParagraph)
        }
        updateBlocksState(
            newBlocks = newBlocks,
            activeBlockId = trailingParagraph.id,
            selection = TextRange.Zero,
            requestFocus = true,
        )
    }

    // --- Inline Image Insertion & Manipulation ---

    suspend fun importImageFromGallery(uri: Uri): String? {
        val state = _uiState.value
        val uid = currentSignedInUidOrLocal()
        val asset = container.imageRepository.importFromUri(
            sourceUri = uri,
            bookId = state.bookId,
            chapterId = state.chapterId,
            userId = uid,
        )
        return asset?.localUri
    }

    suspend fun importImageFromCameraFile(filePath: String): String? {
        val state = _uiState.value
        val uid = currentSignedInUidOrLocal()
        val asset = container.imageRepository.registerExistingFile(
            filePath = filePath,
            bookId = state.bookId,
            chapterId = state.chapterId,
            userId = uid,
        )
        return asset?.localUri
    }

    private suspend fun currentSignedInUidOrLocal(): String {
        val prefs = container.settingsRepository.preferencesFlow.first()
        return prefs.authUser.takeIf { it.isSignedIn && it.uid.isNotBlank() && it.uid != "local_user" }?.uid
            ?: "local_user"
    }

    /**
     * Inserts an inline image directly at the current cursor position by splitting the active
     * paragraph cleanly so the image remains embedded right between Paragraph 1 and Paragraph 2.
     */
    fun insertInlineImageAtCursor(
        imageUri: String,
        caption: String?,
        size: ImageSize = ImageSize.FULL,
        alignment: BlockAlignment = BlockAlignment.CENTER,
    ) {
        val state = _uiState.value
        pushUndoSnapshotIfNeeded(force = true)
        val imageBlock = RichBlock.imageBlock(
            uri = imageUri,
            caption = caption,
            size = size,
            alignment = alignment,
        )
        val newBlocks = state.blocks.toMutableList()
        val activeIdx = newBlocks.indexOfFirst { it.id == state.activeBlockId }

        val focusParagraphId: String
        if (activeIdx >= 0 && newBlocks[activeIdx].type.isTextBlock) {
            val activeBlock = newBlocks[activeIdx]
            val cursorPos = state.activeSelection.end.coerceIn(0, activeBlock.text.length)
            if (activeBlock.text.isBlank()) {
                // Insert right before the empty paragraph so the user can continue typing right below
                newBlocks.add(activeIdx, imageBlock)
                focusParagraphId = activeBlock.id
            } else if (cursorPos == activeBlock.text.length) {
                val afterParagraph = RichBlock.emptyParagraph(activeBlock.alignment)
                newBlocks.add(activeIdx + 1, imageBlock)
                newBlocks.add(activeIdx + 2, afterParagraph)
                focusParagraphId = afterParagraph.id
            } else {
                val (beforeBlock, afterBlock) = RichContentUtils.splitBlockAtCursor(activeBlock, cursorPos)
                newBlocks[activeIdx] = beforeBlock
                newBlocks.add(activeIdx + 1, imageBlock)
                newBlocks.add(activeIdx + 2, afterBlock)
                focusParagraphId = afterBlock.id
            }
        } else {
            val afterParagraph = RichBlock.emptyParagraph()
            newBlocks.add(imageBlock)
            newBlocks.add(afterParagraph)
            focusParagraphId = afterParagraph.id
        }

        updateBlocksState(
            newBlocks = newBlocks,
            activeBlockId = focusParagraphId,
            selection = TextRange.Zero,
            selectedImageId = imageBlock.id,
            requestFocus = true,
        )
    }

    fun selectImageBlock(blockId: String?) {
        _uiState.update { it.copy(selectedImageBlockId = blockId) }
    }

    fun updateImageSize(blockId: String, size: ImageSize) {
        updateImageBlock(blockId) { it.copy(imageSize = size) }
    }

    fun updateImageAlignment(blockId: String, alignment: BlockAlignment) {
        updateImageBlock(blockId) { it.copy(imageAlignment = alignment) }
    }

    fun updateImageCaption(blockId: String, caption: String) {
        updateImageBlock(blockId) { it.copy(imageCaption = caption.trim().ifBlank { null }) }
    }

    fun replaceImageUri(blockId: String, newUri: String) {
        updateImageBlock(blockId) { it.copy(imageUri = newUri) }
    }

    fun removeImageBlock(blockId: String) {
        deleteBlockOrMergeUp(blockId)
    }

    private fun updateImageBlock(blockId: String, transform: (RichBlock) -> RichBlock) {
        val state = _uiState.value
        val idx = state.blocks.indexOfFirst { it.id == blockId }
        if (idx < 0) return
        pushUndoSnapshotIfNeeded(force = true)
        val newBlocks = state.blocks.toMutableList().apply { this[idx] = transform(this[idx]) }
        updateBlocksState(newBlocks = newBlocks, selectedImageId = blockId)
    }

    // --- Undo / Redo ---

    fun undo() {
        val prev = undoStack.removeLastOrNull() ?: return
        val current = _uiState.value
        redoStack.addLast(EditorSnapshot(current.documentTitle, current.blocks))
        applyHistorySnapshot(prev, current)
    }

    fun redo() {
        val next = redoStack.removeLastOrNull() ?: return
        val current = _uiState.value
        undoStack.addLast(EditorSnapshot(current.documentTitle, current.blocks))
        applyHistorySnapshot(next, current)
    }

    private fun applyHistorySnapshot(snapshot: EditorSnapshot, current: EditorUiState) {
        val active = snapshot.blocks.firstOrNull { it.id == current.activeBlockId } ?: snapshot.blocks.first()
        val localSel = TextRange(active.text.length)
        val (anchorId, sectionSel) = deriveSectionCursor(snapshot.blocks, active.id, localSel)
        editRevision++
        _uiState.update {
            it.copy(
                documentTitle = snapshot.documentTitle,
                blocks = snapshot.blocks,
                activeBlockId = active.id,
                activeSelection = localSel,
                activeSectionAnchorBlockId = anchorId,
                activeSectionSelection = sectionSel,
                focusRequestNonce = if (active.type.isTextBlock && active.id != current.activeBlockId) it.focusRequestNonce + 1L else it.focusRequestNonce,
                externalSyncVersion = it.externalSyncVersion + 1,
                wordCount = RichContentUtils.countWords(snapshot.blocks),
                characterCount = RichContentUtils.countCharacters(snapshot.blocks),
                canUndo = undoStack.isNotEmpty(),
                canRedo = redoStack.isNotEmpty(),
                saveStatus = SaveStatus.UNSAVED,
                cloudSyncState = if (it.isCloudDocument) EditorCloudSyncState.PENDING else EditorCloudSyncState.HIDDEN,
            )
        }
        scheduleAutoSave()
    }

    private fun pushUndoSnapshotIfNeeded(force: Boolean) {
        val now = System.currentTimeMillis()
        if (!force && now - lastUndoPushTime < 900L && undoStack.isNotEmpty()) return
        val current = _uiState.value
        undoStack.addLast(EditorSnapshot(current.documentTitle, current.blocks))
        if (undoStack.size > 40) undoStack.removeFirst()
        redoStack.clear()
        lastUndoPushTime = now
    }

    // --- Auto-save & Manual Save ---

    private fun updateBlocksState(
        newBlocks: List<RichBlock>,
        activeBlockId: String? = _uiState.value.activeBlockId,
        selection: TextRange = _uiState.value.activeSelection,
        sectionAnchorBlockId: String? = null,
        sectionSelection: TextRange? = null,
        activeInlineStyle: ActiveInlineStyle = _uiState.value.activeInlineStyle,
        selectedImageId: String? = _uiState.value.selectedImageBlockId,
        requestFocus: Boolean = false,
        bumpExternalSync: Boolean = true,
    ) {
        val safeBlocks = if (newBlocks.isEmpty()) listOf(RichBlock.emptyParagraph()) else newBlocks
        val resolvedActiveId = activeBlockId ?: safeBlocks.first().id
        val (derivedAnchor, derivedSectionSel) = if (sectionAnchorBlockId != null && sectionSelection != null) {
            sectionAnchorBlockId to sectionSelection
        } else {
            deriveSectionCursor(safeBlocks, resolvedActiveId, selection)
        }
        editRevision++
        _uiState.update {
            it.copy(
                blocks = safeBlocks,
                activeBlockId = resolvedActiveId,
                activeSelection = selection,
                activeSectionAnchorBlockId = derivedAnchor,
                activeSectionSelection = derivedSectionSel,
                activeInlineStyle = activeInlineStyle,
                selectedImageBlockId = selectedImageId,
                focusRequestNonce = if (requestFocus) it.focusRequestNonce + 1L else it.focusRequestNonce,
                externalSyncVersion = if (bumpExternalSync) it.externalSyncVersion + 1 else it.externalSyncVersion,
                wordCount = RichContentUtils.countWords(safeBlocks),
                characterCount = RichContentUtils.countCharacters(safeBlocks),
                canUndo = undoStack.isNotEmpty(),
                canRedo = redoStack.isNotEmpty(),
                saveStatus = SaveStatus.UNSAVED,
                cloudSyncState = if (it.isCloudDocument) EditorCloudSyncState.PENDING else EditorCloudSyncState.HIDDEN,
            )
        }
        scheduleAutoSave()
    }

    private fun lineBoundsOf(text: String): List<Pair<Int, Int>> {
        val result = mutableListOf<Pair<Int, Int>>()
        var start = 0
        for (i in text.indices) {
            if (text[i] == '\n') {
                result.add(start to i)
                start = i + 1
            }
        }
        result.add(start to text.length)
        return result
    }

    private fun deriveSectionCursor(
        blocks: List<RichBlock>,
        activeBlockId: String?,
        blockSelection: TextRange,
    ): Pair<String?, TextRange> {
        val runRange = RichContentUtils.findContiguousTextSectionRange(blocks, activeBlockId)
            ?: return null to TextRange.Zero
        val anchorId = blocks[runRange.first].id
        var offset = 0
        for (i in runRange) {
            val b = blocks[i]
            if (b.id == activeBlockId) {
                val s = blockSelection.start.coerceIn(0, b.text.length)
                val e = blockSelection.end.coerceIn(0, b.text.length)
                return anchorId to TextRange(offset + s, offset + e)
            }
            offset += b.text.length + 1
        }
        return anchorId to TextRange.Zero
    }

    private fun mapSectionSelectionToActiveBlock(
        run: List<RichBlock>,
        sectionSelection: TextRange,
    ): Triple<RichBlock, TextRange, ActiveInlineStyle> {
        val cursorOffset = sectionSelection.end.coerceAtLeast(0)
        var offset = 0
        for (idx in run.indices) {
            val b = run[idx]
            val start = offset
            val end = offset + b.text.length
            if (cursorOffset <= end || idx == run.lastIndex) {
                val s = if (sectionSelection.min >= start && sectionSelection.max <= end) {
                    TextRange(
                        (sectionSelection.start - start).coerceIn(0, b.text.length),
                        (sectionSelection.end - start).coerceIn(0, b.text.length),
                    )
                } else {
                    TextRange((cursorOffset - start).coerceIn(0, b.text.length))
                }
                val style = RichContentUtils.inspectStyleAt(b.spans, s.min, s.max)
                return Triple(b, s, style)
            }
            offset = end + 1
        }
        val first = run.first()
        return Triple(first, TextRange.Zero, ActiveInlineStyle())
    }

    private fun scheduleAutoSave() {
        autoSaveJob?.cancel()
        autoSaveJob = viewModelScope.launch {
            delay(1100L)
            persistNow()
        }
    }

    fun saveNow(onSaved: (() -> Unit)? = null) {
        autoSaveJob?.cancel()
        viewModelScope.launch {
            persistNow()
            onSaved?.invoke()
        }
    }

    fun syncCloudNow() {
        val state = _uiState.value
        if (state.isLoading || !state.isCloudDocument) return
        autoSaveJob?.cancel()
        viewModelScope.launch {
            if (_uiState.value.saveStatus != SaveStatus.SAVED) {
                persistNow()
            } else {
                launchLiveSync(editRevision)
            }
        }
    }

    suspend fun flushBeforeExit() {
        autoSaveJob?.cancel()
        val state = _uiState.value
        if (state.isLoading) return
        if (state.saveStatus != SaveStatus.SAVED) {
            _uiState.update { it.copy(saveStatus = SaveStatus.SAVING) }
            saveStateToRepositories(state)
            _uiState.update { it.copy(saveStatus = SaveStatus.SAVED) }
        }
        val latest = _uiState.value
        if (latest.isCloudDocument && latest.cloudSyncState != EditorCloudSyncState.SYNCED) {
            detachedSyncScope.launch {
                val outcome = container.syncManager.syncNow()
                if (outcome is SyncOutcome.Failure) {
                    container.scheduleSyncIfSignedIn(true)
                }
            }
        }
    }

    private suspend fun persistNow() {
        val state = _uiState.value
        if (state.isLoading) return
        val syncedRevision = editRevision
        _uiState.update { it.copy(saveStatus = SaveStatus.SAVING) }
        saveStateToRepositories(state)
        val latest = _uiState.value
        val hasNewerEdits = editRevision != syncedRevision
        _uiState.update {
            it.copy(
                saveStatus = if (hasNewerEdits) SaveStatus.UNSAVED else SaveStatus.SAVED,
            )
        }
        if (!hasNewerEdits && latest.isCloudDocument) {
            launchLiveSync(syncedRevision)
        }
    }

    private fun launchLiveSync(revisionAtSyncStart: Long) {
        if (!_uiState.value.isCloudDocument) return
        liveSyncJob?.cancel()
        liveSyncJob = viewModelScope.launch {
            _uiState.update {
                if (it.isCloudDocument) it.copy(cloudSyncState = EditorCloudSyncState.SYNCING) else it
            }
            val outcome = withContext(Dispatchers.IO) {
                container.syncManager.syncNow()
            }
            val latestState = _uiState.value
            if (!latestState.isCloudDocument) return@launch
            val isStillCurrent = editRevision == revisionAtSyncStart && latestState.saveStatus == SaveStatus.SAVED
            val nextCloudState = when (outcome) {
                is SyncOutcome.SkippedGuest -> EditorCloudSyncState.HIDDEN
                is SyncOutcome.Failure -> {
                    container.scheduleSyncIfSignedIn(true)
                    if (isStillCurrent) EditorCloudSyncState.ERROR else EditorCloudSyncState.PENDING
                }
                is SyncOutcome.Success -> {
                    if (isStillCurrent && isDocumentSyncedInDb(latestState)) {
                        EditorCloudSyncState.SYNCED
                    } else {
                        EditorCloudSyncState.PENDING
                    }
                }
            }
            _uiState.update {
                if (it.isCloudDocument) it.copy(cloudSyncState = nextCloudState) else it
            }
        }
    }

    private suspend fun isDocumentSyncedInDb(state: EditorUiState): Boolean = withContext(Dispatchers.IO) {
        when (state.targetType) {
            EditorTargetType.CHAPTER -> {
                val chId = state.chapterId ?: return@withContext false
                container.chapterRepository.getChapterById(chId)?.syncStatus == SyncStatus.SYNCED
            }
            EditorTargetType.WRITING_ENTRY -> {
                val eId = state.entryId ?: return@withContext false
                container.writingEntryRepository.getEntryById(eId)?.syncStatus == SyncStatus.SYNCED
            }
        }
    }

    private suspend fun saveStateToRepositories(state: EditorUiState) {
        val cleanTitle = state.documentTitle.trim().ifBlank {
            if (state.targetType == EditorTargetType.CHAPTER) "Chapter ${state.chapterNumber}" else "Untitled Note"
        }
        when (state.targetType) {
            EditorTargetType.CHAPTER -> {
                val chapterId = state.chapterId ?: return
                container.chapterRepository.saveChapterContent(
                    chapterId = chapterId,
                    title = cleanTitle,
                    blocks = state.blocks,
                )
            }
            EditorTargetType.WRITING_ENTRY -> {
                val entryId = state.entryId ?: return
                container.writingEntryRepository.saveEntryContent(
                    entryId = entryId,
                    title = cleanTitle,
                    blocks = state.blocks,
                )
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        autoSaveJob?.cancel()
        liveSyncJob?.cancel()
        val state = _uiState.value
        val needsSync = state.isCloudDocument && state.cloudSyncState != EditorCloudSyncState.SYNCED
        if (!state.isLoading && (state.saveStatus != SaveStatus.SAVED || needsSync)) {
            detachedSyncScope.launch {
                if (state.saveStatus != SaveStatus.SAVED) {
                    saveStateToRepositories(state)
                }
                if (state.isCloudDocument) {
                    val outcome = container.syncManager.syncNow()
                    if (outcome is SyncOutcome.Failure) {
                        container.scheduleSyncIfSignedIn(true)
                    }
                }
            }
        }
    }

    companion object {
        fun factory(container: FolioContainer): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return EditorViewModel(container) as T
                }
            }
    }
}
