package com.ashadujjaman.akhor.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface BookDao {
    @Query("SELECT * FROM books ORDER BY updatedAt DESC")
    fun observeAllBooks(): Flow<List<BookEntity>>

    @Query("SELECT * FROM books WHERE id = :bookId LIMIT 1")
    fun observeBook(bookId: String): Flow<BookEntity?>

    @Query("SELECT * FROM books WHERE id = :bookId LIMIT 1")
    suspend fun getBookById(bookId: String): BookEntity?

    @Query("SELECT * FROM books ORDER BY updatedAt DESC")
    suspend fun getAllBooksOnce(): List<BookEntity>

    @Upsert
    suspend fun upsert(book: BookEntity)

    @Query("UPDATE books SET lastReadChapterId = :chapterId, lastReadProgress = :progress WHERE id = :bookId")
    suspend fun updateReadingPosition(bookId: String, chapterId: String, progress: Float)

    @Query("UPDATE books SET lastEditedChapterId = :chapterId, updatedAt = :updatedAt WHERE id = :bookId")
    suspend fun updateLastEditedChapter(bookId: String, chapterId: String, updatedAt: Long)

    @Query("UPDATE books SET updatedAt = :updatedAt WHERE id = :bookId")
    suspend fun touchBook(bookId: String, updatedAt: Long)

    @Query("UPDATE books SET isLocked = :isLocked, updatedAt = :updatedAt WHERE id = :bookId")
    suspend fun setBookLocked(bookId: String, isLocked: Boolean, updatedAt: Long)

    @Query("DELETE FROM books WHERE id = :bookId")
    suspend fun deleteById(bookId: String)

    @Query("DELETE FROM books")
    suspend fun deleteAll()
}

@Dao
interface ChapterDao {
    @Query("SELECT * FROM chapters WHERE bookId = :bookId ORDER BY chapterNumber ASC")
    fun observeChaptersForBook(bookId: String): Flow<List<ChapterEntity>>

    @Query("SELECT * FROM chapters ORDER BY chapterNumber ASC")
    fun observeAllChapters(): Flow<List<ChapterEntity>>

    @Query("SELECT * FROM chapters WHERE bookId = :bookId ORDER BY chapterNumber ASC")
    suspend fun getChaptersForBookOnce(bookId: String): List<ChapterEntity>

    @Query("SELECT * FROM chapters ORDER BY updatedAt DESC")
    suspend fun getAllChaptersOnce(): List<ChapterEntity>

    @Query("SELECT * FROM chapters WHERE id = :chapterId LIMIT 1")
    suspend fun getChapterById(chapterId: String): ChapterEntity?

    @Upsert
    suspend fun upsert(chapter: ChapterEntity)

    @Query(
        "UPDATE chapters SET title = :title, contentJson = :contentJson, wordCount = :wordCount, " +
            "characterCount = :characterCount, updatedAt = :updatedAt WHERE id = :chapterId"
    )
    suspend fun updateContent(
        chapterId: String,
        title: String,
        contentJson: String,
        wordCount: Int,
        characterCount: Int,
        updatedAt: Long,
    )

    @Query("UPDATE chapters SET chapterNumber = :number WHERE id = :chapterId")
    suspend fun updateChapterNumber(chapterId: String, number: Int)

    @Query("UPDATE chapters SET isRead = :isRead WHERE id = :chapterId")
    suspend fun markRead(chapterId: String, isRead: Boolean)

    @Query("DELETE FROM chapters WHERE id = :chapterId")
    suspend fun deleteById(chapterId: String)
}

@Dao
interface WritingEntryDao {
    @Query("SELECT * FROM writing_entries ORDER BY sortOrder ASC, updatedAt DESC")
    fun observeAllEntries(): Flow<List<WritingEntryEntity>>

    @Query("SELECT * FROM writing_entries ORDER BY sortOrder ASC, updatedAt DESC")
    suspend fun getAllEntriesOnce(): List<WritingEntryEntity>

    @Query("SELECT * FROM writing_entries WHERE id = :entryId LIMIT 1")
    suspend fun getEntryById(entryId: String): WritingEntryEntity?

    @Upsert
    suspend fun upsert(entry: WritingEntryEntity)

    @Query(
        "UPDATE writing_entries SET title = :title, contentJson = :contentJson, " +
            "wordCount = :wordCount, updatedAt = :updatedAt WHERE id = :entryId"
    )
    suspend fun updateContent(
        entryId: String,
        title: String,
        contentJson: String,
        wordCount: Int,
        updatedAt: Long,
    )

    @Query("UPDATE writing_entries SET sortOrder = :sortOrder WHERE id = :entryId")
    suspend fun updateSortOrder(entryId: String, sortOrder: Int)

    @Query("DELETE FROM writing_entries WHERE id = :entryId")
    suspend fun deleteById(entryId: String)

    @Query("DELETE FROM writing_entries")
    suspend fun deleteAll()
}

@Dao
interface ImageAssetDao {
    @Query("SELECT * FROM image_assets ORDER BY createdAt DESC")
    fun observeAllImages(): Flow<List<ImageAssetEntity>>

    @Query("SELECT * FROM image_assets")
    suspend fun getAllImagesOnce(): List<ImageAssetEntity>

    @Query("SELECT * FROM image_assets WHERE bookId = :bookId")
    suspend fun getImagesForBookOnce(bookId: String): List<ImageAssetEntity>

    @Query("SELECT * FROM image_assets WHERE chapterId = :chapterId")
    suspend fun getImagesForChapterOnce(chapterId: String): List<ImageAssetEntity>

    @Upsert
    suspend fun upsert(asset: ImageAssetEntity)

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
    @Query("SELECT * FROM bookmarks ORDER BY createdAt DESC")
    fun observeAllBookmarks(): Flow<List<BookmarkEntity>>

    @Query("SELECT * FROM bookmarks WHERE bookId = :bookId ORDER BY createdAt DESC")
    fun observeBookmarksForBook(bookId: String): Flow<List<BookmarkEntity>>

    @Query("SELECT * FROM bookmarks ORDER BY createdAt DESC")
    suspend fun getAllBookmarksOnce(): List<BookmarkEntity>

    @Upsert
    suspend fun upsert(bookmark: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE id = :bookmarkId")
    suspend fun deleteById(bookmarkId: String)

    @Query("DELETE FROM bookmarks")
    suspend fun deleteAll()
}
