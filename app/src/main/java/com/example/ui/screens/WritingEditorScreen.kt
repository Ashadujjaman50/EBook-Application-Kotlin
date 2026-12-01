package com.example.ui.screens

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
import androidx.compose.foundation.lazy.itemsIndexed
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.data.local.LocalMediaManager
import com.example.domain.model.BlockAlignment
import com.example.domain.model.BlockType
import com.example.domain.model.ImageSize
import com.example.domain.model.RichBlock
import com.example.domain.model.RichContentUtils
import com.example.ui.components.FullscreenImageDialog
import com.example.ui.theme.LocalFolioColors
import com.example.ui.theme.containsBengaliScript
import com.example.ui.theme.resolveEditorialFontFamily
import com.example.ui.viewmodel.EditorTargetType
import com.example.ui.viewmodel.EditorViewModel
import com.example.ui.viewmodel.SaveStatus
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WritingEditorScreen(
    editorViewModel: EditorViewModel,
    mediaManager: LocalMediaManager,
    defaultFontKey: String,
    onNavigateBack: () -> Unit,
    onOpenReader: ((bookId: String, chapterId: String) -> Unit)?,
) {
    val ext = LocalFolioColors.current
    val uiState by editorViewModel.uiState.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current

    var showMoreMenu by remember { mutableStateOf(false) }
    var showInsertImageSheet by remember { mutableStateOf(false) }
    var fullscreenImage by remember { mutableStateOf<Pair<String, String?>?>(null) }
    var editingCaptionBlock by remember { mutableStateOf<RichBlock?>(null) }
    var replacingImageBlockId by remember { mutableStateOf<String?>(null) }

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
                color = ext.writingPaper,
                shadowElevation = 1.dp,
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
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Save and go back")
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                editorViewModel.saveNow()
                            },
                            modifier = Modifier.testTag("editor_manual_save_button"),
                        ) {
                            Icon(
                                Icons.Rounded.Save,
                                contentDescription = "Save now",
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                        if (uiState.targetType == EditorTargetType.CHAPTER &&
                            uiState.bookId != null && uiState.chapterId != null && onOpenReader != null
                        ) {
                            IconButton(
                                onClick = {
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
                                    tint = ext.coral,
                                )
                            }
                        }
                        Box {
                            IconButton(onClick = { showMoreMenu = true }) {
                                Icon(Icons.Rounded.MoreVert, contentDescription = "More editor options")
                            }
                            DropdownMenu(expanded = showMoreMenu, onDismissRequest = { showMoreMenu = false }) {
                                DropdownMenuItem(
                                    text = { Text("Insert Inline Image") },
                                    onClick = {
                                        showMoreMenu = false
                                        showInsertImageSheet = true
                                    },
                                )
                                DropdownMenuItem(
                                    text = { Text("Insert Divider") },
                                    onClick = {
                                        showMoreMenu = false
                                        editorViewModel.insertDividerAtCursor()
                                    },
                                )
                                DropdownMenuItem(
                                    text = { Text("Save Now") },
                                    onClick = {
                                        showMoreMenu = false
                                        editorViewModel.saveNow()
                                    },
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = ext.writingPaper,
                    ),
                )
            }
        },
        bottomBar = {
            if (!uiState.isLoading) {
                WritingEditorToolbar(
                    activeBlockType = activeBlock?.type ?: BlockType.PARAGRAPH,
                    activeAlignment = activeBlock?.alignment ?: BlockAlignment.LEFT,
                    activeFontKey = activeBlock?.fontFamilyKey ?: defaultFontKey,
                    inlineStyle = uiState.activeInlineStyle,
                    canUndo = uiState.canUndo,
                    canRedo = uiState.canRedo,
                    wordCount = uiState.wordCount,
                    characterCount = uiState.characterCount,
                    saveStatusLabel = saveStatusText,
                    onUndo = { editorViewModel.undo() },
                    onRedo = { editorViewModel.redo() },
                    onToggleBold = { editorViewModel.toggleBold() },
                    onToggleItalic = { editorViewModel.toggleItalic() },
                    onToggleUnderline = { editorViewModel.toggleUnderline() },
                    onToggleStrikethrough = { editorViewModel.toggleStrikethrough() },
                    onSelectBlockType = { editorViewModel.setActiveBlockType(it) },
                    onSelectAlignment = { editorViewModel.setActiveBlockAlignment(it) },
                    onSelectFont = { editorViewModel.setActiveBlockFontFamily(it) },
                    onSelectTextColor = { editorViewModel.setTextColor(it) },
                    onSelectHighlightColor = { editorViewModel.setHighlightColor(it) },
                    onInsertImageClick = { showInsertImageSheet = true },
                    onInsertDividerClick = { editorViewModel.insertDividerAtCursor() },
                    modifier = Modifier
                        .navigationBarsPadding()
                        .imePadding(),
                )
            }
        },
        containerColor = ext.writingPaper,
    ) { innerPadding ->
        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ext.writingPaper)
                    .padding(innerPadding),
                contentAlignment = Alignment.TopCenter,
            ) {
                LazyColumn(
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
                                    color = ext.primarySoft,
                                ) {
                                    Text(
                                        text = "CHAPTER ${uiState.chapterNumber}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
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
                                    color = MaterialTheme.colorScheme.onBackground,
                                ),
                                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                decorationBox = { inner ->
                                    Box {
                                        if (uiState.documentTitle.isEmpty()) {
                                            Text(
                                                text = if (uiState.isContinuousBook) "Story Title" else "Chapter Title",
                                                fontFamily = titleFont,
                                                fontSize = 27.sp,
                                                color = ext.secondaryText.copy(alpha = 0.5f),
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
                            HorizontalDivider(color = ext.border.copy(alpha = 0.8f))
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }

                    // Rich Content Blocks (Paragraphs, Headings, Blockquotes, Lists, Dividers, Inline Images)
                    val orderedNumbers = buildList(uiState.blocks.size) {
                        var runCount = 0
                        for (b in uiState.blocks) {
                            if (b.type == BlockType.ORDERED_LIST) {
                                runCount++
                                add(runCount)
                            } else {
                                runCount = 0
                                add(0)
                            }
                        }
                    }
                    itemsIndexed(uiState.blocks, key = { _, block -> block.id }) { index, block ->
                        val currentOrderNum = orderedNumbers.getOrElse(index) { 0 }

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
                                    HorizontalDivider(modifier = Modifier.weight(1f), color = ext.border)
                                    Text(
                                        text = "  ✦  ",
                                        color = ext.amber,
                                        fontSize = 13.sp,
                                    )
                                    HorizontalDivider(modifier = Modifier.weight(1f), color = ext.border)
                                    IconButton(
                                        onClick = { editorViewModel.deleteBlockOrMergeUp(block.id) },
                                        modifier = Modifier.size(32.dp),
                                    ) {
                                        Icon(
                                            Icons.Rounded.Close,
                                            contentDescription = "Remove divider",
                                            tint = ext.secondaryText.copy(alpha = 0.6f),
                                            modifier = Modifier.size(16.dp),
                                        )
                                    }
                                }
                            }

                            else -> {
                                EditableRichTextBlock(
                                    block = block,
                                    orderedIndex = currentOrderNum,
                                    isFirstBlock = index == 0,
                                    isActive = uiState.activeBlockId == block.id,
                                    activeSelection = if (uiState.activeBlockId == block.id) uiState.activeSelection else null,
                                    defaultFontKey = defaultFontKey,
                                    onFocused = { sel -> editorViewModel.onBlockFocused(block.id, sel) },
                                    onSelectionChange = { sel -> editorViewModel.onBlockSelectionChange(block.id, sel) },
                                    onTextChange = { txt, sel -> editorViewModel.onBlockTextChange(block.id, txt, sel) },
                                    onRemoveEmptyBlock = { editorViewModel.deleteBlockOrMergeUp(block.id) },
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
                                    val last = uiState.blocks.lastOrNull()
                                    if (last != null && last.type.isTextBlock) {
                                        editorViewModel.onBlockTextChange(
                                            last.id,
                                            last.text + "\n",
                                            TextRange(last.text.length + 1),
                                        )
                                    }
                                },
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Add Paragraph")
                            }
                            TextButton(onClick = { showInsertImageSheet = true }) {
                                Icon(
                                    Icons.Rounded.PhotoLibrary,
                                    contentDescription = null,
                                    tint = ext.coral,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Insert Image", color = ext.coral)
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

@Composable
private fun EditableRichTextBlock(
    block: RichBlock,
    orderedIndex: Int,
    isFirstBlock: Boolean,
    isActive: Boolean,
    activeSelection: TextRange?,
    defaultFontKey: String,
    onFocused: (TextRange) -> Unit,
    onSelectionChange: (TextRange) -> Unit,
    onTextChange: (String, TextRange) -> Unit,
    onRemoveEmptyBlock: () -> Unit,
) {
    val ext = LocalFolioColors.current
    val defaultTextColor = MaterialTheme.colorScheme.onBackground
    val annotated = remember(block.text, block.spans, defaultTextColor) {
        RichContentUtils.toAnnotatedString(block.text, block.spans, defaultTextColor)
    }

    var localSelection by remember(block.id) { mutableStateOf(TextRange(block.text.length)) }
    var localComposition by remember(block.id) { mutableStateOf<TextRange?>(null) }

    LaunchedEffect(activeSelection, block.text.length) {
        if (isActive && activeSelection != null) {
            val clamped = TextRange(
                activeSelection.start.coerceIn(0, block.text.length),
                activeSelection.end.coerceIn(0, block.text.length),
            )
            if (clamped != localSelection) {
                localSelection = clamped
            }
        }
    }

    val tfv = TextFieldValue(
        annotatedString = annotated,
        selection = TextRange(
            localSelection.start.coerceIn(0, block.text.length),
            localSelection.end.coerceIn(0, block.text.length),
        ),
        composition = localComposition,
    )

    val hasBengali = block.text.containsBengaliScript()
    val fontFamily = resolveEditorialFontFamily(
        fontKey = block.fontFamilyKey ?: defaultFontKey,
        containsBengali = hasBengali,
    )
    val textAlign = when (block.alignment) {
        BlockAlignment.LEFT -> TextAlign.Start
        BlockAlignment.CENTER -> TextAlign.Center
        BlockAlignment.RIGHT -> TextAlign.End
        BlockAlignment.JUSTIFY -> TextAlign.Justify
    }

    val (fontSize, lineHeight, fontWeight, fontStyle) = when (block.type) {
        BlockType.HEADING_1 -> Quad(25.sp, 35.sp, FontWeight.SemiBold, FontStyle.Normal)
        BlockType.HEADING_2 -> Quad(21.sp, 30.sp, FontWeight.SemiBold, FontStyle.Normal)
        BlockType.HEADING_3 -> Quad(18.5.sp, 27.sp, FontWeight.Medium, FontStyle.Normal)
        BlockType.BLOCKQUOTE -> Quad(17.5.sp, 29.sp, FontWeight.Normal, FontStyle.Italic)
        else -> Quad(17.5.sp, 30.sp, FontWeight.Normal, FontStyle.Normal)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                top = if (block.type in listOf(BlockType.HEADING_1, BlockType.HEADING_2, BlockType.HEADING_3)) 10.dp else 2.dp,
                bottom = 2.dp,
            ),
        verticalAlignment = Alignment.Top,
    ) {
        if (block.type == BlockType.BLOCKQUOTE) {
            Box(
                modifier = Modifier
                    .padding(top = 5.dp, end = 14.dp)
                    .width(3.5.dp)
                    .height(30.dp)
                    .background(ext.coral, RoundedCornerShape(2.dp))
            )
        } else if (block.type == BlockType.BULLET_LIST || block.type == BlockType.ORDERED_LIST) {
            Text(
                text = if (block.type == BlockType.BULLET_LIST) "•" else "$orderedIndex.",
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold,
                fontSize = 17.5.sp,
                modifier = Modifier
                    .padding(top = 2.dp)
                    .width(26.dp),
            )
        }

        BasicTextField(
            value = tfv,
            onValueChange = { updatedValue ->
                localSelection = updatedValue.selection
                localComposition = updatedValue.composition
                if (updatedValue.text != block.text) {
                    onTextChange(updatedValue.text, updatedValue.selection)
                } else {
                    onSelectionChange(updatedValue.selection)
                }
            },
            textStyle = TextStyle(
                fontFamily = fontFamily,
                fontSize = fontSize,
                lineHeight = lineHeight,
                fontWeight = fontWeight,
                fontStyle = fontStyle,
                textAlign = textAlign,
                color = defaultTextColor,
            ),
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            decorationBox = { innerTextField ->
                Box(modifier = Modifier.fillMaxWidth()) {
                    if (block.text.isEmpty() && (isFirstBlock || isActive)) {
                        Text(
                            text = when (block.type) {
                                BlockType.HEADING_1, BlockType.HEADING_2, BlockType.HEADING_3 -> "Section heading…"
                                BlockType.BLOCKQUOTE -> "Write a quote or inner reflection…"
                                BlockType.BULLET_LIST, BlockType.ORDERED_LIST -> "List item…"
                                else -> "Begin writing your story here…"
                            },
                            fontFamily = fontFamily,
                            fontSize = fontSize,
                            fontStyle = fontStyle,
                            color = ext.secondaryText.copy(alpha = 0.5f),
                        )
                    }
                    innerTextField()
                }
            },
            modifier = Modifier
                .weight(1f)
                .onFocusChanged { focusState ->
                    if (focusState.isFocused) {
                        onFocused(localSelection)
                    }
                }
                .testTag("editor_text_block_${block.id}"),
        )

        if (block.text.isEmpty() && !isFirstBlock && isActive) {
            IconButton(
                onClick = onRemoveEmptyBlock,
                modifier = Modifier.size(30.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Remove empty paragraph",
                    tint = ext.secondaryText.copy(alpha = 0.5f),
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
    val ext = LocalFolioColors.current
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
                .shadow(elevation = if (isSelected) 8.dp else 4.dp, shape = imageShape)
                .clip(imageShape)
                .border(
                    width = if (isSelected) 2.5.dp else 0.dp,
                    color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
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
                color = ext.secondaryText,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth(block.imageSize.widthFraction)
                    .clickable { onEditCaption() },
            )
        }

        AnimatedVisibility(visible = isSelected) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 5.dp,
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
                                    color = if (block.imageSize == sz) ext.primarySoft else Color.Transparent,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { onResize(sz) },
                                ) {
                                    Text(
                                        text = sz.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (block.imageSize == sz) FontWeight.SemiBold else FontWeight.Normal,
                                        color = if (block.imageSize == sz) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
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
                                        tint = if (block.imageAlignment == align) MaterialTheme.colorScheme.primary
                                        else ext.secondaryText,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = ext.border)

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
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(15.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Remove", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SaveStatusPill(status: SaveStatus) {
    val ext = LocalFolioColors.current
    val (bg, fg, label) = when (status) {
        SaveStatus.SAVED -> Triple(ext.mintSoft, ext.mintAccent, "Saved")
        SaveStatus.SAVING -> Triple(ext.amberSoft, ext.amber, "Saving…")
        SaveStatus.UNSAVED -> Triple(ext.peachSoft, ext.coral, "Unsaved")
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
