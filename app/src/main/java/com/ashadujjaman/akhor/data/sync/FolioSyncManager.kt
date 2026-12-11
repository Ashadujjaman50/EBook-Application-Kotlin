package com.ashadujjaman.akhor.data.sync

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import androidx.room.withTransaction
import com.ashadujjaman.akhor.data.local.FolioDatabase
import com.ashadujjaman.akhor.data.local.LocalMediaManager
import com.ashadujjaman.akhor.data.remote.AkhorApiService
import com.ashadujjaman.akhor.data.remote.SessionInitRequest
import com.ashadujjaman.akhor.data.remote.SyncPushRequest
import com.ashadujjaman.akhor.data.remote.toDomainReadingPreferences
import com.ashadujjaman.akhor.data.remote.toRemoteDto
import com.ashadujjaman.akhor.data.remote.toRemotePreferencesDto
import com.ashadujjaman.akhor.data.remote.toSyncedEntity
import com.ashadujjaman.akhor.data.repository.AuthRepository
import com.ashadujjaman.akhor.data.repository.SettingsRepository
import com.ashadujjaman.akhor.domain.model.AppThemeMode
import com.ashadujjaman.akhor.domain.model.BlockType
import com.ashadujjaman.akhor.domain.model.LibrarySortOption
import com.ashadujjaman.akhor.domain.model.LibraryViewMode
import com.ashadujjaman.akhor.domain.model.RichBlock
import com.ashadujjaman.akhor.domain.model.RichContentSerializer
import com.ashadujjaman.akhor.domain.model.SyncStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.UUID

enum class CloudSyncStatus {
    IDLE,
    GUEST_OFFLINE,
    SYNCING,
    SYNCED,
    ERROR,
}

data class SyncUiState(
    val status: CloudSyncStatus = CloudSyncStatus.GUEST_OFFLINE,
    val lastSyncedAt: Long = 0L,
    val lastError: String? = null,
    val lastAppliedCount: Int = 0,
    val conflictCopiesCreated: Int = 0,
)

data class RemoteDeletionCandidate(
    val id: String,
    val entityType: String, // "BOOK" | "CHAPTER" | "ENTRY"
    val title: String,
    val bookId: String? = null,
    val deletedAt: Long,
)

sealed class SyncOutcome {
    data object SkippedGuest : SyncOutcome()
    data class Success(
        val pushedCount: Int,
        val pulledCount: Int,
        val conflictCopies: Int,
        val syncedBookId: String? = null,
    ) : SyncOutcome()
    data class Failure(val message: String) : SyncOutcome()
}

/**
 * Offline-First PostgreSQL & S3 Media Sync Engine ("Room = Single Source of Truth").
 * Strictly enforces offline-only behavior for Guest Users (`uid == "local_user"` or `!isSignedIn`);
 * only signed-in users push/pull records and media assets scoped to their authenticated `uid`.
 */
class FolioSyncManager(
    private val database: FolioDatabase,
    private val settingsRepository: SettingsRepository,
    private val authRepository: AuthRepository,
    private val apiService: AkhorApiService,
    private val mediaManager: LocalMediaManager? = null,
) {
    private val mutex = Mutex()
    private val initializedUsers = mutableSetOf<String>()

    private val _syncUiState = MutableStateFlow(SyncUiState())
    val syncUiState: StateFlow<SyncUiState> = _syncUiState.asStateFlow()

    private val _syncingBookIds = MutableStateFlow<Set<String>>(emptySet())
    val syncingBookIds: StateFlow<Set<String>> = _syncingBookIds.asStateFlow()

    private val _pendingRemoteDeletions = MutableStateFlow<List<RemoteDeletionCandidate>>(emptyList())
    val pendingRemoteDeletions: StateFlow<List<RemoteDeletionCandidate>> = _pendingRemoteDeletions.asStateFlow()

    suspend fun refreshStatusFromPreferences() {
        val prefs = settingsRepository.preferencesFlow.first()
        val uid = prefs.authUser.uid
        if (!prefs.authUser.isSignedIn || uid.isBlank() || uid == "local_user") {
            _syncUiState.value = SyncUiState(status = CloudSyncStatus.GUEST_OFFLINE)
        } else {
            val lastSync = settingsRepository.getLastSyncServerTime(uid)
            _syncUiState.value = SyncUiState(
                status = if (lastSync > 0L) CloudSyncStatus.SYNCED else CloudSyncStatus.IDLE,
                lastSyncedAt = lastSync,
            )
        }
    }

    /**
     * Promotes a single Guest-mode book (`userId == "local_user"`) — along with its chapters,
     * bookmarks, and referenced local image assets — to the currently signed-in account and syncs
     * immediately. Re-keys deterministic `sample_*` IDs so starter samples never collide across
     * different Google accounts on PostgreSQL. Other Guest books remain untouched offline.
     */
    suspend fun syncBook(bookId: String): SyncOutcome = mutex.withLock {
        val prefs = settingsRepository.preferencesFlow.first()
        val uid = prefs.authUser.uid
        if (!prefs.authUser.isSignedIn || uid.isBlank() || uid == "local_user") {
            _syncUiState.value = SyncUiState(status = CloudSyncStatus.GUEST_OFFLINE)
            return@withLock SyncOutcome.SkippedGuest
        }

        _syncingBookIds.value = _syncingBookIds.value + bookId
        var effectiveBookId = bookId
        try {
            effectiveBookId = prepareBookForSyncLocked(bookId, uid)
            if (effectiveBookId != bookId) {
                _syncingBookIds.value = _syncingBookIds.value + effectiveBookId
            }

            val outcome = syncNowLocked()
            return@withLock when (outcome) {
                is SyncOutcome.Success -> {
                    val synced = database.bookDao().getBookById(effectiveBookId)
                    if (synced != null && synced.userId == uid && synced.syncStatus == SyncStatus.SYNCED.name) {
                        outcome.copy(syncedBookId = effectiveBookId)
                    } else {
                        val errMsg = "Book was rejected by server and stayed offline."
                        _syncUiState.value = _syncUiState.value.copy(
                            status = CloudSyncStatus.ERROR,
                            lastError = errMsg,
                        )
                        SyncOutcome.Failure(errMsg)
                    }
                }
                else -> outcome
            }
        } finally {
            _syncingBookIds.value = _syncingBookIds.value - bookId - effectiveBookId
        }
    }

    /**
     * Promotes and syncs user-selected Guest/pending Books and Scene Notes (Writing Entries)
     * together in one pass while keeping unselected Guest items strictly offline.
     */
    suspend fun syncSelectedItems(
        bookIds: Collection<String>,
        entryIds: Collection<String>,
    ): SyncOutcome = mutex.withLock {
        val prefs = settingsRepository.preferencesFlow.first()
        val uid = prefs.authUser.uid
        if (!prefs.authUser.isSignedIn || uid.isBlank() || uid == "local_user") {
            _syncUiState.value = SyncUiState(status = CloudSyncStatus.GUEST_OFFLINE)
            return@withLock SyncOutcome.SkippedGuest
        }

        val trackedBookIds = mutableSetOf<String>().apply { addAll(bookIds) }
        _syncingBookIds.value = _syncingBookIds.value + trackedBookIds
        try {
            val effectiveBookIds = mutableListOf<String>()
            for (id in bookIds) {
                val effective = prepareBookForSyncLocked(id, uid)
                effectiveBookIds.add(effective)
                if (effective != id) {
                    trackedBookIds.add(effective)
                    _syncingBookIds.value = _syncingBookIds.value + effective
                }
            }
            val effectiveEntryIds = entryIds.map { prepareEntryForSyncLocked(it, uid) }

            val outcome = syncNowLocked()
            return@withLock when (outcome) {
                is SyncOutcome.Success -> {
                    val anyBookPending = effectiveBookIds.any { id ->
                        val row = database.bookDao().getBookById(id)
                        row == null || row.userId != uid || row.syncStatus != SyncStatus.SYNCED.name
                    }
                    val anyEntryPending = effectiveEntryIds.any { id ->
                        val row = database.writingEntryDao().getEntryById(id)
                        row == null || row.userId != uid || row.syncStatus != SyncStatus.SYNCED.name
                    }
                    if (!anyBookPending && !anyEntryPending) {
                        outcome
                    } else {
                        val errMsg = "Some selected items could not be synced yet."
                        _syncUiState.value = _syncUiState.value.copy(
                            status = CloudSyncStatus.ERROR,
                            lastError = errMsg,
                        )
                        SyncOutcome.Failure(errMsg)
                    }
                }
                else -> outcome
            }
        } finally {
            _syncingBookIds.value = _syncingBookIds.value - trackedBookIds
        }
    }

    private suspend fun prepareBookForSyncLocked(bookId: String, uid: String): String {
        val book = database.bookDao().getBookById(bookId) ?: return bookId
        return if (book.lastSyncedAt == 0L && book.id.startsWith("sample_")) {
            rekeyBookForCloudSync(bookId, uid)
        } else {
            if (book.userId == "local_user" || book.userId.isBlank()) {
                promoteLocalBookToUid(bookId, uid)
            }
            bookId
        }
    }

    private suspend fun prepareEntryForSyncLocked(entryId: String, uid: String): String {
        val entry = database.writingEntryDao().getEntryById(entryId) ?: return entryId
        val now = System.currentTimeMillis()
        val referencedUris = RichContentSerializer.fromJson(entry.contentJson)
            .filter {
                it.type == BlockType.IMAGE &&
                    !it.imageUri.isNullOrBlank() &&
                    it.imageUri.startsWith("file://")
            }
            .mapNotNull { it.imageUri }
            .distinct()

        return if (entry.lastSyncedAt == 0L && entry.id.startsWith("sample_")) {
            val newId = UUID.randomUUID().toString()
            database.withTransaction {
                database.writingEntryDao().upsert(
                    entry.copy(
                        id = newId,
                        userId = uid,
                        syncStatus = SyncStatus.PENDING_UPSERT.name,
                        lastSyncedAt = 0L,
                        version = 1L,
                        updatedAt = now,
                    )
                )
                if (referencedUris.isNotEmpty()) {
                    database.imageAssetDao().migrateLocalUrisToUid(null, uid, referencedUris)
                }
                database.writingEntryDao().deleteById(entry.id)
            }
            newId
        } else {
            database.withTransaction {
                if (entry.userId == "local_user" || entry.userId.isBlank()) {
                    database.writingEntryDao().migrateEntryLocalUserToUid(entryId, uid, now)
                }
                if (referencedUris.isNotEmpty()) {
                    database.imageAssetDao().migrateLocalUrisToUid(null, uid, referencedUris)
                }
            }
            entryId
        }
    }

    private suspend fun promoteLocalBookToUid(bookId: String, uid: String) {
        val book = database.bookDao().getBookById(bookId) ?: return
        val now = System.currentTimeMillis()
        val chapters = database.chapterDao().getChaptersForBookOnce(bookId)
        val referencedImageUris = buildSet {
            book.coverImageUri?.takeIf { it.startsWith("file://") }?.let(::add)
            chapters.forEach { ch ->
                RichContentSerializer.fromJson(ch.contentJson)
                    .filter {
                        it.type == BlockType.IMAGE &&
                            !it.imageUri.isNullOrBlank() &&
                            it.imageUri.startsWith("file://")
                    }
                    .mapNotNullTo(this) { it.imageUri }
            }
        }.toList()

        database.withTransaction {
            database.bookDao().migrateBookLocalUserToUid(bookId, uid, now)
            database.chapterDao().markBookChaptersPendingSync(bookId)
            database.bookmarkDao().migrateBookBookmarksLocalUserToUid(bookId, uid)
            database.imageAssetDao().migrateBookImagesLocalUserToUid(bookId, uid)
            if (referencedImageUris.isNotEmpty()) {
                database.imageAssetDao().migrateLocalUrisToUid(bookId, uid, referencedImageUris)
            }
        }
    }

    /**
     * Reassigns fresh UUIDs to a never-synced local book (plus its chapters, bookmarks, and
     * book-scoped image links) so starter sample IDs or colliding IDs push cleanly without `FORBIDDEN`.
     */
    private suspend fun rekeyBookForCloudSync(oldBookId: String, uid: String): String {
        val book = database.bookDao().getBookById(oldBookId) ?: return oldBookId
        val chapters = database.chapterDao().getChaptersForBookOnce(oldBookId)
        val bookmarks = database.bookmarkDao().getAllBookmarksOnce().filter { it.bookId == oldBookId }
        val assets = database.imageAssetDao().getAllImagesOnce().filter { it.bookId == oldBookId }
        val referencedUris = buildSet {
            book.coverImageUri?.takeIf { it.startsWith("file://") }?.let(::add)
            chapters.forEach { ch ->
                RichContentSerializer.fromJson(ch.contentJson)
                    .filter {
                        it.type == BlockType.IMAGE &&
                            !it.imageUri.isNullOrBlank() &&
                            it.imageUri.startsWith("file://")
                    }
                    .mapNotNullTo(this) { it.imageUri }
            }
        }.toList()

        val newBookId = UUID.randomUUID().toString()
        val chapterIdMap = chapters.associate { ch ->
            val newChId = if (ch.id.startsWith("sample_") || ch.lastSyncedAt == 0L) {
                UUID.randomUUID().toString()
            } else {
                ch.id
            }
            ch.id to newChId
        }
        val now = System.currentTimeMillis()
        val mappedLastRead = book.lastReadChapterId?.let { chapterIdMap[it] ?: it }
        val mappedLastEdited = book.lastEditedChapterId?.let { chapterIdMap[it] ?: it }

        database.withTransaction {
            database.bookDao().upsert(
                book.copy(
                    id = newBookId,
                    userId = uid,
                    lastReadChapterId = mappedLastRead,
                    lastEditedChapterId = mappedLastEdited,
                    syncStatus = SyncStatus.PENDING_UPSERT.name,
                    lastSyncedAt = 0L,
                    version = 1L,
                    updatedAt = now,
                )
            )
            for (ch in chapters) {
                val newChId = chapterIdMap[ch.id] ?: UUID.randomUUID().toString()
                database.chapterDao().upsert(
                    ch.copy(
                        id = newChId,
                        bookId = newBookId,
                        syncStatus = SyncStatus.PENDING_UPSERT.name,
                        lastSyncedAt = 0L,
                        version = 1L,
                        updatedAt = now,
                    )
                )
            }
            for (bm in bookmarks) {
                val newBmId = if (bm.id.startsWith("sample_") || bm.lastSyncedAt == 0L) {
                    UUID.randomUUID().toString()
                } else {
                    bm.id
                }
                database.bookmarkDao().upsert(
                    bm.copy(
                        id = newBmId,
                        userId = uid,
                        bookId = newBookId,
                        chapterId = chapterIdMap[bm.chapterId] ?: bm.chapterId,
                        syncStatus = SyncStatus.PENDING_UPSERT.name,
                        lastSyncedAt = 0L,
                        version = 1L,
                        updatedAt = now,
                    )
                )
            }
            for (asset in assets) {
                database.imageAssetDao().upsert(
                    asset.copy(
                        userId = uid,
                        bookId = newBookId,
                        chapterId = asset.chapterId?.let { chapterIdMap[it] ?: it },
                        syncStatus = SyncStatus.PENDING_UPSERT.name,
                        updatedAt = now,
                    )
                )
            }
            if (referencedUris.isNotEmpty()) {
                database.imageAssetDao().migrateLocalUrisToUid(newBookId, uid, referencedUris)
            }
            database.bookDao().deleteById(oldBookId)
        }

        val currentPrefs = settingsRepository.preferencesFlow.first()
        if (currentPrefs.lastReadBookId == oldBookId && !mappedLastRead.isNullOrBlank()) {
            settingsRepository.setLastRead(newBookId, mappedLastRead)
        }
        if (currentPrefs.lastEditedBookId == oldBookId && !mappedLastEdited.isNullOrBlank()) {
            settingsRepository.setLastEdited(newBookId, mappedLastEdited)
        }

        return newBookId
    }

    suspend fun syncNow(): SyncOutcome = mutex.withLock {
        syncNowLocked()
    }

    suspend fun pushLockSettingsToCloud(enabled: Boolean, pinHash: String?) {
        val prefs = settingsRepository.preferencesFlow.first()
        if (!prefs.authUser.isSignedIn || prefs.authUser.uid.isBlank() || prefs.authUser.uid == "local_user") {
            return
        }
        runCatching {
            apiService.initSession(
                SessionInitRequest(
                    lockModeEnabled = enabled,
                    lockPinHash = pinHash,
                )
            )
        }
    }

    private suspend fun syncNowLocked(): SyncOutcome {
        val prefs = settingsRepository.preferencesFlow.first()
        val uid = prefs.authUser.uid

        // Strict Guest Rule: Guest user data & media NEVER leave the device.
        if (!prefs.authUser.isSignedIn || uid.isBlank() || uid == "local_user") {
            _syncUiState.value = SyncUiState(status = CloudSyncStatus.GUEST_OFFLINE)
            return SyncOutcome.SkippedGuest
        }

        _syncUiState.value = _syncUiState.value.copy(
            status = CloudSyncStatus.SYNCING,
            lastError = null,
        )

        return runCatching {
            if (uid !in initializedUsers) {
                // Never push default local lockModeEnabled=false on initial session handshake,
                // otherwise reinstalling the app would disable Private Lock on Cloud & Web!
                val sessionResp = apiService.initSession(SessionInitRequest())
                val remoteUser = sessionResp.user
                if (remoteUser.lockModeEnabled && !remoteUser.lockPinHash.isNullOrBlank()) {
                    settingsRepository.applyRemoteLockState(true, remoteUser.lockPinHash)
                } else if (!remoteUser.lockModeEnabled && prefs.isLockEnabled) {
                    settingsRepository.applyRemoteLockState(false, null)
                }
                initializedUsers.add(uid)
            }

            val bookDao = database.bookDao()
            val chapterDao = database.chapterDao()
            val entryDao = database.writingEntryDao()
            val imageDao = database.imageAssetDao()
            val bookmarkDao = database.bookmarkDao()

            var pushedApplied = 0
            var conflictCopies = 0

            // 1. Media Upload / Delete Phase (uploads pending local images to S3 bucket first so
            // outbound books/chapters can reference cloud-portable remoteUrls instead of file://)
            val pendingMedia = imageDao.getPendingSync().filter { it.userId == uid }
            for (asset in pendingMedia) {
                if (asset.isDeleted) {
                    if (!asset.remoteUrl.isNullOrBlank() || !asset.storageKey.isNullOrBlank()) {
                        runCatching { apiService.deleteMedia(asset.id) }
                    }
                    imageDao.markSynced(asset.id, System.currentTimeMillis(), asset.version)
                    pushedApplied++
                } else if (asset.remoteUrl.isNullOrBlank()) {
                    val file = resolveReadableFile(asset.localUri)
                    if (file != null) {
                        val originalMime = asset.mimeType.ifBlank { "image/jpeg" }
                        val originalName = asset.fileName.ifBlank { file.name }
                        val (uploadBytes, uploadMime, uploadName) = prepareCompressedUploadPayload(
                            file = file,
                            originalMime = originalMime,
                            originalFileName = originalName,
                        )
                        val mediaType = uploadMime.toMediaTypeOrNull()
                        val filePart = MultipartBody.Part.createFormData(
                            name = "file",
                            filename = uploadName,
                            body = uploadBytes.toRequestBody(mediaType),
                        )
                        val textType = "text/plain".toMediaTypeOrNull()
                        val uploaded = apiService.uploadMedia(
                            file = filePart,
                            id = asset.id.toRequestBody(textType),
                            bookId = asset.bookId?.toRequestBody(textType),
                            chapterId = asset.chapterId?.toRequestBody(textType),
                            fileName = uploadName.toRequestBody(textType),
                            createdAt = asset.createdAt.toString().toRequestBody(textType),
                        ).asset
                        imageDao.markSynced(
                            assetId = asset.id,
                            syncedAt = uploaded.serverUpdatedAt ?: uploaded.updatedAt,
                            version = uploaded.version,
                            remoteUrl = uploaded.remoteUrl,
                            storageKey = uploaded.storageKey,
                        )
                        pushedApplied++
                    }
                }
            }

            val localToRemoteUri = imageDao.getAllImagesForUserOnce(uid)
                .mapNotNull { asset ->
                    val remote = asset.remoteUrl?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                    asset.localUri to remote
                }
                .toMap()

            // 2. Push Phase (strictly scoped to signed-in `uid`, never `"local_user"`)
            val ownedBookIds = bookDao.getBookIdsForUser(uid).toSet()
            val pendingBooks = bookDao.getPendingSync().filter { it.userId == uid }
            val pendingBookIds = pendingBooks.map { it.id }.toSet()
            val validBookIds = ownedBookIds + pendingBookIds

            val pendingChapters = chapterDao.getPendingSync().filter { it.bookId in validBookIds }
            val pendingEntries = entryDao.getPendingSync().filter { it.userId == uid }
            val pendingImageMeta = imageDao.getPendingSync().filter { it.userId == uid }
            val pendingBookmarks = bookmarkDao.getPendingSync()
                .filter { it.userId == uid && it.bookId in validBookIds }

            val hasPending = pendingBooks.isNotEmpty() ||
                pendingChapters.isNotEmpty() ||
                pendingEntries.isNotEmpty() ||
                pendingImageMeta.isNotEmpty() ||
                pendingBookmarks.isNotEmpty()

            if (hasPending) {
                val pushRes = apiService.pushSync(
                    SyncPushRequest(
                        books = pendingBooks.map {
                            val dto = it.toRemoteDto()
                            dto.copy(coverImageUri = rewriteToRemoteUri(dto.coverImageUri, localToRemoteUri))
                        },
                        chapters = pendingChapters.map {
                            val dto = it.toRemoteDto()
                            dto.copy(
                                contentJson = rewriteBlocksToRemoteUri(dto.contentJson, localToRemoteUri),
                                force = true,
                            )
                        },
                        writingEntries = pendingEntries.map {
                            val dto = it.toRemoteDto()
                            dto.copy(
                                contentJson = rewriteBlocksToRemoteUri(dto.contentJson, localToRemoteUri),
                                force = true,
                            )
                        },
                        imageAssets = pendingImageMeta.map { it.toRemoteDto() },
                        bookmarks = pendingBookmarks.map { it.toRemoteDto() },
                    )
                )

                database.withTransaction {
                    for (item in pushRes.applied) {
                        when (item.entityType) {
                            "book" -> bookDao.markSynced(item.id, item.serverUpdatedAt, item.version)
                            "chapter" -> chapterDao.markSynced(item.id, item.serverUpdatedAt, item.version)
                            "writingEntry" -> entryDao.markSynced(item.id, item.serverUpdatedAt, item.version)
                            "imageAsset" -> imageDao.markSynced(item.id, item.serverUpdatedAt, item.version)
                            "bookmark" -> bookmarkDao.markSynced(item.id, item.serverUpdatedAt, item.version)
                        }
                        pushedApplied++
                    }

                    // Handle version conflicts without losing local chapter edits
                    for (conflict in pushRes.conflicts) {
                        when (conflict.entityType) {
                            "chapter" -> {
                                val local = chapterDao.getChapterByIdIncludingDeleted(conflict.id)
                                if (local != null && !local.isDeleted) {
                                    val now = System.currentTimeMillis()
                                    val nextNum = (chapterDao.getChaptersForBookOnce(local.bookId)
                                        .maxOfOrNull { it.chapterNumber } ?: local.chapterNumber) + 1
                                    val copyTitle = if (local.title.endsWith("(Conflict Copy)")) {
                                        local.title
                                    } else {
                                        "${local.title} (Conflict Copy)"
                                    }
                                    chapterDao.upsert(
                                        local.copy(
                                            id = UUID.randomUUID().toString(),
                                            title = copyTitle,
                                            chapterNumber = nextNum,
                                            syncStatus = SyncStatus.PENDING_UPSERT.name,
                                            lastSyncedAt = 0L,
                                            version = 1L,
                                            updatedAt = now,
                                        )
                                    )
                                    conflictCopies++
                                }
                                chapterDao.markSynced(conflict.id, pushRes.serverTime, conflict.serverVersion)
                            }
                            "book" -> bookDao.markSynced(conflict.id, pushRes.serverTime, conflict.serverVersion)
                            "writingEntry" -> entryDao.markSynced(conflict.id, pushRes.serverTime, conflict.serverVersion)
                            "imageAsset" -> imageDao.markSynced(conflict.id, pushRes.serverTime, conflict.serverVersion)
                            "bookmark" -> bookmarkDao.markSynced(conflict.id, pushRes.serverTime, conflict.serverVersion)
                        }
                    }
                }
            }

            // 3. Pull Phase (delta since last serverTime for this uid + remote image caching)
            val since = settingsRepository.getLastSyncServerTime(uid)
            val pull = apiService.pullSync(since)

            val remoteToLocalUri = mutableMapOf<String, String>()
            imageDao.getAllImagesForUserOnce(uid).forEach { existing ->
                val rem = existing.remoteUrl?.takeIf { it.isNotBlank() }
                if (rem != null && existing.localUri.startsWith("file://")) {
                    remoteToLocalUri[rem] = existing.localUri
                }
            }

            val cachedAssetLocalUris = mutableMapOf<String, String>()
            for (dto in pull.imageAssets) {
                val existing = imageDao.getByIdIncludingDeleted(dto.id)
                if (dto.isDeleted) {
                    if (existing?.localUri?.startsWith("file://") == true) {
                        mediaManager?.deleteLocalUriIfOwned(existing.localUri)
                    }
                } else {
                    val existingLocal = existing?.localUri?.takeIf {
                        it.startsWith("file://") && resolveReadableFile(it) != null
                    }
                    val cached = existingLocal ?: dto.remoteUrl?.let { remUrl ->
                        mediaManager?.cacheRemoteImageIfNeeded(remUrl, dto.id, dto.mimeType)
                    }
                    if (cached != null) {
                        cachedAssetLocalUris[dto.id] = cached
                        dto.remoteUrl?.let { remoteToLocalUri[it] = cached }
                    }
                }
            }

            val detectedDeletions = mutableListOf<RemoteDeletionCandidate>()
            database.withTransaction {
                for (dto in pull.imageAssets) {
                    val existingLocal = cachedAssetLocalUris[dto.id]
                        ?: imageDao.getByIdIncludingDeleted(dto.id)?.localUri
                    imageDao.upsert(dto.toSyncedEntity(uid, existingLocal, pull.serverTime))
                }
                for (dto in pull.books) {
                    if (dto.isDeleted) {
                        val existing = bookDao.getBookById(dto.id)
                        if (existing != null && !existing.isDeleted) {
                            detectedDeletions += RemoteDeletionCandidate(
                                id = dto.id,
                                entityType = "BOOK",
                                title = existing.title.ifBlank { dto.title },
                                bookId = dto.id,
                                deletedAt = dto.deletedAt ?: pull.serverTime,
                            )
                            continue
                        }
                    }
                    val resolvedCover = rewriteFromRemoteUri(dto.coverImageUri, remoteToLocalUri)
                    bookDao.upsert(dto.copy(coverImageUri = resolvedCover).toSyncedEntity(uid, pull.serverTime))
                }
                val currentBookIds = bookDao.getBookIdsForUser(uid).toSet()
                for (dto in pull.chapters) {
                    if (dto.isDeleted) {
                        val existing = chapterDao.getChapterById(dto.id)
                        if (existing != null && !existing.isDeleted) {
                            detectedDeletions += RemoteDeletionCandidate(
                                id = dto.id,
                                entityType = "CHAPTER",
                                title = existing.title.ifBlank { dto.title },
                                bookId = existing.bookId,
                                deletedAt = dto.deletedAt ?: pull.serverTime,
                            )
                            continue
                        }
                    }
                    if (dto.bookId in currentBookIds) {
                        val resolvedBlocks = rewriteBlocksFromRemoteUri(dto.contentJson, remoteToLocalUri)
                        chapterDao.upsert(dto.copy(contentJson = resolvedBlocks).toSyncedEntity(pull.serverTime))
                    }
                }
                for (dto in pull.writingEntries) {
                    if (dto.isDeleted) {
                        val existing = entryDao.getEntryById(dto.id)
                        if (existing != null && !existing.isDeleted) {
                            detectedDeletions += RemoteDeletionCandidate(
                                id = dto.id,
                                entityType = "ENTRY",
                                title = existing.title.ifBlank { dto.title },
                                deletedAt = dto.deletedAt ?: pull.serverTime,
                            )
                            continue
                        }
                    }
                    val resolvedBlocks = rewriteBlocksFromRemoteUri(dto.contentJson, remoteToLocalUri)
                    entryDao.upsert(dto.copy(contentJson = resolvedBlocks).toSyncedEntity(uid, pull.serverTime))
                }
                for (dto in pull.bookmarks) {
                    if (dto.bookId in currentBookIds &&
                        chapterDao.getChapterByIdIncludingDeleted(dto.chapterId) != null
                    ) {
                        bookmarkDao.upsert(dto.toSyncedEntity(uid, pull.serverTime))
                    }
                }
            }
            if (detectedDeletions.isNotEmpty()) {
                val existingIds = _pendingRemoteDeletions.value.map { it.id }.toSet()
                _pendingRemoteDeletions.value = _pendingRemoteDeletions.value +
                    detectedDeletions.filterNot { it.id in existingIds }
            }

            // 4. Preferences Two-Way Sync (only for logged-in user)
            val remotePrefs = pull.preferences
            if (remotePrefs != null && remotePrefs.updatedAt > prefs.readingPreferences.updatedAt) {
                remotePrefs.appThemeMode
                    ?.let { runCatching { AppThemeMode.valueOf(it) }.getOrNull() }
                    ?.let { settingsRepository.setAppThemeMode(it) }
                remotePrefs.librarySort
                    ?.let { runCatching { LibrarySortOption.valueOf(it) }.getOrNull() }
                    ?.let { settingsRepository.setDefaultLibrarySort(it) }
                remotePrefs.libraryViewMode
                    ?.let { runCatching { LibraryViewMode.valueOf(it) }.getOrNull() }
                    ?.let { settingsRepository.setLibraryViewMode(it) }
                if (!remotePrefs.lastReadBookId.isNullOrBlank() && !remotePrefs.lastReadChapterId.isNullOrBlank()) {
                    settingsRepository.setLastRead(remotePrefs.lastReadBookId, remotePrefs.lastReadChapterId)
                }
                if (!remotePrefs.lastEditedBookId.isNullOrBlank() && !remotePrefs.lastEditedChapterId.isNullOrBlank()) {
                    settingsRepository.setLastEdited(remotePrefs.lastEditedBookId, remotePrefs.lastEditedChapterId)
                }
                settingsRepository.updateReadingPreferences(
                    remotePrefs.toDomainReadingPreferences(uid),
                    preserveTimestamp = true,
                )
            } else if (prefs.readingPreferences.updatedAt > since) {
                apiService.updatePreferences(prefs.toRemotePreferencesDto())
            }

            settingsRepository.setLastSyncServerTime(uid, pull.serverTime)
            val pulledCount = pull.books.size + pull.chapters.size + pull.writingEntries.size +
                pull.imageAssets.size + pull.bookmarks.size

            _syncUiState.value = SyncUiState(
                status = CloudSyncStatus.SYNCED,
                lastSyncedAt = pull.serverTime,
                lastError = null,
                lastAppliedCount = pushedApplied + pulledCount,
                conflictCopiesCreated = conflictCopies,
            )
            SyncOutcome.Success(
                pushedCount = pushedApplied,
                pulledCount = pulledCount,
                conflictCopies = conflictCopies,
            )
        }.getOrElse { err ->
            val msg = err.localizedMessage ?: "Cloud sync failed."
            _syncUiState.value = _syncUiState.value.copy(
                status = CloudSyncStatus.ERROR,
                lastError = msg,
            )
            SyncOutcome.Failure(msg)
        }
    }

    suspend fun confirmPermanentRemoteDeletions() {
        val items = _pendingRemoteDeletions.value
        if (items.isEmpty()) return
        val bookDao = database.bookDao()
        val chapterDao = database.chapterDao()
        val entryDao = database.writingEntryDao()
        database.withTransaction {
            for (item in items) {
                when (item.entityType) {
                    "BOOK" -> {
                        bookDao.softDeleteById(item.id, item.deletedAt)
                        chapterDao.softDeleteByBookId(item.id, item.deletedAt)
                    }
                    "CHAPTER" -> chapterDao.softDeleteById(item.id, item.deletedAt)
                    "ENTRY" -> entryDao.softDeleteById(item.id, item.deletedAt)
                }
            }
        }
        _pendingRemoteDeletions.value = emptyList()
    }

    fun keepRemoteDeletionsOffline() {
        _pendingRemoteDeletions.value = emptyList()
    }

    private fun resolveReadableFile(localUri: String?): File? {
        mediaManager?.resolveOwnedLocalFile(localUri)?.let { return it }
        if (localUri.isNullOrBlank() || !localUri.startsWith("file://")) return null
        val parsed = Uri.parse(localUri).path?.let(::File)
        if (parsed != null && parsed.exists() && parsed.length() > 0L) return parsed
        val fallback = File(Uri.decode(localUri.removePrefix("file://")))
        return fallback.takeIf { it.exists() && it.length() > 0L }
    }

    private fun rewriteToRemoteUri(uri: String?, map: Map<String, String>): String? {
        if (uri.isNullOrBlank() || uri.startsWith("drawable://")) return uri
        return map[uri] ?: uri
    }

    private fun rewriteFromRemoteUri(uri: String?, map: Map<String, String>): String? {
        if (uri.isNullOrBlank() || uri.startsWith("drawable://")) return uri
        return map[uri] ?: uri
    }

    private fun rewriteBlocksToRemoteUri(blocks: List<RichBlock>, map: Map<String, String>): List<RichBlock> {
        if (map.isEmpty()) return blocks
        return blocks.map { b ->
            if (b.type == BlockType.IMAGE && !b.imageUri.isNullOrBlank()) {
                b.copy(imageUri = rewriteToRemoteUri(b.imageUri, map))
            } else {
                b
            }
        }
    }

    private fun rewriteBlocksFromRemoteUri(blocks: List<RichBlock>, map: Map<String, String>): List<RichBlock> {
        if (map.isEmpty()) return blocks
        return blocks.map { b ->
            if (b.type == BlockType.IMAGE && !b.imageUri.isNullOrBlank()) {
                b.copy(imageUri = rewriteFromRemoteUri(b.imageUri, map))
            } else {
                b
            }
        }
    }

    companion object {
        private const val MAX_CLOUD_IMAGE_PX = 1600
        private const val SKIP_COMPRESS_BELOW_BYTES = 80L * 1024L

        @Suppress("DEPRECATION")
        internal fun prepareCompressedUploadPayload(
            file: File,
            originalMime: String,
            originalFileName: String,
        ): Triple<ByteArray, String, String> {
            val rawBytes = file.readBytes()
            if (rawBytes.size <= SKIP_COMPRESS_BELOW_BYTES || !originalMime.startsWith("image/")) {
                return Triple(rawBytes, originalMime, originalFileName)
            }
            return try {
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, bounds)
                if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
                    return Triple(rawBytes, originalMime, originalFileName)
                }

                var sample = 1
                val maxSide = maxOf(bounds.outWidth, bounds.outHeight)
                while (maxSide / (sample * 2) >= MAX_CLOUD_IMAGE_PX) {
                    sample *= 2
                }
                val decodeOpts = BitmapFactory.Options().apply {
                    inJustDecodeBounds = false
                    inSampleSize = sample.coerceAtLeast(1)
                }
                val decoded = BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, decodeOpts)
                    ?: return Triple(rawBytes, originalMime, originalFileName)

                val scaled = if (decoded.width > MAX_CLOUD_IMAGE_PX || decoded.height > MAX_CLOUD_IMAGE_PX) {
                    val scale = MAX_CLOUD_IMAGE_PX.toFloat() / maxOf(decoded.width, decoded.height).toFloat()
                    val w = (decoded.width * scale).toInt().coerceAtLeast(1)
                    val h = (decoded.height * scale).toInt().coerceAtLeast(1)
                    Bitmap.createScaledBitmap(decoded, w, h, true).also {
                        if (it !== decoded) decoded.recycle()
                    }
                } else {
                    decoded
                }

                val out = ByteArrayOutputStream()
                val format = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    Bitmap.CompressFormat.WEBP_LOSSY
                } else {
                    Bitmap.CompressFormat.WEBP
                }
                val ok = try {
                    scaled.compress(format, 78, out)
                } finally {
                    scaled.recycle()
                }

                val compressed = out.toByteArray()
                if (ok && compressed.isNotEmpty() && compressed.size < rawBytes.size) {
                    val base = originalFileName.replace(Regex("\\.[A-Za-z0-9]+$"), "").ifBlank { "image" }
                    Triple(compressed, "image/webp", "$base.webp")
                } else {
                    Triple(rawBytes, originalMime, originalFileName)
                }
            } catch (_: Exception) {
                Triple(rawBytes, originalMime, originalFileName)
            }
        }
    }
}
