package com.ashadujjaman.akhor.ui.screens

import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.FormatAlignLeft
import androidx.compose.material.icons.automirrored.rounded.FormatAlignRight
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FormatAlignCenter
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.ParagraphStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.ashadujjaman.akhor.data.local.LocalMediaManager
import com.ashadujjaman.akhor.domain.model.ActiveInlineStyle
import com.ashadujjaman.akhor.domain.model.BlockAlignment
import com.ashadujjaman.akhor.domain.model.BlockType
import com.ashadujjaman.akhor.domain.model.EditorCanvasItem
import com.ashadujjaman.akhor.domain.model.ImageAsset
import com.ashadujjaman.akhor.domain.model.ImageSize
import com.ashadujjaman.akhor.domain.model.RichBlock
import com.ashadujjaman.akhor.domain.model.RichContentUtils
import com.ashadujjaman.akhor.domain.model.RichEditorHtmlBridge
import com.ashadujjaman.akhor.ui.components.FullscreenImageDialog
import com.ashadujjaman.akhor.ui.theme.AkhorTheme
import com.ashadujjaman.akhor.ui.theme.containsBengaliScript
import com.ashadujjaman.akhor.ui.theme.parseHexColorOrNull
import com.ashadujjaman.akhor.ui.theme.resolveEditorialFontFamily
import com.ashadujjaman.akhor.ui.viewmodel.EditorTargetType
import com.ashadujjaman.akhor.ui.viewmodel.EditorViewModel
import com.ashadujjaman.akhor.ui.viewmodel.SaveStatus
import com.mohamedrejeb.richeditor.model.RichTextState
import com.mohamedrejeb.richeditor.model.rememberRichTextState
import com.mohamedrejeb.richeditor.ui.BasicRichTextEditor
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WritingEditorScreen(
    editorViewModel: EditorViewModel,
    mediaManager: LocalMediaManager,
    defaultFontKey: String,
    defaultLineSpacingSp: Float = 24f,
    galleryImages: List<ImageAsset> = emptyList(),
    onSaveGalleryImage: (suspend (Bitmap, String) -> ImageAsset?)? = null,
    onNavigateBack: () -> Unit,
    onOpenReader: ((bookId: String, chapterId: String) -> Unit)?,
) {
    val colors = AkhorTheme.colors
    val uiState by editorViewModel.uiState.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    val haptic = LocalHapticFeedback.current

    val canvasItems = remember(uiState.blocks) {
        RichContentUtils.buildEditorCanvasItems(uiState.blocks)
    }

    LaunchedEffect(uiState.focusRequestNonce) {
        if (uiState.focusRequestNonce > 0L) {
            val itemIdx = canvasItems.indexOfFirst { item ->
                when (item) {
                    is EditorCanvasItem.TextSection ->
                        item.anchorBlockId == uiState.activeSectionAnchorBlockId ||
                            item.ranges.any { it.block.id == uiState.activeBlockId }
                    is EditorCanvasItem.MediaBlock -> item.block.id == uiState.activeBlockId
                }
            }
            if (itemIdx >= 0) {
                val listItemIdx = itemIdx + 1 // offset 1 for editor_doc_title header item
                val visible = listState.layoutInfo.visibleItemsInfo.any { it.index == listItemIdx }
                if (!visible) {
                    listState.animateScrollToItem(listItemIdx)
                }
            }
        }
    }

    var showMoreMenu by remember { mutableStateOf(false) }
    var showInsertImageSheet by remember { mutableStateOf(false) }
    var fullscreenImage by remember { mutableStateOf<Pair<String, String?>?>(null) }
    var editingCaptionBlock by remember { mutableStateOf<RichBlock?>(null) }
    var replacingImageBlockId by remember { mutableStateOf<String?>(null) }

    val sectionRichStates = remember { mutableStateMapOf<String, RichTextState>() }
    val sectionFlushHandlers = remember { mutableStateMapOf<String, () -> Unit>() }

    fun flushAllRichSections() {
        sectionFlushHandlers.values.toList().forEach { it.invoke() }
    }

    val activeRichState: RichTextState? =
        sectionRichStates[uiState.activeSectionAnchorBlockId ?: canvasItems.filterIsInstance<EditorCanvasItem.TextSection>().firstOrNull()?.anchorBlockId]

    val replacePhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        val targetId = replacingImageBlockId
        if (uri != null && targetId != null) {
            scope.launch {
                val savedUri = editorViewModel.importImageFromGallery(uri)
                if (savedUri != null) {
                    editorViewModel.replaceImageUri(targetId, savedUri)
                }
            }
        }
        replacingImageBlockId = null
    }

    val handleSafeBack: () -> Unit = {
        flushAllRichSections()
        scope.launch {
            editorViewModel.flushBeforeExit()
            onNavigateBack()
        }
    }

    BackHandler(onBack = handleSafeBack)

    val activeBlock = uiState.blocks.find { it.id == uiState.activeBlockId }
        ?: uiState.blocks.firstOrNull()

    val saveStatusText = when (uiState.saveStatus) {
        SaveStatus.SAVED -> "Saved"
        SaveStatus.SAVING -> "Saving…"
        SaveStatus.UNSAVED -> "Unsaved"
    }

    Scaffold(
        topBar = {
            Surface(
                color = colors.surface,
                border = BorderStroke(1.dp, colors.border),
            ) {
                TopAppBar(
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Column(modifier = Modifier.weight(1f, fill = false)) {
                                Text(
                                    text = uiState.bookTitle.ifBlank { "Writing Studio" },
                                    style = MaterialTheme.typography.titleSmall,
                                    color = colors.textPrimary,
                                    fontFamily = resolveEditorialFontFamily(
                                        if (uiState.bookTitle.containsBengaliScript()) "NOTO_SERIF_BENGALI" else "LORA_SERIF",
                                        uiState.bookTitle.containsBengaliScript(),
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                SaveStatusPill(status = uiState.saveStatus)
                            }
                        }
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = handleSafeBack,
                            modifier = Modifier.testTag("editor_back_button"),
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Save and go back", tint = colors.textPrimary)
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                flushAllRichSections()
                                editorViewModel.saveNow()
                            },
                            modifier = Modifier.testTag("editor_manual_save_button"),
                        ) {
                            Icon(
                                Icons.Rounded.Save,
                                contentDescription = "Save now",
                                tint = colors.primary,
                            )
                        }
                        if (uiState.targetType == EditorTargetType.CHAPTER &&
                            uiState.bookId != null && uiState.chapterId != null && onOpenReader != null
                        ) {
                            IconButton(
                                onClick = {
                                    flushAllRichSections()
                                    scope.launch {
                                        editorViewModel.flushBeforeExit()
                                        onOpenReader(uiState.bookId!!, uiState.chapterId!!)
                                    }
                                },
                                modifier = Modifier.testTag("editor_open_reader_button"),
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Rounded.MenuBook,
                                    contentDescription = "Read chapter",
                                    tint = colors.secondary,
                                )
                            }
                        }
                        Box {
                            IconButton(onClick = { showMoreMenu = true }) {
                                Icon(Icons.Rounded.MoreVert, contentDescription = "More editor options", tint = colors.textPrimary)
                            }
                            DropdownMenu(expanded = showMoreMenu, onDismissRequest = { showMoreMenu = false }) {
                                DropdownMenuItem(
                                    text = { Text("Insert Inline Image") },
                                    onClick = {
                                        showMoreMenu = false
                                        flushAllRichSections()
                                        showInsertImageSheet = true
                                    },
                                )
                                DropdownMenuItem(
                                    text = { Text("Insert Divider") },
                                    onClick = {
                                        showMoreMenu = false
                                        flushAllRichSections()
                                        editorViewModel.insertDividerAtCursor()
                                    },
                                )
                                DropdownMenuItem(
                                    text = { Text("Save Now") },
                                    onClick = {
                                        showMoreMenu = false
                                        flushAllRichSections()
                                        editorViewModel.saveNow()
                                    },
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = colors.surface,
                    ),
                )
            }
        },
        bottomBar = {
            if (!uiState.isLoading) {
                val curSpan = activeRichState?.currentSpanStyle
                val liveInlineStyle = if (curSpan != null) {
                    ActiveInlineStyle(
                        bold = curSpan.fontWeight == FontWeight.Bold || (curSpan.fontWeight?.weight ?: 0) >= 600,
                        italic = curSpan.fontStyle == FontStyle.Italic,
                        underline = curSpan.textDecoration?.contains(TextDecoration.Underline) == true,
                        strikethrough = curSpan.textDecoration?.contains(TextDecoration.LineThrough) == true,
                    )
                } else {
                    uiState.activeInlineStyle
                }
                val liveBlockType = when {
                    activeRichState?.isUnorderedList == true -> BlockType.BULLET_LIST
                    activeRichState?.isOrderedList == true -> BlockType.ORDERED_LIST
                    curSpan?.fontSize == 25.sp -> BlockType.HEADING_1
                    curSpan?.fontSize == 21.sp -> BlockType.HEADING_2
                    curSpan?.fontSize == 18.5.sp -> BlockType.HEADING_3
                    else -> activeBlock?.type ?: BlockType.PARAGRAPH
                }
                val liveAlign = when (activeRichState?.currentParagraphStyle?.textAlign) {
                    TextAlign.Center -> BlockAlignment.CENTER
                    TextAlign.End -> BlockAlignment.RIGHT
                    TextAlign.Justify -> BlockAlignment.JUSTIFY
                    TextAlign.Start -> BlockAlignment.LEFT
                    else -> activeBlock?.alignment ?: BlockAlignment.LEFT
                }

                WritingEditorToolbar(
                    activeBlockType = liveBlockType,
                    activeAlignment = liveAlign,
                    activeFontKey = activeBlock?.fontFamilyKey ?: defaultFontKey,
                    inlineStyle = liveInlineStyle,
                    canUndo = uiState.canUndo,
                    canRedo = uiState.canRedo,
                    wordCount = uiState.wordCount,
                    characterCount = uiState.characterCount,
                    saveStatusLabel = saveStatusText,
                    onUndo = {
                        flushAllRichSections()
                        editorViewModel.undo()
                    },
                    onRedo = {
                        flushAllRichSections()
                        editorViewModel.redo()
                    },
                    onToggleBold = {
                        val st = activeRichState
                        if (st != null) {
                            st.toggleSpanStyle(SpanStyle(fontWeight = FontWeight.Bold))
                            flushAllRichSections()
                        } else {
                            editorViewModel.toggleBold()
                        }
                    },
                    onToggleItalic = {
                        val st = activeRichState
                        if (st != null) {
                            st.toggleSpanStyle(SpanStyle(fontStyle = FontStyle.Italic))
                            flushAllRichSections()
                        } else {
                            editorViewModel.toggleItalic()
                        }
                    },
                    onToggleUnderline = {
                        val st = activeRichState
                        if (st != null) {
                            st.toggleSpanStyle(SpanStyle(textDecoration = TextDecoration.Underline))
                            flushAllRichSections()
                        } else {
                            editorViewModel.toggleUnderline()
                        }
                    },
                    onToggleStrikethrough = {
                        val st = activeRichState
                        if (st != null) {
                            st.toggleSpanStyle(SpanStyle(textDecoration = TextDecoration.LineThrough))
                            flushAllRichSections()
                        } else {
                            editorViewModel.toggleStrikethrough()
                        }
                    },
                    onSelectBlockType = { targetType ->
                        val st = activeRichState
                        if (st != null) {
                            when (targetType) {
                                BlockType.BULLET_LIST -> st.toggleUnorderedList()
                                BlockType.ORDERED_LIST -> st.toggleOrderedList()
                                BlockType.HEADING_1 -> {
                                    clearHeadingSpans(st)
                                    st.toggleSpanStyle(SpanStyle(fontSize = 25.sp, fontWeight = FontWeight.SemiBold))
                                }
                                BlockType.HEADING_2 -> {
                                    clearHeadingSpans(st)
                                    st.toggleSpanStyle(SpanStyle(fontSize = 21.sp, fontWeight = FontWeight.SemiBold))
                                }
                                BlockType.HEADING_3 -> {
                                    clearHeadingSpans(st)
                                    st.toggleSpanStyle(SpanStyle(fontSize = 18.5.sp, fontWeight = FontWeight.Medium))
                                }
                                BlockType.BLOCKQUOTE -> {
                                    st.toggleSpanStyle(SpanStyle(fontStyle = FontStyle.Italic))
                                }
                                else -> {
                                    clearHeadingSpans(st)
                                    if (st.isUnorderedList) st.toggleUnorderedList()
                                    if (st.isOrderedList) st.toggleOrderedList()
                                }
                            }
                            flushAllRichSections()
                        } else {
                            editorViewModel.setActiveBlockType(targetType)
                        }
                    },
                    onSelectAlignment = { align ->
                        val st = activeRichState
                        if (st != null) {
                            val ta = when (align) {
                                BlockAlignment.CENTER -> TextAlign.Center
                                BlockAlignment.RIGHT -> TextAlign.End
                                BlockAlignment.JUSTIFY -> TextAlign.Justify
                                BlockAlignment.LEFT -> TextAlign.Start
                            }
                            st.toggleParagraphStyle(ParagraphStyle(textAlign = ta))
                            flushAllRichSections()
                        } else {
                            editorViewModel.setActiveBlockAlignment(align)
                        }
                    },
                    onSelectFont = { fontKey ->
                        flushAllRichSections()
                        editorViewModel.setActiveBlockFontFamily(fontKey)
                    },
                    onSelectTextColor = { hex ->
                        val st = activeRichState
                        if (st != null) {
                            val prev = st.currentSpanStyle.color
                            if (prev != Color.Unspecified) {
                                st.removeSpanStyle(SpanStyle(color = prev))
                            }
                            parseHexColorOrNull(hex)?.let { col ->
                                st.addSpanStyle(SpanStyle(color = col))
                            }
                            flushAllRichSections()
                        } else {
                            editorViewModel.setTextColor(hex)
                        }
                    },
                    onSelectHighlightColor = { hex ->
                        val st = activeRichState
                        if (st != null) {
                            val prev = st.currentSpanStyle.background
                            if (prev != Color.Unspecified) {
                                st.removeSpanStyle(SpanStyle(background = prev))
                            }
                            parseHexColorOrNull(hex)?.let { bg ->
                                st.addSpanStyle(SpanStyle(background = bg))
                            }
                            flushAllRichSections()
                        } else {
                            editorViewModel.setHighlightColor(hex)
                        }
                    },
                    onInsertImageClick = {
                        flushAllRichSections()
                        showInsertImageSheet = true
                    },
                    onInsertDividerClick = {
                        flushAllRichSections()
                        editorViewModel.insertDividerAtCursor()
                    },
                    modifier = Modifier
                        .navigationBarsPadding()
                        .imePadding(),
                )
            }
        },
        containerColor = colors.writingPaper,
    ) { innerPadding ->
        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(color = colors.primary)
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(colors.writingPaper)
                    .padding(innerPadding),
                contentAlignment = Alignment.TopCenter,
            ) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 680.dp)
                        .testTag("editor_canvas"),
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 22.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    // Chapter / Story / Entry Editable Title Header
                    item(key = "editor_doc_title") {
                        val titleBengali = uiState.documentTitle.containsBengaliScript()
                        val titleFont = resolveEditorialFontFamily(
                            if (titleBengali) "NOTO_SERIF_BENGALI" else "PLAYFAIR_DISPLAY",
                            titleBengali,
                        )
                        Column(modifier = Modifier.fillMaxWidth()) {
                            if (uiState.targetType == EditorTargetType.CHAPTER && !uiState.isContinuousBook) {
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = colors.softSurface,
                                ) {
                                    Text(
                                        text = "CHAPTER ${uiState.chapterNumber}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.primary,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 1.2.sp,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                            }
                            BasicTextField(
                                value = uiState.documentTitle,
                                onValueChange = { editorViewModel.onDocumentTitleChange(it) },
                                textStyle = TextStyle(
                                    fontFamily = titleFont,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 27.sp,
                                    lineHeight = 36.sp,
                                    color = colors.textPrimary,
                                ),
                                cursorBrush = SolidColor(colors.primary),
                                decorationBox = { inner ->
                                    Box {
                                        if (uiState.documentTitle.isEmpty()) {
                                            Text(
                                                text = if (uiState.isContinuousBook) "Story Title" else "Chapter Title",
                                                fontFamily = titleFont,
                                                fontSize = 27.sp,
                                                color = colors.textSecondary.copy(alpha = 0.55f),
                                            )
                                        }
                                        inner()
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("editor_chapter_title_input"),
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            HorizontalDivider(color = colors.border)
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }

                    // Seamless multi-paragraph note editor sections interleaved with Inline Images & Dividers
                    items(
                        items = canvasItems,
                        key = { item ->
                            when (item) {
                                is EditorCanvasItem.TextSection -> "section_${item.anchorBlockId}"
                                is EditorCanvasItem.MediaBlock -> "media_${item.block.id}"
                            }
                        },
                    ) { canvasItem ->
                        when (canvasItem) {
                            is EditorCanvasItem.MediaBlock -> {
                                val block = canvasItem.block
                                when (block.type) {
                                    BlockType.IMAGE -> {
                                        EditableInlineImageBlock(
                                            block = block,
                                            isSelected = uiState.selectedImageBlockId == block.id,
                                            defaultFontKey = defaultFontKey,
                                            onSelect = {
                                                editorViewModel.selectImageBlock(
                                                    if (uiState.selectedImageBlockId == block.id) null else block.id
                                                )
                                            },
                                            onResize = { size -> editorViewModel.updateImageSize(block.id, size) },
                                            onAlign = { align -> editorViewModel.updateImageAlignment(block.id, align) },
                                            onEditCaption = { editingCaptionBlock = block },
                                            onReplace = {
                                                replacingImageBlockId = block.id
                                                replacePhotoPicker.launch(
                                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                )
                                            },
                                            onPreviewFullscreen = {
                                                block.imageUri?.let { uri ->
                                                    fullscreenImage = uri to block.imageCaption
                                                }
                                            },
                                            onRemove = { editorViewModel.removeImageBlock(block.id) },
                                        )
                                    }

                                    BlockType.DIVIDER -> {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 14.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center,
                                        ) {
                                            HorizontalDivider(modifier = Modifier.weight(1f), color = colors.border)
                                            Text(
                                                text = "  ✦  ",
                                                color = colors.secondary,
                                                fontSize = 13.sp,
                                            )
                                            HorizontalDivider(modifier = Modifier.weight(1f), color = colors.border)
                                            IconButton(
                                                onClick = { editorViewModel.deleteBlockOrMergeUp(block.id) },
                                                modifier = Modifier.size(32.dp),
                                            ) {
                                                Icon(
                                                    Icons.Rounded.Close,
                                                    contentDescription = "Remove divider",
                                                    tint = colors.textSecondary.copy(alpha = 0.6f),
                                                    modifier = Modifier.size(16.dp),
                                                )
                                            }
                                        }
                                    }

                                    else -> Unit
                                }
                            }

                            is EditorCanvasItem.TextSection -> {
                                val isActiveSection = uiState.activeSectionAnchorBlockId == canvasItem.anchorBlockId ||
                                    canvasItem.ranges.any { it.block.id == uiState.activeBlockId }
                                RichComposeSectionEditor(
                                    section = canvasItem,
                                    isActive = isActiveSection,
                                    focusRequestNonce = uiState.focusRequestNonce,
                                    externalSyncVersion = uiState.externalSyncVersion,
                                    defaultFontKey = defaultFontKey,
                                    defaultLineSpacingSp = defaultLineSpacingSp,
                                    onRegisterState = { state, flushFn ->
                                        sectionRichStates[canvasItem.anchorBlockId] = state
                                        sectionFlushHandlers[canvasItem.anchorBlockId] = flushFn
                                    },
                                    onUnregisterState = {
                                        sectionRichStates.remove(canvasItem.anchorBlockId)
                                        sectionFlushHandlers.remove(canvasItem.anchorBlockId)
                                    },
                                    onFocused = { sel -> editorViewModel.onSectionFocused(canvasItem.anchorBlockId, sel) },
                                    onSelectionChange = { sel -> editorViewModel.onSectionSelectionChange(canvasItem.anchorBlockId, sel) },
                                    onSyncedBlocks = { updatedBlocks, sel ->
                                        editorViewModel.onRichSectionSynced(canvasItem.anchorBlockId, updatedBlocks, sel)
                                    },
                                    onRemoveEmptyBlock = {
                                        if (canvasItem.ranges.size == 1 && canvasItem.joinedText.isEmpty()) {
                                            editorViewModel.deleteBlockOrMergeUp(canvasItem.anchorBlockId)
                                        }
                                    },
                                )
                            }
                        }
                    }

                    // Quiet Add Paragraph / Insert Image bottom actions
                    item(key = "editor_bottom_spacer") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 14.dp, bottom = 72.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            TextButton(
                                onClick = {
                                    flushAllRichSections()
                                    editorViewModel.appendParagraphAtEnd()
                                },
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Add Paragraph")
                            }
                            TextButton(
                                onClick = {
                                    flushAllRichSections()
                                    showInsertImageSheet = true
                                },
                            ) {
                                Icon(
                                    Icons.Rounded.PhotoLibrary,
                                    contentDescription = null,
                                    tint = colors.primary,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Insert Image", color = colors.primary)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showInsertImageSheet) {
        InsertImagePreviewSheet(
            mediaManager = mediaManager,
            uploadImages = galleryImages,
            onSaveCustomizedUploadImage = onSaveGalleryImage,
            onImportGalleryUri = { uri, cb ->
                scope.launch { cb(editorViewModel.importImageFromGallery(uri)) }
            },
            onImportCameraFile = { path, cb ->
                scope.launch { cb(editorViewModel.importImageFromCameraFile(path)) }
            },
            onDismiss = { showInsertImageSheet = false },
            onConfirmInsert = { uri, caption, size, alignment ->
                editorViewModel.insertInlineImageAtCursor(uri, caption, size, alignment)
                showInsertImageSheet = false
            },
        )
    }

    editingCaptionBlock?.let { imgBlock ->
        var captionDraft by remember(imgBlock.id) { mutableStateOf(imgBlock.imageCaption ?: "") }
        AlertDialog(
            onDismissRequest = { editingCaptionBlock = null },
            title = { Text("Image Caption") },
            text = {
                OutlinedTextField(
                    value = captionDraft,
                    onValueChange = { captionDraft = it },
                    label = { Text("Caption") },
                    placeholder = { Text("Describe this scene or add a note…") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                Button(onClick = {
                    editorViewModel.updateImageCaption(imgBlock.id, captionDraft)
                    editingCaptionBlock = null
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { editingCaptionBlock = null }) { Text("Cancel") }
            },
        )
    }

    fullscreenImage?.let { (uri, caption) ->
        FullscreenImageDialog(
            imageUri = uri,
            caption = caption,
            onDismiss = { fullscreenImage = null },
        )
    }
}

private fun clearHeadingSpans(state: RichTextState) {
    val curSize = state.currentSpanStyle.fontSize
    if (curSize == 25.sp || curSize == 21.sp || curSize == 18.5.sp ||
        curSize == 32.sp || curSize == 24.sp || curSize == 20.sp
    ) {
        state.removeSpanStyle(SpanStyle(fontSize = curSize, fontWeight = state.currentSpanStyle.fontWeight))
    }
}

@Composable
private fun RichComposeSectionEditor(
    section: EditorCanvasItem.TextSection,
    isActive: Boolean,
    focusRequestNonce: Long,
    externalSyncVersion: Int,
    defaultFontKey: String,
    defaultLineSpacingSp: Float,
    onRegisterState: (RichTextState, () -> Unit) -> Unit,
    onUnregisterState: () -> Unit,
    onFocused: (TextRange) -> Unit,
    onSelectionChange: (TextRange) -> Unit,
    onSyncedBlocks: (List<RichBlock>, TextRange) -> Unit,
    onRemoveEmptyBlock: () -> Unit,
) {
    val colors = AkhorTheme.colors
    val richState = rememberRichTextState()
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current

    var textLayoutResult by remember(section.anchorBlockId) { mutableStateOf<TextLayoutResult?>(null) }
    var lastLoadedSyncVersion by remember(section.anchorBlockId) { mutableIntStateOf(-1) }
    var lastSyncedHtml by remember(section.anchorBlockId) { mutableStateOf("") }
    var pendingWordSelection by remember(section.anchorBlockId) { mutableStateOf<TextRange?>(null) }

    val latestBlocks by rememberUpdatedState(section.ranges.map { it.block })
    val latestOnSynced by rememberUpdatedState(onSyncedBlocks)
    val latestOnSelectionChange by rememberUpdatedState(onSelectionChange)

    val flushSection: () -> Unit = {
        val currentHtml = richState.toHtml()
        if (currentHtml != lastSyncedHtml) {
            lastSyncedHtml = currentHtml
            val parsed = RichEditorHtmlBridge.htmlToBlocks(currentHtml, latestBlocks)
            latestOnSynced(parsed, richState.selection)
        }
    }

    DisposableEffect(section.anchorBlockId) {
        onRegisterState(richState, flushSection)
        onDispose {
            flushSection()
            onUnregisterState()
        }
    }

    LaunchedEffect(colors.primary) {
        richState.config.linkColor = colors.primary
        richState.config.preserveStyleOnEmptyLine = false
        richState.config.listIndent = 20
    }

    LaunchedEffect(section.anchorBlockId, externalSyncVersion) {
        if (lastLoadedSyncVersion != externalSyncVersion) {
            val html = RichEditorHtmlBridge.blocksToHtml(latestBlocks)
            richState.setHtml(html)
            lastSyncedHtml = richState.toHtml()
            lastLoadedSyncVersion = externalSyncVersion
        }
    }

    LaunchedEffect(richState.annotatedString) {
        delay(120L)
        flushSection()
    }

    LaunchedEffect(richState.selection) {
        if (isActive) {
            latestOnSelectionChange(richState.selection)
        }
    }

    LaunchedEffect(pendingWordSelection) {
        val target = pendingWordSelection ?: return@LaunchedEffect
        androidx.compose.runtime.withFrameNanos { }
        richState.selection = target
        latestOnSelectionChange(target)
        pendingWordSelection = null
    }

    LaunchedEffect(isActive, focusRequestNonce) {
        if (isActive && focusRequestNonce > 0L) {
            androidx.compose.runtime.withFrameNanos { }
            runCatching {
                focusRequester.requestFocus()
                keyboardController?.show()
            }
        }
    }

    val leadBlock = section.ranges.first().block
    val plainText = richState.annotatedString.text
    val hasBengali = plainText.containsBengaliScript()
    val leadFont = resolveEditorialFontFamily(leadBlock.fontFamilyKey ?: defaultFontKey, hasBengali)

    val effectiveLineSpacingSp = defaultLineSpacingSp.coerceIn(18f, 36f)
    val lineHeightBehavior = remember {
        LineHeightStyle(
            alignment = LineHeightStyle.Alignment.Center,
            trim = LineHeightStyle.Trim.Both,
        )
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.Top,
    ) {
        BasicRichTextEditor(
            state = richState,
            textStyle = TextStyle(
                fontFamily = leadFont,
                fontSize = 17.5.sp,
                lineHeight = effectiveLineSpacingSp.sp,
                lineHeightStyle = lineHeightBehavior,
                color = colors.textPrimary,
            ),
            cursorBrush = SolidColor(colors.primary),
            onTextLayout = { layout -> textLayoutResult = layout },
            decorationBox = { innerTextField ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 40.dp),
                ) {
                    if (plainText.isEmpty() && (section.isFirstSection || isActive)) {
                        Text(
                            text = when (leadBlock.type) {
                                BlockType.HEADING_1, BlockType.HEADING_2, BlockType.HEADING_3 -> "Section heading…"
                                BlockType.BLOCKQUOTE -> "Write a quote or inner reflection…"
                                BlockType.BULLET_LIST, BlockType.ORDERED_LIST -> "List item…"
                                else -> "Begin writing your story here…"
                            },
                            fontFamily = leadFont,
                            fontSize = 17.5.sp,
                            lineHeight = effectiveLineSpacingSp.sp,
                            color = colors.textSecondary.copy(alpha = 0.55f),
                        )
                    }
                    innerTextField()
                }
            },
            modifier = Modifier
                .weight(1f)
                .focusRequester(focusRequester)
                .pointerInput(section.anchorBlockId) {
                    var lastTapUpTimeMs = 0L
                    var lastTapUpPos = Offset.Zero
                    var downId: PointerId? = null
                    var downPos = Offset.Zero
                    var downTimeMs = 0L
                    var movedTooMuch = false
                    val doubleTapMaxDelayMs = viewConfiguration.doubleTapTimeoutMillis.coerceAtLeast(380L)
                    val tapSlopPx = viewConfiguration.touchSlop * 2.5f
                    val doubleTapSlopPx = viewConfiguration.touchSlop * 6f

                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent(PointerEventPass.Initial)
                            val changes = event.changes
                            if (changes.isEmpty()) continue
                            when (event.type) {
                                PointerEventType.Press -> {
                                    if (changes.size == 1) {
                                        val c = changes.first()
                                        downId = c.id
                                        downPos = c.position
                                        downTimeMs = c.uptimeMillis
                                        movedTooMuch = false
                                    } else {
                                        downId = null
                                    }
                                }

                                PointerEventType.Move -> {
                                    val c = changes.firstOrNull { it.id == downId }
                                    if (c != null && (c.position - downPos).getDistance() > tapSlopPx) {
                                        movedTooMuch = true
                                    }
                                }

                                PointerEventType.Release -> {
                                    val c = changes.firstOrNull { it.id == downId }
                                    if (c != null && !movedTooMuch && (c.uptimeMillis - downTimeMs) <= 320L) {
                                        val now = c.uptimeMillis
                                        val pos = c.position
                                        val isDoubleTap = lastTapUpTimeMs > 0L &&
                                            (now - lastTapUpTimeMs) in 1L..doubleTapMaxDelayMs &&
                                            (pos - lastTapUpPos).getDistance() <= doubleTapSlopPx
                                        if (isDoubleTap) {
                                            val layout = textLayoutResult
                                            val currentTxt = richState.annotatedString.text
                                            if (layout != null && currentTxt.isNotEmpty()) {
                                                val offset = layout.getOffsetForPosition(pos).coerceIn(0, currentTxt.length)
                                                val wordRange = RichContentUtils.findWordRangeAt(currentTxt, offset)
                                                if (!wordRange.collapsed) {
                                                    pendingWordSelection = wordRange
                                                    richState.selection = wordRange
                                                    latestOnSelectionChange(wordRange)
                                                }
                                            }
                                            lastTapUpTimeMs = 0L
                                        } else {
                                            lastTapUpTimeMs = now
                                            lastTapUpPos = pos
                                        }
                                    }
                                    downId = null
                                }
                            }
                        }
                    }
                }
                .onFocusChanged { focusState ->
                    if (focusState.isFocused) {
                        onFocused(richState.selection)
                    }
                }
                .testTag("editor_text_block_${section.anchorBlockId}"),
        )

        if (section.ranges.size == 1 && plainText.isEmpty() && !section.isFirstSection && isActive) {
            IconButton(
                onClick = onRemoveEmptyBlock,
                modifier = Modifier.size(30.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Remove empty paragraph",
                    tint = colors.textSecondary.copy(alpha = 0.55f),
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

@Composable
private fun EditableInlineImageBlock(
    block: RichBlock,
    isSelected: Boolean,
    defaultFontKey: String,
    onSelect: () -> Unit,
    onResize: (ImageSize) -> Unit,
    onAlign: (BlockAlignment) -> Unit,
    onEditCaption: () -> Unit,
    onReplace: () -> Unit,
    onPreviewFullscreen: () -> Unit,
    onRemove: () -> Unit,
) {
    val colors = AkhorTheme.colors
    val alignment = when (block.imageAlignment) {
        BlockAlignment.LEFT -> Alignment.Start
        BlockAlignment.RIGHT -> Alignment.End
        else -> Alignment.CenterHorizontally
    }
    val imageShape = RoundedCornerShape(14.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 14.dp),
        horizontalAlignment = alignment,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(block.imageSize.widthFraction)
                .clip(imageShape)
                .border(
                    width = if (isSelected) 2.5.dp else 1.dp,
                    color = if (isSelected) colors.primary else colors.border,
                    shape = imageShape,
                )
                .clickable { onSelect() }
                .testTag("editor_inline_image_${block.id}"),
        ) {
            AsyncImage(
                model = LocalMediaManager.resolveCoilModel(block.imageUri),
                contentDescription = block.imageCaption ?: "Inline story image",
                contentScale = ContentScale.FillWidth,
                modifier = Modifier.fillMaxWidth(),
            )
            IconButton(
                onClick = onPreviewFullscreen,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .size(34.dp)
                    .background(Color.Black.copy(alpha = 0.45f), RoundedCornerShape(10.dp)),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Fullscreen,
                    contentDescription = "Preview image fullscreen",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp),
                )
            }
        }

        if (!block.imageCaption.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(7.dp))
            Text(
                text = block.imageCaption,
                style = MaterialTheme.typography.bodySmall,
                fontFamily = resolveEditorialFontFamily(defaultFontKey, block.imageCaption.containsBengaliScript()),
                fontStyle = FontStyle.Italic,
                color = colors.textSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth(block.imageSize.widthFraction)
                    .clickable { onEditCaption() },
            )
        }

        AnimatedVisibility(visible = isSelected) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = colors.surface,
                border = BorderStroke(1.dp, colors.border),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp),
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            ImageSize.entries.forEach { sz ->
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (block.imageSize == sz) colors.softSurface else Color.Transparent,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { onResize(sz) },
                                ) {
                                    Text(
                                        text = sz.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (block.imageSize == sz) FontWeight.SemiBold else FontWeight.Normal,
                                        color = if (block.imageSize == sz) colors.primary else colors.textPrimary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    )
                                }
                            }
                        }
                        Row {
                            listOf(
                                BlockAlignment.LEFT to Icons.AutoMirrored.Rounded.FormatAlignLeft,
                                BlockAlignment.CENTER to Icons.Rounded.FormatAlignCenter,
                                BlockAlignment.RIGHT to Icons.AutoMirrored.Rounded.FormatAlignRight,
                            ).forEach { (align, icon) ->
                                IconButton(onClick = { onAlign(align) }, modifier = Modifier.size(36.dp)) {
                                    Icon(
                                        icon,
                                        contentDescription = "Align ${align.label}",
                                        tint = if (block.imageAlignment == align) colors.primary
                                        else colors.textSecondary,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = colors.border)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        TextButton(onClick = onEditCaption) {
                            Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Caption", style = MaterialTheme.typography.labelMedium)
                        }
                        TextButton(onClick = onReplace) {
                            Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Replace", style = MaterialTheme.typography.labelMedium)
                        }
                        TextButton(onClick = onRemove) {
                            Icon(
                                Icons.Rounded.DeleteOutline,
                                contentDescription = null,
                                tint = colors.error,
                                modifier = Modifier.size(15.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Remove", style = MaterialTheme.typography.labelMedium, color = colors.error)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SaveStatusPill(status: SaveStatus) {
    val colors = AkhorTheme.colors
    val (bg, fg, label) = when (status) {
        SaveStatus.SAVED -> Triple(colors.successSoft, colors.success, "Saved")
        SaveStatus.SAVING -> Triple(colors.warningSoft, colors.warning, "Saving…")
        SaveStatus.UNSAVED -> Triple(colors.errorSoft, colors.error, "Unsaved")
    }
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = bg,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (status == SaveStatus.SAVED) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = fg,
                    modifier = Modifier.size(11.dp),
                )
                Spacer(modifier = Modifier.width(3.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                color = fg,
            )
        }
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
