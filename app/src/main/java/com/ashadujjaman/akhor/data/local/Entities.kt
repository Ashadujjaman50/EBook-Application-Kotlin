package com.ashadujjaman.akhor.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.ashadujjaman.akhor.domain.model.Book
import com.ashadujjaman.akhor.domain.model.BookGenre
import com.ashadujjaman.akhor.domain.model.BookStatus
import com.ashadujjaman.akhor.domain.model.BookType
import com.ashadujjaman.akhor.domain.model.Bookmark
import com.ashadujjaman.akhor.domain.model.Chapter
import com.ashadujjaman.akhor.domain.model.CoverTemplate
import com.ashadujjaman.akhor.domain.model.ImageAsset
import com.ashadujjaman.akhor.domain.model.RichContentSerializer
import com.ashadujjaman.akhor.domain.model.WritingEntry
import com.ashadujjaman.akhor.domain.model.WritingEntryType

@Entity(tableName = "books")
data class BookEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val title: String,
    val subtitle: String,
    val description: String,
    val genre: String,
    val bookType: String,
    val coverTemplate: String,
    val coverColorHex: String,
    val coverImageUri: String?,
    val authorName: String,
    val status: String,
    val lastReadChapterId: String?,
    val lastReadProgress: Float,
    val lastEditedChapterId: String?,
    val isLocked: Boolean = false,
    val createdAt: Long,
    val updatedAt: Long,
)

@Entity(
    tableName = "chapters",
    foreignKeys = [
        ForeignKey(
            entity = BookEntity::class,
            parentColumns = ["id"],
            childColumns = ["bookId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("bookId")]
)
data class ChapterEntity(
    @PrimaryKey val id: String,
    val bookId: String,
    val title: String,
    val chapterNumber: Int,
    val contentJson: String,
    val wordCount: Int,
    val characterCount: Int,
    val isRead: Boolean,
    val createdAt: Long,
    val updatedAt: Long,
)

@Entity(tableName = "writing_entries")
data class WritingEntryEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val title: String,
    val contentJson: String,
    val entryType: String,
    val sortOrder: Int,
    val wordCount: Int,
    val createdAt: Long,
    val updatedAt: Long,
)

@Entity(tableName = "image_assets")
data class ImageAssetEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val bookId: String?,
    val chapterId: String?,
    val localUri: String,
    val fileName: String,
    val mimeType: String,
    val fileSizeBytes: Long,
    val createdAt: Long,
)

@Entity(
    tableName = "bookmarks",
    foreignKeys = [
        ForeignKey(
            entity = BookEntity::class,
            parentColumns = ["id"],
            childColumns = ["bookId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("bookId"), Index("chapterId")]
)
data class BookmarkEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val bookId: String,
    val chapterId: String,
    val bookTitle: String,
    val chapterTitle: String,
    val positionPercent: Float,
    val excerpt: String,
    val note: String,
    val createdAt: Long,
)

// Mappers between Room entities and clean Domain models

fun BookEntity.toDomain(): Book = Book(
    id = id,
    userId = userId,
    title = title,
    subtitle = subtitle,
    description = description,
    genre = runCatching { BookGenre.valueOf(genre) }.getOrDefault(BookGenre.OTHER),
    bookType = runCatching { BookType.valueOf(bookType) }.getOrDefault(BookType.NOVEL),
    coverTemplate = runCatching { CoverTemplate.valueOf(coverTemplate) }.getOrDefault(CoverTemplate.CLASSIC_SPINE),
    coverColorHex = coverColorHex,
    coverImageUri = coverImageUri,
    authorName = authorName,
    status = runCatching { BookStatus.valueOf(status) }.getOrDefault(BookStatus.DRAFT),
    lastReadChapterId = lastReadChapterId,
    lastReadProgress = lastReadProgress,
    lastEditedChapterId = lastEditedChapterId,
    isLocked = isLocked,
    createdAt = createdAt,
    updatedAt = updatedAt,
)

fun Book.toEntity(): BookEntity = BookEntity(
    id = id,
    userId = userId,
    title = title,
    subtitle = subtitle,
    description = description,
    genre = genre.name,
    bookType = bookType.name,
    coverTemplate = coverTemplate.name,
    coverColorHex = coverColorHex,
    coverImageUri = coverImageUri,
    authorName = authorName,
    status = status.name,
    lastReadChapterId = lastReadChapterId,
    lastReadProgress = lastReadProgress,
    lastEditedChapterId = lastEditedChapterId,
    isLocked = isLocked,
    createdAt = createdAt,
    updatedAt = updatedAt,
)

fun ChapterEntity.toDomain(): Chapter = Chapter(
    id = id,
    bookId = bookId,
    title = title,
    chapterNumber = chapterNumber,
    blocks = RichContentSerializer.fromJson(contentJson),
    wordCount = wordCount,
    characterCount = characterCount,
    isRead = isRead,
    createdAt = createdAt,
    updatedAt = updatedAt,
)

fun Chapter.toEntity(): ChapterEntity = ChapterEntity(
    id = id,
    bookId = bookId,
    title = title,
    chapterNumber = chapterNumber,
    contentJson = RichContentSerializer.toJson(blocks),
    wordCount = wordCount,
    characterCount = characterCount,
    isRead = isRead,
    createdAt = createdAt,
    updatedAt = updatedAt,
)

fun WritingEntryEntity.toDomain(): WritingEntry = WritingEntry(
    id = id,
    userId = userId,
    title = title,
    blocks = RichContentSerializer.fromJson(contentJson),
    entryType = runCatching { WritingEntryType.valueOf(entryType) }.getOrDefault(WritingEntryType.PARAGRAPH),
    sortOrder = sortOrder,
    wordCount = wordCount,
    createdAt = createdAt,
    updatedAt = updatedAt,
)

fun WritingEntry.toEntity(): WritingEntryEntity = WritingEntryEntity(
    id = id,
    userId = userId,
    title = title,
    contentJson = RichContentSerializer.toJson(blocks),
    entryType = entryType.name,
    sortOrder = sortOrder,
    wordCount = wordCount,
    createdAt = createdAt,
    updatedAt = updatedAt,
)

fun ImageAssetEntity.toDomain(): ImageAsset = ImageAsset(
    id = id,
    userId = userId,
    bookId = bookId,
    chapterId = chapterId,
    localUri = localUri,
    fileName = fileName,
    mimeType = mimeType,
    fileSizeBytes = fileSizeBytes,
    createdAt = createdAt,
)

fun ImageAsset.toEntity(): ImageAssetEntity = ImageAssetEntity(
    id = id,
    userId = userId,
    bookId = bookId,
    chapterId = chapterId,
    localUri = localUri,
    fileName = fileName,
    mimeType = mimeType,
    fileSizeBytes = fileSizeBytes,
    createdAt = createdAt,
)

fun BookmarkEntity.toDomain(): Bookmark = Bookmark(
    id = id,
    userId = userId,
    bookId = bookId,
    chapterId = chapterId,
    bookTitle = bookTitle,
    chapterTitle = chapterTitle,
    positionPercent = positionPercent,
    excerpt = excerpt,
    note = note,
    createdAt = createdAt,
)

fun Bookmark.toEntity(): BookmarkEntity = BookmarkEntity(
    id = id,
    userId = userId,
    bookId = bookId,
    chapterId = chapterId,
    bookTitle = bookTitle,
    chapterTitle = chapterTitle,
    positionPercent = positionPercent,
    excerpt = excerpt,
    note = note,
    createdAt = createdAt,
)
