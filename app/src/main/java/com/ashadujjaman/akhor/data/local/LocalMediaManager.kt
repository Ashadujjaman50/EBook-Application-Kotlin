package com.ashadujjaman.akhor.data.local

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.core.content.FileProvider
import com.ashadujjaman.akhor.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID

/**
 * Manages app-private media storage for cover art and inline story images.
 * Uses local file URIs today and cleanly supports future cloud upload syncing.
 */
class LocalMediaManager(private val context: Context) {

    private val mediaDir: File
        get() = File(context.filesDir, "folio_media").apply { if (!exists()) mkdirs() }

    private val cameraCacheDir: File
        get() = File(context.cacheDir, "camera").apply { if (!exists()) mkdirs() }

    /**
     * Copies a picked gallery URI (zero-permission Photo Picker) into app-private storage
     * so inline story images and book covers remain permanently accessible across restarts.
     */
    suspend fun copyUriToPrivateStorage(sourceUri: Uri): ImportedMediaFile? = withContext(Dispatchers.IO) {
        try {
            val mimeType = context.contentResolver.getType(sourceUri) ?: "image/jpeg"
            val ext = when {
                mimeType.contains("png", ignoreCase = true) -> "png"
                mimeType.contains("webp", ignoreCase = true) -> "webp"
                else -> "jpg"
            }
            val fileName = "img_${UUID.randomUUID().toString().take(8)}.$ext"
            val destFile = File(mediaDir, fileName)
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                FileOutputStream(destFile).use { output ->
                    input.copyTo(output)
                }
            } ?: return@withContext null

            ImportedMediaFile(
                uriString = Uri.fromFile(destFile).toString(),
                fileName = fileName,
                mimeType = mimeType,
                fileSizeBytes = destFile.length(),
            )
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Creates a FileProvider URI for capturing a new photo with the device camera.
     */
    fun createCameraCaptureFileAndUri(): Pair<File, Uri> {
        val fileName = "cam_${System.currentTimeMillis()}.jpg"
        val file = File(cameraCacheDir, fileName)
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        return file to uri
    }

    suspend fun promoteCameraFileToPrivateStorage(tempFile: File): ImportedMediaFile? = withContext(Dispatchers.IO) {
        try {
            if (!tempFile.exists() || tempFile.length() == 0L) return@withContext null
            val fileName = "img_${UUID.randomUUID().toString().take(8)}.jpg"
            val destFile = File(mediaDir, fileName)
            tempFile.copyTo(destFile, overwrite = true)
            tempFile.delete()
            ImportedMediaFile(
                uriString = Uri.fromFile(destFile).toString(),
                fileName = fileName,
                mimeType = "image/jpeg",
                fileSizeBytes = destFile.length(),
            )
        } catch (_: Exception) {
            null
        }
    }

    suspend fun calculateMediaDirectoryBytes(): Long = withContext(Dispatchers.IO) {
        mediaDir.listFiles()?.sumOf { it.length() } ?: 0L
    }

    suspend fun calculateDatabaseBytes(): Long = withContext(Dispatchers.IO) {
        val dbFile = context.getDatabasePath(FolioDatabase.DB_NAME)
        val walFile = File("${dbFile.path}-wal")
        val shmFile = File("${dbFile.path}-shm")
        (if (dbFile.exists()) dbFile.length() else 0L) +
            (if (walFile.exists()) walFile.length() else 0L) +
            (if (shmFile.exists()) shmFile.length() else 0L)
    }

    suspend fun saveBitmapToPrivateStorage(
        bitmap: Bitmap,
        fileNamePrefix: String = "gal_",
        displayName: String? = null,
    ): ImportedMediaFile? = withContext(Dispatchers.IO) {
        try {
            val safeLabel = displayName
                ?.trim()
                ?.takeIf { it.isNotBlank() }
                ?.replace(Regex("[^A-Za-z0-9._-]"), "_")
                ?.take(36)
            val maxDim = 1600
            val scaledBitmap = if (bitmap.width > maxDim || bitmap.height > maxDim) {
                val scale = maxDim.toFloat() / maxOf(bitmap.width, bitmap.height).toFloat()
                val targetW = (bitmap.width * scale).toInt().coerceAtLeast(1)
                val targetH = (bitmap.height * scale).toInt().coerceAtLeast(1)
                Bitmap.createScaledBitmap(bitmap, targetW, targetH, true)
            } else {
                bitmap
            }
            val fileName = "${fileNamePrefix}${UUID.randomUUID().toString().take(8)}.jpg"
            val destFile = File(mediaDir, fileName)
            try {
                FileOutputStream(destFile).use { out ->
                    scaledBitmap.compress(Bitmap.CompressFormat.JPEG, 82, out)
                }
            } finally {
                if (scaledBitmap !== bitmap) {
                    scaledBitmap.recycle()
                }
            }
            ImportedMediaFile(
                uriString = Uri.fromFile(destFile).toString(),
                fileName = safeLabel ?: fileName,
                mimeType = "image/jpeg",
                fileSizeBytes = destFile.length(),
            )
        } catch (_: Exception) {
            null
        }
    }

    suspend fun decodeBitmapFromRef(uriOrRef: String, maxDimensionPx: Int = 1600): Bitmap? =
        withContext(Dispatchers.IO) {
            try {
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                val optionsFor: (Int, Int) -> BitmapFactory.Options = { w, h ->
                    var sample = 1
                    val maxSide = maxOf(w, h)
                    while (maxSide / sample > maxDimensionPx) {
                        sample *= 2
                    }
                    BitmapFactory.Options().apply {
                        inJustDecodeBounds = false
                        inSampleSize = sample.coerceAtLeast(1)
                        inPreferredConfig = Bitmap.Config.ARGB_8888
                    }
                }
                when {
                    uriOrRef.startsWith("drawable://") -> {
                        val resId = resolveCoilModel(uriOrRef) as? Int ?: return@withContext null
                        BitmapFactory.decodeResource(context.resources, resId, bounds)
                        BitmapFactory.decodeResource(
                            context.resources,
                            resId,
                            optionsFor(bounds.outWidth, bounds.outHeight),
                        )
                    }
                    uriOrRef.startsWith("file://") -> {
                        val path = Uri.parse(uriOrRef).path ?: return@withContext null
                        val file = File(path)
                        if (!file.exists()) return@withContext null
                        BitmapFactory.decodeFile(file.absolutePath, bounds)
                        BitmapFactory.decodeFile(
                            file.absolutePath,
                            optionsFor(bounds.outWidth, bounds.outHeight),
                        )
                    }
                    uriOrRef.startsWith("http://") || uriOrRef.startsWith("https://") -> {
                        val bytes = downloadUrlBytes(uriOrRef) ?: return@withContext null
                        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
                        BitmapFactory.decodeByteArray(
                            bytes,
                            0,
                            bytes.size,
                            optionsFor(bounds.outWidth, bounds.outHeight),
                        )
                    }
                    else -> {
                        val parsed = Uri.parse(uriOrRef)
                        context.contentResolver.openInputStream(parsed)?.use {
                            BitmapFactory.decodeStream(it, null, bounds)
                        }
                        context.contentResolver.openInputStream(parsed)?.use {
                            BitmapFactory.decodeStream(
                                it,
                                null,
                                optionsFor(bounds.outWidth, bounds.outHeight),
                            )
                        }
                    }
                }
            } catch (_: Exception) {
                null
            }
        }

    fun resolveOwnedLocalFile(uriString: String?): File? {
        if (uriString.isNullOrBlank() || !uriString.startsWith("file://")) return null
        val parsed = Uri.parse(uriString).path?.let(::File)
        if (parsed != null && parsed.exists() && parsed.length() > 0L) return parsed
        val rawPath = uriString.removePrefix("file://").let { Uri.decode(it) }
        val fallback = File(rawPath)
        return fallback.takeIf { it.exists() && it.length() > 0L }
    }

    /**
     * Downloads a remote cloud image into app-private storage (`folio_media`) so cross-device
     * pulled books render and export to PDF offline cleanly.
     */
    suspend fun cacheRemoteImageIfNeeded(
        remoteUrl: String,
        assetId: String,
        mimeType: String? = null,
    ): String? = withContext(Dispatchers.IO) {
        if (!remoteUrl.startsWith("http://") && !remoteUrl.startsWith("https://")) return@withContext null
        val safeId = assetId.replace(Regex("[^A-Za-z0-9_-]"), "_").take(64)
        val ext = when {
            mimeType?.contains("png", ignoreCase = true) == true -> "png"
            mimeType?.contains("webp", ignoreCase = true) == true -> "webp"
            else -> "jpg"
        }
        val destFile = File(mediaDir, "cloud_$safeId.$ext")
        if (destFile.exists() && destFile.length() > 0L) {
            return@withContext Uri.fromFile(destFile).toString()
        }
        val bytes = downloadUrlBytes(remoteUrl) ?: return@withContext null
        try {
            FileOutputStream(destFile).use { it.write(bytes) }
            Uri.fromFile(destFile).toString()
        } catch (_: Exception) {
            destFile.delete()
            null
        }
    }

    private fun downloadUrlBytes(urlString: String): ByteArray? {
        var conn: HttpURLConnection? = null
        return try {
            conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
                connectTimeout = 15_000
                readTimeout = 20_000
                instanceFollowRedirects = true
            }
            if (conn.responseCode !in 200..299) return null
            conn.inputStream.use { it.readBytes() }.takeIf { it.isNotEmpty() }
        } catch (_: Exception) {
            null
        } finally {
            conn?.disconnect()
        }
    }

    fun deleteLocalUriIfOwned(uriString: String) {
        if (uriString.startsWith("file://")) {
            val file = File(Uri.parse(uriString).path ?: return)
            if (file.parentFile?.absolutePath == mediaDir.absolutePath) {
                file.delete()
            }
        }
    }

    companion object {
        const val GALLERY_CHAPTER_MARKER = "__gallery_upload__"

        const val DRAWABLE_RAINY_WINDOW = "drawable://img_rainy_window"
        const val DRAWABLE_EVENING_TEA = "drawable://img_evening_tea"
        const val DRAWABLE_AUTUMN_LIBRARY = "drawable://img_autumn_library"
        const val DRAWABLE_MISTY_RIVER = "drawable://img_misty_river"
        const val DRAWABLE_MOONLIT_BALCONY = "drawable://img_moonlit_balcony"
        const val DRAWABLE_FOREST_TRAIL = "drawable://img_forest_trail"
        const val DRAWABLE_COVER_BOTANICAL = "drawable://img_cover_botanical"
        const val DRAWABLE_EMPTY_BOOKSHELF = "drawable://img_empty_bookshelf"

        val DEFAULT_PLATES: List<DefaultMediaPlate> = listOf(
            DefaultMediaPlate(DRAWABLE_RAINY_WINDOW, "Rainy Window", "Atmosphere"),
            DefaultMediaPlate(DRAWABLE_EVENING_TEA, "Evening Tea", "Desk"),
            DefaultMediaPlate(DRAWABLE_AUTUMN_LIBRARY, "Autumn Study", "Study"),
            DefaultMediaPlate(DRAWABLE_MISTY_RIVER, "Misty River", "Landscape"),
            DefaultMediaPlate(DRAWABLE_MOONLIT_BALCONY, "Moonlit Balcony", "Night"),
            DefaultMediaPlate(DRAWABLE_FOREST_TRAIL, "Forest Trail", "Nature"),
            DefaultMediaPlate(DRAWABLE_COVER_BOTANICAL, "Botanical Press", "Floral"),
            DefaultMediaPlate(DRAWABLE_EMPTY_BOOKSHELF, "Quiet Bookshelf", "Library"),
        )

        /**
         * Resolves custom bundled drawable references or local file/content URIs to a model
         * that Coil AsyncImage can render directly.
         */
        fun resolveCoilModel(uriOrRef: String?): Any? {
            if (uriOrRef.isNullOrBlank()) return null
            val normalized = when {
                uriOrRef.startsWith("/assets/plates/") ->
                    "drawable://" + uriOrRef.substringAfterLast("/").substringBeforeLast(".")
                uriOrRef.startsWith("res://drawable/") ->
                    "drawable://" + uriOrRef.removePrefix("res://drawable/")
                else -> uriOrRef
            }
            return when (normalized) {
                DRAWABLE_RAINY_WINDOW -> R.drawable.img_rainy_window
                DRAWABLE_EVENING_TEA -> R.drawable.img_evening_tea
                DRAWABLE_AUTUMN_LIBRARY -> R.drawable.img_autumn_library
                DRAWABLE_MISTY_RIVER -> R.drawable.img_misty_river
                DRAWABLE_MOONLIT_BALCONY -> R.drawable.img_moonlit_balcony
                DRAWABLE_FOREST_TRAIL -> R.drawable.img_forest_trail
                DRAWABLE_COVER_BOTANICAL -> R.drawable.img_cover_botanical
                DRAWABLE_EMPTY_BOOKSHELF -> R.drawable.img_empty_bookshelf
                else -> uriOrRef
            }
        }
    }
}

data class DefaultMediaPlate(
    val uriRef: String,
    val label: String,
    val category: String,
)

data class ImportedMediaFile(
    val uriString: String,
    val fileName: String,
    val mimeType: String,
    val fileSizeBytes: Long,
)
