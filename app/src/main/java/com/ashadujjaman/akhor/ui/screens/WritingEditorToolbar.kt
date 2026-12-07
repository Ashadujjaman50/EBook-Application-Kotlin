package com.ashadujjaman.akhor.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.FormatAlignLeft
import androidx.compose.material.icons.automirrored.rounded.FormatAlignRight
import androidx.compose.material.icons.automirrored.rounded.FormatListBulleted
import androidx.compose.material.icons.automirrored.rounded.Redo
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FormatAlignCenter
import androidx.compose.material.icons.rounded.FormatAlignJustify
import androidx.compose.material.icons.rounded.FormatBold
import androidx.compose.material.icons.rounded.FormatColorText
import androidx.compose.material.icons.rounded.FormatItalic
import androidx.compose.material.icons.rounded.FormatListNumbered
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.FormatStrikethrough
import androidx.compose.material.icons.rounded.FormatUnderlined
import androidx.compose.material.icons.rounded.HorizontalRule
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.Title
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.ashadujjaman.akhor.data.local.LocalMediaManager
import com.ashadujjaman.akhor.domain.model.ActiveInlineStyle
import com.ashadujjaman.akhor.domain.model.BlockAlignment
import com.ashadujjaman.akhor.domain.model.BlockType
import com.ashadujjaman.akhor.domain.model.ImageAsset
import com.ashadujjaman.akhor.domain.model.ImageSize
import com.ashadujjaman.akhor.domain.model.ReadingFontOption
import com.ashadujjaman.akhor.ui.components.ImageCustomizerDialog
import com.ashadujjaman.akhor.ui.components.MediaFolderPickerSection
import com.ashadujjaman.akhor.ui.components.defaultStoryDateLabel
import com.ashadujjaman.akhor.ui.components.defaultUploadDateTimeLabel
import com.ashadujjaman.akhor.ui.theme.AkhorTheme
import kotlinx.coroutines.launch
import com.ashadujjaman.akhor.ui.theme.EditorHighlightSwatches
import com.ashadujjaman.akhor.ui.theme.EditorTextColorSwatches
import com.ashadujjaman.akhor.ui.theme.parseHexColorOrNull
import java.io.File

private enum class ExpandedToolbarTray {
    NONE,
    HEADINGS,
    ALIGNMENT,
    COLORS,
    FONTS,
}

@Composable
fun WritingEditorToolbar(
    activeBlockType: BlockType,
    activeAlignment: BlockAlignment,
    activeFontKey: String?,
    inlineStyle: ActiveInlineStyle,
    canUndo: Boolean,
    canRedo: Boolean,
    wordCount: Int,
    characterCount: Int,
    saveStatusLabel: String,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onToggleBold: () -> Unit,
    onToggleItalic: () -> Unit,
    onToggleUnderline: () -> Unit,
    onToggleStrikethrough: () -> Unit,
    onSelectBlockType: (BlockType) -> Unit,
    onSelectAlignment: (BlockAlignment) -> Unit,
    onSelectFont: (String?) -> Unit,
    onSelectTextColor: (String?) -> Unit,
    onSelectHighlightColor: (String?) -> Unit,
    onInsertImageClick: () -> Unit,
    onInsertDividerClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AkhorTheme.colors
    var expandedTray by remember { mutableStateOf(ExpandedToolbarTray.NONE) }

    Surface(
        color = colors.surface,
        border = BorderStroke(1.dp, colors.border),
        shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Expandable Secondary Formatting Panel
            AnimatedVisibility(visible = expandedTray != ExpandedToolbarTray.NONE) {
                Surface(
                    color = colors.surfaceElevated,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    when (expandedTray) {
                        ExpandedToolbarTray.HEADINGS -> {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState())
                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                listOf(
                                    BlockType.PARAGRAPH,
                                    BlockType.HEADING_1,
                                    BlockType.HEADING_2,
                                    BlockType.HEADING_3,
                                    BlockType.BLOCKQUOTE,
                                ).forEach { bt ->
                                    val sel = activeBlockType == bt
                                    FilterChip(
                                        selected = sel,
                                        onClick = { onSelectBlockType(bt) },
                                        label = { Text(bt.label) },
                                        shape = RoundedCornerShape(10.dp),
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                        ),
                                    )
                                }
                            }
                        }

                        ExpandedToolbarTray.ALIGNMENT -> {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState())
                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                ToolbarIconChip(
                                    icon = Icons.AutoMirrored.Rounded.FormatAlignLeft,
                                    label = "Left",
                                    selected = activeAlignment == BlockAlignment.LEFT,
                                    onClick = { onSelectAlignment(BlockAlignment.LEFT) },
                                )
                                ToolbarIconChip(
                                    icon = Icons.Rounded.FormatAlignCenter,
                                    label = "Center",
                                    selected = activeAlignment == BlockAlignment.CENTER,
                                    onClick = { onSelectAlignment(BlockAlignment.CENTER) },
                                )
                                ToolbarIconChip(
                                    icon = Icons.AutoMirrored.Rounded.FormatAlignRight,
                                    label = "Right",
                                    selected = activeAlignment == BlockAlignment.RIGHT,
                                    onClick = { onSelectAlignment(BlockAlignment.RIGHT) },
                                )
                                ToolbarIconChip(
                                    icon = Icons.Rounded.FormatAlignJustify,
                                    label = "Justify",
                                    selected = activeAlignment == BlockAlignment.JUSTIFY,
                                    onClick = { onSelectAlignment(BlockAlignment.JUSTIFY) },
                                )
                            }
                        }

                        ExpandedToolbarTray.COLORS -> {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                                ) {
                                    Text("Ink", style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
                                    EditorTextColorSwatches.forEach { (hex, name) ->
                                        ColorSwatchDot(
                                            color = parseHexColorOrNull(hex) ?: colors.textPrimary,
                                            isNone = hex == null,
                                            selected = inlineStyle.textColorHex == hex,
                                            contentDescription = "Ink color $name",
                                            onClick = { onSelectTextColor(hex) },
                                        )
                                    }
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                                ) {
                                    Text("Highlight", style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
                                    EditorHighlightSwatches.forEach { (hex, name) ->
                                        ColorSwatchDot(
                                            color = parseHexColorOrNull(hex) ?: colors.surface,
                                            isNone = hex == null,
                                            selected = inlineStyle.highlightColorHex == hex,
                                            contentDescription = "Highlight $name",
                                            onClick = { onSelectHighlightColor(hex) },
                                        )
                                    }
                                }
                            }
                        }

                        ExpandedToolbarTray.FONTS -> {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState())
                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                ReadingFontOption.entries.forEach { fontOpt ->
                                    val sel = activeFontKey == fontOpt.fontKey
                                    FilterChip(
                                        selected = sel,
                                        onClick = { onSelectFont(fontOpt.fontKey) },
                                        label = { Text(fontOpt.label) },
                                        shape = RoundedCornerShape(10.dp),
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                        ),
                                    )
                                }
                            }
                        }

                        ExpandedToolbarTray.NONE -> Unit
                    }
                }
            }

            // Primary Compact Icon-Based Toolbar Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                ToolbarActionButton(
                    icon = Icons.AutoMirrored.Rounded.Undo,
                    contentDescription = "Undo",
                    active = false,
                    enabled = canUndo,
                    onClick = onUndo,
                    testTag = "editor_undo",
                )
                ToolbarActionButton(
                    icon = Icons.AutoMirrored.Rounded.Redo,
                    contentDescription = "Redo",
                    active = false,
                    enabled = canRedo,
                    onClick = onRedo,
                    testTag = "editor_redo",
                )

                ToolbarDivider()

                ToolbarActionButton(
                    icon = Icons.Rounded.FormatBold,
                    contentDescription = "Bold",
                    active = inlineStyle.bold,
                    onClick = onToggleBold,
                    testTag = "editor_bold",
                )
                ToolbarActionButton(
                    icon = Icons.Rounded.FormatItalic,
                    contentDescription = "Italic",
                    active = inlineStyle.italic,
                    onClick = onToggleItalic,
                    testTag = "editor_italic",
                )
                ToolbarActionButton(
                    icon = Icons.Rounded.FormatUnderlined,
                    contentDescription = "Underline",
                    active = inlineStyle.underline,
                    onClick = onToggleUnderline,
                    testTag = "editor_underline",
                )
                ToolbarActionButton(
                    icon = Icons.Rounded.FormatStrikethrough,
                    contentDescription = "Strikethrough",
                    active = inlineStyle.strikethrough,
                    onClick = onToggleStrikethrough,
                    testTag = "editor_strike",
                )

                ToolbarDivider()

                ToolbarActionButton(
                    icon = Icons.Rounded.Title,
                    contentDescription = "Headings and Paragraph style",
                    active = expandedTray == ExpandedToolbarTray.HEADINGS || activeBlockType in listOf(
                        BlockType.HEADING_1, BlockType.HEADING_2, BlockType.HEADING_3
                    ),
                    onClick = {
                        expandedTray = if (expandedTray == ExpandedToolbarTray.HEADINGS) {
                            ExpandedToolbarTray.NONE
                        } else {
                            ExpandedToolbarTray.HEADINGS
                        }
                    },
                    testTag = "editor_headings",
                )
                ToolbarActionButton(
                    icon = Icons.Rounded.FormatQuote,
                    contentDescription = "Blockquote",
                    active = activeBlockType == BlockType.BLOCKQUOTE,
                    onClick = { onSelectBlockType(BlockType.BLOCKQUOTE) },
                    testTag = "editor_quote",
                )
                ToolbarActionButton(
                    icon = Icons.AutoMirrored.Rounded.FormatListBulleted,
                    contentDescription = "Unordered List",
                    active = activeBlockType == BlockType.BULLET_LIST,
                    onClick = { onSelectBlockType(BlockType.BULLET_LIST) },
                    testTag = "editor_bullet_list",
                )
                ToolbarActionButton(
                    icon = Icons.Rounded.FormatListNumbered,
                    contentDescription = "Ordered List",
                    active = activeBlockType == BlockType.ORDERED_LIST,
                    onClick = { onSelectBlockType(BlockType.ORDERED_LIST) },
                    testTag = "editor_ordered_list",
                )
                ToolbarActionButton(
                    icon = Icons.AutoMirrored.Rounded.FormatAlignLeft,
                    contentDescription = "Text alignment",
                    active = expandedTray == ExpandedToolbarTray.ALIGNMENT,
                    onClick = {
                        expandedTray = if (expandedTray == ExpandedToolbarTray.ALIGNMENT) {
                            ExpandedToolbarTray.NONE
                        } else {
                            ExpandedToolbarTray.ALIGNMENT
                        }
                    },
                    testTag = "editor_alignment",
                )

                ToolbarDivider()

                // Highlighted Insert Image button with subtle Sage accent
                IconButton(
                    onClick = onInsertImageClick,
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(colors.softSurface)
                        .testTag("editor_insert_image"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AddPhotoAlternate,
                        contentDescription = "Insert inline image",
                        tint = colors.primary,
                        modifier = Modifier.size(20.dp),
                    )
                }

                ToolbarActionButton(
                    icon = Icons.Rounded.HorizontalRule,
                    contentDescription = "Insert divider",
                    active = false,
                    onClick = onInsertDividerClick,
                    testTag = "editor_insert_divider",
                )
                ToolbarActionButton(
                    icon = Icons.Rounded.TextFields,
                    contentDescription = "Font family",
                    active = expandedTray == ExpandedToolbarTray.FONTS,
                    onClick = {
                        expandedTray = if (expandedTray == ExpandedToolbarTray.FONTS) {
                            ExpandedToolbarTray.NONE
                        } else {
                            ExpandedToolbarTray.FONTS
                        }
                    },
                    testTag = "editor_font_family",
                )
                ToolbarActionButton(
                    icon = Icons.Rounded.FormatColorText,
                    contentDescription = "Text color and highlight",
                    active = expandedTray == ExpandedToolbarTray.COLORS ||
                        inlineStyle.textColorHex != null || inlineStyle.highlightColorHex != null,
                    onClick = {
                        expandedTray = if (expandedTray == ExpandedToolbarTray.COLORS) {
                            ExpandedToolbarTray.NONE
                        } else {
                            ExpandedToolbarTray.COLORS
                        }
                    },
                    testTag = "editor_colors",
                )
            }

            HorizontalDivider(color = colors.border)

            // Minimal Bottom Information Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "$wordCount words · $characterCount chars",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textSecondary,
                )
                Text(
                    text = "${activeBlockType.label} · $saveStatusLabel",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textSecondary,
                )
            }
        }
    }
}

@Composable
private fun ToolbarActionButton(
    icon: ImageVector,
    contentDescription: String,
    active: Boolean,
    enabled: Boolean = true,
    onClick: () -> Unit,
    testTag: String,
) {
    val colors = AkhorTheme.colors
    val bg = if (active) colors.softSurface else Color.Transparent
    val tint = when {
        !enabled -> colors.textSecondary.copy(alpha = 0.35f)
        active -> colors.primary
        else -> colors.textPrimary
    }
    IconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .size(42.dp)
            .clip(RoundedCornerShape(11.dp))
            .background(bg)
            .testTag(testTag),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
private fun ToolbarIconChip(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        leadingIcon = { Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp)) },
        label = { Text(label) },
        shape = RoundedCornerShape(10.dp),
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.primary,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
            selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary,
        ),
    )
}

@Composable
private fun ToolbarDivider() {
    Box(
        modifier = Modifier
            .padding(horizontal = 3.dp)
            .width(1.dp)
            .height(22.dp)
            .background(AkhorTheme.colors.border)
    )
}

@Composable
private fun ColorSwatchDot(
    color: Color,
    isNone: Boolean,
    selected: Boolean,
    contentDescription: String,
    onClick: () -> Unit,
) {
    val colors = AkhorTheme.colors
    Box(
        modifier = Modifier
            .size(30.dp)
            .clip(CircleShape)
            .background(color)
            .border(
                width = if (selected) 2.5.dp else 1.dp,
                color = if (selected) colors.primary else colors.border,
                shape = CircleShape,
            )
            .clickable { onClick() },
        contentAlignment = Alignment.Center,
    ) {
        if (isNone) {
            Text("×", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InsertImagePreviewSheet(
    mediaManager: LocalMediaManager,
    uploadImages: List<ImageAsset> = emptyList(),
    storyTitle: String = "",
    onSaveCustomizedUploadImage: (suspend (Bitmap, String) -> ImageAsset?)? = null,
    onImportGalleryUri: (Uri, (String?) -> Unit) -> Unit,
    onImportCameraFile: (String, (String?) -> Unit) -> Unit,
    onDismiss: () -> Unit,
    onConfirmInsert: (imageUri: String, caption: String?, size: ImageSize, alignment: BlockAlignment) -> Unit,
) {
    val context = LocalContext.current
    val colors = AkhorTheme.colors
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var previewUri by remember { mutableStateOf<String?>(null) }
    var caption by remember { mutableStateOf("") }
    var selectedSize by remember { mutableStateOf(ImageSize.FULL) }
    var selectedAlignment by remember { mutableStateOf(BlockAlignment.CENTER) }
    var pendingCameraFile by remember { mutableStateOf<File?>(null) }
    var cameraPermissionMessage by remember { mutableStateOf<String?>(null) }
    var customizerSourceUri by remember { mutableStateOf<String?>(null) }
    var isDirectUploadCustomize by remember { mutableStateOf(false) }
    var pendingCustomizedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var pendingCustomizedLabel by remember { mutableStateOf<String?>(null) }
    var saveToUploadOnInsert by remember { mutableStateOf(false) }
    var isInserting by remember { mutableStateOf(false) }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onImportGalleryUri(uri) { savedUri ->
                if (savedUri != null) {
                    previewUri = savedUri
                    pendingCustomizedBitmap = null
                    pendingCustomizedLabel = null
                    saveToUploadOnInsert = true
                }
            }
        }
    }

    val uploadCustomizeLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            isDirectUploadCustomize = true
            customizerSourceUri = uri.toString()
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val file = pendingCameraFile
        if (success && file != null) {
            onImportCameraFile(file.absolutePath) { savedUri ->
                if (savedUri != null) {
                    previewUri = savedUri
                    pendingCustomizedBitmap = null
                    pendingCustomizedLabel = null
                    saveToUploadOnInsert = true
                }
            }
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val (file, uri) = mediaManager.createCameraCaptureFileAndUri()
            pendingCameraFile = file
            cameraLauncher.launch(uri)
        } else {
            cameraPermissionMessage = "Camera permission is optional — you can still pick photos from your gallery."
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = "Insert Inline Image",
                style = MaterialTheme.typography.headlineSmall,
            )
            Text(
                text = "Images are placed directly inside your story flow at the current cursor position.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary,
            )

            if (previewUri == null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(
                        onClick = {
                            galleryLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("insert_image_gallery_button"),
                    ) {
                        Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Gallery")
                    }
                    OutlinedButton(
                        onClick = {
                            val hasPerm = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.CAMERA
                            ) == PackageManager.PERMISSION_GRANTED
                            if (hasPerm) {
                                val (file, uri) = mediaManager.createCameraCaptureFileAndUri()
                                pendingCameraFile = file
                                cameraLauncher.launch(uri)
                            } else {
                                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("insert_image_camera_button"),
                    ) {
                        Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Camera")
                    }
                }

                MediaFolderPickerSection(
                    uploadImages = uploadImages,
                    selectedUri = previewUri,
                    onSelectUri = {
                        previewUri = it
                        pendingCustomizedBitmap = null
                        pendingCustomizedLabel = null
                        saveToUploadOnInsert = false
                    },
                    onRequestAddUploadPhoto = if (onSaveCustomizedUploadImage != null) {
                        {
                            uploadCustomizeLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                    } else {
                        null
                    },
                )

                cameraPermissionMessage?.let { msg ->
                    Text(text = msg, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                }
            }

            if (previewUri != null) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = when (selectedAlignment) {
                            BlockAlignment.LEFT -> Alignment.Start
                            BlockAlignment.RIGHT -> Alignment.End
                            else -> Alignment.CenterHorizontally
                        },
                    ) {
                        val customBmp = pendingCustomizedBitmap
                        if (customBmp != null) {
                            Image(
                                bitmap = customBmp.asImageBitmap(),
                                contentDescription = "Image preview before insertion",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth(selectedSize.widthFraction)
                                    .height(142.dp)
                                    .clip(RoundedCornerShape(10.dp)),
                            )
                        } else {
                            AsyncImage(
                                model = LocalMediaManager.resolveCoilModel(previewUri),
                                contentDescription = "Image preview before insertion",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth(selectedSize.widthFraction)
                                    .height(142.dp)
                                    .clip(RoundedCornerShape(10.dp)),
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            OutlinedButton(
                                onClick = {
                                    previewUri = null
                                    pendingCustomizedBitmap = null
                                    pendingCustomizedLabel = null
                                    saveToUploadOnInsert = false
                                    caption = ""
                                },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.testTag("insert_image_clear_button"),
                            ) {
                                Icon(Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Clear", style = MaterialTheme.typography.labelMedium)
                            }
                            if (onSaveCustomizedUploadImage != null) {
                                OutlinedButton(
                                    onClick = {
                                        isDirectUploadCustomize = false
                                        customizerSourceUri = previewUri
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.testTag("insert_image_customize_button"),
                                ) {
                                    Icon(Icons.Rounded.Tune, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Customize", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = caption,
                    onValueChange = { caption = it },
                    label = { Text("Image Caption (optional)") },
                    placeholder = { Text("Add a poetic caption or memory note…") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        ImageSize.entries.forEach { sz ->
                            FilterChip(
                                selected = selectedSize == sz,
                                onClick = { selectedSize = sz },
                                label = { Text(sz.label) },
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        listOf(
                            BlockAlignment.LEFT to Icons.AutoMirrored.Rounded.FormatAlignLeft,
                            BlockAlignment.CENTER to Icons.Rounded.FormatAlignCenter,
                            BlockAlignment.RIGHT to Icons.AutoMirrored.Rounded.FormatAlignRight,
                        ).forEach { (align, icon) ->
                            IconButton(
                                onClick = { selectedAlignment = align },
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        if (selectedAlignment == align) colors.softSurface else Color.Transparent
                                    ),
                            ) {
                                Icon(icon, contentDescription = align.label, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }

                Button(
                    enabled = !isInserting,
                    onClick = {
                        val uri = previewUri ?: return@Button
                        isInserting = true
                        scope.launch {
                            val saveHandler = onSaveCustomizedUploadImage
                            val finalUri = if (saveHandler != null && (pendingCustomizedBitmap != null || saveToUploadOnInsert)) {
                                val bmp = pendingCustomizedBitmap ?: mediaManager.decodeBitmapFromRef(uri, maxDimensionPx = 1500)
                                val label = pendingCustomizedLabel ?: defaultStoryDateLabel(storyTitle)
                                if (bmp != null) {
                                    saveHandler(bmp, label)?.localUri ?: uri
                                } else {
                                    uri
                                }
                            } else {
                                uri
                            }
                            isInserting = false
                            onConfirmInsert(finalUri, caption.ifBlank { null }, selectedSize, selectedAlignment)
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("confirm_insert_image_button"),
                ) {
                    if (isInserting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = colors.primaryForeground,
                            strokeWidth = 2.dp,
                        )
                    } else {
                        Text("Insert Into Story")
                    }
                }
            }
        }
    }

    customizerSourceUri?.let { src ->
        val saveHandler = onSaveCustomizedUploadImage
        if (saveHandler != null) {
            val directUpload = isDirectUploadCustomize
            ImageCustomizerDialog(
                sourceUriOrRef = src,
                initialLabel = if (directUpload) {
                    defaultUploadDateTimeLabel()
                } else {
                    pendingCustomizedLabel ?: defaultStoryDateLabel(storyTitle)
                },
                confirmButtonText = if (directUpload) "Save to Upload Folder" else "Apply",
                mediaManager = mediaManager,
                onDismiss = { customizerSourceUri = null },
                onConfirmSave = { bmp, label ->
                    if (directUpload) {
                        scope.launch {
                            val saved = saveHandler(bmp, label)
                            if (saved != null) {
                                previewUri = saved.localUri
                                pendingCustomizedBitmap = null
                                pendingCustomizedLabel = null
                                saveToUploadOnInsert = false
                            }
                            customizerSourceUri = null
                        }
                    } else {
                        pendingCustomizedBitmap = bmp
                        pendingCustomizedLabel = label
                        saveToUploadOnInsert = true
                        customizerSourceUri = null
                    }
                },
            )
        }
    }
}
