package com.ashadujjaman.akhor.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Bitmap
import android.text.Html
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.FormatAlignLeft
import androidx.compose.material.icons.automirrored.rounded.FormatAlignRight
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FormatAlignCenter
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PhotoLibrary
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
import androidx.compose.runtime.CompositionLocalProvider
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalTextToolbar
import androidx.compose.ui.platform.TextToolbar
import androidx.compose.ui.platform.TextToolbarStatus
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.ParagraphStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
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
import com.ashadujjaman.akhor.ui.viewmodel.EditorCloudSyncState
import com.ashadujjaman.akhor.ui.viewmodel.EditorTargetType
import com.ashadujjaman.akhor.ui.viewmodel.EditorViewModel
import com.ashadujjaman.akhor.ui.viewmodel.SaveStatus
import com.mohamedrejeb.richeditor.model.RichTextState
import com.mohamedrejeb.richeditor.model.rememberRichTextState
import com.mohamedrejeb.richeditor.ui.BasicRichTextEditor
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.filterNot
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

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
                val listItemIdx = itemIdx + 1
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

    var dismissSelectionMenuNonce by remember { mutableIntStateOf(0) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Final)
                        if (event.type == PointerEventType.Release &&
                            event.changes.none { it.isConsumed }
                        ) {
                            dismissSelectionMenuNonce++
                        }
                    }
                }
            },
    ) {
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
                            if (uiState.isCloudDocument && uiState.cloudSyncState != EditorCloudSyncState.HIDDEN) {
                                EditorCloudSyncButton(
                                    state = uiState.cloudSyncState,
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        flushAllRichSections()
                                        editorViewModel.syncCloudNow()
                                    },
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
                                    if (uiState.isCloudDocument) {
                                        DropdownMenuItem(
                                            text = { Text("Sync to Cloud") },
                                            onClick = {
                                                showMoreMenu = false
                                                flushAllRichSections()
                                                editorViewModel.syncCloudNow()
                                            },
                                        )
                                    }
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
                                var syncedDirectly = false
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
                                        flushAllRichSections()
                                        editorViewModel.setActiveBlockType(BlockType.BLOCKQUOTE)
                                        syncedDirectly = true
                                    }
                                    else -> {
                                        clearHeadingSpans(st)
                                        if (st.isUnorderedList) st.toggleUnorderedList()
                                        if (st.isOrderedList) st.toggleOrderedList()
                                        val currentActiveBlock = uiState.blocks.find { it.id == uiState.activeBlockId }
                                        if (currentActiveBlock?.type == BlockType.BLOCKQUOTE) {
                                            flushAllRichSections()
                                            editorViewModel.setActiveBlockType(BlockType.PARAGRAPH)
                                            syncedDirectly = true
                                        }
                                    }
                                }
                                if (!syncedDirectly) {
                                    flushAllRichSections()
                                }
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
                                        dismissSelectionMenuNonce = dismissSelectionMenuNonce,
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
                                        onPasteHtml = { rawHtml ->
                                            editorViewModel.pasteHtmlIntoSection(canvasItem.anchorBlockId, rawHtml)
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
    }

    if (showInsertImageSheet) {
        InsertImagePreviewSheet(
            mediaManager = mediaManager,
            uploadImages = galleryImages,
            storyTitle = uiState.bookTitle.ifBlank { uiState.documentTitle },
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
    dismissSelectionMenuNonce: Int,
    onRegisterState: (RichTextState, () -> Unit) -> Unit,
    onUnregisterState: () -> Unit,
    onFocused: (TextRange) -> Unit,
    onSelectionChange: (TextRange) -> Unit,
    onSyncedBlocks: (List<RichBlock>, TextRange) -> Unit,
    onPasteHtml: (String) -> Unit,
    onRemoveEmptyBlock: () -> Unit,
) {
    val colors = AkhorTheme.colors
    val context = LocalContext.current
    val richState = rememberRichTextState()
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current

    val nativeClipboard = remember(context) {
        context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    }

    var textLayoutResult by remember(section.anchorBlockId) { mutableStateOf<TextLayoutResult?>(null) }
    var lastLoadedSyncVersion by remember(section.anchorBlockId) { mutableIntStateOf(-1) }
    var lastSyncedHtml by remember(section.anchorBlockId) { mutableStateOf("") }
    var pendingWordSelection by remember(section.anchorBlockId) { mutableStateOf<TextRange?>(null) }
    var isSelectionMenuVisible by remember(section.anchorBlockId) { mutableStateOf(false) }
    var isAllSelectedMenuMode by remember(section.anchorBlockId) { mutableStateOf(false) }
    var toolbarCallbacks by remember(section.anchorBlockId) { mutableStateOf<EditorToolbarCallbacks?>(null) }

    val latestBlocks by rememberUpdatedState(section.ranges.map { it.block })
    val latestOnSynced by rememberUpdatedState(onSyncedBlocks)
    val latestOnSelectionChange by rememberUpdatedState(onSelectionChange)
    val latestOnPasteHtml by rememberUpdatedState(onPasteHtml)

    val flushSection: () -> Unit = {
        val currentHtml = richState.toHtml()
        if (currentHtml != lastSyncedHtml) {
            lastSyncedHtml = currentHtml
            val cleanHtml = sanitizeAndDecodeHtml(currentHtml)
            val parsed = RichEditorHtmlBridge.htmlToBlocks(cleanHtml, latestBlocks)
                .map { decodeBlockEntities(it) }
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
            val decodedBlocks = latestBlocks.map { decodeBlockEntities(it) }
            val html = RichEditorHtmlBridge.blocksToHtml(decodedBlocks)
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
        isSelectionMenuVisible = true
        pendingWordSelection = null
    }

    LaunchedEffect(isActive) {
        if (!isActive) {
            isSelectionMenuVisible = false
            toolbarCallbacks = null
        }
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
    val density = LocalDensity.current

    val offsetMapping = remember(plainText, textLayoutResult?.layoutInput?.text?.text) {
        val visTxt = textLayoutResult?.layoutInput?.text?.text ?: plainText
        computeExactOffsetMapping(plainText, visTxt)
    }

    val effectiveLineSpacingSp = defaultLineSpacingSp.coerceIn(18f, 36f)
    val lineHeightBehavior = remember {
        LineHeightStyle(
            alignment = LineHeightStyle.Alignment.Center,
            trim = LineHeightStyle.Trim.Both,
        )
    }

    val selectionColors = TextSelectionColors(
        handleColor = if (richState.selection.collapsed) colors.primary else Color.Transparent,
        backgroundColor = colors.primary.copy(alpha = 0.28f),
    )

    val editorInteractionSource = remember {
        val delegate = MutableInteractionSource()
        object : MutableInteractionSource by delegate {
            override val interactions = delegate.interactions.filterNot { it is PressInteraction.Press }
        }
    }

    val closeSelectionMenu: () -> Unit = {
        isSelectionMenuVisible = false
        isAllSelectedMenuMode = false
        toolbarCallbacks = null
    }

    LaunchedEffect(dismissSelectionMenuNonce) {
        if (dismissSelectionMenuNonce > 0) {
            closeSelectionMenu()
        }
    }

    val customTextToolbar = remember(section.anchorBlockId) {
        object : TextToolbar {
            override var status: TextToolbarStatus = TextToolbarStatus.Hidden
                private set

            override fun showMenu(
                rect: Rect,
                onCopyRequested: (() -> Unit)?,
                onPasteRequested: (() -> Unit)?,
                onCutRequested: (() -> Unit)?,
                onSelectAllRequested: (() -> Unit)?,
            ) {
                status = TextToolbarStatus.Shown
                toolbarCallbacks = EditorToolbarCallbacks(
                    onCopyRequested = onCopyRequested,
                    onPasteRequested = onPasteRequested,
                    onCutRequested = onCutRequested,
                    onSelectAllRequested = onSelectAllRequested,
                )
                isAllSelectedMenuMode = false
                isSelectionMenuVisible = true
            }

            override fun hide() {
                status = TextToolbarStatus.Hidden
                if (pendingWordSelection == null) {
                    closeSelectionMenu()
                }
            }
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Box(modifier = Modifier.weight(1f)) {
            CompositionLocalProvider(
                LocalTextSelectionColors provides selectionColors,
                LocalTextToolbar provides customTextToolbar,
            ) {
                BasicRichTextEditor(
                    state = richState,
                    interactionSource = editorInteractionSource,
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
                        .fillMaxWidth()
                        .focusRequester(focusRequester)
                        .pointerInput(section.anchorBlockId) {
                            var lastTapUpTimeMs = 0L
                            var lastTapUpPos = Offset.Zero
                            var downId: PointerId? = null
                            var downPos = Offset.Zero
                            var downTimeMs = 0L
                            var movedTooMuch = false
                            val doubleTapMaxDelayMs = viewConfiguration.doubleTapTimeoutMillis.coerceIn(220L, 350L)
                            val tapSlopPx = viewConfiguration.touchSlop * 2.5f
                            val doubleTapSlopPx = viewConfiguration.touchSlop * 2.5f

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
                                                    if (layout != null && currentTxt.isNotEmpty() && layout.lineCount > 0) {
                                                        val visOffset = layout.getOffsetForPosition(pos)
                                                            .coerceIn(0, layout.layoutInput.text.length)
                                                        val origOffset = offsetMapping.transformedToOriginal(visOffset)
                                                            .coerceIn(0, currentTxt.length)
                                                        val wordRange = RichContentUtils.findWordRangeAt(currentTxt, origOffset)
                                                        if (!wordRange.collapsed) {
                                                            pendingWordSelection = wordRange
                                                            richState.selection = wordRange
                                                            latestOnSelectionChange(wordRange)
                                                            isAllSelectedMenuMode = false
                                                            isSelectionMenuVisible = true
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
            }

            // Dual Start & End Text Selection Handles
            val layout = textLayoutResult
            if (isActive && !richState.selection.collapsed && layout != null && layout.lineCount > 0) {
                val maxOrig = plainText.length
                val maxVis = layout.layoutInput.text.length
                val selMin = richState.selection.min.coerceIn(0, maxOrig)
                val selMax = richState.selection.max.coerceIn(selMin, maxOrig)
                if (selMax > selMin) {
                    val visStart = offsetMapping.originalToTransformed(selMin).coerceIn(0, maxVis)
                    val visEnd = offsetMapping.originalToTransformed(selMax).coerceIn(visStart, maxVis)
                    val startRect = layout.getCursorRect(visStart)
                    val endRect = layout.getCursorRect(visEnd)

                    val startMidAnchor by rememberUpdatedState(Offset(startRect.left, (startRect.top + startRect.bottom) / 2f))
                    val endMidAnchor by rememberUpdatedState(Offset(endRect.left, (endRect.top + endRect.bottom) / 2f))
                    val latestMin by rememberUpdatedState(selMin)
                    val latestMax by rememberUpdatedState(selMax)
                    val latestMapping by rememberUpdatedState(offsetMapping)
                    val latestLayout by rememberUpdatedState(layout)

                    val tipEndPadPx = with(density) { 28.dp.roundToPx() }
                    val tipStartPadPx = with(density) { 8.dp.roundToPx() }
                    val tipTopPadPx = with(density) { 2.dp.roundToPx() }

                    SelectionPointHandle(
                        isStart = true,
                        handleColor = colors.primary,
                        borderColor = colors.surface,
                        modifier = Modifier
                            .offset {
                                IntOffset(
                                    x = startRect.left.roundToInt() - tipEndPadPx,
                                    y = startRect.bottom.roundToInt() - tipTopPadPx,
                                )
                            }
                            .pointerInput(section.anchorBlockId) {
                                var dragCursor = Offset.Zero
                                detectDragGestures(
                                    onDragStart = { dragCursor = startMidAnchor },
                                    onDrag = { change, dragAmount ->
                                        change.consume()
                                        dragCursor += dragAmount
                                        val curLayout = latestLayout
                                        val curVisMax = curLayout.layoutInput.text.length
                                        val vis = curLayout.getOffsetForPosition(dragCursor).coerceIn(0, curVisMax)
                                        val orig = latestMapping.transformedToOriginal(vis).coerceIn(0, maxOrig)
                                        val fixedEnd = latestMax
                                        if (orig != latestMin && orig != fixedEnd) {
                                            val updatedRange = if (orig < fixedEnd) {
                                                TextRange(orig, fixedEnd)
                                            } else {
                                                TextRange(fixedEnd, orig)
                                            }
                                            richState.selection = updatedRange
                                            latestOnSelectionChange(updatedRange)
                                        }
                                    },
                                )
                            }
                            .testTag("editor_selection_start_handle"),
                    )

                    SelectionPointHandle(
                        isStart = false,
                        handleColor = colors.primary,
                        borderColor = colors.surface,
                        modifier = Modifier
                            .offset {
                                IntOffset(
                                    x = endRect.left.roundToInt() - tipStartPadPx,
                                    y = endRect.bottom.roundToInt() - tipTopPadPx,
                                )
                            }
                            .pointerInput(section.anchorBlockId) {
                                var dragCursor = Offset.Zero
                                detectDragGestures(
                                    onDragStart = { dragCursor = endMidAnchor },
                                    onDrag = { change, dragAmount ->
                                        change.consume()
                                        dragCursor += dragAmount
                                        val curLayout = latestLayout
                                        val curVisMax = curLayout.layoutInput.text.length
                                        val vis = curLayout.getOffsetForPosition(dragCursor).coerceIn(0, curVisMax)
                                        val orig = latestMapping.transformedToOriginal(vis).coerceIn(0, maxOrig)
                                        val fixedStart = latestMin
                                        if (orig != latestMax && orig != fixedStart) {
                                            val updatedRange = if (orig > fixedStart) {
                                                TextRange(fixedStart, orig)
                                            } else {
                                                TextRange(orig, fixedStart)
                                            }
                                            richState.selection = updatedRange
                                            latestOnSelectionChange(updatedRange)
                                        }
                                    },
                                )
                            }
                            .testTag("editor_selection_end_handle"),
                    )
                }
            }

            // Compact Floating Selection & Clipboard Menu
            if (isActive && isSelectionMenuVisible && layout != null && layout.lineCount > 0) {
                val maxOrig = plainText.length
                val maxVis = layout.layoutInput.text.length
                val selMin = richState.selection.min.coerceIn(0, maxOrig)
                val selMax = richState.selection.max.coerceIn(selMin, maxOrig)
                val hasSelection = !richState.selection.collapsed && selMax > selMin

                val clipItem = nativeClipboard.primaryClip?.takeIf { it.itemCount > 0 }?.getItemAt(0)
                val clipHtml = clipItem?.htmlText?.takeIf { it.isNotBlank() }
                val clipPlain = clipItem?.coerceToText(context)?.toString()?.takeIf { it.isNotEmpty() }

                val canPaste = clipHtml != null || clipPlain != null || toolbarCallbacks?.onPasteRequested != null
                val canSelectAll = hasSelection || (plainText.isNotEmpty() && toolbarCallbacks?.onSelectAllRequested != null)

                if (hasSelection || canPaste || canSelectAll) {
                    val visStart = offsetMapping.originalToTransformed(selMin).coerceIn(0, maxVis)
                    val visEnd = offsetMapping.originalToTransformed(selMax).coerceIn(visStart, maxVis)
                    val startRect = layout.getCursorRect(visStart)
                    val endRect = layout.getCursorRect(visEnd)
                    val showPaste = !isAllSelectedMenuMode && canPaste
                    val showSelectAll = !isAllSelectedMenuMode && canSelectAll
                    val estimatedMenuWidthDp = when {
                        isAllSelectedMenuMode -> 116.dp
                        hasSelection && showPaste -> 252.dp
                        hasSelection -> 196.dp
                        showPaste && showSelectAll -> 150.dp
                        else -> 84.dp
                    }
                    val menuOffsetY = with(density) {
                        val aboveY = startRect.top.roundToInt() - 46.dp.roundToPx()
                        if (aboveY >= 0) aboveY else (endRect.bottom.roundToInt() + 28.dp.roundToPx())
                    }
                    val menuOffsetX = with(density) {
                        (startRect.left.roundToInt() - 12.dp.roundToPx())
                            .coerceIn(0, (layout.size.width - estimatedMenuWidthDp.roundToPx()).coerceAtLeast(0))
                    }
                    SelectionMenuBar(
                        offset = IntOffset(x = menuOffsetX, y = menuOffsetY),
                        borderColor = colors.border,
                        surfaceColor = colors.surface,
                        onDismissRequest = closeSelectionMenu,
                        onCopy = if (hasSelection) {
                            {
                                val selectedStr = plainText.substring(selMin, selMax)
                                nativeClipboard.setPrimaryClip(ClipData.newPlainText("AKHOR", selectedStr))
                                val collapsed = TextRange(selMax)
                                richState.selection = collapsed
                                latestOnSelectionChange(collapsed)
                                closeSelectionMenu()
                            }
                        } else {
                            null
                        },
                        onPaste = if (showPaste) {
                            {
                                if (clipHtml != null) {
                                    // Flush current typing first so nothing is lost before merging rich HTML
                                    flushSection()
                                    val normalizedHtml = normalizeExternalRichHtml(clipHtml)
                                    latestOnPasteHtml(normalizedHtml)
                                } else if (clipPlain != null) {
                                    if (hasSelection) {
                                        richState.replaceSelectedText(clipPlain)
                                    } else {
                                        richState.addTextAfterSelection(clipPlain)
                                    }
                                    flushSection()
                                    latestOnSelectionChange(richState.selection)
                                } else {
                                    toolbarCallbacks?.onPasteRequested?.invoke()
                                }
                                closeSelectionMenu()
                            }
                        } else {
                            null
                        },
                        onCut = if (hasSelection) {
                            {
                                val selectedStr = plainText.substring(selMin, selMax)
                                nativeClipboard.setPrimaryClip(ClipData.newPlainText("AKHOR", selectedStr))
                                richState.removeSelectedText()
                                flushSection()
                                latestOnSelectionChange(richState.selection)
                                closeSelectionMenu()
                            }
                        } else {
                            null
                        },
                        onSelectAll = if (showSelectAll) {
                            {
                                val full = TextRange(0, maxOrig)
                                richState.selection = full
                                latestOnSelectionChange(full)
                                isAllSelectedMenuMode = true
                                isSelectionMenuVisible = true
                            }
                        } else {
                            null
                        },
                    )
                }
            }
        }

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

/**
 * Normalizes Google Docs / WebView HTML styles into standard semantic HTML tags
 * (<b>, <i>, <u>, <s>, <mark>, <ul>, <ol>) and decodes HTML5 entities like &lpar;, &rpar;, &colon;.
 */
private fun normalizeExternalRichHtml(rawHtml: String): String {
    var html = rawHtml
        .replace(Regex("(?is)<style.*?>.*?</style>"), "")
        .replace(Regex("(?is)<meta[^>]*>"), "")
        .replace(Regex("(?is)<!--.*?-->"), "")

    // Convert Google Docs inline CSS spans into standard tags
    val spanRegex = Regex("(?is)<span\\b([^>]*)>(.*?)</span>")
    var previous: String
    do {
        previous = html
        html = spanRegex.replace(html) { match ->
            val attrs = match.groupValues[1]
            var inner = match.groupValues[2]
            val styleMatch = Regex("(?i)style\\s*=\\s*[\"']([^\"']*)[\"']").find(attrs)
            val style = styleMatch?.groupValues?.get(1)?.lowercase() ?: ""

            if (style.contains("font-weight:700") || style.contains("font-weight: 700") ||
                style.contains("font-weight:bold") || style.contains("font-weight: bold")
            ) {
                inner = "<b>$inner</b>"
            }
            if (style.contains("font-style:italic") || style.contains("font-style: italic")) {
                inner = "<i>$inner</i>"
            }
            if (style.contains("underline")) {
                inner = "<u>$inner</u>"
            }
            if (style.contains("line-through")) {
                inner = "<s>$inner</s>"
            }
            val bgMatch = Regex("background-color\\s*:\\s*([^;\"']+)").find(style)
            val bgVal = bgMatch?.groupValues?.get(1)?.trim()
            if (!bgVal.isNullOrBlank() && bgVal != "transparent" && bgVal != "rgb(255, 255, 255)" && bgVal != "#ffffff") {
                inner = "<span style=\"background-color:$bgVal;\">$inner</span>"
            }
            inner
        }
    } while (html != previous)

    // Unwrap <p> inside <li> so list items parse cleanly
    html = html.replace(Regex("(?is)<li[^>]*>\\s*<p[^>]*>(.*?)</p>\\s*</li>"), "<li>$1</li>")

    return sanitizeAndDecodeHtml(html)
}

/**
 * Replaces HTML5 named entities (&lpar;, &rpar;, &colon;, &nbsp;, etc.) that richeditor-compose
 * emits or external clipboards contain, while keeping HTML tags intact.
 */
private fun sanitizeAndDecodeHtml(html: String): String {
    return html
        .replace("&lpar;", "(")
        .replace("&rpar;", ")")
        .replace("&colon;", ":")
        .replace("&semi;", ";")
        .replace("&comma;", ",")
        .replace("&excl;", "!")
        .replace("&quest;", "?")
        .replace("&apos;", "'")
        .replace("&quot;", "\"")
        .replace("&nbsp;", " ")
        .replace("&#40;", "(")
        .replace("&#41;", ")")
        .replace("&#58;", ":")
}

private fun decodeEntityString(text: String): String {
    if (!text.contains('&')) return text
    val preDecoded = sanitizeAndDecodeHtml(text)
    return if (preDecoded.contains('&')) {
        Html.fromHtml(preDecoded.replace("\n", "<br>"), Html.FROM_HTML_MODE_LEGACY)
            .toString()
            .replace('\u00A0', ' ')
    } else {
        preDecoded
    }
}

private fun decodeBlockEntities(block: RichBlock): RichBlock {
    val cleanText = decodeEntityString(block.text)
    if (cleanText == block.text) return block
    // Clamp span bounds safely after entity decoding shrinks string length
    val maxLen = cleanText.length
    val safeSpans = block.spans.mapNotNull { span ->
        val s = span.start.coerceIn(0, maxLen)
        val e = span.end.coerceIn(s, maxLen)
        if (e > s) span.copy(start = s, end = e) else null
    }
    return block.copy(text = cleanText, spans = safeSpans)
}

@Composable
private fun SelectionPointHandle(
    isStart: Boolean,
    handleColor: Color,
    borderColor: Color,
    modifier: Modifier = Modifier,
) {
    val teardropShape = if (isStart) {
        RoundedCornerShape(
            topStartPercent = 50,
            topEndPercent = 0,
            bottomStartPercent = 50,
            bottomEndPercent = 50,
        )
    } else {
        RoundedCornerShape(
            topStartPercent = 0,
            topEndPercent = 50,
            bottomStartPercent = 50,
            bottomEndPercent = 50,
        )
    }
    Box(
        modifier = modifier.size(36.dp),
        contentAlignment = if (isStart) Alignment.TopEnd else Alignment.TopStart,
    ) {
        Box(
            modifier = Modifier
                .padding(
                    top = 2.dp,
                    start = if (isStart) 0.dp else 8.dp,
                    end = if (isStart) 8.dp else 0.dp,
                )
                .size(20.dp)
                .shadow(3.dp, teardropShape)
                .clip(teardropShape)
                .background(handleColor)
                .border(1.5.dp, borderColor, teardropShape),
        )
    }
}

private data class EditorToolbarCallbacks(
    val onCopyRequested: (() -> Unit)? = null,
    val onPasteRequested: (() -> Unit)? = null,
    val onCutRequested: (() -> Unit)? = null,
    val onSelectAllRequested: (() -> Unit)? = null,
)

@Composable
private fun SelectionMenuBar(
    offset: IntOffset,
    borderColor: Color,
    surfaceColor: Color,
    onDismissRequest: () -> Unit,
    onCopy: (() -> Unit)? = null,
    onPaste: (() -> Unit)? = null,
    onCut: (() -> Unit)? = null,
    onSelectAll: (() -> Unit)? = null,
) {
    Popup(
        alignment = Alignment.TopStart,
        offset = offset,
        onDismissRequest = onDismissRequest,
        properties = PopupProperties(
            focusable = false,
            dismissOnClickOutside = true,
            clippingEnabled = false,
        ),
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = surfaceColor,
            shadowElevation = 6.dp,
            border = BorderStroke(1.dp, borderColor),
            modifier = Modifier.testTag("editor_selection_menu"),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                onCopy?.let { SelectionActionChip("Copy", it) }
                onPaste?.let { SelectionActionChip("Paste", it) }
                onCut?.let { SelectionActionChip("Cut", it) }
                onSelectAll?.let { SelectionActionChip("Select All", it) }
            }
        }
    }
}

@Composable
private fun SelectionActionChip(
    label: String,
    onClick: () -> Unit,
) {
    val colors = AkhorTheme.colors
    Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.SemiBold,
        color = colors.textPrimary,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
    )
}

private fun computeExactOffsetMapping(
    origText: String,
    visText: String,
): androidx.compose.ui.text.input.OffsetMapping {
    if (origText == visText || origText.length == visText.length) {
        return androidx.compose.ui.text.input.OffsetMapping.Identity
    }
    val origToVis = IntArray(origText.length + 1)
    val visToOrig = IntArray(visText.length + 1)
    var i = 0
    var j = 0
    while (i < origText.length && j < visText.length) {
        origToVis[i] = j
        visToOrig[j] = i
        if (origText[i] == visText[j]) {
            i++
            j++
        } else if (visText.length - j > origText.length - i) {
            j++
        } else {
            i++
        }
    }
    while (i <= origText.length) {
        origToVis[i] = j.coerceIn(0, visText.length)
        i++
    }
    while (j <= visText.length) {
        visToOrig[j] = i.coerceIn(0, origText.length)
        j++
    }
    return object : androidx.compose.ui.text.input.OffsetMapping {
        override fun originalToTransformed(offset: Int): Int =
            origToVis[offset.coerceIn(0, origText.length)]

        override fun transformedToOriginal(offset: Int): Int =
            visToOrig[offset.coerceIn(0, visText.length)]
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
private fun EditorCloudSyncButton(
    state: EditorCloudSyncState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (state == EditorCloudSyncState.HIDDEN) return
    val colors = AkhorTheme.colors
    val (bgColor, borderColor, iconTint) = when (state) {
        EditorCloudSyncState.SYNCED -> Triple(colors.successSoft, colors.success.copy(alpha = 0.4f), colors.success)
        EditorCloudSyncState.ERROR -> Triple(colors.warningSoft, colors.warning.copy(alpha = 0.45f), colors.warning)
        EditorCloudSyncState.PENDING -> Triple(colors.softSurface, colors.primary.copy(alpha = 0.3f), colors.primary)
        EditorCloudSyncState.SYNCING -> Triple(colors.surface, colors.border, colors.primary)
        EditorCloudSyncState.HIDDEN -> return
    }
    Surface(
        shape = CircleShape,
        color = bgColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier
            .padding(end = 4.dp)
            .size(34.dp)
            .clip(CircleShape)
            .clickable(enabled = state != EditorCloudSyncState.SYNCING, onClick = onClick)
            .testTag("editor_cloud_sync_button"),
    ) {
        Box(contentAlignment = Alignment.Center) {
            when (state) {
                EditorCloudSyncState.SYNCING -> CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    strokeWidth = 2.dp,
                    color = iconTint,
                )
                EditorCloudSyncState.SYNCED -> Icon(
                    imageVector = Icons.Rounded.CloudDone,
                    contentDescription = "Synced to cloud",
                    tint = iconTint,
                    modifier = Modifier.size(18.dp),
                )
                EditorCloudSyncState.PENDING -> Icon(
                    imageVector = Icons.Rounded.CloudSync,
                    contentDescription = "Cloud sync pending",
                    tint = iconTint,
                    modifier = Modifier.size(18.dp),
                )
                EditorCloudSyncState.ERROR -> Icon(
                    imageVector = Icons.Rounded.CloudOff,
                    contentDescription = "Cloud sync paused, tap to retry",
                    tint = iconTint,
                    modifier = Modifier.size(18.dp),
                )
                EditorCloudSyncState.HIDDEN -> Unit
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