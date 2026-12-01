package com.example.data.local

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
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

    fun deleteLocalUriIfOwned(uriString: String) {
        if (uriString.startsWith("file://")) {
            val file = File(Uri.parse(uriString).path ?: return)
            if (file.parentFile?.absolutePath == mediaDir.absolutePath) {
                file.delete()
            }
        }
    }

    companion object {
        const val DRAWABLE_RAINY_WINDOW = "drawable://img_rainy_window"
        const val DRAWABLE_EVENING_TEA = "drawable://img_evening_tea"
        const val DRAWABLE_COVER_BOTANICAL = "drawable://img_cover_botanical"
        const val DRAWABLE_EMPTY_BOOKSHELF = "drawable://img_empty_bookshelf"

        /**
         * Resolves custom bundled drawable references or local file/content URIs to a model
         * that Coil AsyncImage can render directly.
         */
        fun resolveCoilModel(uriOrRef: String?): Any? {
            if (uriOrRef.isNullOrBlank()) return null
            return when (uriOrRef) {
                DRAWABLE_RAINY_WINDOW -> R.drawable.img_rainy_window
                DRAWABLE_EVENING_TEA -> R.drawable.img_evening_tea
                DRAWABLE_COVER_BOTANICAL -> R.drawable.img_cover_botanical
                DRAWABLE_EMPTY_BOOKSHELF -> R.drawable.img_empty_bookshelf
                else -> uriOrRef
            }
        }
    }
}

data class ImportedMediaFile(
    val uriString: String,
    val fileName: String,
    val mimeType: String,
    val fileSizeBytes: Long,
)
