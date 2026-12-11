package com.ashadujjaman.akhor.data.remote

import com.ashadujjaman.akhor.data.local.BookEntity
import com.ashadujjaman.akhor.data.local.BookmarkEntity
import com.ashadujjaman.akhor.data.local.ChapterEntity
import com.ashadujjaman.akhor.data.local.ImageAssetEntity
import com.ashadujjaman.akhor.data.local.WritingEntryEntity
import com.ashadujjaman.akhor.domain.model.AppPreferences
import com.ashadujjaman.akhor.domain.model.LineHeightOption
import com.ashadujjaman.akhor.domain.model.ReadingFontOption
import com.ashadujjaman.akhor.domain.model.ReadingPreferences
import com.ashadujjaman.akhor.domain.model.ReadingTheme
import com.ashadujjaman.akhor.domain.model.ReadingWidthOption
import com.ashadujjaman.akhor.domain.model.RichBlock
import com.ashadujjaman.akhor.domain.model.RichContentSerializer
import com.ashadujjaman.akhor.domain.model.SyncStatus
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class SessionInitRequest(
    val authorDisplayName: String? = null,
    val lockModeEnabled: Boolean? = null,
    val lockPinHash: String? = null,
)

@JsonClass(generateAdapter = true)
data class RemoteUserDto(
    val uid: String,
    val email: String? = null,
    val displayName: String? = null,
    val photoUrl: String? = null,
    val authorDisplayName: String = "Me",
    val lockModeEnabled: Boolean = false,
    val hasLockPin: Boolean = false,
    val lockPinHash: String? = null,
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L,
)

@JsonClass(generateAdapter = true)
data class RemotePreferencesDto(
    val userId: String? = null,
    val appThemeMode: String? = null,
    val readingTheme: String? = null,
    val readingFont: String? = null,
    val readingFontSize: Float? = null,
    val readingLineHeight: String? = null,
    val readingLineSpacingSp: Float? = null,
    val readingWidth: String? = null,
    val librarySort: String? = null,
    val libraryViewMode: String? = null,
    val lastReadBookId: String? = null,
    val lastReadChapterId: String? = null,
    val lastEditedBookId: String? = null,
    val lastEditedChapterId: String? = null,
    val updatedAt: Long = 0L,
    val serverUpdatedAt: Long = 0L,
)

@JsonClass(generateAdapter = true)
data class SessionInitResponse(
    val user: RemoteUserDto,
    val preferences: RemotePreferencesDto,
    val serverTime: Long,
)

@JsonClass(generateAdapter = true)
data class PreferencesResponse(
    val preferences: RemotePreferencesDto,
)

@JsonClass(generateAdapter = true)
data class MediaAssetResponse(
    val asset: RemoteImageAssetDto,
)

@JsonClass(generateAdapter = true)
data class RemoteBookDto(
    val id: String,
    val userId: String? = null,
    val title: String,
    val subtitle: String = "",
    val description: String = "",
    val genre: String = "OTHER",
    val bookType: String = "NOVEL",
    val coverTemplate: String = "CLASSIC_SPINE",
    val coverColorHex: String = "#596B58",
    val coverImageUri: String? = null,
    val authorName: String = "Me",
    val status: String = "DRAFT",
    val lastReadChapterId: String? = null,
    val lastReadProgress: Float = 0f,
    val lastEditedChapterId: String? = null,
    val isLocked: Boolean = false,
    val isDeleted: Boolean = false,
    val deletedAt: Long? = null,
    val version: Long = 1L,
    val baseVersion: Long? = null,
    val force: Boolean = false,
    val createdAt: Long,
    val updatedAt: Long,
    val serverUpdatedAt: Long? = null,
)

@JsonClass(generateAdapter = true)
data class RemoteChapterDto(
    val id: String,
    val bookId: String,
    val userId: String? = null,
    val title: String,
    val chapterNumber: Int,
    val contentJson: List<RichBlock> = emptyList(),
    val wordCount: Int = 0,
    val characterCount: Int = 0,
    val isRead: Boolean = false,
    val isDeleted: Boolean = false,
    val deletedAt: Long? = null,
    val version: Long = 1L,
    val baseVersion: Long? = null,
    val force: Boolean = false,
    val createdAt: Long,
    val updatedAt: Long,
    val serverUpdatedAt: Long? = null,
)

@JsonClass(generateAdapter = true)
data class RemoteWritingEntryDto(
    val id: String,
    val userId: String? = null,
    val title: String,
    val contentJson: List<RichBlock> = emptyList(),
    val entryType: String = "PARAGRAPH",
    val sortOrder: Int = 0,
    val wordCount: Int = 0,
    val isDeleted: Boolean = false,
    val deletedAt: Long? = null,
    val version: Long = 1L,
    val baseVersion: Long? = null,
    val force: Boolean = false,
    val createdAt: Long,
    val updatedAt: Long,
    val serverUpdatedAt: Long? = null,
)

@JsonClass(generateAdapter = true)
data class RemoteImageAssetDto(
    val id: String,
    val userId: String? = null,
    val bookId: String? = null,
    val chapterId: String? = null,
    val fileName: String,
    val mimeType: String = "image/jpeg",
    val fileSizeBytes: Long = 0L,
    val storageKey: String? = null,
    val remoteUrl: String? = null,
    val isDeleted: Boolean = false,
    val deletedAt: Long? = null,
    val version: Long = 1L,
    val baseVersion: Long? = null,
    val force: Boolean = false,
    val createdAt: Long,
    val updatedAt: Long,
    val serverUpdatedAt: Long? = null,
)

@JsonClass(generateAdapter = true)
data class RemoteBookmarkDto(
    val id: String,
    val userId: String? = null,
    val bookId: String,
    val chapterId: String,
    val bookTitle: String,
    val chapterTitle: String,
    val positionPercent: Float = 0f,
    val excerpt: String = "",
    val note: String = "",
    val isDeleted: Boolean = false,
    val deletedAt: Long? = null,
    val version: Long = 1L,
    val baseVersion: Long? = null,
    val force: Boolean = false,
    val createdAt: Long,
    val updatedAt: Long,
    val serverUpdatedAt: Long? = null,
)

@JsonClass(generateAdapter = true)
data class SyncPushRequest(
    val books: List<RemoteBookDto> = emptyList(),
    val chapters: List<RemoteChapterDto> = emptyList(),
    val writingEntries: List<RemoteWritingEntryDto> = emptyList(),
    val imageAssets: List<RemoteImageAssetDto> = emptyList(),
    val bookmarks: List<RemoteBookmarkDto> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class SyncAppliedDto(
    val entityType: String,
    val id: String,
    val version: Long,
    val serverUpdatedAt: Long,
    val isDeleted: Boolean = false,
)

@JsonClass(generateAdapter = true)
data class SyncConflictDto(
    val entityType: String,
    val id: String,
    val clientBaseVersion: Long? = null,
    val serverVersion: Long,
)

@JsonClass(generateAdapter = true)
data class SyncRejectedDto(
    val entityType: String,
    val id: String,
    val reason: String,
)

@JsonClass(generateAdapter = true)
data class SyncPushResponse(
    val applied: List<SyncAppliedDto> = emptyList(),
    val conflicts: List<SyncConflictDto> = emptyList(),
    val rejected: List<SyncRejectedDto> = emptyList(),
    val serverTime: Long,
)

@JsonClass(generateAdapter = true)
data class SyncPullResponse(
    val serverTime: Long,
    val since: Long = 0L,
    val books: List<RemoteBookDto> = emptyList(),
    val chapters: List<RemoteChapterDto> = emptyList(),
    val writingEntries: List<RemoteWritingEntryDto> = emptyList(),
    val imageAssets: List<RemoteImageAssetDto> = emptyList(),
    val bookmarks: List<RemoteBookmarkDto> = emptyList(),
    val preferences: RemotePreferencesDto? = null,
)

// --- Entity <-> Remote DTO Mappers ---

fun BookEntity.toRemoteDto(): RemoteBookDto = RemoteBookDto(
    id = id,
    userId = userId,
    title = title,
    subtitle = subtitle,
    description = description,
    genre = genre,
    bookType = bookType,
    coverTemplate = coverTemplate,
    coverColorHex = coverColorHex,
    coverImageUri = coverImageUri,
    authorName = authorName,
    status = status,
    lastReadChapterId = lastReadChapterId,
    lastReadProgress = lastReadProgress,
    lastEditedChapterId = lastEditedChapterId,
    isLocked = isLocked,
    isDeleted = isDeleted,
    deletedAt = deletedAt,
    version = version,
    baseVersion = if (lastSyncedAt > 0L) version - 1 else null,
    createdAt = createdAt,
    updatedAt = updatedAt,
)

fun RemoteBookDto.toSyncedEntity(ownerUid: String, serverTime: Long): BookEntity = BookEntity(
    id = id,
    userId = userId ?: ownerUid,
    title = title,
    subtitle = subtitle,
    description = description,
    genre = genre,
    bookType = bookType,
    coverTemplate = coverTemplate,
    coverColorHex = coverColorHex,
    coverImageUri = coverImageUri,
    authorName = authorName,
    status = status,
    lastReadChapterId = lastReadChapterId,
    lastReadProgress = lastReadProgress,
    lastEditedChapterId = lastEditedChapterId,
    isLocked = isLocked,
    syncStatus = SyncStatus.SYNCED.name,
    isDeleted = isDeleted,
    deletedAt = deletedAt,
    lastSyncedAt = serverUpdatedAt ?: serverTime,
    version = version,
    createdAt = createdAt,
    updatedAt = updatedAt,
)

fun ChapterEntity.toRemoteDto(): RemoteChapterDto = RemoteChapterDto(
    id = id,
    bookId = bookId,
    title = title,
    chapterNumber = chapterNumber,
    contentJson = RichContentSerializer.fromJson(contentJson),
    wordCount = wordCount,
    characterCount = characterCount,
    isRead = isRead,
    isDeleted = isDeleted,
    deletedAt = deletedAt,
    version = version,
    baseVersion = if (lastSyncedAt > 0L) version - 1 else null,
    createdAt = createdAt,
    updatedAt = updatedAt,
)

fun RemoteChapterDto.toSyncedEntity(serverTime: Long): ChapterEntity = ChapterEntity(
    id = id,
    bookId = bookId,
    title = title,
    chapterNumber = chapterNumber,
    contentJson = RichContentSerializer.toJson(contentJson),
    wordCount = wordCount,
    characterCount = characterCount,
    isRead = isRead,
    syncStatus = SyncStatus.SYNCED.name,
    isDeleted = isDeleted,
    deletedAt = deletedAt,
    lastSyncedAt = serverUpdatedAt ?: serverTime,
    version = version,
    createdAt = createdAt,
    updatedAt = updatedAt,
)

fun WritingEntryEntity.toRemoteDto(): RemoteWritingEntryDto = RemoteWritingEntryDto(
    id = id,
    userId = userId,
    title = title,
    contentJson = RichContentSerializer.fromJson(contentJson),
    entryType = entryType,
    sortOrder = sortOrder,
    wordCount = wordCount,
    isDeleted = isDeleted,
    deletedAt = deletedAt,
    version = version,
    baseVersion = if (lastSyncedAt > 0L) version - 1 else null,
    createdAt = createdAt,
    updatedAt = updatedAt,
)

fun RemoteWritingEntryDto.toSyncedEntity(ownerUid: String, serverTime: Long): WritingEntryEntity = WritingEntryEntity(
    id = id,
    userId = userId ?: ownerUid,
    title = title,
    contentJson = RichContentSerializer.toJson(contentJson),
    entryType = entryType,
    sortOrder = sortOrder,
    wordCount = wordCount,
    syncStatus = SyncStatus.SYNCED.name,
    isDeleted = isDeleted,
    deletedAt = deletedAt,
    lastSyncedAt = serverUpdatedAt ?: serverTime,
    version = version,
    createdAt = createdAt,
    updatedAt = updatedAt,
)

fun ImageAssetEntity.toRemoteDto(): RemoteImageAssetDto = RemoteImageAssetDto(
    id = id,
    userId = userId,
    bookId = bookId,
    chapterId = chapterId,
    fileName = fileName,
    mimeType = mimeType,
    fileSizeBytes = fileSizeBytes,
    storageKey = storageKey,
    remoteUrl = remoteUrl,
    isDeleted = isDeleted,
    deletedAt = deletedAt,
    version = version,
    baseVersion = if (lastSyncedAt > 0L) version - 1 else null,
    createdAt = createdAt,
    updatedAt = updatedAt,
)

fun RemoteImageAssetDto.toSyncedEntity(
    ownerUid: String,
    existingLocalUri: String?,
    serverTime: Long,
): ImageAssetEntity = ImageAssetEntity(
    id = id,
    userId = userId ?: ownerUid,
    bookId = bookId,
    chapterId = chapterId,
    localUri = existingLocalUri ?: remoteUrl.orEmpty(),
    fileName = fileName,
    mimeType = mimeType,
    fileSizeBytes = fileSizeBytes,
    remoteUrl = remoteUrl,
    storageKey = storageKey,
    syncStatus = SyncStatus.SYNCED.name,
    isDeleted = isDeleted,
    deletedAt = deletedAt,
    lastSyncedAt = serverUpdatedAt ?: serverTime,
    version = version,
    createdAt = createdAt,
    updatedAt = updatedAt,
)

fun BookmarkEntity.toRemoteDto(): RemoteBookmarkDto = RemoteBookmarkDto(
    id = id,
    userId = userId,
    bookId = bookId,
    chapterId = chapterId,
    bookTitle = bookTitle,
    chapterTitle = chapterTitle,
    positionPercent = positionPercent,
    excerpt = excerpt,
    note = note,
    isDeleted = isDeleted,
    deletedAt = deletedAt,
    version = version,
    baseVersion = if (lastSyncedAt > 0L) version - 1 else null,
    createdAt = createdAt,
    updatedAt = updatedAt,
)

fun RemoteBookmarkDto.toSyncedEntity(ownerUid: String, serverTime: Long): BookmarkEntity = BookmarkEntity(
    id = id,
    userId = userId ?: ownerUid,
    bookId = bookId,
    chapterId = chapterId,
    bookTitle = bookTitle,
    chapterTitle = chapterTitle,
    positionPercent = positionPercent,
    excerpt = excerpt,
    note = note,
    syncStatus = SyncStatus.SYNCED.name,
    isDeleted = isDeleted,
    deletedAt = deletedAt,
    lastSyncedAt = serverUpdatedAt ?: serverTime,
    version = version,
    createdAt = createdAt,
    updatedAt = updatedAt,
)

fun AppPreferences.toRemotePreferencesDto(): RemotePreferencesDto = RemotePreferencesDto(
    userId = authUser.uid,
    appThemeMode = appThemeMode.name,
    readingTheme = readingPreferences.readingTheme.name,
    readingFont = readingPreferences.fontFamily.name,
    readingFontSize = readingPreferences.fontSizeSp,
    readingLineHeight = readingPreferences.lineHeight.name,
    readingLineSpacingSp = readingPreferences.lineSpacingSp,
    readingWidth = readingPreferences.readingWidth.name,
    librarySort = defaultLibrarySort.name,
    libraryViewMode = libraryViewMode.name,
    lastReadBookId = lastReadBookId,
    lastReadChapterId = lastReadChapterId,
    lastEditedBookId = lastEditedBookId,
    lastEditedChapterId = lastEditedChapterId,
    updatedAt = readingPreferences.updatedAt,
)

fun RemotePreferencesDto.toDomainReadingPreferences(uid: String): ReadingPreferences {
    val lineSpacing = (readingLineSpacingSp ?: 24f).coerceIn(18f, 36f)
    return ReadingPreferences(
        userId = userId ?: uid,
        readingTheme = readingTheme?.let { runCatching { ReadingTheme.valueOf(it) }.getOrNull() }
            ?: ReadingTheme.LIGHT,
        fontFamily = readingFont?.let { runCatching { ReadingFontOption.valueOf(it) }.getOrNull() }
            ?: ReadingFontOption.NOTO_SERIF_BENGALI,
        fontSizeSp = (readingFontSize ?: 18f).coerceIn(13f, 28f),
        lineHeight = readingLineHeight?.let { runCatching { LineHeightOption.valueOf(it) }.getOrNull() }
            ?: LineHeightOption.fromSpacingSp(lineSpacing),
        lineSpacingSp = lineSpacing,
        readingWidth = readingWidth?.let { runCatching { ReadingWidthOption.valueOf(it) }.getOrNull() }
            ?: ReadingWidthOption.COMFORTABLE,
        updatedAt = updatedAt,
    )
}

@JsonClass(generateAdapter = true)
data class QrVerifyRequestDto(
    val sessionId: String,
    val qrToken: String,
)

@JsonClass(generateAdapter = true)
data class QrVerifyResponseDto(
    val ok: Boolean = false,
    val status: String = "",
)

@JsonClass(generateAdapter = true)
data class DeviceSessionDto(
    val deviceId: String,
    val deviceName: String,
    val platform: String = "WEB",
    val lastActiveAt: Long = 0L,
    val createdAt: Long = 0L,
    val isCurrent: Boolean = false,
)

@JsonClass(generateAdapter = true)
data class DeviceListResponseDto(
    val devices: List<DeviceSessionDto> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class RemoveDeviceResponseDto(
    val ok: Boolean = false,
    val removedDeviceId: String = "",
)
