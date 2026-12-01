package com.example.ui.viewmodel

import android.net.Uri
import androidx.compose.ui.text.TextRange
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.FolioContainer
import com.example.domain.model.ActiveInlineStyle
import com.example.domain.model.BlockAlignment
import com.example.domain.model.BlockType
import com.example.domain.model.Book
import com.example.domain.model.ImageSize
import com.example.domain.model.RichBlock
import com.example.domain.model.RichContentUtils
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

enum class SaveStatus {
    SAVED,
    SAVING,
    UNSAVED,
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
    val activeInlineStyle: ActiveInlineStyle = ActiveInlineStyle(),
    val saveStatus: SaveStatus = SaveStatus.SAVED,
    val wordCount: Int = 0,
    val characterCount: Int = 0,
    val canUndo: Boolean = false,
    val canRedo: Boolean = false,
    val selectedImageBlockId: String? = null,
    val chapterNumber: Int = 1,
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
    private var lastUndoPushTime: Long = 0L

    fun loadChapter(bookId: String, chapterId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val book: Book? = container.bookRepository.getBookById(bookId)
            val chapter = container.chapterRepository.getChapterById(chapterId)
            if (chapter != null) {
                undoStack.clear()
                redoStack.clear()
                val safeBlocks = if (chapter.blocks.isEmpty()) listOf(RichBlock.emptyParagraph()) else chapter.blocks
                val firstTextBlock = safeBlocks.firstOrNull { it.type.isTextBlock } ?: safeBlocks.first()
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
                    activeSelection = TextRange(firstTextBlock.text.length),
                    saveStatus = SaveStatus.SAVED,
                    wordCount = RichContentUtils.countWords(safeBlocks),
                    characterCount = RichContentUtils.countCharacters(safeBlocks),
                    chapterNumber = chapter.chapterNumber,
                )
                container.settingsRepository.setLastEdited(bookId, chapterId)
            } else {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun loadWritingEntry(entryId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val entry = container.writingEntryRepository.getEntryById(entryId)
            if (entry != null) {
                undoStack.clear()
                redoStack.clear()
                val safeBlocks = if (entry.blocks.isEmpty()) listOf(RichBlock.emptyParagraph()) else entry.blocks
                val firstTextBlock = safeBlocks.firstOrNull { it.type.isTextBlock } ?: safeBlocks.first()
                _uiState.value = EditorUiState(
                    isLoading = false,
                    targetType = EditorTargetType.WRITING_ENTRY,
                    entryId = entryId,
                    bookTitle = entry.entryType.label,
                    isContinuousBook = true,
                    documentTitle = entry.title,
                    blocks = safeBlocks,
                    activeBlockId = firstTextBlock.id,
                    activeSelection = TextRange(firstTextBlock.text.length),
                    saveStatus = SaveStatus.SAVED,
                    wordCount = RichContentUtils.countWords(safeBlocks),
                    characterCount = RichContentUtils.countCharacters(safeBlocks),
                )
            } else {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun onDocumentTitleChange(newTitle: String) {
        pushUndoSnapshotIfNeeded(force = false)
        _uiState.update { it.copy(documentTitle = newTitle, saveStatus = SaveStatus.UNSAVED) }
        scheduleAutoSave()
    }

    fun onBlockFocused(blockId: String, selection: TextRange) {
        val block = _uiState.value.blocks.find { it.id == blockId } ?: return
        val style = if (block.type.isTextBlock) {
            RichContentUtils.inspectStyleAt(block.spans, selection.min, selection.max)
        } else {
            ActiveInlineStyle()
        }
        _uiState.update {
            it.copy(
                activeBlockId = blockId,
                activeSelection = selection,
                activeInlineStyle = style,
                selectedImageBlockId = if (block.type == BlockType.IMAGE) blockId else null,
            )
        }
    }

    fun onBlockSelectionChange(blockId: String, selection: TextRange) {
        val block = _uiState.value.blocks.find { it.id == blockId } ?: return
        val style = RichContentUtils.inspectStyleAt(block.spans, selection.min, selection.max)
        _uiState.update {
            it.copy(
                activeBlockId = blockId,
                activeSelection = selection,
                activeInlineStyle = style,
            )
        }
    }

    fun onBlockTextChange(blockId: String, newText: String, newSelection: TextRange) {
        val state = _uiState.value
        val index = state.blocks.indexOfFirst { it.id == blockId }
        if (index < 0) return
        val oldBlock = state.blocks[index]

        // Detect newline pressed inside a block to cleanly split into a new paragraph block!
        if (newText.contains('\n') && !oldBlock.text.contains('\n')) {
            val newlineIdx = newText.indexOf('\n')
            val before = newText.substring(0, newlineIdx)
            val after = newText.substring(newlineIdx + 1)
            pushUndoSnapshotIfNeeded(force = true)

            val updatedBeforeSpans = RichContentUtils.adjustSpansForTextEdit(
                oldBlock.text, before, oldBlock.spans, state.activeInlineStyle
            )
            val updatedBefore = oldBlock.copy(text = before, spans = updatedBeforeSpans)
            val nextType = when (oldBlock.type) {
                BlockType.BULLET_LIST, BlockType.ORDERED_LIST -> {
                    if (before.isBlank()) BlockType.PARAGRAPH else oldBlock.type
                }
                else -> BlockType.PARAGRAPH
            }
            val newBlock = RichBlock(
                id = UUID.randomUUID().toString(),
                type = nextType,
                text = after,
                alignment = oldBlock.alignment,
                fontFamilyKey = oldBlock.fontFamilyKey,
            )
            val newBlocks = state.blocks.toMutableList().apply {
                this[index] = updatedBefore
                add(index + 1, newBlock)
            }
            updateBlocksState(
                newBlocks = newBlocks,
                activeBlockId = newBlock.id,
                selection = TextRange(0),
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
        val state = _uiState.value
        val activeId = state.activeBlockId
        val idx = state.blocks.indexOfFirst { it.id == activeId }
        if (idx >= 0 && !state.activeSelection.collapsed) {
            pushUndoSnapshotIfNeeded(force = true)
            val block = state.blocks[idx]
            val updatedSpans = RichContentUtils.applyStyleToRange(
                textLength = block.text.length,
                existingSpans = block.spans,
                rangeStart = state.activeSelection.min,
                rangeEnd = state.activeSelection.max,
            ) { it.copy(textColorHex = hex) }
            val newBlocks = state.blocks.toMutableList().apply { this[idx] = block.copy(spans = updatedSpans) }
            updateBlocksState(
                newBlocks = newBlocks,
                activeInlineStyle = state.activeInlineStyle.copy(textColorHex = hex),
            )
        } else {
            _uiState.update { it.copy(activeInlineStyle = it.activeInlineStyle.copy(textColorHex = hex)) }
        }
    }

    fun setHighlightColor(hex: String?) {
        val state = _uiState.value
        val activeId = state.activeBlockId
        val idx = state.blocks.indexOfFirst { it.id == activeId }
        if (idx >= 0 && !state.activeSelection.collapsed) {
            pushUndoSnapshotIfNeeded(force = true)
            val block = state.blocks[idx]
            val updatedSpans = RichContentUtils.applyStyleToRange(
                textLength = block.text.length,
                existingSpans = block.spans,
                rangeStart = state.activeSelection.min,
                rangeEnd = state.activeSelection.max,
            ) { it.copy(highlightColorHex = hex) }
            val newBlocks = state.blocks.toMutableList().apply { this[idx] = block.copy(spans = updatedSpans) }
            updateBlocksState(
                newBlocks = newBlocks,
                activeInlineStyle = state.activeInlineStyle.copy(highlightColorHex = hex),
            )
        } else {
            _uiState.update { it.copy(activeInlineStyle = it.activeInlineStyle.copy(highlightColorHex = hex)) }
        }
    }

    private fun toggleInlineFlag(
        read: (ActiveInlineStyle) -> Boolean,
        writeActive: (ActiveInlineStyle, Boolean) -> ActiveInlineStyle,
        writeSpan: (com.example.domain.model.TextSpanStyle, Boolean) -> com.example.domain.model.TextSpanStyle,
    ) {
        val state = _uiState.value
        val newValue = !read(state.activeInlineStyle)
        val activeId = state.activeBlockId
        val idx = state.blocks.indexOfFirst { it.id == activeId }

        if (idx >= 0 && !state.activeSelection.collapsed) {
            pushUndoSnapshotIfNeeded(force = true)
            val block = state.blocks[idx]
            val updatedSpans = RichContentUtils.applyStyleToRange(
                textLength = block.text.length,
                existingSpans = block.spans,
                rangeStart = state.activeSelection.min,
                rangeEnd = state.activeSelection.max,
            ) { writeSpan(it, newValue) }
            val newBlocks = state.blocks.toMutableList().apply { this[idx] = block.copy(spans = updatedSpans) }
            updateBlocksState(
                newBlocks = newBlocks,
                activeInlineStyle = writeActive(state.activeInlineStyle, newValue),
            )
        } else {
            _uiState.update { it.copy(activeInlineStyle = writeActive(it.activeInlineStyle, newValue)) }
        }
    }

    // --- Block Style, Alignment, Font, & Dividers ---

    fun setActiveBlockType(blockType: BlockType) {
        val state = _uiState.value
        val idx = state.blocks.indexOfFirst { it.id == state.activeBlockId }
        if (idx < 0) return
        val block = state.blocks[idx]
        if (!block.type.isTextBlock) return

        pushUndoSnapshotIfNeeded(force = true)
        val target = if (block.type == blockType && blockType != BlockType.PARAGRAPH) BlockType.PARAGRAPH else blockType
        val newBlocks = state.blocks.toMutableList().apply { this[idx] = block.copy(type = target) }
        updateBlocksState(newBlocks = newBlocks)
    }

    fun setActiveBlockAlignment(alignment: BlockAlignment) {
        val state = _uiState.value
        val idx = state.blocks.indexOfFirst { it.id == state.activeBlockId }
        if (idx < 0) return
        val block = state.blocks[idx]
        pushUndoSnapshotIfNeeded(force = true)
        val newBlocks = state.blocks.toMutableList().apply {
            this[idx] = if (block.type == BlockType.IMAGE) {
                block.copy(imageAlignment = alignment)
            } else {
                block.copy(alignment = alignment)
            }
        }
        updateBlocksState(newBlocks = newBlocks)
    }

    fun setActiveBlockFontFamily(fontKey: String?) {
        val state = _uiState.value
        val idx = state.blocks.indexOfFirst { it.id == state.activeBlockId }
        if (idx < 0) return
        val block = state.blocks[idx]
        if (!block.type.isTextBlock) return
        pushUndoSnapshotIfNeeded(force = true)
        val newBlocks = state.blocks.toMutableList().apply { this[idx] = block.copy(fontFamilyKey = fontKey) }
        updateBlocksState(newBlocks = newBlocks)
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
        )
    }

    // --- Inline Image Insertion & Manipulation ---

    suspend fun importImageFromGallery(uri: Uri): String? {
        val state = _uiState.value
        val asset = container.imageRepository.importFromUri(
            sourceUri = uri,
            bookId = state.bookId,
            chapterId = state.chapterId,
        )
        return asset?.localUri
    }

    suspend fun importImageFromCameraFile(filePath: String): String? {
        val state = _uiState.value
        val asset = container.imageRepository.registerExistingFile(
            filePath = filePath,
            bookId = state.bookId,
            chapterId = state.chapterId,
        )
        return asset?.localUri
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
        val active = prev.blocks.firstOrNull { it.id == current.activeBlockId } ?: prev.blocks.first()
        _uiState.update {
            it.copy(
                documentTitle = prev.documentTitle,
                blocks = prev.blocks,
                activeBlockId = active.id,
                activeSelection = TextRange(active.text.length),
                wordCount = RichContentUtils.countWords(prev.blocks),
                characterCount = RichContentUtils.countCharacters(prev.blocks),
                canUndo = undoStack.isNotEmpty(),
                canRedo = redoStack.isNotEmpty(),
                saveStatus = SaveStatus.UNSAVED,
            )
        }
        scheduleAutoSave()
    }

    fun redo() {
        val next = redoStack.removeLastOrNull() ?: return
        val current = _uiState.value
        undoStack.addLast(EditorSnapshot(current.documentTitle, current.blocks))
        val active = next.blocks.firstOrNull { it.id == current.activeBlockId } ?: next.blocks.first()
        _uiState.update {
            it.copy(
                documentTitle = next.documentTitle,
                blocks = next.blocks,
                activeBlockId = active.id,
                activeSelection = TextRange(active.text.length),
                wordCount = RichContentUtils.countWords(next.blocks),
                characterCount = RichContentUtils.countCharacters(next.blocks),
                canUndo = undoStack.isNotEmpty(),
                canRedo = redoStack.isNotEmpty(),
                saveStatus = SaveStatus.UNSAVED,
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
        activeInlineStyle: ActiveInlineStyle = _uiState.value.activeInlineStyle,
        selectedImageId: String? = _uiState.value.selectedImageBlockId,
    ) {
        val safeBlocks = if (newBlocks.isEmpty()) listOf(RichBlock.emptyParagraph()) else newBlocks
        _uiState.update {
            it.copy(
                blocks = safeBlocks,
                activeBlockId = activeBlockId ?: safeBlocks.first().id,
                activeSelection = selection,
                activeInlineStyle = activeInlineStyle,
                selectedImageBlockId = selectedImageId,
                wordCount = RichContentUtils.countWords(safeBlocks),
                characterCount = RichContentUtils.countCharacters(safeBlocks),
                canUndo = undoStack.isNotEmpty(),
                canRedo = redoStack.isNotEmpty(),
                saveStatus = SaveStatus.UNSAVED,
            )
        }
        scheduleAutoSave()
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

    suspend fun flushBeforeExit() {
        autoSaveJob?.cancel()
        if (_uiState.value.saveStatus != SaveStatus.SAVED) {
            persistNow()
        }
    }

    private suspend fun persistNow() {
        val state = _uiState.value
        if (state.isLoading) return
        _uiState.update { it.copy(saveStatus = SaveStatus.SAVING) }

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
        _uiState.update { it.copy(saveStatus = SaveStatus.SAVED) }
    }

    override fun onCleared() {
        super.onCleared()
        autoSaveJob?.cancel()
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
