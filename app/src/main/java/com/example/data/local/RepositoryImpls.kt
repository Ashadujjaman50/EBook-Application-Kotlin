package com.example.data.local

import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import com.example.data.repository.BookRepository
import com.example.data.repository.BookmarkRepository
import com.example.data.repository.ChapterRepository
import com.example.data.repository.ImageRepository
import com.example.data.repository.LibraryExportService
import com.example.data.repository.SearchService
import com.example.data.repository.WritingEntryRepository
import com.example.domain.model.BlockType
import com.example.domain.model.Book
import com.example.domain.model.BookWithStats
import com.example.domain.model.Bookmark
import com.example.domain.model.Chapter
import com.example.domain.model.ImageAsset
import com.example.domain.model.RichBlock
import com.example.domain.model.RichContentSerializer
import com.example.domain.model.RichContentUtils
import com.example.domain.model.SearchResult
import com.example.domain.model.SearchResultType
import com.example.domain.model.StorageUsageStats
import com.example.domain.model.WritingEntry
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

class LocalBookRepository(
    private val bookDao: BookDao,
    private val chapterDao: ChapterDao,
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
        bookDao.upsert(book.toEntity())
    }

    override suspend fun updateReadingPosition(bookId: String, chapterId: String, progress: Float) {
        bookDao.updateReadingPosition(bookId, chapterId, progress.coerceIn(0f, 1f))
    }

    override suspend fun updateLastEditedChapter(bookId: String, chapterId: String) {
        bookDao.updateLastEditedChapter(bookId, chapterId, System.currentTimeMillis())
    }

    override suspend fun deleteBook(bookId: String) {
        bookDao.deleteById(bookId)
    }

    override suspend fun deleteAllBooks() {
        bookDao.deleteAll()
    }
}

class LocalChapterRepository(
    private val chapterDao: ChapterDao,
    private val bookDao: BookDao,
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
        chapterDao.upsert(chapter.toEntity())
        bookDao.touchBook(chapter.bookId, System.currentTimeMillis())
    }

    override suspend fun saveChapterContent(
        chapterId: String,
        title: String,
        blocks: List<RichBlock>,
    ) {
        val now = System.currentTimeMillis()
        val json = RichContentSerializer.toJson(blocks)
        val words = RichContentUtils.countWords(blocks)
        val chars = RichContentUtils.countCharacters(blocks)
        chapterDao.updateContent(chapterId, title, json, words, chars, now)
        val existing = chapterDao.getChapterById(chapterId)
        if (existing != null) {
            bookDao.updateLastEditedChapter(existing.bookId, chapterId, now)
        }
    }

    override suspend fun reorderChapters(bookId: String, orderedChapterIds: List<String>) {
        orderedChapterIds.forEachIndexed { index, id ->
            chapterDao.updateChapterNumber(id, index + 1)
        }
        bookDao.touchBook(bookId, System.currentTimeMillis())
    }

    override suspend fun markChapterRead(chapterId: String, isRead: Boolean) {
        chapterDao.markRead(chapterId, isRead)
    }

    override suspend fun deleteChapter(chapterId: String) {
        val chapter = chapterDao.getChapterById(chapterId) ?: return
        chapterDao.deleteById(chapterId)
        val remaining = chapterDao.getChaptersForBookOnce(chapter.bookId)
        remaining.forEachIndexed { idx, ch ->
            chapterDao.updateChapterNumber(ch.id, idx + 1)
        }
        bookDao.touchBook(chapter.bookId, System.currentTimeMillis())
    }
}

class LocalWritingEntryRepository(
    private val entryDao: WritingEntryDao,
) : WritingEntryRepository {

    override fun observeAllEntries(): Flow<List<WritingEntry>> =
        entryDao.observeAllEntries().map { list -> list.map { it.toDomain() } }

    override suspend fun getEntryById(entryId: String): WritingEntry? =
        entryDao.getEntryById(entryId)?.toDomain()

    override suspend fun upsertEntry(entry: WritingEntry) {
        entryDao.upsert(entry.toEntity())
    }

    override suspend fun saveEntryContent(
        entryId: String,
        title: String,
        blocks: List<RichBlock>,
    ) {
        val now = System.currentTimeMillis()
        val json = RichContentSerializer.toJson(blocks)
        val words = RichContentUtils.countWords(blocks)
        entryDao.updateContent(entryId, title, json, words, now)
    }

    override suspend fun reorderEntries(orderedIds: List<String>) {
        orderedIds.forEachIndexed { index, id ->
            entryDao.updateSortOrder(id, index)
        }
    }

    override suspend fun deleteEntry(entryId: String) {
        entryDao.deleteById(entryId)
    }

    override suspend fun deleteAllEntries() {
        entryDao.deleteAll()
    }
}

class LocalImageRepository(
    private val imageAssetDao: ImageAssetDao,
    private val bookDao: BookDao,
    private val mediaManager: LocalMediaManager,
) : ImageRepository {

    override fun observeAllImages(): Flow<List<ImageAsset>> =
        imageAssetDao.observeAllImages().map { list -> list.map { it.toDomain() } }

    override suspend fun importFromUri(
        sourceUri: Uri,
        bookId: String?,
        chapterId: String?,
    ): ImageAsset? {
        val imported = mediaManager.copyUriToPrivateStorage(sourceUri) ?: return null
        val asset = ImageAsset(
            id = UUID.randomUUID().toString(),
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

    override suspend fun registerExistingFile(
        filePath: String,
        bookId: String?,
        chapterId: String?,
    ): ImageAsset? {
        val file = File(filePath)
        val imported = mediaManager.promoteCameraFileToPrivateStorage(file) ?: return null
        val asset = ImageAsset(
            id = UUID.randomUUID().toString(),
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
        val assets = imageAssetDao.getAllImagesOnce()
        val match = assets.find { it.id == assetId }
        if (match != null) {
            mediaManager.deleteLocalUriIfOwned(match.localUri)
            imageAssetDao.deleteById(assetId)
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
        bookmarkDao.upsert(bookmark.toEntity())
    }

    override suspend fun deleteBookmark(bookmarkId: String) {
        bookmarkDao.deleteById(bookmarkId)
    }

    override suspend fun deleteAllBookmarks() {
        bookmarkDao.deleteAll()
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
    private val bookDao: BookDao,
    private val chapterDao: ChapterDao,
    private val entryDao: WritingEntryDao,
    private val bookmarkDao: BookmarkDao,
) : LibraryExportService {

    private val moshi = Moshi.Builder().build()
    private val backupAdapter = moshi.adapter(FolioBackupPayload::class.java).indent("  ")

    override suspend fun exportLibraryBackupJson(): String = withContext(Dispatchers.IO) {
        val payload = FolioBackupPayload(
            books = bookDao.getAllBooksOnce().map { it.toDomain() },
            chapters = chapterDao.getAllChaptersOnce().map { it.toDomain() },
            entries = entryDao.getAllEntriesOnce().map { it.toDomain() },
            bookmarks = bookmarkDao.getAllBookmarksOnce().map { it.toDomain() },
        )
        backupAdapter.toJson(payload)
    }

    override suspend fun importLibraryBackupJson(json: String): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val payload = backupAdapter.fromJson(json)
                ?: throw IllegalArgumentException("Invalid Folio backup file.")
            payload.books.forEach { bookDao.upsert(it.toEntity()) }
            payload.chapters.forEach { chapterDao.upsert(it.toEntity()) }
            payload.entries.forEach { entryDao.upsert(it.toEntity()) }
            payload.bookmarks.forEach { bookmarkDao.upsert(it.toEntity()) }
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
                "<style>body{font-family:Georgia,serif;background:#F7F5F0;color:#242321;" +
                    "max-width:700px;margin:48px auto;padding:0 24px;line-height:1.8;}" +
                    "h1,h2,h3{color:#5C4778;}blockquote{border-left:3px solid #C49A67;padding-left:16px;" +
                    "font-style:italic;color:#555;}figure{margin:24px 0;text-align:center;}" +
                    "figcaption{font-size:0.9em;color:#77736E;margin-top:8px;}hr{border:none;" +
                    "border-top:1px solid #E8E4DE;margin:32px 0;}</style></head><body>"
            )
            appendLine("<h1>${escapeHtml(book.title)}</h1>")
            if (book.subtitle.isNotBlank()) appendLine("<p><em>${escapeHtml(book.subtitle)}</em></p>")
            appendLine("<p>By ${escapeHtml(book.authorName.ifBlank { "Me" })}</p><hr/>")
            for (chapter in chapters) {
                appendLine("<section><h2>${escapeHtml(chapter.title)}</h2>")
                for (block in chapter.blocks) {
                    val align = block.alignment.name.lowercase()
                    when (block.type) {
                        BlockType.HEADING_1 -> appendLine("<h1 style=\"text-align:$align\">${escapeHtml(block.text)}</h1>")
                        BlockType.HEADING_2 -> appendLine("<h2 style=\"text-align:$align\">${escapeHtml(block.text)}</h2>")
                        BlockType.HEADING_3 -> appendLine("<h3 style=\"text-align:$align\">${escapeHtml(block.text)}</h3>")
                        BlockType.BLOCKQUOTE -> appendLine("<blockquote>${escapeHtml(block.text)}</blockquote>")
                        BlockType.BULLET_LIST -> appendLine("<ul><li>${escapeHtml(block.text)}</li></ul>")
                        BlockType.ORDERED_LIST -> appendLine("<ol><li>${escapeHtml(block.text)}</li></ol>")
                        BlockType.DIVIDER -> appendLine("<hr/>")
                        BlockType.IMAGE -> {
                            appendLine("<figure><p>[Embedded Image]</p>")
                            if (!block.imageCaption.isNullOrBlank()) {
                                appendLine("<figcaption>${escapeHtml(block.imageCaption)}</figcaption>")
                            }
                            appendLine("</figure>")
                        }
                        BlockType.PARAGRAPH -> appendLine("<p style=\"text-align:$align\">${escapeHtml(block.text)}</p>")
                    }
                }
                appendLine("</section><hr/>")
            }
            appendLine("</body></html>")
        }
    }

    override suspend fun exportBookAsPdfBytes(bookId: String): ByteArray? = withContext(Dispatchers.IO) {
        val book = bookDao.getBookById(bookId)?.toDomain() ?: return@withContext null
        val chapters = chapterDao.getChaptersForBookOnce(bookId).map { it.toDomain() }

        val pdf = PdfDocument()
        val pageWidth = 595
        val pageHeight = 842
        val margin = 52
        val contentWidth = pageWidth - margin * 2

        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 22f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            color = android.graphics.Color.parseColor("#242321")
        }
        val subtitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 13f
            typeface = Typeface.create(Typeface.SERIF, Typeface.ITALIC)
            color = android.graphics.Color.parseColor("#77736E")
        }
        val headingPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 16f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            color = android.graphics.Color.parseColor("#5C4778")
        }
        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 12f
            typeface = Typeface.SERIF
            color = android.graphics.Color.parseColor("#242321")
        }

        var pageNum = 1
        var page = pdf.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
        var canvas = page.canvas
        var y = margin.toFloat()

        fun ensureSpace(neededHeight: Float) {
            if (y + neededHeight > pageHeight - margin) {
                pdf.finishPage(page)
                pageNum++
                page = pdf.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
                canvas = page.canvas
                y = margin.toFloat()
            }
        }

        fun drawWrappedText(text: String, paint: TextPaint, spacingAfter: Float) {
            if (text.isBlank()) return
            val layout = StaticLayout.Builder.obtain(text, 0, text.length, paint, contentWidth)
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setLineSpacing(4f, 1.2f)
                .build()
            ensureSpace(layout.height.toFloat())
            canvas.save()
            canvas.translate(margin.toFloat(), y)
            layout.draw(canvas)
            canvas.restore()
            y += layout.height + spacingAfter
        }

        drawWrappedText(book.title, titlePaint, 8f)
        if (book.subtitle.isNotBlank()) drawWrappedText(book.subtitle, subtitlePaint, 6f)
        drawWrappedText("By ${book.authorName.ifBlank { "Me" }}", subtitlePaint, 24f)

        for (chapter in chapters) {
            drawWrappedText("Chapter ${chapter.chapterNumber} — ${chapter.title}", headingPaint, 14f)
            for (block in chapter.blocks) {
                when (block.type) {
                    BlockType.HEADING_1, BlockType.HEADING_2, BlockType.HEADING_3 ->
                        drawWrappedText(block.text, headingPaint, 10f)
                    BlockType.DIVIDER -> {
                        ensureSpace(20f)
                        y += 12f
                    }
                    BlockType.IMAGE -> {
                        val caption = block.imageCaption?.ifBlank { "Illustration" } ?: "Illustration"
                        drawWrappedText("[Image: $caption]", subtitlePaint, 12f)
                    }
                    else -> drawWrappedText(block.text, bodyPaint, 12f)
                }
            }
            y += 16f
        }

        pdf.finishPage(page)
        val out = ByteArrayOutputStream()
        pdf.writeTo(out)
        pdf.close()
        out.toByteArray()
    }

    private fun escapeHtml(text: String): String {
        return text
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
    }
}
