package com.ashadujjaman.akhor.data.sync

import android.content.Context
import android.net.Uri
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.ashadujjaman.akhor.data.local.DataStoreSettingsRepository
import com.ashadujjaman.akhor.data.local.FolioDatabase
import com.ashadujjaman.akhor.data.local.LocalMediaManager
import com.ashadujjaman.akhor.data.local.toEntity
import com.ashadujjaman.akhor.data.remote.AkhorApiService
import com.ashadujjaman.akhor.data.remote.AkhorNetworkClient
import com.ashadujjaman.akhor.data.remote.MediaAssetResponse
import com.ashadujjaman.akhor.data.remote.PreferencesResponse
import com.ashadujjaman.akhor.data.remote.RemoteBookDto
import com.ashadujjaman.akhor.data.remote.RemoteChapterDto
import com.ashadujjaman.akhor.data.remote.RemoteImageAssetDto
import com.ashadujjaman.akhor.data.remote.RemotePreferencesDto
import com.ashadujjaman.akhor.data.remote.RemoteUserDto
import com.ashadujjaman.akhor.data.remote.SessionInitRequest
import com.ashadujjaman.akhor.data.remote.SessionInitResponse
import com.ashadujjaman.akhor.data.remote.SyncAppliedDto
import com.ashadujjaman.akhor.data.remote.SyncConflictDto
import com.ashadujjaman.akhor.data.remote.SyncPullResponse
import com.ashadujjaman.akhor.data.remote.SyncPushRequest
import com.ashadujjaman.akhor.data.remote.SyncPushResponse
import com.ashadujjaman.akhor.data.repository.AuthRepository
import com.ashadujjaman.akhor.data.repository.GoogleSignInResult
import com.ashadujjaman.akhor.domain.model.AuthUser
import com.ashadujjaman.akhor.domain.model.BlockType
import com.ashadujjaman.akhor.domain.model.Book
import com.ashadujjaman.akhor.domain.model.Chapter
import com.ashadujjaman.akhor.domain.model.ImageAsset
import com.ashadujjaman.akhor.domain.model.ReadingPreferences
import com.ashadujjaman.akhor.domain.model.ReadingTheme
import com.ashadujjaman.akhor.domain.model.RichBlock
import com.ashadujjaman.akhor.domain.model.RichContentSerializer
import com.ashadujjaman.akhor.domain.model.SyncStatus
import com.ashadujjaman.akhor.domain.model.WritingEntry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import okhttp3.MultipartBody
import okhttp3.RequestBody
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
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class FolioSyncManagerTest {

    private lateinit var context: Context
    private lateinit var db: FolioDatabase
    private lateinit var settingsRepo: DataStoreSettingsRepository
    private lateinit var fakeAuth: FakeAuthRepository
    private lateinit var fakeApi: FakeAkhorApiService
    private lateinit var syncManager: FolioSyncManager

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, FolioDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        settingsRepo = DataStoreSettingsRepository(context)
        fakeAuth = FakeAuthRepository()
        fakeApi = FakeAkhorApiService()
        syncManager = FolioSyncManager(
            database = db,
            settingsRepository = settingsRepo,
            authRepository = fakeAuth,
            apiService = fakeApi,
        )
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `guest mode stays strictly offline with zero backend calls`() = runTest {
        settingsRepo.setAuthUser(AuthUser(isSignedIn = false))
        db.bookDao().upsert(Book(id = "guest_book", userId = "local_user", title = "Guest Diary").toEntity())

        val outcome = syncManager.syncNow()

        assertTrue(outcome is SyncOutcome.SkippedGuest)
        assertEquals(CloudSyncStatus.GUEST_OFFLINE, syncManager.syncUiState.value.status)
        assertEquals(0, fakeApi.sessionCalls)
        assertEquals(0, fakeApi.pushRequests.size)
        assertEquals(0, fakeApi.pullCalls)
    }

    @Test
    fun `signed-in user syncs only uid-owned records and leaves guest local_user books offline`() = runTest {
        val uid = "fb_uid_writer_1"
        settingsRepo.setAuthUser(AuthUser(uid = uid, displayName = "Anindya", isSignedIn = true))

        // Local guest book MUST stay offline-only
        db.bookDao().upsert(Book(id = "guest_offline_book", userId = "local_user", title = "Guest Only").toEntity())
        db.writingEntryDao().upsert(WritingEntry(id = "guest_entry", userId = "local_user", title = "Guest Note").toEntity())

        // Signed-in user's book and chapter MUST push cleanly
        db.bookDao().upsert(Book(id = "user_book_1", userId = uid, title = "বর্ষার চিঠি").toEntity())
        db.chapterDao().upsert(
            Chapter(
                id = "user_ch_1",
                bookId = "user_book_1",
                title = "প্রথম পাতা",
                chapterNumber = 1,
                blocks = listOf(RichBlock(text = "মেঘলা আকাশ")),
            ).toEntity()
        )

        fakeApi.pullResponse = SyncPullResponse(
            serverTime = 5000L,
            since = 0L,
            books = listOf(
                RemoteBookDto(
                    id = "web_book_2",
                    userId = uid,
                    title = "Written on Web",
                    version = 1L,
                    createdAt = 3000L,
                    updatedAt = 4000L,
                    serverUpdatedAt = 5000L,
                )
            ),
            chapters = listOf(
                RemoteChapterDto(
                    id = "web_ch_2",
                    bookId = "web_book_2",
                    userId = uid,
                    title = "Web Chapter 1",
                    chapterNumber = 1,
                    contentJson = listOf(RichBlock(type = BlockType.PARAGRAPH, text = "Hello from Web")),
                    version = 1L,
                    createdAt = 3000L,
                    updatedAt = 4000L,
                    serverUpdatedAt = 5000L,
                )
            ),
        )

        val outcome = syncManager.syncNow()
        assertTrue(outcome is SyncOutcome.Success)
        val success = outcome as SyncOutcome.Success
        assertEquals(2, success.pushedCount)
        assertEquals(2, success.pulledCount)

        // Verify only uid-owned records were pushed (never guest_offline_book / guest_entry)
        assertEquals(1, fakeApi.pushRequests.size)
        val pushed = fakeApi.pushRequests.single()
        assertEquals(listOf("user_book_1"), pushed.books.map { it.id })
        assertEquals(listOf("user_ch_1"), pushed.chapters.map { it.id })
        assertTrue(pushed.writingEntries.isEmpty())

        // Guest book still untouched and un-synced locally
        val guestLocal = db.bookDao().getBookById("guest_offline_book")!!
        assertEquals(SyncStatus.PENDING_UPSERT.name, guestLocal.syncStatus)

        // Signed-in book marked SYNCED
        val syncedUserBook = db.bookDao().getBookById("user_book_1")!!
        assertEquals(SyncStatus.SYNCED.name, syncedUserBook.syncStatus)

        // Web book & chapter pulled into Room
        val pulledWebChapter = db.chapterDao().getChapterById("web_ch_2")
        assertNotNull(pulledWebChapter)
        assertEquals(SyncStatus.SYNCED.name, pulledWebChapter!!.syncStatus)
        assertEquals(5000L, settingsRepo.getLastSyncServerTime(uid))
    }

    @Test
    fun `chapter version conflict preserves local edit as Conflict Copy and pulls server chapter`() = runTest {
        val uid = "fb_uid_conflict"
        settingsRepo.setAuthUser(AuthUser(uid = uid, displayName = "Writer", isSignedIn = true))

        db.bookDao().upsert(Book(id = "b_conf", userId = uid, title = "Book", syncStatus = SyncStatus.SYNCED, lastSyncedAt = 100L).toEntity())
        db.chapterDao().upsert(
            Chapter(
                id = "c_conf",
                bookId = "b_conf",
                title = "Chapter One",
                chapterNumber = 1,
                blocks = listOf(RichBlock(text = "Offline phone draft")),
                syncStatus = SyncStatus.PENDING_UPSERT,
                lastSyncedAt = 100L,
                version = 2L,
            ).toEntity()
        )

        fakeApi.nextPushResponse = SyncPushResponse(
            applied = emptyList(),
            conflicts = listOf(
                SyncConflictDto(
                    entityType = "chapter",
                    id = "c_conf",
                    clientBaseVersion = 1L,
                    serverVersion = 3L,
                )
            ),
            serverTime = 9000L,
        )
        fakeApi.pullResponse = SyncPullResponse(
            serverTime = 9000L,
            chapters = listOf(
                RemoteChapterDto(
                    id = "c_conf",
                    bookId = "b_conf",
                    userId = uid,
                    title = "Chapter One",
                    chapterNumber = 1,
                    contentJson = listOf(RichBlock(text = "Newer Web edit")),
                    version = 3L,
                    createdAt = 1000L,
                    updatedAt = 8500L,
                    serverUpdatedAt = 9000L,
                )
            ),
        )

        val outcome = syncManager.syncNow() as SyncOutcome.Success
        assertEquals(1, outcome.conflictCopies)

        val allChapters = db.chapterDao().getChaptersForBookOnce("b_conf")
        assertEquals(2, allChapters.size)
        val serverChapter = allChapters.first { it.id == "c_conf" }
        val copyChapter = allChapters.first { it.id != "c_conf" }
        assertTrue(serverChapter.contentJson.contains("Newer Web edit"))
        assertEquals("Chapter One (Conflict Copy)", copyChapter.title)
        assertTrue(copyChapter.contentJson.contains("Offline phone draft"))
        assertEquals(SyncStatus.PENDING_UPSERT.name, copyChapter.syncStatus)
        assertFalse(copyChapter.isDeleted)
    }

    @Test
    fun `signed-in media uploads to S3 API, rewrites outbound book and chapter URIs to remoteUrl, and keeps guest images offline`() = runTest {
        val uid = "fb_uid_media"
        settingsRepo.setAuthUser(AuthUser(uid = uid, displayName = "Artist", isSignedIn = true))

        val mediaDir = File(context.filesDir, "folio_media").apply { mkdirs() }
        val userImgFile = File(mediaDir, "user_scene.jpg").apply { writeBytes(byteArrayOf(1, 2, 3, 4)) }
        val guestImgFile = File(mediaDir, "guest_scene.jpg").apply { writeBytes(byteArrayOf(5, 6, 7, 8)) }
        val userLocalUri = Uri.fromFile(userImgFile).toString()
        val guestLocalUri = Uri.fromFile(guestImgFile).toString()

        db.imageAssetDao().upsert(
            ImageAsset(
                id = "asset_guest",
                userId = "local_user",
                localUri = guestLocalUri,
                fileName = "guest_scene.jpg",
            ).toEntity()
        )
        db.imageAssetDao().upsert(
            ImageAsset(
                id = "asset_user",
                userId = uid,
                bookId = "b_media",
                chapterId = "c_media",
                localUri = userLocalUri,
                fileName = "user_scene.jpg",
            ).toEntity()
        )
        db.bookDao().upsert(
            Book(
                id = "b_media",
                userId = uid,
                title = "Illustrated Cloud Book",
                coverImageUri = userLocalUri,
            ).toEntity()
        )
        db.chapterDao().upsert(
            Chapter(
                id = "c_media",
                bookId = "b_media",
                title = "Illustrated Chapter",
                chapterNumber = 1,
                blocks = listOf(
                    RichBlock.imageBlock(uri = userLocalUri, caption = "User Photo"),
                    RichBlock.imageBlock(uri = LocalMediaManager.DRAWABLE_RAINY_WINDOW, caption = "Default Plate"),
                ),
            ).toEntity()
        )

        val outcome = syncManager.syncNow() as SyncOutcome.Success
        assertTrue(outcome.pushedCount >= 3)

        // Only signed-in asset uploaded (never asset_guest)
        assertEquals(listOf("asset_user"), fakeApi.uploadedMediaIds)

        val savedAsset = db.imageAssetDao().getById("asset_user")!!
        assertEquals("https://cdn.akhor.app/media/asset_user.jpg", savedAsset.remoteUrl)
        assertEquals("fb_uid_media/asset_user.jpg", savedAsset.storageKey)
        assertEquals(userLocalUri, savedAsset.localUri)
        assertEquals(SyncStatus.SYNCED.name, savedAsset.syncStatus)

        // Outbound push payload carries cloud remoteUrl while keeping bundled drawable:// intact
        val pushed = fakeApi.pushRequests.single()
        assertEquals("https://cdn.akhor.app/media/asset_user.jpg", pushed.books.single().coverImageUri)
        val pushedBlocks = pushed.chapters.single().contentJson
        assertEquals("https://cdn.akhor.app/media/asset_user.jpg", pushedBlocks[0].imageUri)
        assertEquals(LocalMediaManager.DRAWABLE_RAINY_WINDOW, pushedBlocks[1].imageUri)

        // Room chapter keeps fast local file:// offline
        val localBlocks = RichContentSerializer.fromJson(db.chapterDao().getChapterById("c_media")!!.contentJson)
        assertEquals(userLocalUri, localBlocks[0].imageUri)

        // Deleting a synced remote asset triggers backend DELETE /api/media/{id}
        db.imageAssetDao().softDeleteById("asset_user", System.currentTimeMillis())
        syncManager.syncNow()
        assertEquals(listOf("asset_user"), fakeApi.deletedMediaIds)
    }

    @Test
    fun `remote reading preferences overwrite stale local preferences and preserve remote timestamp`() = runTest {
        val uid = "fb_uid_prefs"
        settingsRepo.setAuthUser(AuthUser(uid = uid, displayName = "Reader", isSignedIn = true))
        settingsRepo.updateReadingPreferences(
            ReadingPreferences(
                fontSizeSp = 18f,
                lineSpacingSp = 24f,
                updatedAt = 1000L,
            ),
            preserveTimestamp = true,
        )

        fakeApi.pullResponse = SyncPullResponse(
            serverTime = 6000L,
            preferences = RemotePreferencesDto(
                userId = uid,
                readingTheme = "DARK",
                readingFontSize = 22f,
                readingLineSpacingSp = 28f,
                updatedAt = 5000L,
                serverUpdatedAt = 6000L,
            ),
        )

        val outcome = syncManager.syncNow()
        assertTrue(outcome is SyncOutcome.Success)

        val updated = settingsRepo.preferencesFlow.first()
        assertEquals(ReadingTheme.DARK, updated.readingPreferences.readingTheme)
        assertEquals(22f, updated.readingPreferences.fontSizeSp, 0.01f)
        assertEquals(28f, updated.readingPreferences.lineSpacingSp, 0.01f)
        assertEquals(5000L, updated.readingPreferences.updatedAt)
    }

    @Test
    fun `resolveBaseUrl keeps emulator host on emulator and rewrites 10_0_2_2 to loopback for USB real device`() {
        assertEquals(
            "http://10.0.2.2:4000/",
            AkhorNetworkClient.resolveBaseUrl(
                isEmulator = true,
                configuredBaseUrl = "http://10.0.2.2:4000/",
                isDebug = true,
            ),
        )
        assertEquals(
            "http://127.0.0.1:4000/",
            AkhorNetworkClient.resolveBaseUrl(
                isEmulator = false,
                configuredBaseUrl = "http://10.0.2.2:4000/",
                isDebug = true,
            ),
        )
        assertEquals(
            AkhorNetworkClient.PRODUCTION_API_BASE_URL,
            AkhorNetworkClient.resolveBaseUrl(
                isEmulator = false,
                configuredBaseUrl = "http://10.0.2.2:4000/",
                isDebug = false,
            ),
        )
        assertEquals(
            "https://fs1mdevn97ytaxa1kcqm7zdd.sin.prisma.build/",
            AkhorNetworkClient.resolveBaseUrl(
                isEmulator = false,
                configuredBaseUrl = "https://fs1mdevn97ytaxa1kcqm7zdd.sin.prisma.build",
                isDebug = false,
            ),
        )
    }

    @Test
    fun `syncBook promotes and syncs only the selected guest book while keeping other guest books offline`() = runTest {
        val uid = "fb_uid_select"
        settingsRepo.setAuthUser(AuthUser(uid = uid, displayName = "Author", isSignedIn = true))

        val mediaDir = File(context.filesDir, "folio_media").apply { mkdirs() }
        val coverFile = File(mediaDir, "guest_cover_pick.jpg").apply { writeBytes(byteArrayOf(7, 8, 9)) }
        val coverUri = Uri.fromFile(coverFile).toString()

        db.imageAssetDao().upsert(
            ImageAsset(
                id = "asset_g1",
                userId = "local_user",
                bookId = null,
                localUri = coverUri,
                fileName = "guest_cover_pick.jpg",
            ).toEntity()
        )
        db.bookDao().upsert(
            Book(
                id = "b_guest_1",
                userId = "local_user",
                title = "Selected Guest Book",
                coverImageUri = coverUri,
            ).toEntity()
        )
        db.chapterDao().upsert(
            Chapter(
                id = "c_guest_1",
                bookId = "b_guest_1",
                title = "Chapter 1",
                chapterNumber = 1,
                blocks = listOf(RichBlock(text = "Guest draft ready for cloud")),
            ).toEntity()
        )
        db.bookDao().upsert(
            Book(
                id = "b_guest_2",
                userId = "local_user",
                title = "Other Guest Book",
            ).toEntity()
        )

        val outcome = syncManager.syncBook("b_guest_1") as SyncOutcome.Success
        assertTrue(outcome.pushedCount >= 3)

        val promoted = db.bookDao().getBookById("b_guest_1")!!
        assertEquals(uid, promoted.userId)
        assertEquals(SyncStatus.SYNCED.name, promoted.syncStatus)

        val promotedChapter = db.chapterDao().getChapterById("c_guest_1")!!
        assertEquals(SyncStatus.SYNCED.name, promotedChapter.syncStatus)

        val untouched = db.bookDao().getBookById("b_guest_2")!!
        assertEquals("local_user", untouched.userId)
        assertEquals(SyncStatus.PENDING_UPSERT.name, untouched.syncStatus)
        assertEquals(listOf("asset_g1"), fakeApi.uploadedMediaIds)
    }

    @Test
    fun `syncBook rekeys deterministic sample IDs to unique UUIDs so sample books sync without cross-user FORBIDDEN collision`() = runTest {
        val uid = "fb_uid_real_device"
        settingsRepo.setAuthUser(AuthUser(uid = uid, displayName = "Ashadujjaman", isSignedIn = true))

        db.bookDao().upsert(
            Book(
                id = "sample_book_nil_akash",
                userId = "local_user",
                title = "নীল আকাশের নিচে",
                lastReadChapterId = "sample_ch_prothom_dekha",
                lastEditedChapterId = "sample_ch_prothom_dekha",
            ).toEntity()
        )
        db.chapterDao().upsert(
            Chapter(
                id = "sample_ch_prothom_dekha",
                bookId = "sample_book_nil_akash",
                title = "প্রথম দেখা",
                chapterNumber = 1,
                blocks = listOf(RichBlock(text = "বইয়ের দোকানের সেই বিকেল")),
            ).toEntity()
        )

        val outcome = syncManager.syncBook("sample_book_nil_akash") as SyncOutcome.Success
        val newBookId = outcome.syncedBookId!!
        assertFalse(newBookId.startsWith("sample_"))
        assertEquals(null, db.bookDao().getBookById("sample_book_nil_akash"))

        val synced = db.bookDao().getBookById(newBookId)!!
        assertEquals(uid, synced.userId)
        assertEquals(SyncStatus.SYNCED.name, synced.syncStatus)

        val chapters = db.chapterDao().getChaptersForBookOnce(newBookId)
        assertEquals(1, chapters.size)
        assertFalse(chapters.single().id.startsWith("sample_"))
        assertEquals(SyncStatus.SYNCED.name, chapters.single().syncStatus)
    }

    @Test
    fun `syncSelectedItems promotes selected book and scene note while leaving unchecked guest items offline`() = runTest {
        val uid = "fb_uid_batch"
        settingsRepo.setAuthUser(AuthUser(uid = uid, displayName = "Ashad", isSignedIn = true))

        db.bookDao().upsert(Book(id = "b_sel", userId = "local_user", title = "Selected Book").toEntity())
        db.bookDao().upsert(Book(id = "b_skip", userId = "local_user", title = "Skipped Book").toEntity())
        db.writingEntryDao().upsert(WritingEntry(id = "sample_entry_1", userId = "local_user", title = "Picked Note").toEntity())
        db.writingEntryDao().upsert(WritingEntry(id = "e_skip", userId = "local_user", title = "Skipped Note").toEntity())

        val outcome = syncManager.syncSelectedItems(
            bookIds = setOf("b_sel"),
            entryIds = setOf("sample_entry_1"),
        )
        assertTrue(outcome is SyncOutcome.Success)

        assertEquals(SyncStatus.SYNCED.name, db.bookDao().getBookById("b_sel")!!.syncStatus)
        assertEquals("local_user", db.bookDao().getBookById("b_skip")!!.userId)
        assertEquals("local_user", db.writingEntryDao().getEntryById("e_skip")!!.userId)
        val syncedEntries = db.writingEntryDao().getAllEntriesOnce().filter { it.userId == uid }
        assertEquals(1, syncedEntries.size)
        assertEquals("Picked Note", syncedEntries.single().title)
        assertEquals(SyncStatus.SYNCED.name, syncedEntries.single().syncStatus)
    }

    private class FakeAuthRepository : AuthRepository {
        override fun isGoogleSignInConfigured(): Boolean = true
        override suspend fun signInWithGoogle(activityContext: Context): GoogleSignInResult = GoogleSignInResult.Cancelled
        override suspend fun signOut() = Unit
        override fun currentSignedInUser(): AuthUser? = null
        override suspend fun getIdToken(forceRefresh: Boolean): String? = "fake-token"
    }

    private class FakeAkhorApiService : AkhorApiService {
        var sessionCalls = 0
        var pullCalls = 0
        val pushRequests = mutableListOf<SyncPushRequest>()
        val uploadedMediaIds = mutableListOf<String>()
        val deletedMediaIds = mutableListOf<String>()
        var nextPushResponse: SyncPushResponse? = null
        var pullResponse: SyncPullResponse = SyncPullResponse(serverTime = 1000L)

        override suspend fun initSession(body: SessionInitRequest): SessionInitResponse {
            sessionCalls++
            return SessionInitResponse(
                user = RemoteUserDto(uid = "uid", authorDisplayName = body.authorDisplayName ?: "Me"),
                preferences = RemotePreferencesDto(),
                serverTime = 1000L,
            )
        }

        override suspend fun verifyWebQrLogin(
            body: com.ashadujjaman.akhor.data.remote.QrVerifyRequestDto,
        ): com.ashadujjaman.akhor.data.remote.QrVerifyResponseDto {
            return com.ashadujjaman.akhor.data.remote.QrVerifyResponseDto(ok = true, status = "APPROVED")
        }

        override suspend fun getDevices(): com.ashadujjaman.akhor.data.remote.DeviceListResponseDto {
            return com.ashadujjaman.akhor.data.remote.DeviceListResponseDto()
        }

        override suspend fun removeDevice(
            deviceId: String,
            pin: String?,
        ): com.ashadujjaman.akhor.data.remote.RemoveDeviceResponseDto {
            return com.ashadujjaman.akhor.data.remote.RemoveDeviceResponseDto(ok = true, removedDeviceId = deviceId)
        }

        override suspend fun pushSync(body: SyncPushRequest): SyncPushResponse {
            pushRequests.add(body)
            nextPushResponse?.let { return it }
            val now = 2000L
            val applied = buildList {
                body.books.forEach { add(SyncAppliedDto("book", it.id, it.version, now, it.isDeleted)) }
                body.chapters.forEach { add(SyncAppliedDto("chapter", it.id, it.version, now, it.isDeleted)) }
                body.writingEntries.forEach { add(SyncAppliedDto("writingEntry", it.id, it.version, now, it.isDeleted)) }
                body.imageAssets.forEach { add(SyncAppliedDto("imageAsset", it.id, it.version, now, it.isDeleted)) }
                body.bookmarks.forEach { add(SyncAppliedDto("bookmark", it.id, it.version, now, it.isDeleted)) }
            }
            return SyncPushResponse(applied = applied, serverTime = now)
        }

        override suspend fun pullSync(since: Long): SyncPullResponse {
            pullCalls++
            return pullResponse
        }

        override suspend fun updatePreferences(body: RemotePreferencesDto): PreferencesResponse {
            return PreferencesResponse(preferences = body)
        }

        override suspend fun uploadMedia(
            file: MultipartBody.Part,
            id: RequestBody,
            bookId: RequestBody?,
            chapterId: RequestBody?,
            fileName: RequestBody,
            createdAt: RequestBody,
        ): MediaAssetResponse {
            val buf = okio.Buffer()
            id.writeTo(buf)
            val idStr = buf.readUtf8()
            uploadedMediaIds.add(idStr)
            return MediaAssetResponse(
                asset = RemoteImageAssetDto(
                    id = idStr,
                    fileName = "$idStr.jpg",
                    mimeType = "image/jpeg",
                    fileSizeBytes = 4L,
                    storageKey = "fb_uid_media/$idStr.jpg",
                    remoteUrl = "https://cdn.akhor.app/media/$idStr.jpg",
                    version = 1L,
                    createdAt = 1000L,
                    updatedAt = 2000L,
                    serverUpdatedAt = 2000L,
                )
            )
        }

        override suspend fun deleteMedia(assetId: String): MediaAssetResponse {
            deletedMediaIds.add(assetId)
            return MediaAssetResponse(
                asset = RemoteImageAssetDto(
                    id = assetId,
                    fileName = "$assetId.jpg",
                    isDeleted = true,
                    version = 2L,
                    createdAt = 1000L,
                    updatedAt = 3000L,
                    serverUpdatedAt = 3000L,
                )
            )
        }
    }
}
