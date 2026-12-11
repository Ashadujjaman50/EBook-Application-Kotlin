package com.ashadujjaman.akhor.ui.components

import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.ashadujjaman.akhor.data.local.LocalMediaManager
import com.ashadujjaman.akhor.domain.model.CoverTemplate
import com.ashadujjaman.akhor.domain.model.ImageAsset
import com.ashadujjaman.akhor.ui.theme.AkhorTheme
import kotlinx.coroutines.launch
import com.ashadujjaman.akhor.ui.theme.CoverTitleTextColors
import com.ashadujjaman.akhor.ui.theme.LiteraryCoverColors
import com.ashadujjaman.akhor.ui.theme.containsBengaliScript
import com.ashadujjaman.akhor.ui.theme.darkenBy
import com.ashadujjaman.akhor.ui.theme.encodeCoverColorHex
import com.ashadujjaman.akhor.ui.theme.extractCoverBgHex
import com.ashadujjaman.akhor.ui.theme.extractCoverTitleHex
import com.ashadujjaman.akhor.ui.theme.lightenBy
import com.ashadujjaman.akhor.ui.theme.parseHexColorOrNull
import com.ashadujjaman.akhor.ui.theme.resolveEditorialFontFamily

private val CreamFoilAccent = Color(0xFFF5F5EF)
private val SageMistAccent = Color(0xFFDCE5D8)

/**
 * Renders a bookstore-quality literary book cover with realistic physical spine lighting,
 * expressive gradients, artistic vector motifs per template, and crisp Bengali/English typography.
 */
@Composable
fun BookCoverView(
    title: String,
    subtitle: String = "",
    authorName: String = "Me",
    coverTemplate: CoverTemplate = CoverTemplate.CLASSIC_SPINE,
    coverColorHex: String = "#596B58",
    coverImageUri: String? = null,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 12.dp,
    compact: Boolean = false,
    badgeText: String? = null,
) {
    val colors = AkhorTheme.colors
    val baseColor = parseHexColorOrNull(extractCoverBgHex(coverColorHex)) ?: colors.primary
    val customTitleColor = parseHexColorOrNull(extractCoverTitleHex(coverColorHex))
    val titleColor = customTitleColor ?: Color(0xFFFFFDF9)
    val subtitleColor = customTitleColor?.copy(alpha = 0.88f) ?: Color(0xFFF0ECE4)
    val authorColor = customTitleColor?.copy(alpha = 0.90f) ?: CreamFoilAccent.copy(alpha = 0.92f)
    val isDarkTitleInk = titleColor.luminance() < 0.35f
    val lighterTone = remember(baseColor) { baseColor.lightenBy(0.18f) }
    val deeperTone = remember(baseColor) { baseColor.darkenBy(0.28f) }

    val titleHasBengali = title.containsBengaliScript() || subtitle.containsBengaliScript()
    val titleFont = resolveEditorialFontFamily(
        fontKey = if (titleHasBengali) "NOTO_SERIF_BENGALI" else "PLAYFAIR_DISPLAY",
        containsBengali = titleHasBengali,
    )
    val shape = RoundedCornerShape(
        topStart = 5.dp,
        bottomStart = 5.dp,
        topEnd = cornerRadius,
        bottomEnd = cornerRadius,
    )
    val imageModel = LocalMediaManager.resolveCoilModel(
        when {
            !coverImageUri.isNullOrBlank() -> coverImageUri
            coverTemplate == CoverTemplate.BOTANICAL_PRINT -> LocalMediaManager.DRAWABLE_COVER_BOTANICAL
            else -> null
        }
    )

    Box(
        modifier = modifier
            .aspectRatio(0.68f)
            .shadow(
                elevation = if (compact) 7.dp else 12.dp,
                shape = shape,
                ambientColor = baseColor.copy(alpha = 0.35f),
                spotColor = baseColor.copy(alpha = 0.35f),
            )
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(lighterTone, baseColor, deeperTone),
                    start = Offset(0f, 0f),
                    end = Offset(420f, 680f),
                )
            )
    ) {
        if (imageModel != null && (coverTemplate == CoverTemplate.CUSTOM_IMAGE || coverTemplate == CoverTemplate.BOTANICAL_PRINT)) {
            AsyncImage(
                model = imageModel,
                contentDescription = "Book cover for $title",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = if (isDarkTitleInk) {
                                listOf(
                                    Color.White.copy(alpha = 0.28f),
                                    Color.White.copy(alpha = 0.34f),
                                    Color.White.copy(alpha = 0.52f),
                                )
                            } else {
                                listOf(
                                    Color.Black.copy(alpha = 0.16f),
                                    Color.Black.copy(alpha = 0.12f),
                                    Color.Black.copy(alpha = 0.68f),
                                )
                            }
                        )
                    )
            )
        } else {
            // Artistic bookstore cover illustrations per template
            Canvas(modifier = Modifier.fillMaxSize()) {
                when (coverTemplate) {
                    CoverTemplate.CLASSIC_SPINE -> {
                        // Subtle warm radial glow & fine spine band
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color.White.copy(alpha = 0.16f), Color.Transparent),
                                center = Offset(size.width * 0.78f, size.height * 0.22f),
                                radius = size.width * 0.72f,
                            ),
                            radius = size.width * 0.72f,
                            center = Offset(size.width * 0.78f, size.height * 0.22f),
                        )
                        drawRect(
                            color = Color.Black.copy(alpha = 0.22f),
                            size = Size(size.width * 0.095f, size.height),
                        )
                        drawLine(
                            color = SageMistAccent.copy(alpha = 0.65f),
                            start = Offset(size.width * 0.095f, 0f),
                            end = Offset(size.width * 0.095f, size.height),
                            strokeWidth = 2f,
                        )
                        // Subtle bottom literary wave
                        val wave = Path().apply {
                            moveTo(0f, size.height * 0.84f)
                            quadraticTo(size.width * 0.45f, size.height * 0.76f, size.width, size.height * 0.88f)
                            lineTo(size.width, size.height)
                            lineTo(0f, size.height)
                            close()
                        }
                        drawPath(wave, color = Color.White.copy(alpha = 0.08f))
                    }

                    CoverTemplate.EDITORIAL_FRAME -> {
                        val inset = size.width * 0.085f
                        drawRoundRect(
                            color = CreamFoilAccent.copy(alpha = 0.65f),
                            topLeft = Offset(inset, inset),
                            size = Size(size.width - inset * 2, size.height - inset * 2),
                            cornerRadius = CornerRadius(10f, 10f),
                            style = Stroke(width = 2.2f),
                        )
                        val innerInset = inset + 7f
                        drawRoundRect(
                            color = Color.White.copy(alpha = 0.24f),
                            topLeft = Offset(innerInset, innerInset),
                            size = Size(size.width - innerInset * 2, size.height - innerInset * 2),
                            cornerRadius = CornerRadius(6f, 6f),
                            style = Stroke(width = 1f),
                        )
                        drawCircle(
                            color = SageMistAccent.copy(alpha = 0.35f),
                            radius = size.width * 0.09f,
                            center = Offset(size.width * 0.5f, size.height * 0.22f),
                        )
                    }

                    CoverTemplate.DUOTONE_ARCH -> {
                        drawRoundRect(
                            color = Color.White.copy(alpha = 0.14f),
                            topLeft = Offset(size.width * 0.14f, size.height * 0.16f),
                            size = Size(size.width * 0.72f, size.height * 0.72f),
                            cornerRadius = CornerRadius(size.width * 0.36f, size.width * 0.36f),
                        )
                        drawCircle(
                            color = SageMistAccent.copy(alpha = 0.32f),
                            radius = size.width * 0.14f,
                            center = Offset(size.width * 0.72f, size.height * 0.26f),
                        )
                    }

                    CoverTemplate.CLASSIC_ARCH -> {
                        val insetX = size.width * 0.10f
                        val archW = size.width - insetX * 2f
                        val archRadius = archW / 2f
                        val topY = size.height * 0.11f
                        val archPath = Path().apply {
                            moveTo(insetX, size.height)
                            lineTo(insetX, topY + archRadius)
                            arcTo(
                                rect = androidx.compose.ui.geometry.Rect(
                                    left = insetX,
                                    top = topY,
                                    right = insetX + archW,
                                    bottom = topY + archW,
                                ),
                                startAngleDegrees = 180f,
                                sweepAngleDegrees = 180f,
                                forceMoveTo = false,
                            )
                            lineTo(insetX + archW, size.height)
                            close()
                        }
                        drawPath(archPath, color = Color.Black.copy(alpha = 0.15f))
                        drawPath(
                            archPath,
                            color = titleColor.copy(alpha = 0.30f),
                            style = Stroke(width = 1.6f),
                        )
                    }

                    else -> {
                        drawCircle(
                            color = Color.White.copy(alpha = 0.11f),
                            radius = size.width * 0.48f,
                            center = Offset(size.width * 0.92f, size.height * 0.85f),
                        )
                        drawRect(
                            color = CreamFoilAccent.copy(alpha = 0.78f),
                            topLeft = Offset(size.width * 0.14f, size.height * 0.14f),
                            size = Size(size.width * 0.22f, 5f),
                        )
                    }
                }
            }
        }

        // Realistic physical spine lighting + subtle right paper-edge bevel
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .width(9.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            Color.Black.copy(alpha = 0.28f),
                            Color.White.copy(alpha = 0.16f),
                            Color.Transparent,
                        )
                    )
                )
        )
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .fillMaxHeight()
                .width(2.dp)
                .background(Color.White.copy(alpha = 0.22f))
        )

        // Optional floating editorial badge (e.g., Genre or Progress)
        if (!badgeText.isNullOrBlank()) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color.White.copy(alpha = 0.92f),
                shadowElevation = 2.dp,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = if (compact) 8.dp else 10.dp, top = if (compact) 8.dp else 10.dp),
            ) {
                Text(
                    text = badgeText,
                    color = Color(0xFF252B26),
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = if (compact) 9.sp else 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.5.dp),
                )
            }
        }

        // Cover Typography Layout
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    start = if (compact) 13.dp else 18.dp,
                    end = if (compact) 10.dp else 14.dp,
                    top = if (compact) 14.dp else 20.dp,
                    bottom = if (compact) 11.dp else 16.dp,
                ),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = if (coverTemplate == CoverTemplate.MINIMAL_TYPE) Alignment.Start else Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.height(if (!badgeText.isNullOrBlank()) 16.dp else 4.dp))

            Column(
                horizontalAlignment = if (coverTemplate == CoverTemplate.MINIMAL_TYPE) Alignment.Start else Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = title.ifBlank { "Untitled" },
                    color = titleColor,
                    fontFamily = titleFont,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = if (compact) 12.5.sp else 17.sp,
                    lineHeight = if (compact) 16.5.sp else 22.sp,
                    textAlign = if (coverTemplate == CoverTemplate.MINIMAL_TYPE) TextAlign.Start else TextAlign.Center,
                    maxLines = if (compact) 3 else 4,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!compact && subtitle.isNotBlank()) {
                    Spacer(modifier = Modifier.height(5.dp))
                    Text(
                        text = subtitle,
                        color = subtitleColor,
                        fontFamily = titleFont,
                        fontSize = 10.5.sp,
                        lineHeight = 14.sp,
                        textAlign = if (coverTemplate == CoverTemplate.MINIMAL_TYPE) TextAlign.Start else TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Column(
                horizontalAlignment = if (coverTemplate == CoverTemplate.MINIMAL_TYPE) Alignment.Start else Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier
                        .width(if (compact) 18.dp else 26.dp)
                        .height(1.5.dp)
                        .background(authorColor.copy(alpha = 0.78f))
                )
                Spacer(modifier = Modifier.height(5.dp))
                Text(
                    text = authorName.ifBlank { "Me" }.uppercase(),
                    color = authorColor,
                    fontSize = if (compact) 8.sp else 9.sp,
                    letterSpacing = 1.3.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CoverDesignerSheet(
    title: String,
    subtitle: String,
    authorName: String,
    initialTemplate: CoverTemplate,
    initialColorHex: String,
    initialImageUri: String?,
    onPickImageUri: (Uri, (String?) -> Unit) -> Unit,
    uploadImages: List<ImageAsset> = emptyList(),
    mediaManager: LocalMediaManager? = null,
    onSaveCustomizedUploadImage: (suspend (Bitmap, String) -> ImageAsset?)? = null,
    onDismiss: () -> Unit,
    onApply: (CoverTemplate, String, String?) -> Unit,
) {
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedTemplate by remember { mutableStateOf(initialTemplate) }
    var selectedColorHex by remember { mutableStateOf(extractCoverBgHex(initialColorHex)) }
    var selectedTitleTextHex by remember { mutableStateOf(extractCoverTitleHex(initialColorHex) ?: "#FFFDF9") }
    var selectedImageUri by remember { mutableStateOf(initialImageUri) }
    val encodedCoverColorHex = encodeCoverColorHex(selectedColorHex, selectedTitleTextHex)
    var customizerSourceUri by remember { mutableStateOf<String?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onPickImageUri(uri) { savedUri ->
                if (savedUri != null) {
                    selectedImageUri = savedUri
                    selectedTemplate = CoverTemplate.CUSTOM_IMAGE
                }
            }
        }
    }

    val uploadCustomizeLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            customizerSourceUri = uri.toString()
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
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "Design Book Cover",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(16.dp))

            BookCoverView(
                title = title.ifBlank { "Your Story Title" },
                subtitle = subtitle,
                authorName = authorName.ifBlank { "Me" },
                coverTemplate = selectedTemplate,
                coverColorHex = encodedCoverColorHex,
                coverImageUri = selectedImageUri,
                modifier = Modifier.width(146.dp),
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Cover Style",
                style = MaterialTheme.typography.labelLarge,
                color = AkhorTheme.colors.textSecondary,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(end = 8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                items(CoverTemplate.entries.filter { it != CoverTemplate.CUSTOM_IMAGE }) { template ->
                    FilterChip(
                        selected = selectedTemplate == template,
                        onClick = {
                            selectedTemplate = template
                            selectedImageUri = if (template == CoverTemplate.BOTANICAL_PRINT) {
                                LocalMediaManager.DRAWABLE_COVER_BOTANICAL
                            } else {
                                null
                            }
                        },
                        label = { Text(template.label) },
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Cover Palette",
                style = MaterialTheme.typography.labelLarge,
                color = AkhorTheme.colors.textSecondary,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                items(LiteraryCoverColors) { (hex, color) ->
                    val isSelected = selectedColorHex.equals(hex, ignoreCase = true)
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(listOf(color.lightenBy(0.15f), color.darkenBy(0.2f)))
                            )
                            .border(
                                width = if (isSelected) 2.5.dp else 1.dp,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.25f),
                                shape = CircleShape,
                            )
                            .clickable {
                                selectedColorHex = hex
                                if (selectedTemplate == CoverTemplate.CUSTOM_IMAGE || selectedTemplate == CoverTemplate.BOTANICAL_PRINT) {
                                    selectedTemplate = CoverTemplate.CLASSIC_SPINE
                                    selectedImageUri = null
                                }
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "Selected color",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Title Text Color",
                style = MaterialTheme.typography.labelLarge,
                color = AkhorTheme.colors.textSecondary,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                items(CoverTitleTextColors) { (hex, textColor) ->
                    val isSelected = selectedTitleTextHex.equals(hex, ignoreCase = true)
                    val isDarkSwatch = textColor.luminance() < 0.35f
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(textColor)
                            .border(
                                width = if (isSelected) 2.5.dp else 1.dp,
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    AkhorTheme.colors.border
                                },
                                shape = CircleShape,
                            )
                            .clickable { selectedTitleTextHex = hex }
                            .testTag("cover_title_color_$hex"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "Aa",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isDarkSwatch) Color.White else Color(0xFF252B26),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            MediaFolderPickerSection(
                uploadImages = uploadImages,
                selectedUri = selectedImageUri,
                onSelectUri = { chosen ->
                    selectedImageUri = chosen
                    selectedTemplate = if (chosen == LocalMediaManager.DRAWABLE_COVER_BOTANICAL) {
                        CoverTemplate.BOTANICAL_PRINT
                    } else {
                        CoverTemplate.CUSTOM_IMAGE
                    }
                },
                onRequestAddUploadPhoto = if (mediaManager != null && onSaveCustomizedUploadImage != null) {
                    {
                        uploadCustomizeLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    }
                } else {
                    null
                },
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = {
                        photoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("cover_upload_photo_button"),
                ) {
                    Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Upload Cover Photo")
                }
                if (!selectedImageUri.isNullOrBlank()) {
                    OutlinedButton(
                        onClick = {
                            selectedImageUri = null
                            selectedTemplate = CoverTemplate.CLASSIC_SPINE
                        },
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove photo", modifier = Modifier.size(18.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Button(
                onClick = { onApply(selectedTemplate, encodedCoverColorHex, selectedImageUri) },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("cover_apply_button"),
            ) {
                Text("Apply Cover Design")
            }
        }
    }

    customizerSourceUri?.let { src ->
        val mgr = mediaManager
        val saveHandler = onSaveCustomizedUploadImage
        if (mgr != null && saveHandler != null) {
            ImageCustomizerDialog(
                sourceUriOrRef = src,
                mediaManager = mgr,
                onDismiss = { customizerSourceUri = null },
                onConfirmSave = { bmp, label ->
                    scope.launch {
                        val saved = saveHandler(bmp, label)
                        if (saved != null) {
                            selectedImageUri = saved.localUri
                            selectedTemplate = CoverTemplate.CUSTOM_IMAGE
                        }
                        customizerSourceUri = null
                    }
                },
            )
        }
    }
}
