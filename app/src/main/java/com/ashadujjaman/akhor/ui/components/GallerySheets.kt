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
import androidx.compose.foundation.Canvas as ComposeCanvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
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
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Collections
import androidx.compose.material.icons.rounded.Crop
import androidx.compose.material.icons.rounded.Crop169
import androidx.compose.material.icons.rounded.Crop32
import androidx.compose.material.icons.rounded.CropFree
import androidx.compose.material.icons.rounded.CropOriginal
import androidx.compose.material.icons.rounded.CropPortrait
import androidx.compose.material.icons.rounded.CropSquare
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Flip
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material.icons.rounded.ZoomOut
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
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
    CUSTOM("Custom", null),
    ORIGINAL("Original", null),
    LANDSCAPE_16_9("16:9", 16f / 9f),
    WIDE_3_2("3:2", 3f / 2f),
    SQUARE_1_1("1:1", 1f),
    PORTRAIT_2_3("2:3", 2f / 3f),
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
    val flipVertical: Boolean = false,
    val cropPreset: ImageCropPreset = ImageCropPreset.ORIGINAL,
    val cropZoom: Float = 1f, // 1.0f .. 4.0f
    val cropPanX: Float = 0f, // -1.0f .. +1.0f (legacy fallback)
    val cropPanY: Float = 0f, // -1.0f .. +1.0f (legacy fallback)
    val cropLeft: Float = 0f, // 0f .. 1f normalized crop rect on rotated/flipped image
    val cropTop: Float = 0f,
    val cropRight: Float = 1f,
    val cropBottom: Float = 1f,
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
            if (spec.flipHorizontal || spec.flipVertical) {
                postScale(
                    if (spec.flipHorizontal) -1f else 1f,
                    if (spec.flipVertical) -1f else 1f,
                    source.width / 2f,
                    source.height / 2f,
                )
            }
            if (normRotation != 0) {
                postRotate(normRotation.toFloat())
            }
        }

        val transformed = if (normRotation != 0 || spec.flipHorizontal || spec.flipVertical) {
            Bitmap.createBitmap(source, 0, 0, source.width, source.height, matrix, true)
        } else {
            source
        }

        val w = transformed.width
        val h = transformed.height
        val cl = spec.cropLeft.coerceIn(0f, 0.98f)
        val ct = spec.cropTop.coerceIn(0f, 0.98f)
        val cr = spec.cropRight.coerceIn(cl + 0.02f, 1f)
        val cb = spec.cropBottom.coerceIn(ct + 0.02f, 1f)
        val hasExplicitRect = cl > 0.001f || ct > 0.001f || cr < 0.999f || cb < 0.999f

        val cropped = if (hasExplicitRect) {
            val startX = (cl * w).roundToInt().coerceIn(0, (w - 1).coerceAtLeast(0))
            val startY = (ct * h).roundToInt().coerceIn(0, (h - 1).coerceAtLeast(0))
            val cropW = ((cr - cl) * w).roundToInt().coerceIn(1, (w - startX).coerceAtLeast(1))
            val cropH = ((cb - ct) * h).roundToInt().coerceIn(1, (h - startY).coerceAtLeast(1))
            Bitmap.createBitmap(transformed, startX, startY, cropW, cropH)
        } else {
            val zoom = spec.cropZoom.coerceIn(1f, 4f)
            val panX = spec.cropPanX.coerceIn(-1f, 1f)
            val panY = spec.cropPanY.coerceIn(-1f, 1f)
            val targetRatio = spec.cropPreset.aspectRatio

            if (targetRatio != null || zoom > 1.001f) {
                val currentRatio = w.toFloat() / h.coerceAtLeast(1).toFloat()
                val effectiveRatio = targetRatio ?: currentRatio
                val (baseW, baseH) = if (currentRatio > effectiveRatio) {
                    (h * effectiveRatio).coerceIn(1f, w.toFloat()) to h.toFloat()
                } else {
                    w.toFloat() to (w / effectiveRatio).coerceIn(1f, h.toFloat())
                }
                val cropW = (baseW / zoom).roundToInt().coerceIn(1, w)
                val cropH = (baseH / zoom).roundToInt().coerceIn(1, h)
                val maxShiftX = ((w - cropW) / 2f).coerceAtLeast(0f)
                val maxShiftY = ((h - cropH) / 2f).coerceAtLeast(0f)
                val centerX = (w / 2f) - (panX * maxShiftX)
                val centerY = (h / 2f) - (panY * maxShiftY)
                val startX = (centerX - cropW / 2f).roundToInt().coerceIn(0, (w - cropW).coerceAtLeast(0))
                val startY = (centerY - cropH / 2f).roundToInt().coerceIn(0, (h - cropH).coerceAtLeast(0))
                Bitmap.createBitmap(transformed, startX, startY, cropW, cropH)
            } else {
                transformed
            }
        }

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

private enum class CropDragMode {
    NONE,
    MOVE,
    TOP_LEFT,
    TOP_RIGHT,
    BOTTOM_LEFT,
    BOTTOM_RIGHT,
    LEFT,
    RIGHT,
    TOP,
    BOTTOM,
}

private fun ImageCropPreset.iconVector(): ImageVector = when (this) {
    ImageCropPreset.CUSTOM -> Icons.Rounded.CropFree
    ImageCropPreset.ORIGINAL -> Icons.Rounded.CropOriginal
    ImageCropPreset.LANDSCAPE_16_9 -> Icons.Rounded.Crop169
    ImageCropPreset.WIDE_3_2 -> Icons.Rounded.Crop32
    ImageCropPreset.SQUARE_1_1 -> Icons.Rounded.CropSquare
    ImageCropPreset.PORTRAIT_2_3 -> Icons.Rounded.CropPortrait
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SlimStudioSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    modifier: Modifier = Modifier,
) {
    val colors = AkhorTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val fraction = ((value - valueRange.start) / (valueRange.endInclusive - valueRange.start).coerceAtLeast(0.0001f))
        .coerceIn(0f, 1f)

    Slider(
        value = value,
        onValueChange = onValueChange,
        valueRange = valueRange,
        interactionSource = interactionSource,
        modifier = modifier.height(26.dp),
        thumb = {
            Box(
                modifier = Modifier
                    .size(14.dp)
                    .clip(CircleShape)
                    .background(colors.primary)
                    .border(2.dp, Color.White, CircleShape),
            )
        },
        track = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(colors.border),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction)
                        .height(4.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(colors.primary),
                )
            }
        },
    )
}

@Composable
fun ImageCustomizerDialog(
    sourceUriOrRef: String,
    initialLabel: String = defaultUploadDateTimeLabel(),
    confirmButtonText: String = "Save Image",
    mediaManager: LocalMediaManager,
    onDismiss: () -> Unit,
    onConfirmSave: (customizedBitmap: Bitmap, label: String) -> Unit,
) {
    val colors = AkhorTheme.colors
    var rawBitmap by remember(sourceUriOrRef) { mutableStateOf<Bitmap?>(null) }
    var loadFailed by remember(sourceUriOrRef) { mutableStateOf(false) }

    var rotation by remember(sourceUriOrRef) { mutableIntStateOf(0) }
    var flipH by remember(sourceUriOrRef) { mutableStateOf(false) }
    var flipV by remember(sourceUriOrRef) { mutableStateOf(false) }
    var cropPreset by remember(sourceUriOrRef) { mutableStateOf(ImageCropPreset.ORIGINAL) }
    var cropZoom by remember(sourceUriOrRef) { mutableFloatStateOf(1f) }
    var cropLeft by remember(sourceUriOrRef) { mutableFloatStateOf(0f) }
    var cropTop by remember(sourceUriOrRef) { mutableFloatStateOf(0f) }
    var cropRight by remember(sourceUriOrRef) { mutableFloatStateOf(1f) }
    var cropBottom by remember(sourceUriOrRef) { mutableFloatStateOf(1f) }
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
        flipVertical = flipV,
        cropPreset = cropPreset,
        cropZoom = cropZoom,
        cropLeft = cropLeft,
        cropTop = cropTop,
        cropRight = cropRight,
        cropBottom = cropBottom,
        toneFilter = toneFilter,
        brightnessOffset = brightness,
        contrastScale = contrast,
    )

    val previewBaseSpec = ImageCustomizationSpec(
        rotationDegrees = rotation,
        flipHorizontal = flipH,
        flipVertical = flipV,
        cropPreset = ImageCropPreset.ORIGINAL,
        cropZoom = 1f,
        cropLeft = 0f,
        cropTop = 0f,
        cropRight = 1f,
        cropBottom = 1f,
        toneFilter = toneFilter,
        brightnessOffset = brightness,
        contrastScale = contrast,
    )

    val previewBitmap by produceState<Bitmap?>(initialValue = null, rawBitmap, previewBaseSpec) {
        val base = rawBitmap ?: return@produceState
        value = withContext(Dispatchers.Default) {
            ImageCustomizerUtils.renderCustomizedBitmap(base, previewBaseSpec, maxOutputDimension = 900)
        }
    }

    // Helper: compute centered normalized crop rect for a given preset & zoom on current bitmap aspect
    fun applyPresetAndZoom(preset: ImageCropPreset, zoom: Float, bmp: Bitmap?) {
        val imgRatio = if (bmp != null && bmp.height > 0) bmp.width.toFloat() / bmp.height.toFloat() else 1f
        val z = zoom.coerceIn(1f, 4f)
        val cx = ((cropLeft + cropRight) / 2f).coerceIn(0.05f, 0.95f)
        val cy = ((cropTop + cropBottom) / 2f).coerceIn(0.05f, 0.95f)

        val (baseW, baseH) = if (preset.aspectRatio != null) {
            val targetRatio = preset.aspectRatio
            if (imgRatio > targetRatio) {
                ((targetRatio / imgRatio).coerceIn(0.12f, 1f)) to 1f
            } else {
                1f to ((imgRatio / targetRatio).coerceIn(0.12f, 1f))
            }
        } else {
            1f to 1f
        }

        val w = (baseW / z).coerceIn(0.12f, 1f)
        val h = (baseH / z).coerceIn(0.12f, 1f)
        val l = (cx - w / 2f).coerceIn(0f, 1f - w)
        val t = (cy - h / 2f).coerceIn(0f, 1f - h)
        cropLeft = l
        cropTop = t
        cropRight = l + w
        cropBottom = t + h
        cropZoom = z
    }

    val chipColors = FilterChipDefaults.filterChipColors(
        selectedContainerColor = colors.primary,
        selectedLabelColor = colors.primaryForeground,
        containerColor = colors.surfaceElevated,
        labelColor = colors.textPrimary,
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = colors.surface,
            tonalElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .padding(start = 14.dp, end = 14.dp, top = 20.dp, bottom = 52.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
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
                                flipV = false
                                cropPreset = ImageCropPreset.ORIGINAL
                                cropZoom = 1f
                                cropLeft = 0f
                                cropTop = 0f
                                cropRight = 1f
                                cropBottom = 1f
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

                // Full-Image Interactive Crop Stage (Always shows full image + dimmed scrim outside crop box)
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xFF141915),
                    border = BorderStroke(1.dp, colors.border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(264.dp),
                ) {
                    val bmp = previewBitmap ?: rawBitmap
                    when {
                        loadFailed -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(
                                text = "Could not load selected image.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.75f),
                            )
                        }
                        bmp == null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = colors.primary)
                        }
                        else -> {
                            val density = LocalDensity.current
                            BoxWithConstraints(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(14.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                val maxW = with(density) { maxWidth.toPx() }.coerceAtLeast(1f)
                                val maxH = with(density) { maxHeight.toPx() }.coerceAtLeast(1f)
                                val imgRatio = bmp.width.toFloat() / bmp.height.coerceAtLeast(1).toFloat()

                                // Fit ENTIRE image cleanly inside the dark stage so nothing is hidden!
                                val (imgWPx, imgHPx) = if (maxW / maxH > imgRatio) {
                                    (maxH * imgRatio) to maxH
                                } else {
                                    maxW to (maxW / imgRatio)
                                }
                                val imgWDp = with(density) { imgWPx.toDp() }
                                val imgHDp = with(density) { imgHPx.toDp() }
                                val handleSlopPx = with(density) { 26.dp.toPx() }
                                val minBoxNorm = 0.14f

                                var activeDrag by remember { mutableStateOf(CropDragMode.NONE) }

                                Box(
                                    modifier = Modifier
                                        .size(width = imgWDp, height = imgHDp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .pointerInput(cropPreset, imgWPx, imgHPx) {
                                            detectDragGestures(
                                                onDragStart = { start ->
                                                    val lPx = cropLeft * imgWPx
                                                    val tPx = cropTop * imgHPx
                                                    val rPx = cropRight * imgWPx
                                                    val bPx = cropBottom * imgHPx

                                                    val nearL = kotlin.math.abs(start.x - lPx) <= handleSlopPx
                                                    val nearR = kotlin.math.abs(start.x - rPx) <= handleSlopPx
                                                    val nearT = kotlin.math.abs(start.y - tPx) <= handleSlopPx
                                                    val nearB = kotlin.math.abs(start.y - bPx) <= handleSlopPx

                                                    activeDrag = when {
                                                        nearL && nearT -> CropDragMode.TOP_LEFT
                                                        nearR && nearT -> CropDragMode.TOP_RIGHT
                                                        nearL && nearB -> CropDragMode.BOTTOM_LEFT
                                                        nearR && nearB -> CropDragMode.BOTTOM_RIGHT
                                                        nearL && start.y in tPx..bPx -> CropDragMode.LEFT
                                                        nearR && start.y in tPx..bPx -> CropDragMode.RIGHT
                                                        nearT && start.x in lPx..rPx -> CropDragMode.TOP
                                                        nearB && start.x in lPx..rPx -> CropDragMode.BOTTOM
                                                        start.x in lPx..rPx && start.y in tPx..bPx -> CropDragMode.MOVE
                                                        else -> CropDragMode.MOVE
                                                    }
                                                },
                                                onDragEnd = { activeDrag = CropDragMode.NONE },
                                                onDragCancel = { activeDrag = CropDragMode.NONE },
                                                onDrag = { change, dragAmount ->
                                                    change.consume()
                                                    val dx = dragAmount.x / imgWPx
                                                    val dy = dragAmount.y / imgHPx
                                                    val lockedRatio = cropPreset.aspectRatio

                                                    // If user grabs an edge/corner on Original, switch smoothly to Custom free-size!
                                                    if (cropPreset == ImageCropPreset.ORIGINAL && activeDrag != CropDragMode.MOVE) {
                                                        cropPreset = ImageCropPreset.CUSTOM
                                                    }

                                                    when (activeDrag) {
                                                        CropDragMode.MOVE -> {
                                                            val w = cropRight - cropLeft
                                                            val h = cropBottom - cropTop
                                                            val newL = (cropLeft + dx).coerceIn(0f, 1f - w)
                                                            val newT = (cropTop + dy).coerceIn(0f, 1f - h)
                                                            cropLeft = newL
                                                            cropTop = newT
                                                            cropRight = newL + w
                                                            cropBottom = newT + h
                                                        }
                                                        CropDragMode.LEFT -> {
                                                            if (lockedRatio == null) {
                                                                cropLeft = (cropLeft + dx).coerceIn(0f, cropRight - minBoxNorm)
                                                            }
                                                        }
                                                        CropDragMode.RIGHT -> {
                                                            if (lockedRatio == null) {
                                                                cropRight = (cropRight + dx).coerceIn(cropLeft + minBoxNorm, 1f)
                                                            }
                                                        }
                                                        CropDragMode.TOP -> {
                                                            if (lockedRatio == null) {
                                                                cropTop = (cropTop + dy).coerceIn(0f, cropBottom - minBoxNorm)
                                                            }
                                                        }
                                                        CropDragMode.BOTTOM -> {
                                                            if (lockedRatio == null) {
                                                                cropBottom = (cropBottom + dy).coerceIn(cropTop + minBoxNorm, 1f)
                                                            }
                                                        }
                                                        CropDragMode.TOP_LEFT,
                                                        CropDragMode.TOP_RIGHT,
                                                        CropDragMode.BOTTOM_LEFT,
                                                        CropDragMode.BOTTOM_RIGHT -> {
                                                            if (lockedRatio == null) {
                                                                if (activeDrag == CropDragMode.TOP_LEFT || activeDrag == CropDragMode.BOTTOM_LEFT) {
                                                                    cropLeft = (cropLeft + dx).coerceIn(0f, cropRight - minBoxNorm)
                                                                } else {
                                                                    cropRight = (cropRight + dx).coerceIn(cropLeft + minBoxNorm, 1f)
                                                                }
                                                                if (activeDrag == CropDragMode.TOP_LEFT || activeDrag == CropDragMode.TOP_RIGHT) {
                                                                    cropTop = (cropTop + dy).coerceIn(0f, cropBottom - minBoxNorm)
                                                                } else {
                                                                    cropBottom = (cropBottom + dy).coerceIn(cropTop + minBoxNorm, 1f)
                                                                }
                                                            } else {
                                                                // Aspect-locked corner resize
                                                                val anchorRight = activeDrag == CropDragMode.TOP_LEFT || activeDrag == CropDragMode.BOTTOM_LEFT
                                                                val anchorBottom = activeDrag == CropDragMode.TOP_LEFT || activeDrag == CropDragMode.TOP_RIGHT
                                                                val anchorX = if (anchorRight) cropRight else cropLeft
                                                                val anchorY = if (anchorBottom) cropBottom else cropTop

                                                                val rawW = if (anchorRight) (anchorX - (cropLeft + dx)) else ((cropRight + dx) - anchorX)
                                                                val maxAvailW = if (anchorRight) anchorX else (1f - anchorX)
                                                                val maxAvailH = if (anchorBottom) anchorY else (1f - anchorY)
                                                                val normRatio = lockedRatio / imgRatio
                                                                val maxWForH = maxAvailH * normRatio
                                                                val newW = rawW.coerceIn(minBoxNorm, minOf(maxAvailW, maxWForH).coerceAtLeast(minBoxNorm))
                                                                val newH = (newW / normRatio).coerceIn(minBoxNorm, maxAvailH.coerceAtLeast(minBoxNorm))

                                                                if (anchorRight) {
                                                                    cropLeft = (anchorX - newW).coerceIn(0f, anchorX - 0.05f)
                                                                    cropRight = anchorX
                                                                } else {
                                                                    cropLeft = anchorX
                                                                    cropRight = (anchorX + newW).coerceIn(anchorX + 0.05f, 1f)
                                                                }
                                                                if (anchorBottom) {
                                                                    cropTop = (anchorY - newH).coerceIn(0f, anchorY - 0.05f)
                                                                    cropBottom = anchorY
                                                                } else {
                                                                    cropTop = anchorY
                                                                    cropBottom = (anchorY + newH).coerceIn(anchorY + 0.05f, 1f)
                                                                }
                                                            }
                                                        }
                                                        CropDragMode.NONE -> Unit
                                                    }

                                                    // Keep zoom indicator in sync with crop box width
                                                    val ratioW = (cropRight - cropLeft).coerceAtLeast(0.12f)
                                                    val ratioH = (cropBottom - cropTop).coerceAtLeast(0.12f)
                                                    cropZoom = (1f / maxOf(ratioW, ratioH)).coerceIn(1f, 4f)
                                                },
                                            )
                                        },
                                ) {
                                    // Full visible photo underneath
                                    Image(
                                        bitmap = bmp.asImageBitmap(),
                                        contentDescription = "Customized image preview",
                                        contentScale = ContentScale.FillBounds,
                                        modifier = Modifier.fillMaxSize(),
                                    )

                                    // Scrim outside crop box + Rule-of-Thirds grid + Corner & Edge Handles
                                    ComposeCanvas(modifier = Modifier.fillMaxSize()) {
                                        val w = size.width
                                        val h = size.height
                                        val l = cropLeft * w
                                        val t = cropTop * h
                                        val r = cropRight * w
                                        val b = cropBottom * h
                                        val cw = (r - l).coerceAtLeast(1f)
                                        val ch = (b - t).coerceAtLeast(1f)

                                        val scrim = Color.Black.copy(alpha = 0.60f)
                                        // Top scrim
                                        if (t > 0f) drawRect(scrim, Offset(0f, 0f), Size(w, t))
                                        // Bottom scrim
                                        if (b < h) drawRect(scrim, Offset(0f, b), Size(w, h - b))
                                        // Left scrim
                                        if (l > 0f) drawRect(scrim, Offset(0f, t), Size(l, ch))
                                        // Right scrim
                                        if (r < w) drawRect(scrim, Offset(r, t), Size(w - r, ch))

                                        // Rule-of-Thirds grid inside crop rect
                                        val gridColor = Color.White.copy(alpha = 0.30f)
                                        val strokeGrid = 1.dp.toPx()
                                        drawLine(gridColor, Offset(l + cw / 3f, t), Offset(l + cw / 3f, b), strokeGrid)
                                        drawLine(gridColor, Offset(l + cw * 2f / 3f, t), Offset(l + cw * 2f / 3f, b), strokeGrid)
                                        drawLine(gridColor, Offset(l, t + ch / 3f), Offset(r, t + ch / 3f), strokeGrid)
                                        drawLine(gridColor, Offset(l, t + ch * 2f / 3f), Offset(r, t + ch * 2f / 3f), strokeGrid)

                                        // Crop border
                                        drawRect(
                                            color = Color.White.copy(alpha = 0.85f),
                                            topLeft = Offset(l, t),
                                            size = Size(cw, ch),
                                            style = Stroke(width = 1.3.dp.toPx()),
                                        )

                                        // Bold Corner L-Brackets
                                        val bl = 16.dp.toPx().coerceAtMost(minOf(cw, ch) * 0.28f)
                                        val bs = 3.2.dp.toPx()
                                        val bc = Color.White
                                        // TL
                                        drawLine(bc, Offset(l, t), Offset(l + bl, t), bs, StrokeCap.Round)
                                        drawLine(bc, Offset(l, t), Offset(l, t + bl), bs, StrokeCap.Round)
                                        // TR
                                        drawLine(bc, Offset(r, t), Offset(r - bl, t), bs, StrokeCap.Round)
                                        drawLine(bc, Offset(r, t), Offset(r, t + bl), bs, StrokeCap.Round)
                                        // BL
                                        drawLine(bc, Offset(l, b), Offset(l + bl, b), bs, StrokeCap.Round)
                                        drawLine(bc, Offset(l, b), Offset(l, b - bl), bs, StrokeCap.Round)
                                        // BR
                                        drawLine(bc, Offset(r, b), Offset(r - bl, b), bs, StrokeCap.Round)
                                        drawLine(bc, Offset(r, b), Offset(r, b - bl), bs, StrokeCap.Round)

                                        // Mid-edge drag bars when Custom / free-size is active
                                        if (cropPreset == ImageCropPreset.CUSTOM || cropPreset == ImageCropPreset.ORIGINAL) {
                                            val edgeLen = 14.dp.toPx().coerceAtMost(minOf(cw, ch) * 0.22f)
                                            val cx = (l + r) / 2f
                                            val cy = (t + b) / 2f
                                            drawLine(bc, Offset(cx - edgeLen / 2f, t), Offset(cx + edgeLen / 2f, t), bs, StrokeCap.Round)
                                            drawLine(bc, Offset(cx - edgeLen / 2f, b), Offset(cx + edgeLen / 2f, b), bs, StrokeCap.Round)
                                            drawLine(bc, Offset(l, cy - edgeLen / 2f), Offset(l, cy + edgeLen / 2f), bs, StrokeCap.Round)
                                            drawLine(bc, Offset(r, cy - edgeLen / 2f), Offset(r, cy + edgeLen / 2f), bs, StrokeCap.Round)
                                        }
                                    }
                                }

                                // Live Zoom Indicator Pill (top-right)
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = Color.Black.copy(alpha = 0.62f),
                                    modifier = Modifier.align(Alignment.TopEnd),
                                ) {
                                    Text(
                                        text = String.format(Locale.US, "%.1f×", cropZoom),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    )
                                }
                            }
                        }
                    }
                }

                // Slim Manual Zoom In / Out Bar (uses same SlimStudioSlider as Brightness & Contrast)
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = colors.surfaceElevated,
                    border = BorderStroke(1.dp, colors.border),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(
                            enabled = cropZoom > 1.01f,
                            onClick = { applyPresetAndZoom(cropPreset, (cropZoom - 0.25f).coerceAtLeast(1f), previewBitmap ?: rawBitmap) },
                            modifier = Modifier
                                .size(34.dp)
                                .testTag("customizer_zoom_out_button"),
                        ) {
                            Icon(
                                Icons.Rounded.ZoomOut,
                                contentDescription = "Zoom out",
                                tint = if (cropZoom > 1.01f) colors.primary else colors.textSecondary.copy(alpha = 0.45f),
                                modifier = Modifier.size(18.dp),
                            )
                        }

                        SlimStudioSlider(
                            value = cropZoom,
                            onValueChange = { next -> applyPresetAndZoom(cropPreset, next, previewBitmap ?: rawBitmap) },
                            valueRange = 1f..4f,
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 4.dp)
                                .testTag("customizer_zoom_slider"),
                        )

                        IconButton(
                            enabled = cropZoom < 3.99f,
                            onClick = { applyPresetAndZoom(cropPreset, (cropZoom + 0.25f).coerceAtMost(4f), previewBitmap ?: rawBitmap) },
                            modifier = Modifier
                                .size(34.dp)
                                .testTag("customizer_zoom_in_button"),
                        ) {
                            Icon(
                                Icons.Rounded.ZoomIn,
                                contentDescription = "Zoom in",
                                tint = if (cropZoom < 3.99f) colors.primary else colors.textSecondary.copy(alpha = 0.45f),
                                modifier = Modifier.size(18.dp),
                            )
                        }

                        if (cropZoom > 1.01f || cropLeft > 0.005f || cropTop > 0.005f || cropRight < 0.995f || cropBottom < 0.995f) {
                            IconButton(
                                onClick = {
                                    cropZoom = 1f
                                    cropLeft = 0f
                                    cropTop = 0f
                                    cropRight = 1f
                                    cropBottom = 1f
                                    if (cropPreset == ImageCropPreset.CUSTOM) {
                                        cropPreset = ImageCropPreset.ORIGINAL
                                    }
                                },
                                modifier = Modifier
                                    .size(34.dp)
                                    .testTag("customizer_center_button"),
                            ) {
                                Icon(
                                    Icons.Rounded.CenterFocusStrong,
                                    contentDescription = "Reset crop frame",
                                    tint = colors.primary,
                                    modifier = Modifier.size(17.dp),
                                )
                            }
                        }
                    }
                }

                // Row 1: Transform Controls (Rotate + Horizontal Flip + Vertical Flip)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    // Rotate 90° — always shows Rotate icon + live degree when rotated
                    OutlinedButton(
                        onClick = {
                            rotation = (rotation + 90) % 360
                            cropLeft = 0f
                            cropTop = 0f
                            cropRight = 1f
                            cropBottom = 1f
                            cropZoom = 1f
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (rotation != 0) colors.softSurface else Color.Transparent,
                            contentColor = if (rotation != 0) colors.primary else colors.textPrimary,
                        ),
                        border = BorderStroke(1.dp, if (rotation != 0) colors.primary else colors.border),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                            .testTag("customizer_rotate_button"),
                    ) {
                        Icon(
                            Icons.AutoMirrored.Rounded.RotateRight,
                            contentDescription = "Rotate 90°",
                            modifier = Modifier.size(20.dp),
                        )
                        if (rotation != 0) {
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "${rotation}°",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }

                    // Horizontal Flip — icon only
                    OutlinedButton(
                        onClick = {
                            flipH = !flipH
                            val oldL = cropLeft
                            val oldR = cropRight
                            cropLeft = (1f - oldR).coerceIn(0f, 1f)
                            cropRight = (1f - oldL).coerceIn(0f, 1f)
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (flipH) colors.softSurface else Color.Transparent,
                            contentColor = if (flipH) colors.primary else colors.textPrimary,
                        ),
                        border = BorderStroke(1.dp, if (flipH) colors.primary else colors.border),
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                            .testTag("customizer_flip_button"),
                    ) {
                        Icon(
                            Icons.Rounded.Flip,
                            contentDescription = "Horizontal flip",
                            modifier = Modifier.size(20.dp),
                        )
                    }

                    // Vertical Flip — icon only (Flip rotated 90°)
                    OutlinedButton(
                        onClick = {
                            flipV = !flipV
                            val oldT = cropTop
                            val oldB = cropBottom
                            cropTop = (1f - oldB).coerceIn(0f, 1f)
                            cropBottom = (1f - oldT).coerceIn(0f, 1f)
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (flipV) colors.softSurface else Color.Transparent,
                            contentColor = if (flipV) colors.primary else colors.textPrimary,
                        ),
                        border = BorderStroke(1.dp, if (flipV) colors.primary else colors.border),
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                            .testTag("customizer_flip_vertical_button"),
                    ) {
                        Icon(
                            Icons.Rounded.Flip,
                            contentDescription = "Vertical flip",
                            modifier = Modifier
                                .size(20.dp)
                                .graphicsLayer(rotationZ = 90f),
                        )
                    }
                }

                // Row 2: Crop Frame (Separate section below — clean icon-only buttons)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Crop, contentDescription = null, tint = colors.primary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Crop Frame", style = MaterialTheme.typography.labelLarge, color = colors.textPrimary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = cropPreset.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textSecondary,
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ImageCropPreset.entries.forEach { preset ->
                            val isSelected = cropPreset == preset
                            Surface(
                                onClick = {
                                    cropPreset = preset
                                    if (preset == ImageCropPreset.ORIGINAL) {
                                        cropZoom = 1f
                                        cropLeft = 0f
                                        cropTop = 0f
                                        cropRight = 1f
                                        cropBottom = 1f
                                    } else if (preset == ImageCropPreset.CUSTOM) {
                                        if (cropLeft <= 0.01f && cropTop <= 0.01f && cropRight >= 0.99f && cropBottom >= 0.99f) {
                                            cropLeft = 0.08f
                                            cropTop = 0.08f
                                            cropRight = 0.92f
                                            cropBottom = 0.92f
                                            cropZoom = 1f
                                        }
                                    } else {
                                        applyPresetAndZoom(preset, 1f, previewBitmap ?: rawBitmap)
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) colors.primary else colors.surfaceElevated,
                                border = BorderStroke(1.dp, if (isSelected) colors.primary else colors.border),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(40.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        preset.iconVector(),
                                        contentDescription = preset.label,
                                        tint = if (isSelected) colors.primaryForeground else colors.textPrimary,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                        }
                    }
                }

                // Tone / Filter Presets
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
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

                // Slim Brightness & Contrast Sliders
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
                    SlimStudioSlider(
                        value = brightness,
                        onValueChange = { brightness = it },
                        valueRange = -0.35f..0.35f,
                        modifier = Modifier.fillMaxWidth(),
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
                    SlimStudioSlider(
                        value = contrast,
                        onValueChange = { contrast = it },
                        valueRange = 0.65f..1.45f,
                        modifier = Modifier.fillMaxWidth(),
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

                // Scrollable Bottom Action Row: Cancel (left) + Save (right)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedButton(
                        enabled = !isSaving,
                        onClick = onDismiss,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, colors.border),
                        modifier = Modifier
                            .weight(0.36f)
                            .height(48.dp)
                            .testTag("customizer_cancel_button"),
                    ) {
                        Text("Cancel", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }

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
                            .weight(0.64f)
                            .height(48.dp)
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
                            Text(confirmButtonText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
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
