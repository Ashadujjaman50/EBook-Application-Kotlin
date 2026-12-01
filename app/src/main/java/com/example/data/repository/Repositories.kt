package com.example.data.repository

import android.net.Uri
import com.example.domain.model.AppPreferences
import com.example.domain.model.AppThemeMode
import com.example.domain.model.Book
import com.example.domain.model.BookWithStats
import com.example.domain.model.Bookmark
import com.example.domain.model.Chapter
import com.example.domain.model.ImageAsset
import com.example.domain.model.LibrarySortOption
import com.example.domain.model.LibraryViewMode
import com.example.domain.model.ReadingPreferences
import com.example.domain.model.RichBlock
import com.example.domain.model.SearchResult
import com.example.domain.model.StorageUsageStats
import com.example.domain.model.WritingEntry
import kotlinx.coroutines.flow.Flow

interface BookRepository {
    fun observeAllBooks(): Flow<List<Book>>
    fun observeBooksWithStats(): Flow<List<BookWithStats>>
    fun observeBook(bookId: String): Flow<Book?>
    suspend fun getBookById(bookId: String): Book?
    suspend fun upsertBook(book: Book)
    suspend fun updateReadingPosition(bookId: String, chapterId: String, progress: Float)
    suspend fun updateLastEditedChapter(bookId: String, chapterId: String)
    suspend fun deleteBook(bookId: String)
    suspend fun deleteAllBooks()
}

interface ChapterRepository {
    fun observeChaptersForBook(bookId: String): Flow<List<Chapter>>
    fun observeAllChapters(): Flow<List<Chapter>>
    suspend fun getChapterById(chapterId: String): Chapter?
    suspend fun getChaptersForBook(bookId: String): List<Chapter>
    suspend fun upsertChapter(chapter: Chapter)
    suspend fun saveChapterContent(chapterId: String, title: String, blocks: List<RichBlock>)
    suspend fun reorderChapters(bookId: String, orderedChapterIds: List<String>)
    suspend fun markChapterRead(chapterId: String, isRead: Boolean)
    suspend fun deleteChapter(chapterId: String)
}

interface WritingEntryRepository {
    fun observeAllEntries(): Flow<List<WritingEntry>>
    suspend fun getEntryById(entryId: String): WritingEntry?
    suspend fun upsertEntry(entry: WritingEntry)
    suspend fun saveEntryContent(entryId: String, title: String, blocks: List<RichBlock>)
    suspend fun reorderEntries(orderedIds: List<String>)
    suspend fun deleteEntry(entryId: String)
    suspend fun deleteAllEntries()
}

interface ImageRepository {
    fun observeAllImages(): Flow<List<ImageAsset>>
    suspend fun importFromUri(sourceUri: Uri, bookId: String?, chapterId: String?): ImageAsset?
    suspend fun registerExistingFile(filePath: String, bookId: String?, chapterId: String?): ImageAsset?
    suspend fun deleteImageAsset(assetId: String)
    suspend fun calculateStorageUsage(): StorageUsageStats
}

interface BookmarkRepository {
    fun observeAllBookmarks(): Flow<List<Bookmark>>
    fun observeBookmarksForBook(bookId: String): Flow<List<Bookmark>>
    suspend fun upsertBookmark(bookmark: Bookmark)
    suspend fun deleteBookmark(bookmarkId: String)
    suspend fun deleteAllBookmarks()
}

interface SettingsRepository {
    val preferencesFlow: Flow<AppPreferences>
    suspend fun setAppThemeMode(mode: AppThemeMode)
    suspend fun updateReadingPreferences(prefs: ReadingPreferences)
    suspend fun setDefaultLibrarySort(sort: LibrarySortOption)
    suspend fun setLibraryViewMode(mode: LibraryViewMode)
    suspend fun setLastRead(bookId: String, chapterId: String)
    suspend fun setLastEdited(bookId: String, chapterId: String)
    suspend fun setAuthorDisplayName(name: String)
    suspend fun isSampleSeeded(): Boolean
    suspend fun setSampleSeeded(seeded: Boolean)
}

interface SearchService {
    suspend fun search(query: String): List<SearchResult>
}

interface LibraryExportService {
    suspend fun exportLibraryBackupJson(): String
    suspend fun importLibraryBackupJson(json: String): Result<Int>
    suspend fun exportBookAsHtml(bookId: String): String?
    suspend fun exportBookAsText(bookId: String): String?
    suspend fun exportBookAsPdfBytes(bookId: String): ByteArray?
}
