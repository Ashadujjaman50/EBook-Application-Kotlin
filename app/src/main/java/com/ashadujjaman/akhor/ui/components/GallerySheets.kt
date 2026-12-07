package com.ashadujjaman.akhor.ui.components

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Matrix
import android.graphics.Paint
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.RotateRight
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Collections
import androidx.compose.material.icons.rounded.Crop
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Flip
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.ashadujjaman.akhor.data.local.LocalMediaManager
import com.ashadujjaman.akhor.domain.model.ImageAsset
import com.ashadujjaman.akhor.ui.theme.AkhorTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

fun defaultUploadDateTimeLabel(nowMillis: Long = System.currentTimeMillis()): String {
    val formatted = SimpleDateFormat("yyyy-MM-dd_HH-mm", Locale.US).format(Date(nowMillis))
    return "Custom_$formatted"
}

fun defaultStoryDateLabel(storyTitle: String, nowMillis: Long = System.currentTimeMillis()): String {
    val date = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(nowMillis))
    val cleanTitle = storyTitle.trim().ifBlank { "Story" }
    return "${cleanTitle}_$date"
}

enum class MediaFolder {
    DEFAULT,
    UPLOAD,
}

enum class ImageCropPreset(val label: String, val aspectRatio: Float?) {
    ORIGINAL("Original", null),
    LANDSCAPE_16_9("16:9 Scene", 16f / 9f),
    WIDE_3_2("3:2 Frame", 3f / 2f),
    SQUARE_1_1("1:1 Square", 1f),
    PORTRAIT_2_3("2:3 Cover", 2f / 3f),
}

enum class ImageToneFilter(val label: String) {
    NATURAL("Natural"),
    WARM_CREAM("Warm Cream"),
    SAGE_FILM("Sage Film"),
    SEPIA("Vintage Sepia"),
    MONOCHROME("Ink Mono"),
}

data class ImageCustomizationSpec(
    val rotationDegrees: Int = 0,
    val flipHorizontal: Boolean = false,
    val cropPreset: ImageCropPreset = ImageCropPreset.ORIGINAL,
    val toneFilter: ImageToneFilter = ImageToneFilter.NATURAL,
    val brightnessOffset: Float = 0f, // -0.35f .. +0.35f
    val contrastScale: Float = 1f, // 0.65f .. 1.45f
)

object ImageCustomizerUtils {

    fun renderCustomizedBitmap(
        source: Bitmap,
        spec: ImageCustomizationSpec,
        maxOutputDimension: Int = 1400,
    ): Bitmap {
        val normRotation = ((spec.rotationDegrees % 360) + 360) % 360
        val matrix = Matrix().apply {
            if (spec.flipHorizontal) {
                postScale(-1f, 1f, source.width / 2f, source.height / 2f)
            }
            if (normRotation != 0) {
                postRotate(normRotation.toFloat())
            }
        }

        val transformed = if (normRotation != 0 || spec.flipHorizontal) {
            Bitmap.createBitmap(source, 0, 0, source.width, source.height, matrix, true)
        } else {
            source
        }

        val cropped = spec.cropPreset.aspectRatio?.let { targetRatio ->
            val w = transformed.width
            val h = transformed.height
            val currentRatio = w.toFloat() / h.coerceAtLeast(1).toFloat()
            val (cropW, cropH) = if (currentRatio > targetRatio) {
                val cw = (h * targetRatio).roundToInt().coerceIn(1, w)
                cw to h
            } else {
                val ch = (w / targetRatio).roundToInt().coerceIn(1, h)
                w to ch
            }
            val startX = ((w - cropW) / 2).coerceAtLeast(0)
            val startY = ((h - cropH) / 2).coerceAtLeast(0)
            Bitmap.createBitmap(transformed, startX, startY, cropW, cropH)
        } ?: transformed

        val maxSide = maxOf(cropped.width, cropped.height)
        val scale = if (maxSide > maxOutputDimension) {
            maxOutputDimension.toFloat() / maxSide.toFloat()
        } else {
            1f
        }
        val outW = (cropped.width * scale).roundToInt().coerceAtLeast(1)
        val outH = (cropped.height * scale).roundToInt().coerceAtLeast(1)

        val output = Bitmap.createBitmap(outW, outH, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)
        val colorMatrix = buildColorMatrix(spec)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
            colorFilter = ColorMatrixColorFilter(colorMatrix)
        }
        val destRect = android.graphics.Rect(0, 0, outW, outH)
        canvas.drawBitmap(cropped, null, destRect, paint)

        if (cropped !== transformed && cropped !== source) {
            cropped.recycle()
        }
        if (transformed !== source && transformed !== cropped) {
            transformed.recycle()
        }
        return output
    }

    private fun buildColorMatrix(spec: ImageCustomizationSpec): ColorMatrix {
        val result = ColorMatrix()

        when (spec.toneFilter) {
            ImageToneFilter.NATURAL -> Unit
            ImageToneFilter.WARM_CREAM -> {
                result.postConcat(
                    ColorMatrix(
                        floatArrayOf(
                            1.06f, 0f, 0f, 0f, 10f,
                            0f, 1.02f, 0f, 0f, 6f,
                            0f, 0f, 0.90f, 0f, -6f,
                            0f, 0f, 0f, 1f, 0f,
                        )
                    )
                )
            }
            ImageToneFilter.SAGE_FILM -> {
                result.postConcat(
                    ColorMatrix(
                        floatArrayOf(
                            0.88f, 0.08f, 0.02f, 0f, 2f,
                            0.04f, 0.96f, 0.04f, 0f, 6f,
                            0.02f, 0.06f, 0.86f, 0f, 2f,
                            0f, 0f, 0f, 1f, 0f,
                        )
                    )
                )
            }
            ImageToneFilter.SEPIA -> {
                val sepia = ColorMatrix().apply { setSaturation(0.25f) }
                sepia.postConcat(
                    ColorMatrix(
                        floatArrayOf(
                            1.10f, 0.08f, 0.02f, 0f, 12f,
                            0f, 0.98f, 0.04f, 0f, 4f,
                            0f, 0f, 0.80f, 0f, -8f,
                            0f, 0f, 0f, 1f, 0f,
                        )
                    )
                )
                result.postConcat(sepia)
            }
            ImageToneFilter.MONOCHROME -> {
                val bw = ColorMatrix().apply { setSaturation(0f) }
                result.postConcat(bw)
            }
        }

        val c = spec.contrastScale.coerceIn(0.6f, 1.5f)
        val translate = ((-0.5f * c + 0.5f) + spec.brightnessOffset) * 255f
        result.postConcat(
            ColorMatrix(
                floatArrayOf(
                    c, 0f, 0f, 0f, translate,
                    0f, c, 0f, 0f, translate,
                    0f, 0f, c, 0f, translate,
                    0f, 0f, 0f, 1f, 0f,
                )
            )
        )
        return result
    }
}

@Composable
fun MediaFolderPickerSection(
    uploadImages: List<ImageAsset>,
    selectedUri: String?,
    onSelectUri: (String) -> Unit,
    onRequestAddUploadPhoto: (() -> Unit)? = null,
    onRequestOpenSettingsGallery: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val colors = AkhorTheme.colors
    var openedFolder by remember { mutableStateOf<MediaFolder?>(null) }
    val defaultPlates = LocalMediaManager.DEFAULT_PLATES

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (openedFolder == null) {
            Text(
                text = "Media Folders",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = colors.textSecondary,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                FolderTileCard(
                    title = "Default",
                    subtitle = "${defaultPlates.size} scenes",
                    previewModels = defaultPlates.take(3).mapNotNull { LocalMediaManager.resolveCoilModel(it.uriRef) },
                    isOpen = false,
                    onClick = { openedFolder = MediaFolder.DEFAULT },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("folder_card_default"),
                )
                FolderTileCard(
                    title = "Upload",
                    subtitle = if (uploadImages.isEmpty()) "0 saved · Gallery" else "${uploadImages.size} saved",
                    previewModels = uploadImages.take(3).mapNotNull { LocalMediaManager.resolveCoilModel(it.localUri) },
                    isOpen = false,
                    onClick = { openedFolder = MediaFolder.UPLOAD },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("folder_card_upload"),
                )
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = colors.softSurface,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { openedFolder = null }
                            .testTag("folder_back_button"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back to folders",
                                tint = colors.primary,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Folders",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.primary,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                    Text(
                        text = "/  ${if (openedFolder == MediaFolder.DEFAULT) "Default" else "Upload"}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.textPrimary,
                    )
                }

                if (openedFolder == MediaFolder.UPLOAD && onRequestAddUploadPhoto != null) {
                    TextButton(
                        onClick = onRequestAddUploadPhoto,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AddPhotoAlternate,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add & Edit", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

            when (openedFolder) {
                MediaFolder.DEFAULT -> {
                    val rows = defaultPlates.chunked(2)
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        rows.forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                pair.forEach { plate ->
                                    SelectableMediaCard(
                                        model = LocalMediaManager.resolveCoilModel(plate.uriRef),
                                        label = plate.label,
                                        subtitle = plate.category,
                                        selected = selectedUri == plate.uriRef,
                                        onClick = { onSelectUri(plate.uriRef) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("default_plate_${plate.label}"),
                                    )
                                }
                                if (pair.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }

                MediaFolder.UPLOAD -> {
                    if (uploadImages.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = colors.surfaceElevated,
                            border = BorderStroke(1.dp, colors.border),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Collections,
                                    contentDescription = null,
                                    tint = colors.primary,
                                    modifier = Modifier.size(28.dp),
                                )
                                Text(
                                    text = "Your Upload folder is empty",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.textPrimary,
                                )
                                Text(
                                    text = "Pre-load and customize photos from Settings → Gallery, or add one right now for reuse across books & chapters.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textSecondary,
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (onRequestAddUploadPhoto != null) {
                                        Button(
                                            onClick = onRequestAddUploadPhoto,
                                            shape = RoundedCornerShape(10.dp),
                                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                        ) {
                                            Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Upload & Customize")
                                        }
                                    } else if (onRequestOpenSettingsGallery != null) {
                                        OutlinedButton(
                                            onClick = onRequestOpenSettingsGallery,
                                            shape = RoundedCornerShape(10.dp),
                                        ) {
                                            Text("Open Settings Gallery")
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        val rows = uploadImages.chunked(2)
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            rows.forEach { pair ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    pair.forEach { asset ->
                                        SelectableMediaCard(
                                            model = LocalMediaManager.resolveCoilModel(asset.localUri),
                                            label = asset.fileName.substringBeforeLast('.'),
                                            subtitle = formatReadableBytes(asset.fileSizeBytes),
                                            selected = selectedUri == asset.localUri,
                                            onClick = { onSelectUri(asset.localUri) },
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("upload_asset_${asset.id}"),
                                        )
                                    }
                                    if (pair.size == 1) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }

                null -> Unit
            }
        }
    }
}

@Composable
private fun FolderTileCard(
    title: String,
    subtitle: String,
    previewModels: List<Any>,
    isOpen: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AkhorTheme.colors
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = colors.surfaceElevated,
        border = BorderStroke(1.dp, colors.border),
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Symmetrical top media preview window
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(colors.softSurface.copy(alpha = 0.5f))
                    .border(1.dp, colors.border.copy(alpha = 0.7f), RoundedCornerShape(11.dp)),
                contentAlignment = Alignment.Center,
            ) {
                if (previewModels.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        previewModels.take(3).forEach { model ->
                            AsyncImage(
                                model = model,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(8.dp)),
                            )
                        }
                        if (previewModels.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Collections,
                            contentDescription = null,
                            tint = colors.primary.copy(alpha = 0.65f),
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = "No photos yet",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textSecondary,
                        )
                    }
                }
            }

            // Aligned footer with folder badge, label, and chevron
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(colors.softSurface),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (isOpen) Icons.Rounded.FolderOpen else Icons.Rounded.Folder,
                        contentDescription = null,
                        tint = colors.primary,
                        modifier = Modifier.size(17.dp),
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    tint = colors.textSecondary,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
private fun SelectableMediaCard(
    model: Any?,
    label: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AkhorTheme.colors
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = colors.surfaceElevated,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) colors.primary else colors.border,
        ),
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(84.dp),
            ) {
                AsyncImage(
                    model = model,
                    contentDescription = label,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                if (selected) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(6.dp)
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(colors.primary),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "Selected",
                            tint = colors.primaryForeground,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                }
            }
            Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
fun ImageCustomizerDialog(
    sourceUriOrRef: String,
    initialLabel: String = defaultUploadDateTimeLabel(),
    confirmButtonText: String = "Save to Upload Folder",
    mediaManager: LocalMediaManager,
    onDismiss: () -> Unit,
    onConfirmSave: (customizedBitmap: Bitmap, label: String) -> Unit,
) {
    val colors = AkhorTheme.colors
    var rawBitmap by remember(sourceUriOrRef) { mutableStateOf<Bitmap?>(null) }
    var loadFailed by remember(sourceUriOrRef) { mutableStateOf(false) }

    var rotation by remember(sourceUriOrRef) { mutableIntStateOf(0) }
    var flipH by remember(sourceUriOrRef) { mutableStateOf(false) }
    var cropPreset by remember(sourceUriOrRef) { mutableStateOf(ImageCropPreset.ORIGINAL) }
    var toneFilter by remember(sourceUriOrRef) { mutableStateOf(ImageToneFilter.NATURAL) }
    var brightness by remember(sourceUriOrRef) { mutableFloatStateOf(0f) }
    var contrast by remember(sourceUriOrRef) { mutableFloatStateOf(1f) }
    var label by remember(sourceUriOrRef) { mutableStateOf(initialLabel) }
    var isSaving by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(sourceUriOrRef) {
        loadFailed = false
        val decoded = mediaManager.decodeBitmapFromRef(sourceUriOrRef, maxDimensionPx = 1500)
        rawBitmap = decoded
        if (decoded == null) loadFailed = true
    }

    val spec = ImageCustomizationSpec(
        rotationDegrees = rotation,
        flipHorizontal = flipH,
        cropPreset = cropPreset,
        toneFilter = toneFilter,
        brightnessOffset = brightness,
        contrastScale = contrast,
    )

    val previewBitmap by produceState<Bitmap?>(initialValue = null, rawBitmap, spec) {
        val base = rawBitmap ?: return@produceState
        value = withContext(Dispatchers.Default) {
            ImageCustomizerUtils.renderCustomizedBitmap(base, spec, maxOutputDimension = 720)
        }
    }

    val chipColors = FilterChipDefaults.filterChipColors(
        selectedContainerColor = colors.primary,
        selectedLabelColor = colors.primaryForeground,
        containerColor = colors.surfaceElevated,
        labelColor = colors.textPrimary,
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = colors.surface,
            tonalElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Customize Image",
                        style = MaterialTheme.typography.headlineSmall,
                        color = colors.textPrimary,
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TextButton(
                            onClick = {
                                rotation = 0
                                flipH = false
                                cropPreset = ImageCropPreset.ORIGINAL
                                toneFilter = ImageToneFilter.NATURAL
                                brightness = 0f
                                contrast = 1f
                            },
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Reset")
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close")
                        }
                    }
                }

                // Live Preview Frame
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = colors.surfaceElevated,
                    border = BorderStroke(1.dp, colors.border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 180.dp, max = 240.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        val bmp = previewBitmap ?: rawBitmap
                        when {
                            loadFailed -> Text(
                                text = "Could not load selected image.",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary,
                            )
                            bmp == null -> CircularProgressIndicator(color = colors.primary)
                            else -> Image(
                                bitmap = bmp.asImageBitmap(),
                                contentDescription = "Customized image preview",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(8.dp)
                                    .clip(RoundedCornerShape(10.dp)),
                            )
                        }
                    }
                }

                // Transform Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(
                        onClick = { rotation = (rotation + 90) % 360 },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("customizer_rotate_button"),
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.RotateRight, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Rotate 90°")
                    }
                    OutlinedButton(
                        onClick = { flipH = !flipH },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (flipH) colors.softSurface else Color.Transparent,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("customizer_flip_button"),
                    ) {
                        Icon(Icons.Rounded.Flip, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (flipH) "Flipped" else "Flip")
                    }
                }

                // Aspect Crop
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Crop, contentDescription = null, tint = colors.primary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Crop Frame", style = MaterialTheme.typography.labelLarge, color = colors.textPrimary)
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(ImageCropPreset.entries) { preset ->
                            FilterChip(
                                selected = cropPreset == preset,
                                onClick = { cropPreset = preset },
                                label = { Text(preset.label) },
                                colors = chipColors,
                            )
                        }
                    }
                }

                // Tone / Filter Presets
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Filter Preset", style = MaterialTheme.typography.labelLarge, color = colors.textPrimary)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(ImageToneFilter.entries) { filter ->
                            FilterChip(
                                selected = toneFilter == filter,
                                onClick = { toneFilter = filter },
                                label = { Text(filter.label) },
                                colors = chipColors,
                            )
                        }
                    }
                }

                // Brightness & Contrast Sliders
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text("Brightness", style = MaterialTheme.typography.labelMedium, color = colors.textSecondary)
                        Text(
                            text = "${(brightness * 100).roundToInt()}%",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.textPrimary,
                        )
                    }
                    Slider(
                        value = brightness,
                        onValueChange = { brightness = it },
                        valueRange = -0.35f..0.35f,
                        colors = SliderDefaults.colors(
                            thumbColor = colors.primary,
                            activeTrackColor = colors.primary,
                        ),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text("Contrast", style = MaterialTheme.typography.labelMedium, color = colors.textSecondary)
                        Text(
                            text = "${(contrast * 100).roundToInt()}%",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.textPrimary,
                        )
                    }
                    Slider(
                        value = contrast,
                        onValueChange = { contrast = it },
                        valueRange = 0.65f..1.45f,
                        colors = SliderDefaults.colors(
                            thumbColor = colors.primary,
                            activeTrackColor = colors.primary,
                        ),
                    )
                }

                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it },
                    label = { Text("Image Label (Optional)") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                )

                Button(
                    enabled = rawBitmap != null && !isSaving,
                    onClick = {
                        val base = rawBitmap ?: return@Button
                        isSaving = true
                        scope.launch {
                            val finalBmp = withContext(Dispatchers.Default) {
                                ImageCustomizerUtils.renderCustomizedBitmap(base, spec, maxOutputDimension = 1400)
                            }
                            isSaving = false
                            onConfirmSave(finalBmp, label.ifBlank { "Custom Photo" })
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("customizer_save_button"),
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = colors.primaryForeground,
                            strokeWidth = 2.dp,
                        )
                    } else {
                        Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(confirmButtonText)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GalleryManagerSheet(
    uploadImages: List<ImageAsset>,
    mediaManager: LocalMediaManager,
    onSaveCustomizedNewImage: suspend (Bitmap, String) -> ImageAsset?,
    onUpdateCustomizedImage: suspend (String, Bitmap, String) -> ImageAsset?,
    onDeleteImage: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val colors = AkhorTheme.colors
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var customizeSourceUri by remember { mutableStateOf<String?>(null) }
    var editingAsset by remember { mutableStateOf<ImageAsset?>(null) }
    var pendingCameraFile by remember { mutableStateOf<File?>(null) }
    var cameraMessage by remember { mutableStateOf<String?>(null) }
    var deletingAsset by remember { mutableStateOf<ImageAsset?>(null) }

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            editingAsset = null
            customizeSourceUri = uri.toString()
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val file = pendingCameraFile
        if (success && file != null && file.exists()) {
            editingAsset = null
            customizeSourceUri = Uri.fromFile(file).toString()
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
            cameraMessage = "Camera permission is optional — you can pick images from your device anytime."
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Akhor Gallery",
                        style = MaterialTheme.typography.headlineSmall,
                        color = colors.textPrimary,
                    )
                    Text(
                        text = "Pre-load & customize photos in your Upload folder for chapters & covers.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary,
                    )
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = colors.softSurface,
                ) {
                    Text(
                        text = "${uploadImages.size} saved",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.primary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Button(
                    onClick = {
                        picker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("gallery_add_photo_button"),
                ) {
                    Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Load Photo")
                }

                OutlinedButton(
                    onClick = {
                        val hasPerm = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.CAMERA,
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
                        .testTag("gallery_camera_button"),
                ) {
                    Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Camera")
                }
            }

            cameraMessage?.let { msg ->
                Text(text = msg, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
            }

            HorizontalDivider(color = colors.border)

            if (uploadImages.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = colors.surfaceElevated,
                    border = BorderStroke(1.dp, colors.border),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Collections,
                            contentDescription = null,
                            tint = colors.primary,
                            modifier = Modifier.size(34.dp),
                        )
                        Text(
                            text = "No Pre-loaded Photos Yet",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary,
                        )
                        Text(
                            text = "Tap Load Photo or Camera above to crop, filter, and save images into your Upload folder. Available for both guest and signed-in accounts.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary,
                        )
                    }
                }
            } else {
                Text(
                    text = "Upload Folder",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.textSecondary,
                )
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    uploadImages.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            pair.forEach { asset ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = colors.surfaceElevated,
                                    border = BorderStroke(1.dp, colors.border),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Column {
                                        AsyncImage(
                                            model = LocalMediaManager.resolveCoilModel(asset.localUri),
                                            contentDescription = asset.fileName,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .aspectRatio(1.35f),
                                        )
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(start = 10.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = asset.fileName.substringBeforeLast('.'),
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = colors.textPrimary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                                Text(
                                                    text = formatReadableBytes(asset.fileSizeBytes),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = colors.textSecondary,
                                                )
                                            }
                                            IconButton(
                                                onClick = {
                                                    editingAsset = asset
                                                    customizeSourceUri = asset.localUri
                                                },
                                                modifier = Modifier.size(30.dp),
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Edit,
                                                    contentDescription = "Customize image",
                                                    tint = colors.primary,
                                                    modifier = Modifier.size(16.dp),
                                                )
                                            }
                                            IconButton(
                                                onClick = { deletingAsset = asset },
                                                modifier = Modifier.size(30.dp),
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.DeleteOutline,
                                                    contentDescription = "Delete image",
                                                    tint = MaterialTheme.colorScheme.error,
                                                    modifier = Modifier.size(16.dp),
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            if (pair.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }

    customizeSourceUri?.let { src ->
        val currentAsset = editingAsset
        ImageCustomizerDialog(
            sourceUriOrRef = src,
            initialLabel = currentAsset?.fileName?.substringBeforeLast('.') ?: defaultUploadDateTimeLabel(),
            mediaManager = mediaManager,
            onDismiss = {
                customizeSourceUri = null
                editingAsset = null
            },
            onConfirmSave = { bmp, label ->
                scope.launch {
                    if (currentAsset != null) {
                        onUpdateCustomizedImage(currentAsset.id, bmp, label)
                    } else {
                        onSaveCustomizedNewImage(bmp, label)
                    }
                    customizeSourceUri = null
                    editingAsset = null
                }
            },
        )
    }

    deletingAsset?.let { target ->
        AkhorDialog(
            title = "Remove from Upload Folder?",
            onDismissRequest = { deletingAsset = null },
            confirmText = "Remove",
            isDestructive = true,
            onConfirm = {
                onDeleteImage(target.id)
                deletingAsset = null
            },
        ) {
            Text(
                text = "\"${target.fileName}\" will be removed from your pre-loaded Gallery folder.",
                color = colors.textSecondary,
            )
        }
    }
}
