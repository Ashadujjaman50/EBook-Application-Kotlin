package com.ashadujjaman.akhor.data.local

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.text.Layout
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.StaticLayout
import android.text.TextPaint
import android.text.style.BackgroundColorSpan
import android.text.style.ForegroundColorSpan
import android.text.style.StrikethroughSpan
import android.text.style.StyleSpan
import android.text.style.UnderlineSpan
import androidx.core.content.res.ResourcesCompat
import androidx.room.withTransaction
import com.ashadujjaman.akhor.R
import com.ashadujjaman.akhor.data.repository.BookRepository
import com.ashadujjaman.akhor.data.repository.BookmarkRepository
import com.ashadujjaman.akhor.data.repository.ChapterRepository
import com.ashadujjaman.akhor.data.repository.ImageRepository
import com.ashadujjaman.akhor.data.repository.LibraryExportService
import com.ashadujjaman.akhor.data.repository.SearchService
import com.ashadujjaman.akhor.data.repository.WritingEntryRepository
import com.ashadujjaman.akhor.domain.model.BlockType
import com.ashadujjaman.akhor.domain.model.Book
import com.ashadujjaman.akhor.domain.model.BookWithStats
import com.ashadujjaman.akhor.domain.model.Bookmark
import com.ashadujjaman.akhor.domain.model.Chapter
import com.ashadujjaman.akhor.domain.model.ImageAsset
import com.ashadujjaman.akhor.domain.model.RichBlock
import com.ashadujjaman.akhor.domain.model.RichContentSerializer
import com.ashadujjaman.akhor.domain.model.RichContentUtils
import com.ashadujjaman.akhor.domain.model.SearchResult
import com.ashadujjaman.akhor.domain.model.SearchResultType
import com.ashadujjaman.akhor.domain.model.StorageUsageStats
import com.ashadujjaman.akhor.domain.model.SyncStatus
import com.ashadujjaman.akhor.domain.model.TextSpanStyle
import com.ashadujjaman.akhor.domain.model.WritingEntry
import com.ashadujjaman.akhor.ui.theme.containsBengaliScript
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.UUID

/**
 * Deletes local owned media files and orphan ImageAssetEntity rows that are no longer
 * referenced by any book cover, chapter block, or standalone writing entry.
 */
private suspend fun cleanupUnreferencedMedia(
    candidateUris: Set<String>,
    bookDao: BookDao,
    chapterDao: ChapterDao,
    entryDao: WritingEntryDao,
    imageAssetDao: ImageAssetDao,
    mediaManager: LocalMediaManager,
) {
    val ownedCandidates = candidateUris.filter { it.startsWith("file://") }.toSet()
    if (ownedCandidates.isEmpty()) return

    val referenced = buildSet {
        bookDao.getAllBooksOnce().forEach { b ->
            b.coverImageUri?.let { add(it) }
        }
        chapterDao.getAllChaptersOnce().forEach { ch ->
            RichContentSerializer.fromJson(ch.contentJson).forEach { block ->
                block.imageUri?.let { add(it) }
            }
        }
        entryDao.getAllEntriesOnce().forEach { entry ->
            RichContentSerializer.fromJson(entry.contentJson).forEach { block ->
                block.imageUri?.let { add(it) }
            }
        }
        imageAssetDao.getImagesForChapterOnce(LocalMediaManager.GALLERY_CHAPTER_MARKER).forEach { asset ->
            add(asset.localUri)
        }
    }

    val deleteNow = System.currentTimeMillis()
    for (uri in ownedCandidates) {
        if (uri !in referenced) {
            mediaManager.deleteLocalUriIfOwned(uri)
            imageAssetDao.softDeleteByUri(uri, deleteNow)
        }
    }
}

class LocalBookRepository(
    private val database: FolioDatabase,
    private val bookDao: BookDao,
    private val chapterDao: ChapterDao,
    private val writingEntryDao: WritingEntryDao,
    private val imageAssetDao: ImageAssetDao,
    private val mediaManager: LocalMediaManager,
    private val bookmarkDao: BookmarkDao? = null,
) : BookRepository {

    override fun observeAllBooks(): Flow<List<Book>> =
        bookDao.observeAllBooks().map { list -> list.map { it.toDomain() } }

    override fun observeBooksWithStats(): Flow<List<BookWithStats>> =
        combine(
            bookDao.observeAllBooks(),
            chapterDao.observeAllChapters(),
        ) { books, chapters ->
            val grouped = chapters.groupBy { it.bookId }
            books.map { bookEntity ->
                val bookChapters = grouped[bookEntity.id].orEmpty().map { it.toDomain() }
                BookWithStats(
                    book = bookEntity.toDomain(),
                    chapterCount = bookChapters.size,
                    wordCount = bookChapters.sumOf { it.wordCount },
                    chapters = bookChapters,
                )
            }
        }

    override fun observeBook(bookId: String): Flow<Book?> =
        bookDao.observeBook(bookId).map { it?.toDomain() }

    override suspend fun getBookById(bookId: String): Book? =
        bookDao.getBookById(bookId)?.toDomain()

    override suspend fun upsertBook(book: Book) {
        val existing = bookDao.getBookById(book.id)
        val nextVersion = if (existing != null && existing.lastSyncedAt > 0L) {
            maxOf(book.version, existing.version + 1)
        } else {
            maxOf(1L, book.version)
        }
        bookDao.upsert(
            book.copy(
                syncStatus = SyncStatus.PENDING_UPSERT,
                isDeleted = false,
                deletedAt = null,
                version = nextVersion,
            ).toEntity()
        )
    }

    override suspend fun updateReadingPosition(bookId: String, chapterId: String, progress: Float) {
        bookDao.updateReadingPosition(bookId, chapterId, progress.coerceIn(0f, 1f))
    }

    override suspend fun updateLastEditedChapter(bookId: String, chapterId: String) {
        bookDao.updateLastEditedChapter(bookId, chapterId, System.currentTimeMillis())
    }

    override suspend fun setBookLocked(bookId: String, isLocked: Boolean) {
        bookDao.setBookLocked(bookId, isLocked, System.currentTimeMillis())
    }

    override suspend fun deleteBook(bookId: String) {
        val candidateUris = mutableSetOf<String>()
        bookDao.getBookById(bookId)?.coverImageUri?.let { candidateUris.add(it) }
        chapterDao.getChaptersForBookOnce(bookId).forEach { ch ->
            RichContentSerializer.fromJson(ch.contentJson).forEach { block ->
                block.imageUri?.let { candidateUris.add(it) }
            }
        }
        imageAssetDao.getImagesForBookOnce(bookId).forEach { candidateUris.add(it.localUri) }

        val deletedAt = System.currentTimeMillis()
        database.withTransaction {
            imageAssetDao.softDeleteByBookId(bookId, deletedAt)
            chapterDao.softDeleteByBookId(bookId, deletedAt)
            bookmarkDao?.softDeleteByBookId(bookId, deletedAt)
            bookDao.softDeleteById(bookId, deletedAt)
        }
        cleanupUnreferencedMedia(
            candidateUris = candidateUris,
            bookDao = bookDao,
            chapterDao = chapterDao,
            entryDao = writingEntryDao,
            imageAssetDao = imageAssetDao,
            mediaManager = mediaManager,
        )
    }

    override suspend fun deleteAllBooks() {
        val candidateUris = mutableSetOf<String>()
        bookDao.getAllBooksOnce().forEach { b -> b.coverImageUri?.let { candidateUris.add(it) } }
        chapterDao.getAllChaptersOnce().forEach { ch ->
            RichContentSerializer.fromJson(ch.contentJson).forEach { block ->
                block.imageUri?.let { candidateUris.add(it) }
            }
        }
        imageAssetDao.getAllImagesOnce().forEach { candidateUris.add(it.localUri) }

        val deletedAt = System.currentTimeMillis()
        database.withTransaction {
            chapterDao.softDeleteAll(deletedAt)
            bookmarkDao?.softDeleteAll(deletedAt)
            bookDao.softDeleteAll(deletedAt)
        }
        cleanupUnreferencedMedia(
            candidateUris = candidateUris,
            bookDao = bookDao,
            chapterDao = chapterDao,
            entryDao = writingEntryDao,
            imageAssetDao = imageAssetDao,
            mediaManager = mediaManager,
        )
    }
}

class LocalChapterRepository(
    private val database: FolioDatabase,
    private val chapterDao: ChapterDao,
    private val bookDao: BookDao,
    private val writingEntryDao: WritingEntryDao,
    private val imageAssetDao: ImageAssetDao,
    private val mediaManager: LocalMediaManager,
    private val bookmarkDao: BookmarkDao? = null,
) : ChapterRepository {

    override fun observeChaptersForBook(bookId: String): Flow<List<Chapter>> =
        chapterDao.observeChaptersForBook(bookId).map { list -> list.map { it.toDomain() } }

    override fun observeAllChapters(): Flow<List<Chapter>> =
        chapterDao.observeAllChapters().map { list -> list.map { it.toDomain() } }

    override suspend fun getChapterById(chapterId: String): Chapter? =
        chapterDao.getChapterById(chapterId)?.toDomain()

    override suspend fun getChaptersForBook(bookId: String): List<Chapter> =
        chapterDao.getChaptersForBookOnce(bookId).map { it.toDomain() }

    override suspend fun upsertChapter(chapter: Chapter) {
        database.withTransaction {
            val existing = chapterDao.getChapterById(chapter.id)
            val nextVersion = if (existing != null && existing.lastSyncedAt > 0L) {
                maxOf(chapter.version, existing.version + 1)
            } else {
                maxOf(1L, chapter.version)
            }
            chapterDao.upsert(
                chapter.copy(
                    syncStatus = SyncStatus.PENDING_UPSERT,
                    isDeleted = false,
                    deletedAt = null,
                    version = nextVersion,
                ).toEntity()
            )
            bookDao.touchBook(chapter.bookId, System.currentTimeMillis())
        }
    }

    override suspend fun saveChapterContent(
        chapterId: String,
        title: String,
        blocks: List<RichBlock>,
    ) {
        val now = System.currentTimeMillis()
        val previous = chapterDao.getChapterById(chapterId)
        val oldUris = previous?.let { ch ->
            RichContentSerializer.fromJson(ch.contentJson).mapNotNull { it.imageUri }.toSet()
        }.orEmpty()
        val newUris = blocks.mapNotNull { it.imageUri }.toSet()
        val removedUris = oldUris - newUris

        val json = RichContentSerializer.toJson(blocks)
        val words = RichContentUtils.countWords(blocks)
        val chars = RichContentUtils.countCharacters(blocks)
        database.withTransaction {
            chapterDao.updateContent(chapterId, title, json, words, chars, now)
            val existing = chapterDao.getChapterById(chapterId)
            if (existing != null) {
                bookDao.updateLastEditedChapter(existing.bookId, chapterId, now)
            }
        }
        if (removedUris.isNotEmpty()) {
            cleanupUnreferencedMedia(
                candidateUris = removedUris,
                bookDao = bookDao,
                chapterDao = chapterDao,
                entryDao = writingEntryDao,
                imageAssetDao = imageAssetDao,
                mediaManager = mediaManager,
            )
        }
    }

    override suspend fun reorderChapters(bookId: String, orderedChapterIds: List<String>) {
        database.withTransaction {
            orderedChapterIds.forEachIndexed { index, id ->
                chapterDao.updateChapterNumber(id, index + 1)
            }
            bookDao.touchBook(bookId, System.currentTimeMillis())
        }
    }

    override suspend fun markChapterRead(chapterId: String, isRead: Boolean) {
        chapterDao.markRead(chapterId, isRead)
    }

    override suspend fun deleteChapter(chapterId: String) {
        val chapter = chapterDao.getChapterById(chapterId) ?: return
        val candidateUris = mutableSetOf<String>()
        RichContentSerializer.fromJson(chapter.contentJson).forEach { block ->
            block.imageUri?.let { candidateUris.add(it) }
        }
        imageAssetDao.getImagesForChapterOnce(chapterId).forEach { candidateUris.add(it.localUri) }

        val deletedAt = System.currentTimeMillis()
        database.withTransaction {
            imageAssetDao.softDeleteByChapterId(chapterId, deletedAt)
            bookmarkDao?.softDeleteByChapterId(chapterId, deletedAt)
            chapterDao.softDeleteById(chapterId, deletedAt)
            val remaining = chapterDao.getChaptersForBookOnce(chapter.bookId)
            remaining.forEachIndexed { idx, ch ->
                chapterDao.updateChapterNumber(ch.id, idx + 1, deletedAt)
            }
            bookDao.touchBook(chapter.bookId, deletedAt)
        }

        cleanupUnreferencedMedia(
            candidateUris = candidateUris,
            bookDao = bookDao,
            chapterDao = chapterDao,
            entryDao = writingEntryDao,
            imageAssetDao = imageAssetDao,
            mediaManager = mediaManager,
        )
    }
}

class LocalWritingEntryRepository(
    private val database: FolioDatabase,
    private val entryDao: WritingEntryDao,
    private val bookDao: BookDao,
    private val chapterDao: ChapterDao,
    private val imageAssetDao: ImageAssetDao,
    private val mediaManager: LocalMediaManager,
) : WritingEntryRepository {

    override fun observeAllEntries(): Flow<List<WritingEntry>> =
        entryDao.observeAllEntries().map { list -> list.map { it.toDomain() } }

    override suspend fun getEntryById(entryId: String): WritingEntry? =
        entryDao.getEntryById(entryId)?.toDomain()

    override suspend fun upsertEntry(entry: WritingEntry) {
        val existing = entryDao.getEntryById(entry.id)
        val nextVersion = if (existing != null && existing.lastSyncedAt > 0L) {
            maxOf(entry.version, existing.version + 1)
        } else {
            maxOf(1L, entry.version)
        }
        entryDao.upsert(
            entry.copy(
                syncStatus = SyncStatus.PENDING_UPSERT,
                isDeleted = false,
                deletedAt = null,
                version = nextVersion,
            ).toEntity()
        )
    }

    override suspend fun saveEntryContent(
        entryId: String,
        title: String,
        blocks: List<RichBlock>,
    ) {
        val now = System.currentTimeMillis()
        val previous = entryDao.getEntryById(entryId)
        val oldUris = previous?.let { e ->
            RichContentSerializer.fromJson(e.contentJson).mapNotNull { it.imageUri }.toSet()
        }.orEmpty()
        val newUris = blocks.mapNotNull { it.imageUri }.toSet()
        val removedUris = oldUris - newUris

        val json = RichContentSerializer.toJson(blocks)
        val words = RichContentUtils.countWords(blocks)
        entryDao.updateContent(entryId, title, json, words, now)
        if (removedUris.isNotEmpty()) {
            cleanupUnreferencedMedia(
                candidateUris = removedUris,
                bookDao = bookDao,
                chapterDao = chapterDao,
                entryDao = entryDao,
                imageAssetDao = imageAssetDao,
                mediaManager = mediaManager,
            )
        }
    }

    override suspend fun reorderEntries(orderedIds: List<String>) {
        database.withTransaction {
            orderedIds.forEachIndexed { index, id ->
                entryDao.updateSortOrder(id, index)
            }
        }
    }

    override suspend fun deleteEntry(entryId: String) {
        val entry = entryDao.getEntryById(entryId) ?: return
        val candidateUris = RichContentSerializer.fromJson(entry.contentJson)
            .mapNotNull { it.imageUri }
            .toSet()
        entryDao.softDeleteById(entryId, System.currentTimeMillis())
        cleanupUnreferencedMedia(
            candidateUris = candidateUris,
            bookDao = bookDao,
            chapterDao = chapterDao,
            entryDao = entryDao,
            imageAssetDao = imageAssetDao,
            mediaManager = mediaManager,
        )
    }

    override suspend fun deleteAllEntries() {
        val candidateUris = entryDao.getAllEntriesOnce()
            .flatMap { RichContentSerializer.fromJson(it.contentJson) }
            .mapNotNull { it.imageUri }
            .toSet()
        entryDao.softDeleteAll(System.currentTimeMillis())
        cleanupUnreferencedMedia(
            candidateUris = candidateUris,
            bookDao = bookDao,
            chapterDao = chapterDao,
            entryDao = entryDao,
            imageAssetDao = imageAssetDao,
            mediaManager = mediaManager,
        )
    }
}

class LocalImageRepository(
    private val imageAssetDao: ImageAssetDao,
    private val bookDao: BookDao,
    private val mediaManager: LocalMediaManager,
) : ImageRepository {

    override fun observeAllImages(): Flow<List<ImageAsset>> =
        imageAssetDao.observeAllImages().map { list -> list.map { it.toDomain() } }

    override fun observeGalleryImages(): Flow<List<ImageAsset>> =
        imageAssetDao.observeAllImages().map { list ->
            list.filter { it.chapterId == LocalMediaManager.GALLERY_CHAPTER_MARKER }
                .map { it.toDomain() }
        }

    override suspend fun importFromUri(
        sourceUri: Uri,
        bookId: String?,
        chapterId: String?,
        userId: String,
    ): ImageAsset? {
        val imported = mediaManager.copyUriToPrivateStorage(sourceUri) ?: return null
        val asset = ImageAsset(
            id = UUID.randomUUID().toString(),
            userId = userId,
            bookId = bookId,
            chapterId = chapterId,
            localUri = imported.uriString,
            fileName = imported.fileName,
            mimeType = imported.mimeType,
            fileSizeBytes = imported.fileSizeBytes,
        )
        imageAssetDao.upsert(asset.toEntity())
        return asset
    }

    override suspend fun saveGalleryBitmap(
        bitmap: Bitmap,
        displayName: String?,
        userId: String,
    ): ImageAsset? {
        val imported = mediaManager.saveBitmapToPrivateStorage(
            bitmap = bitmap,
            fileNamePrefix = "gal_",
            displayName = displayName,
        ) ?: return null
        val asset = ImageAsset(
            id = UUID.randomUUID().toString(),
            userId = userId,
            bookId = null,
            chapterId = LocalMediaManager.GALLERY_CHAPTER_MARKER,
            localUri = imported.uriString,
            fileName = imported.fileName,
            mimeType = imported.mimeType,
            fileSizeBytes = imported.fileSizeBytes,
        )
        imageAssetDao.upsert(asset.toEntity())
        return asset
    }

    override suspend fun updateGalleryBitmap(
        assetId: String,
        bitmap: Bitmap,
        displayName: String?,
    ): ImageAsset? {
        val existing = imageAssetDao.getById(assetId) ?: return null
        val imported = mediaManager.saveBitmapToPrivateStorage(
            bitmap = bitmap,
            fileNamePrefix = "gal_",
            displayName = displayName ?: existing.fileName,
        ) ?: return null
        val oldUri = existing.localUri
        val now = System.currentTimeMillis()
        val updated = existing.toDomain().copy(
            localUri = imported.uriString,
            fileName = imported.fileName,
            mimeType = imported.mimeType,
            fileSizeBytes = imported.fileSizeBytes,
            remoteUrl = null,
            storageKey = null,
            syncStatus = SyncStatus.PENDING_UPSERT,
            version = existing.version + 1,
            updatedAt = now,
            createdAt = now,
        )
        imageAssetDao.upsert(updated.toEntity())
        if (oldUri != imported.uriString) {
            mediaManager.deleteLocalUriIfOwned(oldUri)
        }
        return updated
    }

    override suspend fun registerExistingFile(
        filePath: String,
        bookId: String?,
        chapterId: String?,
        userId: String,
    ): ImageAsset? {
        val file = File(filePath)
        val imported = mediaManager.promoteCameraFileToPrivateStorage(file) ?: return null
        val asset = ImageAsset(
            id = UUID.randomUUID().toString(),
            userId = userId,
            bookId = bookId,
            chapterId = chapterId,
            localUri = imported.uriString,
            fileName = imported.fileName,
            mimeType = imported.mimeType,
            fileSizeBytes = imported.fileSizeBytes,
        )
        imageAssetDao.upsert(asset.toEntity())
        return asset
    }

    override suspend fun deleteImageAsset(assetId: String) {
        val match = imageAssetDao.getById(assetId)
        if (match != null) {
            mediaManager.deleteLocalUriIfOwned(match.localUri)
            imageAssetDao.softDeleteById(assetId, System.currentTimeMillis())
        }
    }

    override suspend fun calculateStorageUsage(): StorageUsageStats {
        val dbBytes = mediaManager.calculateDatabaseBytes()
        val imgBytes = mediaManager.calculateMediaDirectoryBytes()
        val images = imageAssetDao.getAllImagesOnce()
        val books = bookDao.getAllBooksOnce()
        return StorageUsageStats(
            databaseSizeBytes = dbBytes,
            imageStorageBytes = imgBytes,
            totalImagesCount = images.size,
            totalBooksCount = books.size,
        )
    }
}

class LocalBookmarkRepository(
    private val bookmarkDao: BookmarkDao,
) : BookmarkRepository {

    override fun observeAllBookmarks(): Flow<List<Bookmark>> =
        bookmarkDao.observeAllBookmarks().map { list -> list.map { it.toDomain() } }

    override fun observeBookmarksForBook(bookId: String): Flow<List<Bookmark>> =
        bookmarkDao.observeBookmarksForBook(bookId).map { list -> list.map { it.toDomain() } }

    override suspend fun upsertBookmark(bookmark: Bookmark) {
        bookmarkDao.upsert(
            bookmark.copy(
                syncStatus = SyncStatus.PENDING_UPSERT,
                isDeleted = false,
                deletedAt = null,
                updatedAt = System.currentTimeMillis(),
            ).toEntity()
        )
    }

    override suspend fun deleteBookmark(bookmarkId: String) {
        bookmarkDao.softDeleteById(bookmarkId, System.currentTimeMillis())
    }

    override suspend fun deleteAllBookmarks() {
        bookmarkDao.softDeleteAll(System.currentTimeMillis())
    }
}

class LocalSearchService(
    private val bookDao: BookDao,
    private val chapterDao: ChapterDao,
    private val entryDao: WritingEntryDao,
    private val bookmarkDao: BookmarkDao,
) : SearchService {

    override suspend fun search(query: String): List<SearchResult> = withContext(Dispatchers.Default) {
        val q = query.trim()
        if (q.isEmpty()) return@withContext emptyList()

        val results = mutableListOf<SearchResult>()
        val books = bookDao.getAllBooksOnce().map { it.toDomain() }
        val bookMap = books.associateBy { it.id }

        // Search books (title, subtitle, description, author, genre)
        for (book in books) {
            val haystack = listOf(book.title, book.subtitle, book.description, book.genre.label)
                .filter { it.isNotBlank() }
                .joinToString(" • ")
            if (haystack.contains(q, ignoreCase = true)) {
                results.add(
                    SearchResult(
                        id = "book_${book.id}",
                        type = SearchResultType.BOOK,
                        bookId = book.id,
                        bookTitle = book.title,
                        chapterTitle = "${book.bookType.label} · ${book.genre.label}",
                        snippet = extractSnippet(book.description.ifBlank { book.title }, q),
                        query = q,
                    )
                )
            }
        }

        // Search chapters (title + rich text content)
        val chapters = chapterDao.getAllChaptersOnce().map { it.toDomain() }
        for (chapter in chapters) {
            val book = bookMap[chapter.bookId] ?: continue
            val plainText = RichContentUtils.toPlainText(chapter.blocks)
            val titleMatch = chapter.title.contains(q, ignoreCase = true)
            val contentMatch = plainText.contains(q, ignoreCase = true)
            if (titleMatch || contentMatch) {
                val snippetSource = if (contentMatch) plainText else chapter.title
                results.add(
                    SearchResult(
                        id = "chapter_${chapter.id}",
                        type = SearchResultType.CHAPTER,
                        bookId = book.id,
                        chapterId = chapter.id,
                        bookTitle = book.title,
                        chapterTitle = "Ch. ${chapter.chapterNumber} · ${chapter.title}",
                        snippet = extractSnippet(snippetSource, q),
                        query = q,
                    )
                )
            }
        }

        // Search standalone writing entries
        val entries = entryDao.getAllEntriesOnce().map { it.toDomain() }
        for (entry in entries) {
            val plain = RichContentUtils.toPlainText(entry.blocks)
            if (entry.title.contains(q, ignoreCase = true) || plain.contains(q, ignoreCase = true)) {
                results.add(
                    SearchResult(
                        id = "entry_${entry.id}",
                        type = SearchResultType.ENTRY,
                        entryId = entry.id,
                        bookTitle = entry.title,
                        chapterTitle = entry.entryType.label,
                        snippet = extractSnippet(plain.ifBlank { entry.title }, q),
                        query = q,
                    )
                )
            }
        }

        // Search bookmark notes
        val bookmarks = bookmarkDao.getAllBookmarksOnce().map { it.toDomain() }
        for (bm in bookmarks) {
            if (bm.note.contains(q, ignoreCase = true) || bm.excerpt.contains(q, ignoreCase = true)) {
                results.add(
                    SearchResult(
                        id = "bm_${bm.id}",
                        type = SearchResultType.BOOKMARK,
                        bookId = bm.bookId,
                        chapterId = bm.chapterId,
                        bookTitle = bm.bookTitle,
                        chapterTitle = bm.chapterTitle,
                        snippet = extractSnippet(bm.note.ifBlank { bm.excerpt }, q),
                        query = q,
                    )
                )
            }
        }

        results
    }

    private fun extractSnippet(source: String, query: String): String {
        val clean = source.replace("\n", " ").replace(Regex("\\s+"), " ").trim()
        val idx = clean.indexOf(query, ignoreCase = true)
        if (idx < 0) return clean.take(120)
        val start = (idx - 42).coerceAtLeast(0)
        val end = (idx + query.length + 72).coerceAtMost(clean.length)
        val prefix = if (start > 0) "…" else ""
        val suffix = if (end < clean.length) "…" else ""
        return "$prefix${clean.substring(start, end)}$suffix"
    }
}

@JsonClass(generateAdapter = true)
data class FolioBackupPayload(
    val version: Int = 1,
    val exportedAt: Long = System.currentTimeMillis(),
    val books: List<Book>,
    val chapters: List<Chapter>,
    val entries: List<WritingEntry>,
    val bookmarks: List<Bookmark>,
)

class LocalLibraryExportService(
    private val database: FolioDatabase,
    private val bookDao: BookDao,
    private val chapterDao: ChapterDao,
    private val entryDao: WritingEntryDao,
    private val bookmarkDao: BookmarkDao,
    private val context: Context? = null,
) : LibraryExportService {

    private val moshi = Moshi.Builder().build()
    private val backupAdapter = moshi.adapter(FolioBackupPayload::class.java).indent("  ")

    override suspend fun exportLibraryBackupJson(includeLocked: Boolean): String = withContext(Dispatchers.IO) {
        val allBooks = bookDao.getAllBooksOnce().map { it.toDomain() }
        val exportedBooks = if (includeLocked) allBooks else allBooks.filter { !it.isLocked }
        val includedBookIds = exportedBooks.map { it.id }.toSet()
        val payload = FolioBackupPayload(
            books = exportedBooks,
            chapters = chapterDao.getAllChaptersOnce().map { it.toDomain() }.filter { it.bookId in includedBookIds },
            entries = entryDao.getAllEntriesOnce().map { it.toDomain() },
            bookmarks = bookmarkDao.getAllBookmarksOnce().map { it.toDomain() }.filter { it.bookId in includedBookIds },
        )
        backupAdapter.toJson(payload)
    }

    override suspend fun importLibraryBackupJson(json: String): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val payload = backupAdapter.fromJson(json)
                ?: throw IllegalArgumentException("Invalid Folio backup file.")
            database.withTransaction {
                val existingBookIds = bookDao.getAllBooksOnce().map { it.id }.toSet()
                val validBookIds = existingBookIds + payload.books.map { it.id }
                val importedChapters = payload.chapters.filter { it.bookId in validBookIds }
                val existingChapterIds = chapterDao.getAllChaptersOnce().map { it.id }.toSet()
                val validChapterIds = existingChapterIds + importedChapters.map { it.id }

                payload.books.forEach { bookDao.upsert(it.toEntity()) }
                importedChapters.forEach { chapterDao.upsert(it.toEntity()) }
                payload.entries.forEach { entryDao.upsert(it.toEntity()) }
                payload.bookmarks
                    .filter { it.bookId in validBookIds && it.chapterId in validChapterIds }
                    .forEach { bookmarkDao.upsert(it.toEntity()) }
            }
            payload.books.size
        }
    }

    override suspend fun exportBookAsText(bookId: String): String? = withContext(Dispatchers.IO) {
        val book = bookDao.getBookById(bookId)?.toDomain() ?: return@withContext null
        val chapters = chapterDao.getChaptersForBookOnce(bookId).map { it.toDomain() }
        buildString {
            appendLine(book.title)
            if (book.subtitle.isNotBlank()) appendLine(book.subtitle)
            appendLine("By ${book.authorName.ifBlank { "Me" }}")
            appendLine("=".repeat(36))
            appendLine()
            if (book.description.isNotBlank()) {
                appendLine(book.description)
                appendLine()
            }
            for (chapter in chapters) {
                appendLine("Chapter ${chapter.chapterNumber}: ${chapter.title}")
                appendLine("-".repeat(28))
                appendLine(RichContentUtils.toPlainText(chapter.blocks))
                appendLine()
                appendLine()
            }
        }
    }

    override suspend fun exportBookAsHtml(bookId: String): String? = withContext(Dispatchers.IO) {
        val book = bookDao.getBookById(bookId)?.toDomain() ?: return@withContext null
        val chapters = chapterDao.getChaptersForBookOnce(bookId).map { it.toDomain() }
        buildString {
            appendLine("<!DOCTYPE html>")
            appendLine("<html lang=\"bn\">")
            appendLine("<head><meta charset=\"UTF-8\"><title>${escapeHtml(book.title)}</title>")
            appendLine(
                "<style>body{font-family:'Noto Serif Bengali',Georgia,serif;background:#F5F5EF;color:#252B26;" +
                    "max-width:700px;margin:48px auto;padding:0 24px;line-height:1.8;}" +
                    "h1,h2,h3{color:#596B58;}blockquote{border-left:3px solid #8EAA91;padding-left:16px;" +
                    "font-style:italic;color:#72786F;}figure{margin:24px 0;text-align:center;}" +
                    "figcaption{font-size:0.9em;color:#72786F;margin-top:8px;}hr{border:none;" +
                    "border-top:1px solid #E4E6DE;margin:32px 0;}</style></head><body>"
            )
            appendLine("<h1>${escapeHtml(book.title)}</h1>")
            if (book.subtitle.isNotBlank()) appendLine("<p><em>${escapeHtml(book.subtitle)}</em></p>")
            appendLine("<p>By ${escapeHtml(book.authorName.ifBlank { "Me" })}</p><hr/>")
            for (chapter in chapters) {
                appendLine("<section><h2>${escapeHtml(chapter.title)}</h2>")
                var activeListTag: String? = null
                fun closeListIfNeeded() {
                    activeListTag?.let {
                        appendLine("</$it>")
                        activeListTag = null
                    }
                }
                for (block in chapter.blocks) {
                    val align = block.alignment.name.lowercase()
                    val renderedText = renderRichTextHtml(block.text, block.spans)
                    when (block.type) {
                        BlockType.BULLET_LIST -> {
                            if (activeListTag != "ul") {
                                closeListIfNeeded()
                                appendLine("<ul>")
                                activeListTag = "ul"
                            }
                            appendLine("<li>$renderedText</li>")
                        }
                        BlockType.ORDERED_LIST -> {
                            if (activeListTag != "ol") {
                                closeListIfNeeded()
                                appendLine("<ol>")
                                activeListTag = "ol"
                            }
                            appendLine("<li>$renderedText</li>")
                        }
                        else -> {
                            closeListIfNeeded()
                            when (block.type) {
                                BlockType.HEADING_1 -> appendLine("<h1 style=\"text-align:$align\">$renderedText</h1>")
                                BlockType.HEADING_2 -> appendLine("<h2 style=\"text-align:$align\">$renderedText</h2>")
                                BlockType.HEADING_3 -> appendLine("<h3 style=\"text-align:$align\">$renderedText</h3>")
                                BlockType.BLOCKQUOTE -> appendLine("<blockquote style=\"text-align:$align\">$renderedText</blockquote>")
                                BlockType.DIVIDER -> appendLine("<hr/>")
                                BlockType.IMAGE -> {
                                    appendLine("<figure><p>[Embedded Image]</p>")
                                    if (!block.imageCaption.isNullOrBlank()) {
                                        appendLine("<figcaption>${escapeHtml(block.imageCaption)}</figcaption>")
                                    }
                                    appendLine("</figure>")
                                }
                                BlockType.PARAGRAPH -> appendLine("<p style=\"text-align:$align\">$renderedText</p>")
                            }
                        }
                    }
                }
                closeListIfNeeded()
                appendLine("</section><hr/>")
            }
            appendLine("</body></html>")
        }
    }

    override suspend fun exportBookAsPdfBytes(bookId: String): ByteArray? = withContext(Dispatchers.IO) {
        val book = bookDao.getBookById(bookId)?.toDomain() ?: return@withContext null
        val chapters = chapterDao.getChaptersForBookOnce(bookId).map { it.toDomain() }

        val pdf = PdfDocument()
        try {
            val pageWidth = 595
            val pageHeight = 842
            val margin = 52
            val contentWidth = pageWidth - margin * 2
            val maxContentHeight = (pageHeight - margin * 2).toFloat()

            val hasBengali = book.title.containsBengaliScript() || chapters.any { ch ->
                ch.title.containsBengaliScript() || ch.blocks.any { it.text.containsBengaliScript() }
            }
            val baseSerifTypeface = if (hasBengali && context != null) {
                runCatching { ResourcesCompat.getFont(context, R.font.noto_serif_bengali) }.getOrNull()
                    ?: Typeface.SERIF
            } else {
                Typeface.SERIF
            }

            val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                textSize = 22f
                typeface = Typeface.create(baseSerifTypeface, Typeface.BOLD)
                color = android.graphics.Color.parseColor("#252B26")
            }
            val subtitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                textSize = 13f
                typeface = Typeface.create(baseSerifTypeface, Typeface.ITALIC)
                color = android.graphics.Color.parseColor("#72786F")
            }
            val headingPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                textSize = 16f
                typeface = Typeface.create(baseSerifTypeface, Typeface.BOLD)
                color = android.graphics.Color.parseColor("#596B58")
            }
            val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                textSize = 12f
                typeface = baseSerifTypeface
                color = android.graphics.Color.parseColor("#252B26")
            }

            val imagePaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
            val coverFramePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 1.2f
                color = android.graphics.Color.parseColor("#E4E6DE")
            }

            var pageNum = 1
            var page = pdf.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
            var canvas = page.canvas
            var y = margin.toFloat()
            val pageBitmaps = mutableListOf<Bitmap>()

            fun recyclePageBitmaps() {
                pageBitmaps.forEach { runCatching { if (!it.isRecycled) it.recycle() } }
                pageBitmaps.clear()
            }

            fun startNewPage() {
                pdf.finishPage(page)
                recyclePageBitmaps()
                pageNum++
                page = pdf.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
                canvas = page.canvas
                y = margin.toFloat()
            }

            fun ensureSpace(neededHeight: Float) {
                if (y + neededHeight > pageHeight - margin && y > margin.toFloat()) {
                    startNewPage()
                }
            }

            fun drawBitmapBlock(
                bmp: Bitmap,
                widthFraction: Float,
                alignment: Layout.Alignment,
                maxWidthCap: Float = contentWidth.toFloat(),
                maxHeightCap: Float = maxContentHeight - 36f,
                drawFrame: Boolean = false,
            ) {
                val targetWidth = (contentWidth * widthFraction).coerceIn(80f, maxWidthCap)
                val aspect = bmp.height.toFloat() / bmp.width.coerceAtLeast(1).toFloat()
                var targetHeight = targetWidth * aspect
                var finalWidth = targetWidth
                if (targetHeight > maxHeightCap) {
                    val scale = maxHeightCap / targetHeight
                    targetHeight = maxHeightCap
                    finalWidth *= scale
                }
                ensureSpace(targetHeight + 10f)
                val left = when (alignment) {
                    Layout.Alignment.ALIGN_NORMAL -> margin.toFloat()
                    Layout.Alignment.ALIGN_OPPOSITE -> margin + contentWidth - finalWidth
                    else -> margin + (contentWidth - finalWidth) / 2f
                }
                val destRect = RectF(left, y, left + finalWidth, y + targetHeight)
                canvas.drawBitmap(bmp, null, destRect, imagePaint)
                if (drawFrame) {
                    canvas.drawRect(destRect, coverFramePaint)
                }
                pageBitmaps.add(bmp)
                y += targetHeight + 10f
            }

            fun drawWrappedStyledText(
                text: CharSequence,
                paint: TextPaint,
                spacingAfter: Float,
                alignment: Layout.Alignment = Layout.Alignment.ALIGN_NORMAL,
            ) {
                if (text.isBlank()) return
                val layout = StaticLayout.Builder.obtain(text, 0, text.length, paint, contentWidth)
                    .setAlignment(alignment)
                    .setLineSpacing(4f, 1.2f)
                    .build()

                for (line in 0 until layout.lineCount) {
                    val lineTop = layout.getLineTop(line)
                    val lineBottom = layout.getLineBottom(line)
                    val lineHeight = (lineBottom - lineTop).toFloat()
                    ensureSpace(lineHeight)

                    canvas.save()
                    canvas.clipRect(margin.toFloat(), y, (margin + contentWidth).toFloat(), y + lineHeight)
                    canvas.translate(margin.toFloat(), y - lineTop)
                    layout.draw(canvas)
                    canvas.restore()
                    y += lineHeight
                }
                y += spacingAfter
            }

            try {
                // Title & optional Book Cover Image
                val coverBmp = decodeBitmapForPdf(book.coverImageUri, 240)
                val headerAlign = if (coverBmp != null) Layout.Alignment.ALIGN_CENTER else Layout.Alignment.ALIGN_NORMAL
                if (coverBmp != null) {
                    drawBitmapBlock(
                        bmp = coverBmp,
                        widthFraction = 0.42f,
                        alignment = Layout.Alignment.ALIGN_CENTER,
                        maxWidthCap = 190f,
                        maxHeightCap = 240f,
                        drawFrame = true,
                    )
                    y += 8f
                }

                drawWrappedStyledText(book.title, titlePaint, 8f, headerAlign)
                if (book.subtitle.isNotBlank()) drawWrappedStyledText(book.subtitle, subtitlePaint, 6f, headerAlign)
                drawWrappedStyledText("By ${book.authorName.ifBlank { "Me" }}", subtitlePaint, 22f, headerAlign)

                for (chapter in chapters) {
                    drawWrappedStyledText("Chapter ${chapter.chapterNumber} — ${chapter.title}", headingPaint, 14f)
                    var orderedIndex = 0
                    for (block in chapter.blocks) {
                        if (block.type == BlockType.ORDERED_LIST) orderedIndex++ else orderedIndex = 0
                        val align = when (block.alignment) {
                            com.ashadujjaman.akhor.domain.model.BlockAlignment.CENTER -> Layout.Alignment.ALIGN_CENTER
                            com.ashadujjaman.akhor.domain.model.BlockAlignment.RIGHT -> Layout.Alignment.ALIGN_OPPOSITE
                            else -> Layout.Alignment.ALIGN_NORMAL
                        }
                        when (block.type) {
                            BlockType.HEADING_1, BlockType.HEADING_2, BlockType.HEADING_3 ->
                                drawWrappedStyledText(toSpannableText(block.text, block.spans), headingPaint, 10f, align)
                            BlockType.DIVIDER -> {
                                ensureSpace(20f)
                                val lineY = y + 8f
                                val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                                    color = android.graphics.Color.parseColor("#8EAA91")
                                    strokeWidth = 1f
                                }
                                canvas.drawLine(
                                    margin + contentWidth * 0.35f,
                                    lineY,
                                    margin + contentWidth * 0.65f,
                                    lineY,
                                    dividerPaint,
                                )
                                y += 18f
                            }
                            BlockType.IMAGE -> {
                                val bmp = decodeBitmapForPdf(block.imageUri, contentWidth)
                                if (bmp != null) {
                                    val imgAlign = when (block.imageAlignment) {
                                        com.ashadujjaman.akhor.domain.model.BlockAlignment.LEFT -> Layout.Alignment.ALIGN_NORMAL
                                        com.ashadujjaman.akhor.domain.model.BlockAlignment.RIGHT -> Layout.Alignment.ALIGN_OPPOSITE
                                        else -> Layout.Alignment.ALIGN_CENTER
                                    }
                                    drawBitmapBlock(
                                        bmp = bmp,
                                        widthFraction = block.imageSize.widthFraction,
                                        alignment = imgAlign,
                                    )
                                }
                                val caption = block.imageCaption?.takeIf { it.isNotBlank() }
                                if (caption != null) {
                                    drawWrappedStyledText(caption, subtitlePaint, 12f, Layout.Alignment.ALIGN_CENTER)
                                } else if (bmp == null) {
                                    drawWrappedStyledText("[Image: Illustration]", subtitlePaint, 12f)
                                } else {
                                    y += 4f
                                }
                            }
                            BlockType.BULLET_LIST -> {
                                val prefixed = SpannableStringBuilder("• ").append(toSpannableText(block.text, block.spans))
                                drawWrappedStyledText(prefixed, bodyPaint, 8f, align)
                            }
                            BlockType.ORDERED_LIST -> {
                                val prefixed = SpannableStringBuilder("$orderedIndex. ").append(toSpannableText(block.text, block.spans))
                                drawWrappedStyledText(prefixed, bodyPaint, 8f, align)
                            }
                            BlockType.BLOCKQUOTE ->
                                drawWrappedStyledText(toSpannableText(block.text, block.spans), subtitlePaint, 12f, align)
                            BlockType.PARAGRAPH ->
                                drawWrappedStyledText(toSpannableText(block.text, block.spans), bodyPaint, 12f, align)
                        }
                    }
                    y += 16f
                }

                pdf.finishPage(page)
                recyclePageBitmaps()
                val out = ByteArrayOutputStream()
                pdf.writeTo(out)
                out.toByteArray()
            } finally {
                recyclePageBitmaps()
            }
        } finally {
            pdf.close()
        }
    }

    private fun toSpannableText(text: String, spans: List<TextSpanStyle>): CharSequence {
        if (spans.isEmpty() || text.isEmpty()) return text
        val builder = SpannableStringBuilder(text)
        for (span in spans) {
            val s = span.start.coerceIn(0, text.length)
            val e = span.end.coerceIn(s, text.length)
            if (e <= s) continue
            val styleFlag = when {
                span.bold && span.italic -> Typeface.BOLD_ITALIC
                span.bold -> Typeface.BOLD
                span.italic -> Typeface.ITALIC
                else -> null
            }
            if (styleFlag != null) {
                builder.setSpan(StyleSpan(styleFlag), s, e, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            }
            if (span.underline) {
                builder.setSpan(UnderlineSpan(), s, e, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            }
            if (span.strikethrough) {
                builder.setSpan(StrikethroughSpan(), s, e, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            }
            span.textColorHex?.let { hex ->
                runCatching { android.graphics.Color.parseColor(hex) }.getOrNull()?.let { colorInt ->
                    builder.setSpan(ForegroundColorSpan(colorInt), s, e, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                }
            }
            span.highlightColorHex?.let { hex ->
                runCatching { android.graphics.Color.parseColor(hex) }.getOrNull()?.let { colorInt ->
                    builder.setSpan(BackgroundColorSpan(colorInt), s, e, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                }
            }
        }
        return builder
    }

    private fun decodeBitmapForPdf(uriOrRef: String?, targetWidthPx: Int): Bitmap? {
        if (uriOrRef.isNullOrBlank()) return null
        return try {
            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            val decodeOpts = { outWidth: Int ->
                BitmapFactory.Options().apply {
                    inJustDecodeBounds = false
                    inPreferredConfig = Bitmap.Config.ARGB_8888
                    inSampleSize = calculateInSampleSize(outWidth, targetWidthPx * 2)
                }
            }
            when {
                uriOrRef.startsWith("drawable://") && context != null -> {
                    val mapped = LocalMediaManager.resolveCoilModel(uriOrRef) as? Int
                    val resId = mapped ?: uriOrRef.removePrefix("drawable://").let { resName ->
                        context.resources.getIdentifier(resName, "drawable", context.packageName)
                    }.takeIf { it != 0 } ?: return null
                    BitmapFactory.decodeResource(context.resources, resId, boundsOpts)
                    BitmapFactory.decodeResource(context.resources, resId, decodeOpts(boundsOpts.outWidth))
                }
                uriOrRef.startsWith("file://") -> {
                    val path = Uri.parse(uriOrRef).path ?: return null
                    val file = File(path)
                    if (!file.exists()) return null
                    BitmapFactory.decodeFile(file.absolutePath, boundsOpts)
                    BitmapFactory.decodeFile(file.absolutePath, decodeOpts(boundsOpts.outWidth))
                }
                (uriOrRef.startsWith("content://") || uriOrRef.startsWith("android.resource://")) && context != null -> {
                    val parsed = Uri.parse(uriOrRef)
                    context.contentResolver.openInputStream(parsed)?.use { stream ->
                        BitmapFactory.decodeStream(stream, null, boundsOpts)
                    }
                    context.contentResolver.openInputStream(parsed)?.use { stream ->
                        BitmapFactory.decodeStream(stream, null, decodeOpts(boundsOpts.outWidth))
                    }
                }
                (uriOrRef.startsWith("http://") || uriOrRef.startsWith("https://")) -> {
                    var conn: java.net.HttpURLConnection? = null
                    val bytes = try {
                        conn = (java.net.URL(uriOrRef).openConnection() as java.net.HttpURLConnection).apply {
                            connectTimeout = 10_000
                            readTimeout = 15_000
                            instanceFollowRedirects = true
                        }
                        if (conn.responseCode in 200..299) conn.inputStream.use { it.readBytes() } else null
                    } catch (_: Exception) {
                        null
                    } finally {
                        conn?.disconnect()
                    }
                    if (bytes == null || bytes.isEmpty()) return null
                    BitmapFactory.decodeByteArray(bytes, 0, bytes.size, boundsOpts)
                    BitmapFactory.decodeByteArray(bytes, 0, bytes.size, decodeOpts(boundsOpts.outWidth))
                }
                else -> {
                    val rawFile = File(uriOrRef)
                    if (!rawFile.exists()) return null
                    BitmapFactory.decodeFile(rawFile.absolutePath, boundsOpts)
                    BitmapFactory.decodeFile(rawFile.absolutePath, decodeOpts(boundsOpts.outWidth))
                }
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun calculateInSampleSize(width: Int, reqWidth: Int): Int {
        var inSampleSize = 1
        if (width > reqWidth && reqWidth > 0) {
            var half = width / 2
            while (half / inSampleSize >= reqWidth) {
                inSampleSize *= 2
            }
        }
        return inSampleSize.coerceAtLeast(1)
    }

    private fun renderRichTextHtml(text: String, spans: List<TextSpanStyle>): String {
        if (text.isEmpty() || spans.isEmpty()) return escapeHtml(text)
        val boundaries = sortedSetOf(0, text.length)
        spans.forEach { sp ->
            boundaries.add(sp.start.coerceIn(0, text.length))
            boundaries.add(sp.end.coerceIn(0, text.length))
        }
        val pts = boundaries.toList()
        return buildString {
            for (i in 0 until pts.size - 1) {
                val start = pts[i]
                val end = pts[i + 1]
                if (end <= start) continue
                val active = spans.filter { it.start < end && it.end > start }
                var chunk = escapeHtml(text.substring(start, end))
                val bold = active.any { it.bold }
                val italic = active.any { it.italic }
                val underline = active.any { it.underline }
                val strike = active.any { it.strikethrough }
                val color = active.lastOrNull { it.textColorHex != null }?.textColorHex
                val bg = active.lastOrNull { it.highlightColorHex != null }?.highlightColorHex
                if (color != null || bg != null) {
                    val css = buildList {
                        color?.let { add("color:${escapeHtml(it)}") }
                        bg?.let { add("background-color:${escapeHtml(it)}") }
                    }.joinToString(";")
                    chunk = "<span style=\"$css\">$chunk</span>"
                }
                if (strike) chunk = "<s>$chunk</s>"
                if (underline) chunk = "<u>$chunk</u>"
                if (italic) chunk = "<em>$chunk</em>"
                if (bold) chunk = "<strong>$chunk</strong>"
                append(chunk)
            }
        }
    }

    private fun escapeHtml(text: String): String {
        return text
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
    }
}
