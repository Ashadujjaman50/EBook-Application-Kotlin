package com.ashadujjaman.akhor.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface BookDao {
    @Query("SELECT * FROM books WHERE isDeleted = 0 ORDER BY updatedAt DESC")
    fun observeAllBooks(): Flow<List<BookEntity>>

    @Query("SELECT * FROM books WHERE id = :bookId AND isDeleted = 0 LIMIT 1")
    fun observeBook(bookId: String): Flow<BookEntity?>

    @Query("SELECT * FROM books WHERE id = :bookId AND isDeleted = 0 LIMIT 1")
    suspend fun getBookById(bookId: String): BookEntity?

    @Query("SELECT * FROM books WHERE id = :bookId LIMIT 1")
    suspend fun getBookByIdIncludingDeleted(bookId: String): BookEntity?

    @Query("SELECT * FROM books WHERE isDeleted = 0 ORDER BY updatedAt DESC")
    suspend fun getAllBooksOnce(): List<BookEntity>

    @Query("SELECT * FROM books WHERE syncStatus != 'SYNCED'")
    suspend fun getPendingSync(): List<BookEntity>

    @Query("SELECT id FROM books WHERE userId = :uid")
    suspend fun getBookIdsForUser(uid: String): List<String>

    @Upsert
    suspend fun upsert(book: BookEntity)

    @Query(
        "UPDATE books SET lastReadChapterId = :chapterId, lastReadProgress = :progress, " +
            "updatedAt = :updatedAt, syncStatus = 'PENDING_UPSERT' WHERE id = :bookId AND isDeleted = 0"
    )
    suspend fun updateReadingPosition(
        bookId: String,
        chapterId: String,
        progress: Float,
        updatedAt: Long = System.currentTimeMillis(),
    )

    @Query(
        "UPDATE books SET lastEditedChapterId = :chapterId, updatedAt = :updatedAt, " +
            "syncStatus = 'PENDING_UPSERT', version = version + 1 WHERE id = :bookId AND isDeleted = 0"
    )
    suspend fun updateLastEditedChapter(bookId: String, chapterId: String, updatedAt: Long)

    @Query(
        "UPDATE books SET updatedAt = :updatedAt, syncStatus = 'PENDING_UPSERT', version = version + 1 " +
            "WHERE id = :bookId AND isDeleted = 0"
    )
    suspend fun touchBook(bookId: String, updatedAt: Long)

    @Query(
        "UPDATE books SET isLocked = :isLocked, updatedAt = :updatedAt, " +
            "syncStatus = 'PENDING_UPSERT', version = version + 1 WHERE id = :bookId AND isDeleted = 0"
    )
    suspend fun setBookLocked(bookId: String, isLocked: Boolean, updatedAt: Long)

    @Query(
        "UPDATE books SET isDeleted = 1, deletedAt = :deletedAt, updatedAt = :deletedAt, " +
            "syncStatus = 'PENDING_DELETE', version = version + 1 WHERE id = :bookId"
    )
    suspend fun softDeleteById(bookId: String, deletedAt: Long)

    @Query(
        "UPDATE books SET isDeleted = 1, deletedAt = :deletedAt, updatedAt = :deletedAt, " +
            "syncStatus = 'PENDING_DELETE', version = version + 1 WHERE isDeleted = 0"
    )
    suspend fun softDeleteAll(deletedAt: Long)

    @Query(
        "UPDATE books SET syncStatus = 'SYNCED', lastSyncedAt = :syncedAt, version = :version " +
            "WHERE id = :bookId AND version <= :version"
    )
    suspend fun markSynced(bookId: String, syncedAt: Long, version: Long)

    @Query("UPDATE books SET userId = :uid, syncStatus = 'PENDING_UPSERT' WHERE userId = 'local_user'")
    suspend fun migrateLocalUserToUid(uid: String)

    @Query(
        "UPDATE books SET userId = :uid, syncStatus = 'PENDING_UPSERT', updatedAt = :updatedAt " +
            "WHERE id = :bookId AND (userId = 'local_user' OR userId = '') AND isDeleted = 0"
    )
    suspend fun migrateBookLocalUserToUid(bookId: String, uid: String, updatedAt: Long)

    @Query("DELETE FROM books WHERE id = :bookId")
    suspend fun deleteById(bookId: String)

    @Query("DELETE FROM books")
    suspend fun deleteAll()
}

@Dao
interface ChapterDao {
    @Query("SELECT * FROM chapters WHERE bookId = :bookId AND isDeleted = 0 ORDER BY chapterNumber ASC")
    fun observeChaptersForBook(bookId: String): Flow<List<ChapterEntity>>

    @Query("SELECT * FROM chapters WHERE isDeleted = 0 ORDER BY chapterNumber ASC")
    fun observeAllChapters(): Flow<List<ChapterEntity>>

    @Query("SELECT * FROM chapters WHERE bookId = :bookId AND isDeleted = 0 ORDER BY chapterNumber ASC")
    suspend fun getChaptersForBookOnce(bookId: String): List<ChapterEntity>

    @Query("SELECT * FROM chapters WHERE isDeleted = 0 ORDER BY updatedAt DESC")
    suspend fun getAllChaptersOnce(): List<ChapterEntity>

    @Query("SELECT * FROM chapters WHERE id = :chapterId AND isDeleted = 0 LIMIT 1")
    suspend fun getChapterById(chapterId: String): ChapterEntity?

    @Query("SELECT * FROM chapters WHERE id = :chapterId LIMIT 1")
    suspend fun getChapterByIdIncludingDeleted(chapterId: String): ChapterEntity?

    @Query("SELECT * FROM chapters WHERE syncStatus != 'SYNCED'")
    suspend fun getPendingSync(): List<ChapterEntity>

    @Upsert
    suspend fun upsert(chapter: ChapterEntity)

    @Query(
        "UPDATE chapters SET title = :title, contentJson = :contentJson, wordCount = :wordCount, " +
            "characterCount = :characterCount, updatedAt = :updatedAt, syncStatus = 'PENDING_UPSERT', " +
            "version = version + 1 WHERE id = :chapterId AND isDeleted = 0"
    )
    suspend fun updateContent(
        chapterId: String,
        title: String,
        contentJson: String,
        wordCount: Int,
        characterCount: Int,
        updatedAt: Long,
    )

    @Query(
        "UPDATE chapters SET chapterNumber = :number, updatedAt = :updatedAt, " +
            "syncStatus = 'PENDING_UPSERT', version = version + 1 WHERE id = :chapterId AND isDeleted = 0"
    )
    suspend fun updateChapterNumber(
        chapterId: String,
        number: Int,
        updatedAt: Long = System.currentTimeMillis(),
    )

    @Query(
        "UPDATE chapters SET isRead = :isRead, updatedAt = :updatedAt, " +
            "syncStatus = 'PENDING_UPSERT' WHERE id = :chapterId AND isDeleted = 0"
    )
    suspend fun markRead(
        chapterId: String,
        isRead: Boolean,
        updatedAt: Long = System.currentTimeMillis(),
    )

    @Query(
        "UPDATE chapters SET isDeleted = 1, deletedAt = :deletedAt, updatedAt = :deletedAt, " +
            "syncStatus = 'PENDING_DELETE', version = version + 1 WHERE id = :chapterId"
    )
    suspend fun softDeleteById(chapterId: String, deletedAt: Long)

    @Query(
        "UPDATE chapters SET isDeleted = 1, deletedAt = :deletedAt, updatedAt = :deletedAt, " +
            "syncStatus = 'PENDING_DELETE', version = version + 1 WHERE bookId = :bookId AND isDeleted = 0"
    )
    suspend fun softDeleteByBookId(bookId: String, deletedAt: Long)

    @Query(
        "UPDATE chapters SET isDeleted = 1, deletedAt = :deletedAt, updatedAt = :deletedAt, " +
            "syncStatus = 'PENDING_DELETE', version = version + 1 WHERE isDeleted = 0"
    )
    suspend fun softDeleteAll(deletedAt: Long)

    @Query(
        "UPDATE chapters SET syncStatus = 'SYNCED', lastSyncedAt = :syncedAt, version = :version " +
            "WHERE id = :chapterId AND version <= :version"
    )
    suspend fun markSynced(chapterId: String, syncedAt: Long, version: Long)

    @Query(
        "UPDATE chapters SET syncStatus = 'PENDING_UPSERT' " +
            "WHERE bookId = :bookId AND isDeleted = 0 AND syncStatus != 'PENDING_DELETE'"
    )
    suspend fun markBookChaptersPendingSync(bookId: String)

    @Query("DELETE FROM chapters WHERE id = :chapterId")
    suspend fun deleteById(chapterId: String)
}

@Dao
interface WritingEntryDao {
    @Query("SELECT * FROM writing_entries WHERE isDeleted = 0 ORDER BY sortOrder ASC, updatedAt DESC")
    fun observeAllEntries(): Flow<List<WritingEntryEntity>>

    @Query("SELECT * FROM writing_entries WHERE isDeleted = 0 ORDER BY sortOrder ASC, updatedAt DESC")
    suspend fun getAllEntriesOnce(): List<WritingEntryEntity>

    @Query("SELECT * FROM writing_entries WHERE id = :entryId AND isDeleted = 0 LIMIT 1")
    suspend fun getEntryById(entryId: String): WritingEntryEntity?

    @Query("SELECT * FROM writing_entries WHERE id = :entryId LIMIT 1")
    suspend fun getEntryByIdIncludingDeleted(entryId: String): WritingEntryEntity?

    @Query("SELECT * FROM writing_entries WHERE syncStatus != 'SYNCED'")
    suspend fun getPendingSync(): List<WritingEntryEntity>

    @Upsert
    suspend fun upsert(entry: WritingEntryEntity)

    @Query(
        "UPDATE writing_entries SET title = :title, contentJson = :contentJson, " +
            "wordCount = :wordCount, updatedAt = :updatedAt, syncStatus = 'PENDING_UPSERT', " +
            "version = version + 1 WHERE id = :entryId AND isDeleted = 0"
    )
    suspend fun updateContent(
        entryId: String,
        title: String,
        contentJson: String,
        wordCount: Int,
        updatedAt: Long,
    )

    @Query(
        "UPDATE writing_entries SET sortOrder = :sortOrder, updatedAt = :updatedAt, " +
            "syncStatus = 'PENDING_UPSERT', version = version + 1 WHERE id = :entryId AND isDeleted = 0"
    )
    suspend fun updateSortOrder(
        entryId: String,
        sortOrder: Int,
        updatedAt: Long = System.currentTimeMillis(),
    )

    @Query(
        "UPDATE writing_entries SET isDeleted = 1, deletedAt = :deletedAt, updatedAt = :deletedAt, " +
            "syncStatus = 'PENDING_DELETE', version = version + 1 WHERE id = :entryId"
    )
    suspend fun softDeleteById(entryId: String, deletedAt: Long)

    @Query(
        "UPDATE writing_entries SET isDeleted = 1, deletedAt = :deletedAt, updatedAt = :deletedAt, " +
            "syncStatus = 'PENDING_DELETE', version = version + 1 WHERE isDeleted = 0"
    )
    suspend fun softDeleteAll(deletedAt: Long)

    @Query(
        "UPDATE writing_entries SET syncStatus = 'SYNCED', lastSyncedAt = :syncedAt, version = :version " +
            "WHERE id = :entryId AND version <= :version"
    )
    suspend fun markSynced(entryId: String, syncedAt: Long, version: Long)

    @Query("UPDATE writing_entries SET userId = :uid, syncStatus = 'PENDING_UPSERT' WHERE userId = 'local_user'")
    suspend fun migrateLocalUserToUid(uid: String)

    @Query(
        "UPDATE writing_entries SET userId = :uid, syncStatus = 'PENDING_UPSERT', updatedAt = :updatedAt " +
            "WHERE id = :entryId AND (userId = 'local_user' OR userId = '') AND isDeleted = 0"
    )
    suspend fun migrateEntryLocalUserToUid(entryId: String, uid: String, updatedAt: Long)

    @Query("DELETE FROM writing_entries WHERE id = :entryId")
    suspend fun deleteById(entryId: String)

    @Query("DELETE FROM writing_entries")
    suspend fun deleteAll()
}

@Dao
interface ImageAssetDao {
    @Query("SELECT * FROM image_assets WHERE isDeleted = 0 ORDER BY createdAt DESC")
    fun observeAllImages(): Flow<List<ImageAssetEntity>>

    @Query("SELECT * FROM image_assets WHERE isDeleted = 0")
    suspend fun getAllImagesOnce(): List<ImageAssetEntity>

    @Query("SELECT * FROM image_assets WHERE userId = :uid AND isDeleted = 0")
    suspend fun getAllImagesForUserOnce(uid: String): List<ImageAssetEntity>

    @Query("SELECT * FROM image_assets WHERE id = :assetId AND isDeleted = 0 LIMIT 1")
    suspend fun getById(assetId: String): ImageAssetEntity?

    @Query("SELECT * FROM image_assets WHERE id = :assetId LIMIT 1")
    suspend fun getByIdIncludingDeleted(assetId: String): ImageAssetEntity?

    @Query("SELECT * FROM image_assets WHERE bookId = :bookId AND isDeleted = 0")
    suspend fun getImagesForBookOnce(bookId: String): List<ImageAssetEntity>

    @Query("SELECT * FROM image_assets WHERE chapterId = :chapterId AND isDeleted = 0")
    suspend fun getImagesForChapterOnce(chapterId: String): List<ImageAssetEntity>

    @Query("SELECT * FROM image_assets WHERE syncStatus != 'SYNCED'")
    suspend fun getPendingSync(): List<ImageAssetEntity>

    @Upsert
    suspend fun upsert(asset: ImageAssetEntity)

    @Query(
        "UPDATE image_assets SET isDeleted = 1, deletedAt = :deletedAt, updatedAt = :deletedAt, " +
            "syncStatus = 'PENDING_DELETE', version = version + 1 WHERE id = :assetId"
    )
    suspend fun softDeleteById(assetId: String, deletedAt: Long)

    @Query(
        "UPDATE image_assets SET isDeleted = 1, deletedAt = :deletedAt, updatedAt = :deletedAt, " +
            "syncStatus = 'PENDING_DELETE', version = version + 1 WHERE bookId = :bookId AND isDeleted = 0"
    )
    suspend fun softDeleteByBookId(bookId: String, deletedAt: Long)

    @Query(
        "UPDATE image_assets SET isDeleted = 1, deletedAt = :deletedAt, updatedAt = :deletedAt, " +
            "syncStatus = 'PENDING_DELETE', version = version + 1 WHERE chapterId = :chapterId AND isDeleted = 0"
    )
    suspend fun softDeleteByChapterId(chapterId: String, deletedAt: Long)

    @Query(
        "UPDATE image_assets SET isDeleted = 1, deletedAt = :deletedAt, updatedAt = :deletedAt, " +
            "syncStatus = 'PENDING_DELETE', version = version + 1 WHERE localUri = :localUri AND isDeleted = 0"
    )
    suspend fun softDeleteByUri(localUri: String, deletedAt: Long)

    @Query(
        "UPDATE image_assets SET syncStatus = 'SYNCED', lastSyncedAt = :syncedAt, version = :version, " +
            "remoteUrl = COALESCE(:remoteUrl, remoteUrl), storageKey = COALESCE(:storageKey, storageKey) " +
            "WHERE id = :assetId AND version <= :version"
    )
    suspend fun markSynced(
        assetId: String,
        syncedAt: Long,
        version: Long,
        remoteUrl: String? = null,
        storageKey: String? = null,
    )

    @Query("UPDATE image_assets SET userId = :uid, syncStatus = 'PENDING_UPSERT' WHERE userId = 'local_user'")
    suspend fun migrateLocalUserToUid(uid: String)

    @Query(
        "UPDATE image_assets SET userId = :uid, syncStatus = 'PENDING_UPSERT' " +
            "WHERE bookId = :bookId AND (userId = 'local_user' OR userId = '') AND isDeleted = 0"
    )
    suspend fun migrateBookImagesLocalUserToUid(bookId: String, uid: String)

    @Query(
        "UPDATE image_assets SET userId = :uid, bookId = COALESCE(bookId, :bookId), syncStatus = 'PENDING_UPSERT' " +
            "WHERE localUri IN (:localUris) AND (userId = 'local_user' OR userId = '') AND isDeleted = 0"
    )
    suspend fun migrateLocalUrisToUid(bookId: String?, uid: String, localUris: List<String>)

    @Query("DELETE FROM image_assets WHERE id = :assetId")
    suspend fun deleteById(assetId: String)

    @Query("DELETE FROM image_assets WHERE bookId = :bookId")
    suspend fun deleteByBookId(bookId: String)

    @Query("DELETE FROM image_assets WHERE chapterId = :chapterId")
    suspend fun deleteByChapterId(chapterId: String)

    @Query("DELETE FROM image_assets WHERE localUri = :localUri")
    suspend fun deleteByUri(localUri: String)

    @Query("DELETE FROM image_assets")
    suspend fun deleteAll()
}

@Dao
interface BookmarkDao {
    @Query("SELECT * FROM bookmarks WHERE isDeleted = 0 ORDER BY createdAt DESC")
    fun observeAllBookmarks(): Flow<List<BookmarkEntity>>

    @Query("SELECT * FROM bookmarks WHERE bookId = :bookId AND isDeleted = 0 ORDER BY createdAt DESC")
    fun observeBookmarksForBook(bookId: String): Flow<List<BookmarkEntity>>

    @Query("SELECT * FROM bookmarks WHERE isDeleted = 0 ORDER BY createdAt DESC")
    suspend fun getAllBookmarksOnce(): List<BookmarkEntity>

    @Query("SELECT * FROM bookmarks WHERE syncStatus != 'SYNCED'")
    suspend fun getPendingSync(): List<BookmarkEntity>

    @Upsert
    suspend fun upsert(bookmark: BookmarkEntity)

    @Query(
        "UPDATE bookmarks SET isDeleted = 1, deletedAt = :deletedAt, updatedAt = :deletedAt, " +
            "syncStatus = 'PENDING_DELETE', version = version + 1 WHERE id = :bookmarkId"
    )
    suspend fun softDeleteById(bookmarkId: String, deletedAt: Long)

    @Query(
        "UPDATE bookmarks SET isDeleted = 1, deletedAt = :deletedAt, updatedAt = :deletedAt, " +
            "syncStatus = 'PENDING_DELETE', version = version + 1 WHERE bookId = :bookId AND isDeleted = 0"
    )
    suspend fun softDeleteByBookId(bookId: String, deletedAt: Long)

    @Query(
        "UPDATE bookmarks SET isDeleted = 1, deletedAt = :deletedAt, updatedAt = :deletedAt, " +
            "syncStatus = 'PENDING_DELETE', version = version + 1 WHERE chapterId = :chapterId AND isDeleted = 0"
    )
    suspend fun softDeleteByChapterId(chapterId: String, deletedAt: Long)

    @Query(
        "UPDATE bookmarks SET isDeleted = 1, deletedAt = :deletedAt, updatedAt = :deletedAt, " +
            "syncStatus = 'PENDING_DELETE', version = version + 1 WHERE isDeleted = 0"
    )
    suspend fun softDeleteAll(deletedAt: Long)

    @Query(
        "UPDATE bookmarks SET syncStatus = 'SYNCED', lastSyncedAt = :syncedAt, version = :version " +
            "WHERE id = :bookmarkId AND version <= :version"
    )
    suspend fun markSynced(bookmarkId: String, syncedAt: Long, version: Long)

    @Query("UPDATE bookmarks SET userId = :uid, syncStatus = 'PENDING_UPSERT' WHERE userId = 'local_user'")
    suspend fun migrateLocalUserToUid(uid: String)

    @Query(
        "UPDATE bookmarks SET userId = :uid, syncStatus = 'PENDING_UPSERT' " +
            "WHERE bookId = :bookId AND (userId = 'local_user' OR userId = '') AND isDeleted = 0"
    )
    suspend fun migrateBookBookmarksLocalUserToUid(bookId: String, uid: String)

    @Query("DELETE FROM bookmarks WHERE id = :bookmarkId")
    suspend fun deleteById(bookmarkId: String)

    @Query("DELETE FROM bookmarks")
    suspend fun deleteAll()
}
