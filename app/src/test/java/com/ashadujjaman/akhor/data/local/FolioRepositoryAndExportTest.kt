package com.ashadujjaman.akhor.data.local

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.ashadujjaman.akhor.data.auth.GoogleAuthRepository
import com.ashadujjaman.akhor.data.repository.GoogleSignInResult
import com.ashadujjaman.akhor.domain.model.AuthUser
import com.ashadujjaman.akhor.domain.model.BlockType
import com.ashadujjaman.akhor.domain.model.Book
import com.ashadujjaman.akhor.domain.model.BookGenre
import com.ashadujjaman.akhor.domain.model.BookStatus
import com.ashadujjaman.akhor.domain.model.BookType
import com.ashadujjaman.akhor.domain.model.Bookmark
import com.ashadujjaman.akhor.domain.model.Chapter
import com.ashadujjaman.akhor.domain.model.ImageAsset
import com.ashadujjaman.akhor.domain.model.RichBlock
import com.ashadujjaman.akhor.domain.model.SearchResultType
import com.ashadujjaman.akhor.domain.model.TextSpanStyle
import com.ashadujjaman.akhor.domain.model.WritingEntry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.Implementation
import org.robolectric.annotation.Implements
import org.robolectric.util.ReflectionHelpers
import java.io.File
import java.io.OutputStream

private class TrackingPdfCanvas : Canvas() {
    val drawnBitmapsOnPage = mutableListOf<Bitmap>()

    override fun drawBitmap(bitmap: Bitmap, src: Rect?, dst: RectF, paint: Paint?) {
        super.drawBitmap(bitmap, src, dst, paint)
        assertFalse("Bitmap must NOT be recycled before finishPage!", bitmap.isRecycled)
        drawnBitmapsOnPage.add(bitmap)
        ShadowTestPdfDocument.totalBitmapsDrawn++
    }
}

@Implements(PdfDocument::class)
class ShadowTestPdfDocument {
    private val finishedPages = mutableListOf<PdfDocument.PageInfo>()

    @Implementation
    fun __constructor__() {
        lastPagesCount = 0
        totalBitmapsDrawn = 0
    }

    @Implementation
    fun startPage(pageInfo: PdfDocument.PageInfo): PdfDocument.Page {
        return ReflectionHelpers.callConstructor(
            PdfDocument.Page::class.java,
            ReflectionHelpers.ClassParameter.from(Canvas::class.java, TrackingPdfCanvas()),
            ReflectionHelpers.ClassParameter.from(PdfDocument.PageInfo::class.java, pageInfo),
        )
    }

    @Implementation
    fun finishPage(page: PdfDocument.Page) {
        val tracking = page.canvas as? TrackingPdfCanvas
        tracking?.drawnBitmapsOnPage?.forEach { bmp ->
            assertFalse("Bitmap on page must remain unrecycled until finishPage completes!", bmp.isRecycled)
        }
        finishedPages.add(page.info)
        lastPagesCount = finishedPages.size
    }

    @Implementation
    fun writeTo(out: OutputStream) {
        out.write("%PDF-1.4\n%Test PDF (${finishedPages.size} pages)\n".toByteArray())
    }

    @Implementation
    fun close() = Unit

    companion object {
        var lastPagesCount: Int = 0
        var totalBitmapsDrawn: Int = 0
    }
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], shadows = [ShadowTestPdfDocument::class])
class FolioRepositoryAndExportTest {

    private lateinit var context: Context
    private lateinit var db: FolioDatabase
    private lateinit var mediaManager: LocalMediaManager
    private lateinit var bookRepo: LocalBookRepository
    private lateinit var chapterRepo: LocalChapterRepository
    private lateinit var entryRepo: LocalWritingEntryRepository
    private lateinit var bookmarkRepo: LocalBookmarkRepository
    private lateinit var searchService: LocalSearchService
    private lateinit var exportService: LocalLibraryExportService

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, FolioDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        mediaManager = LocalMediaManager(context)
        bookRepo = LocalBookRepository(
            database = db,
            bookDao = db.bookDao(),
            chapterDao = db.chapterDao(),
            writingEntryDao = db.writingEntryDao(),
            imageAssetDao = db.imageAssetDao(),
            mediaManager = mediaManager,
        )
        chapterRepo = LocalChapterRepository(
            database = db,
            chapterDao = db.chapterDao(),
            bookDao = db.bookDao(),
            writingEntryDao = db.writingEntryDao(),
            imageAssetDao = db.imageAssetDao(),
            mediaManager = mediaManager,
        )
        entryRepo = LocalWritingEntryRepository(
            database = db,
            entryDao = db.writingEntryDao(),
            bookDao = db.bookDao(),
            chapterDao = db.chapterDao(),
            imageAssetDao = db.imageAssetDao(),
            mediaManager = mediaManager,
        )
        bookmarkRepo = LocalBookmarkRepository(db.bookmarkDao())
        searchService = LocalSearchService(
            db.bookDao(),
            db.chapterDao(),
            db.writingEntryDao(),
            db.bookmarkDao(),
        )
        exportService = LocalLibraryExportService(
            database = db,
            bookDao = db.bookDao(),
            chapterDao = db.chapterDao(),
            entryDao = db.writingEntryDao(),
            bookmarkDao = db.bookmarkDao(),
            context = context,
        )
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `reorderChapters and deleteChapter maintain sequential chapter numbering`() = runTest {
        val book = Book(id = "b1", title = "Test Book", status = BookStatus.IN_PROGRESS)
        bookRepo.upsertBook(book)
        chapterRepo.upsertChapter(Chapter(id = "c1", bookId = "b1", title = "One", chapterNumber = 1))
        chapterRepo.upsertChapter(Chapter(id = "c2", bookId = "b1", title = "Two", chapterNumber = 2))
        chapterRepo.upsertChapter(Chapter(id = "c3", bookId = "b1", title = "Three", chapterNumber = 3))

        chapterRepo.reorderChapters("b1", listOf("c3", "c1", "c2"))
        val reordered = chapterRepo.getChaptersForBook("b1")
        assertEquals(listOf("c3", "c1", "c2"), reordered.map { it.id })
        assertEquals(listOf(1, 2, 3), reordered.map { it.chapterNumber })

        chapterRepo.deleteChapter("c1")
        val afterDelete = chapterRepo.getChaptersForBook("b1")
        assertEquals(listOf("c3", "c2"), afterDelete.map { it.id })
        assertEquals(listOf(1, 2), afterDelete.map { it.chapterNumber })
    }

    @Test
    fun `deleteBook cleans up unreferenced owned media files while keeping shared ones`() = runTest {
        val mediaDir = File(context.filesDir, "folio_media").apply { mkdirs() }
        val uniqueFile = File(mediaDir, "unique_cover.jpg").apply { writeText("img1") }
        val sharedFile = File(mediaDir, "shared_inline.jpg").apply { writeText("img2") }
        val uniqueUri = Uri.fromFile(uniqueFile).toString()
        val sharedUri = Uri.fromFile(sharedFile).toString()

        bookRepo.upsertBook(Book(id = "b_del", title = "Delete Me", coverImageUri = uniqueUri))
        chapterRepo.upsertChapter(
            Chapter(
                id = "c_del",
                bookId = "b_del",
                title = "Ch 1",
                chapterNumber = 1,
                blocks = listOf(RichBlock.imageBlock(sharedUri)),
            )
        )
        db.imageAssetDao().upsert(
            ImageAsset(id = "a1", bookId = "b_del", localUri = uniqueUri, fileName = "unique_cover.jpg").toEntity()
        )
        // Entry still references sharedUri
        entryRepo.upsertEntry(
            WritingEntry(id = "e_keep", title = "Keep", blocks = listOf(RichBlock.imageBlock(sharedUri)))
        )

        bookRepo.deleteBook("b_del")

        assertFalse(uniqueFile.exists())
        assertTrue(sharedFile.exists())
        assertTrue(db.imageAssetDao().getImagesForBookOnce("b_del").isEmpty())
    }

    @Test
    fun `search finds matches across books, chapters, entries, and bookmarks`() = runTest {
        bookRepo.upsertBook(Book(id = "b1", title = "বর্ষার চিঠি", description = "নীরব গল্প"))
        chapterRepo.upsertChapter(
            Chapter(
                id = "c1",
                bookId = "b1",
                title = "প্রথম সন্ধ্যা",
                chapterNumber = 1,
                blocks = listOf(RichBlock(text = "রেলস্টেশনের শেষ ট্রেন চলে গেল।")),
            )
        )
        entryRepo.upsertEntry(
            WritingEntry(
                id = "e1",
                title = "রেলস্টেশনের নোট",
                blocks = listOf(RichBlock(text = "ছোট্ট দৃশ্য")),
            )
        )
        bookmarkRepo.upsertBookmark(
            Bookmark(
                id = "bm1",
                bookId = "b1",
                chapterId = "c1",
                bookTitle = "বর্ষার চিঠি",
                chapterTitle = "প্রথম সন্ধ্যা",
                note = "রেলস্টেশনের বর্ণনা বাড়াতে হবে",
            )
        )

        val results = searchService.search("রেলস্টেশন")
        val types = results.map { it.type }.toSet()
        assertTrue(SearchResultType.CHAPTER in types)
        assertTrue(SearchResultType.ENTRY in types)
        assertTrue(SearchResultType.BOOKMARK in types)
    }

    @Test
    fun `exportBookAsHtml, exportBookAsPdfBytes, and JSON backup import-export work`() = runTest {
        val manyParagraphs = List(80) {
            RichBlock(type = BlockType.PARAGRAPH, text = "Paragraph number $it in a multi-page literary manuscript.")
        }
        bookRepo.upsertBook(Book(id = "b1", title = "নীল আকাশ", subtitle = "Sub", authorName = "Author"))
        chapterRepo.upsertChapter(
            Chapter(
                id = "c1",
                bookId = "b1",
                title = "Chapter One",
                chapterNumber = 1,
                blocks = listOf(
                    RichBlock(
                        type = BlockType.PARAGRAPH,
                        text = "Bold Italic Text",
                        spans = listOf(
                            TextSpanStyle(start = 0, end = 4, bold = true),
                            TextSpanStyle(start = 5, end = 11, italic = true),
                        ),
                    ),
                    RichBlock(type = BlockType.BULLET_LIST, text = "Item A"),
                    RichBlock(type = BlockType.BULLET_LIST, text = "Item B"),
                ) + manyParagraphs,
            )
        )

        val html = exportService.exportBookAsHtml("b1")
        assertNotNull(html)
        assertTrue(html!!.contains("<strong>Bold</strong>"))
        assertTrue(html.contains("<em>Italic</em>"))
        assertTrue(html.contains("<ul>\n<li>Item A</li>\n<li>Item B</li>\n</ul>") || html.contains("<ul>"))

        val pdfBytes = exportService.exportBookAsPdfBytes("b1")
        assertNotNull(pdfBytes)
        assertTrue(pdfBytes!!.isNotEmpty())
        assertEquals("%PDF", String(pdfBytes.copyOfRange(0, 4)))
        assertTrue(
            "Expected multi-page pagination, got ${ShadowTestPdfDocument.lastPagesCount}",
            ShadowTestPdfDocument.lastPagesCount >= 2,
        )

        val backupJson = exportService.exportLibraryBackupJson()
        bookRepo.deleteAllBooks()
        assertTrue(bookRepo.getBookById("b1") == null)

        val importResult = exportService.importLibraryBackupJson(backupJson)
        assertTrue(importResult.isSuccess)
        assertEquals(1, importResult.getOrNull())
        assertNotNull(bookRepo.getBookById("b1"))
        assertEquals(1, chapterRepo.getChaptersForBook("b1").size)
    }

    @Test
    fun `updating book details preserves all existing chapters and bookmarks`() = runTest {
        val book = Book(
            id = "b_preserve",
            title = "নীল আকাশের নিচে",
            subtitle = "একটি বর্ষার উপন্যাস",
            genre = BookGenre.ROMANCE,
            bookType = BookType.NOVEL,
            status = BookStatus.IN_PROGRESS,
            lastReadChapterId = "c2",
            lastReadProgress = 0.64f,
        )
        bookRepo.upsertBook(book)
        chapterRepo.upsertChapter(
            Chapter(
                id = "c1",
                bookId = "b_preserve",
                title = "প্রথম দেখা",
                chapterNumber = 1,
                blocks = listOf(RichBlock(text = "অধ্যায় একের গল্প।")),
            )
        )
        chapterRepo.upsertChapter(
            Chapter(
                id = "c2",
                bookId = "b_preserve",
                title = "শেষ বিকেলের বৃষ্টি",
                chapterNumber = 2,
                blocks = listOf(RichBlock(text = "অধ্যায় দুইয়ের গল্প।")),
            )
        )
        bookmarkRepo.upsertBookmark(
            Bookmark(
                id = "bm1",
                bookId = "b_preserve",
                chapterId = "c2",
                bookTitle = book.title,
                chapterTitle = "শেষ বিকেলের বৃষ্টি",
                positionPercent = 0.64f,
            )
        )

        // Simulate editing metadata / cover / bookType / status from Book Details
        bookRepo.upsertBook(
            book.copy(
                title = "নীল আকাশের নিচে (পরিমার্জিত)",
                bookType = BookType.SHORT_STORY,
                status = BookStatus.COMPLETED,
                updatedAt = System.currentTimeMillis(),
            )
        )

        val updatedBook = bookRepo.getBookById("b_preserve")
        assertNotNull(updatedBook)
        assertEquals("নীল আকাশের নিচে (পরিমার্জিত)", updatedBook!!.title)
        assertEquals(BookType.SHORT_STORY, updatedBook.bookType)
        assertEquals(0.64f, updatedBook.lastReadProgress, 0.001f)

        val preservedChapters = chapterRepo.getChaptersForBook("b_preserve")
        assertEquals(listOf("c1", "c2"), preservedChapters.map { it.id })
        assertEquals("অধ্যায় একের গল্প।", preservedChapters[0].blocks.first().text)

        val preservedBookmarks = db.bookmarkDao().getAllBookmarksOnce().filter { it.bookId == "b_preserve" }
        assertEquals(1, preservedBookmarks.size)
        assertEquals("bm1", preservedBookmarks.first().id)
    }

    @Test
    fun `optional auth persists Google account and safe fallback without google-services config`() = runTest {
        val settingsRepo = DataStoreSettingsRepository(context)
        val initial = settingsRepo.preferencesFlow.first()
        assertFalse(initial.authUser.isSignedIn)

        val googleUser = AuthUser(
            uid = "google_123",
            displayName = "Hanif Writer",
            email = "hanif@example.com",
            photoUrl = "https://example.com/avatar.png",
            isSignedIn = true,
        )
        settingsRepo.setAuthUser(googleUser)
        val afterLogin = settingsRepo.preferencesFlow.first()
        assertTrue(afterLogin.authUser.isSignedIn)
        assertTrue(afterLogin.hasCompletedAuthPrompt)
        assertEquals("Hanif Writer", afterLogin.authUser.displayName)
        assertEquals("hanif@example.com", afterLogin.authUser.email)

        // Signing out keeps hasCompletedAuthPrompt=true so user stays unblocked in Guest Mode
        settingsRepo.setAuthUser(AuthUser(isSignedIn = false))
        val afterLogout = settingsRepo.preferencesFlow.first()
        assertFalse(afterLogout.authUser.isSignedIn)
        assertTrue(afterLogout.hasCompletedAuthPrompt)

        // Without google-services.json/WEB_CLIENT_ID, GoogleAuthRepository fails gracefully instead of crashing
        val authRepo = GoogleAuthRepository(context)
        if (!authRepo.isGoogleSignInConfigured()) {
            val result = authRepo.signInWithGoogle(context)
            assertTrue(result is GoogleSignInResult.Error)
            assertTrue((result as GoogleSignInResult.Error).needsConfig)
        }
    }

    @Test
    fun `book lock preserves genre and DataStore PIN hashes validate on enable change and disable`() = runTest {
        val book = Book(
            id = "b_lock_test",
            title = "Secret Romance",
            genre = BookGenre.ROMANCE,
            bookType = BookType.NOVEL,
            status = BookStatus.IN_PROGRESS,
        )
        bookRepo.upsertBook(book)
        bookRepo.setBookLocked("b_lock_test", true)

        val lockedBook = bookRepo.getBookById("b_lock_test")!!
        assertTrue(lockedBook.isLocked)
        assertEquals(BookGenre.ROMANCE, lockedBook.genre)
        assertEquals(BookType.NOVEL, lockedBook.bookType)

        bookRepo.setBookLocked("b_lock_test", false)
        val unlockedBook = bookRepo.getBookById("b_lock_test")!!
        assertFalse(unlockedBook.isLocked)
        assertEquals(BookGenre.ROMANCE, unlockedBook.genre)

        val settingsRepo = DataStoreSettingsRepository(context)
        settingsRepo.enableLockWithPin("1234")
        val afterEnable = settingsRepo.preferencesFlow.first()
        assertTrue(afterEnable.isLockEnabled)
        assertTrue(afterEnable.hasLockPin)

        assertTrue(settingsRepo.verifyLockPin("1234"))
        assertFalse(settingsRepo.verifyLockPin("9999"))

        assertFalse(settingsRepo.changeLockPin("0000", "5678"))
        assertTrue(settingsRepo.changeLockPin("1234", "5678"))
        assertTrue(settingsRepo.verifyLockPin("5678"))
        assertFalse(settingsRepo.verifyLockPin("1234"))

        assertFalse(settingsRepo.disableLockWithPin("1234"))
        assertTrue(settingsRepo.disableLockWithPin("5678"))
        val afterDisable = settingsRepo.preferencesFlow.first()
        assertFalse(afterDisable.isLockEnabled)
        assertFalse(afterDisable.hasLockPin)
    }

    @Test
    fun `pdf export includes book cover image and inline chapter images without premature recycling`() = runTest {
        val localImg = File(context.filesDir, "story_inline_sample.png")
        Bitmap.createBitmap(120, 80, Bitmap.Config.ARGB_8888).also { bmp ->
            localImg.outputStream().use { out ->
                bmp.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            bmp.recycle()
        }
        val localFileUri = Uri.fromFile(localImg).toString()

        bookRepo.upsertBook(
            Book(
                id = "b_pdf_img",
                title = "Illustrated Story",
                coverImageUri = LocalMediaManager.DRAWABLE_COVER_BOTANICAL,
                status = BookStatus.IN_PROGRESS,
            )
        )
        chapterRepo.upsertChapter(
            Chapter(
                id = "c_pdf_1",
                bookId = "b_pdf_img",
                title = "Rainy Afternoon",
                chapterNumber = 1,
                blocks = listOf(
                    RichBlock(text = "Opening scene with cover and inline illustrations."),
                    RichBlock.imageBlock(uri = LocalMediaManager.DRAWABLE_RAINY_WINDOW, caption = "Bundled scene"),
                    RichBlock.imageBlock(uri = localFileUri, caption = "User photo"),
                ),
            )
        )

        val pdfBytes = exportService.exportBookAsPdfBytes("b_pdf_img")
        assertNotNull(pdfBytes)
        assertTrue(pdfBytes!!.isNotEmpty())
        assertEquals(
            "Expected cover image + 2 inline chapter images (3 bitmaps) drawn into PDF",
            3,
            ShadowTestPdfDocument.totalBitmapsDrawn,
        )
    }
}
