package com.ashadujjaman.akhor.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import com.ashadujjaman.akhor.domain.model.AppPreferences
import com.ashadujjaman.akhor.domain.model.AppThemeMode
import com.ashadujjaman.akhor.domain.model.AuthUser
import com.ashadujjaman.akhor.domain.model.Book
import com.ashadujjaman.akhor.domain.model.BookWithStats
import com.ashadujjaman.akhor.domain.model.Bookmark
import com.ashadujjaman.akhor.domain.model.Chapter
import com.ashadujjaman.akhor.domain.model.ImageAsset
import com.ashadujjaman.akhor.domain.model.LibrarySortOption
import com.ashadujjaman.akhor.domain.model.LibraryViewMode
import com.ashadujjaman.akhor.domain.model.ReadingPreferences
import com.ashadujjaman.akhor.domain.model.RichBlock
import com.ashadujjaman.akhor.domain.model.SearchResult
import com.ashadujjaman.akhor.domain.model.StorageUsageStats
import com.ashadujjaman.akhor.domain.model.WritingEntry
import kotlinx.coroutines.flow.Flow

interface BookRepository {
    fun observeAllBooks(): Flow<List<Book>>
    fun observeBooksWithStats(): Flow<List<BookWithStats>>
    fun observeBook(bookId: String): Flow<Book?>
    suspend fun getBookById(bookId: String): Book?
    suspend fun upsertBook(book: Book)
    suspend fun updateReadingPosition(bookId: String, chapterId: String, progress: Float)
    suspend fun updateLastEditedChapter(bookId: String, chapterId: String)
    suspend fun setBookLocked(bookId: String, isLocked: Boolean)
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
    fun observeGalleryImages(): Flow<List<ImageAsset>>
    suspend fun importFromUri(sourceUri: Uri, bookId: String?, chapterId: String?, userId: String = "local_user"): ImageAsset?
    suspend fun saveGalleryBitmap(bitmap: Bitmap, displayName: String? = null, userId: String = "local_user"): ImageAsset?
    suspend fun updateGalleryBitmap(assetId: String, bitmap: Bitmap, displayName: String? = null): ImageAsset?
    suspend fun registerExistingFile(filePath: String, bookId: String?, chapterId: String?, userId: String = "local_user"): ImageAsset?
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
    suspend fun updateReadingPreferences(prefs: ReadingPreferences, preserveTimestamp: Boolean = false)
    suspend fun setDefaultLibrarySort(sort: LibrarySortOption)
    suspend fun setLibraryViewMode(mode: LibraryViewMode)
    suspend fun setLastRead(bookId: String, chapterId: String)
    suspend fun setLastEdited(bookId: String, chapterId: String)
    suspend fun setAuthorDisplayName(name: String)
    suspend fun setAuthUser(user: AuthUser)
    suspend fun setAuthPromptCompleted(completed: Boolean)
    suspend fun enableLockWithPin(pin: String)
    suspend fun verifyLockPin(pin: String): Boolean
    suspend fun disableLockWithPin(pin: String): Boolean
    suspend fun changeLockPin(currentPin: String, newPin: String): Boolean
    suspend fun getLockPinHash(): String?
    suspend fun applyRemoteLockState(enabled: Boolean, pinHash: String?)
    suspend fun isSampleSeeded(): Boolean
    suspend fun setSampleSeeded(seeded: Boolean)
    suspend fun getLastSyncServerTime(uid: String): Long
    suspend fun setLastSyncServerTime(uid: String, serverTime: Long)
}

sealed class GoogleSignInResult {
    data class Success(val user: AuthUser) : GoogleSignInResult()
    data object Cancelled : GoogleSignInResult()
    data class Error(val message: String, val needsConfig: Boolean = false) : GoogleSignInResult()
}

interface AuthRepository {
    fun isGoogleSignInConfigured(): Boolean
    suspend fun signInWithGoogle(activityContext: Context): GoogleSignInResult
    suspend fun signOut()
    fun currentSignedInUser(): AuthUser?
    suspend fun getIdToken(forceRefresh: Boolean = false): String?
}

interface SearchService {
    suspend fun search(query: String): List<SearchResult>
}

interface LibraryExportService {
    suspend fun exportLibraryBackupJson(includeLocked: Boolean = true): String
    suspend fun importLibraryBackupJson(json: String): Result<Int>
    suspend fun exportBookAsHtml(bookId: String): String?
    suspend fun exportBookAsText(bookId: String): String?
    suspend fun exportBookAsPdfBytes(bookId: String): ByteArray?
}
