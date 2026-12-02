package com.ashadujjaman.akhor.data

import android.content.Context
import com.ashadujjaman.akhor.data.auth.GoogleAuthRepository
import com.ashadujjaman.akhor.data.local.DataStoreSettingsRepository
import com.ashadujjaman.akhor.data.local.FolioDatabase
import com.ashadujjaman.akhor.data.local.LocalBookRepository
import com.ashadujjaman.akhor.data.local.LocalBookmarkRepository
import com.ashadujjaman.akhor.data.local.LocalChapterRepository
import com.ashadujjaman.akhor.data.local.LocalImageRepository
import com.ashadujjaman.akhor.data.local.LocalLibraryExportService
import com.ashadujjaman.akhor.data.local.LocalMediaManager
import com.ashadujjaman.akhor.data.local.LocalSearchService
import com.ashadujjaman.akhor.data.local.LocalWritingEntryRepository
import com.ashadujjaman.akhor.data.local.SampleLibrarySeeder
import com.ashadujjaman.akhor.data.remote.AkhorApiService
import com.ashadujjaman.akhor.data.remote.AkhorNetworkClient
import com.ashadujjaman.akhor.data.repository.AuthRepository
import com.ashadujjaman.akhor.data.repository.BookRepository
import com.ashadujjaman.akhor.data.repository.BookmarkRepository
import com.ashadujjaman.akhor.data.repository.ChapterRepository
import com.ashadujjaman.akhor.data.repository.ImageRepository
import com.ashadujjaman.akhor.data.repository.LibraryExportService
import com.ashadujjaman.akhor.data.repository.SearchService
import com.ashadujjaman.akhor.data.repository.SettingsRepository
import com.ashadujjaman.akhor.data.repository.WritingEntryRepository
import com.ashadujjaman.akhor.data.sync.FolioSyncManager
import com.ashadujjaman.akhor.data.sync.SyncWorker

/**
 * Lightweight dependency container providing abstract repository interfaces
 * so the UI, ViewModels, and WorkManager remain decoupled from storage implementation.
 */
class FolioContainer(context: Context) {
    private val appContext = context.applicationContext
    private val database = FolioDatabase.getInstance(appContext)

    val mediaManager = LocalMediaManager(appContext)
    val authRepository: AuthRepository = GoogleAuthRepository(appContext)
    val settingsRepository: SettingsRepository = DataStoreSettingsRepository(appContext)
    val bookRepository: BookRepository = LocalBookRepository(
        database = database,
        bookDao = database.bookDao(),
        chapterDao = database.chapterDao(),
        writingEntryDao = database.writingEntryDao(),
        imageAssetDao = database.imageAssetDao(),
        mediaManager = mediaManager,
        bookmarkDao = database.bookmarkDao(),
    )
    val chapterRepository: ChapterRepository = LocalChapterRepository(
        database = database,
        chapterDao = database.chapterDao(),
        bookDao = database.bookDao(),
        writingEntryDao = database.writingEntryDao(),
        imageAssetDao = database.imageAssetDao(),
        mediaManager = mediaManager,
        bookmarkDao = database.bookmarkDao(),
    )
    val writingEntryRepository: WritingEntryRepository = LocalWritingEntryRepository(
        database = database,
        entryDao = database.writingEntryDao(),
        bookDao = database.bookDao(),
        chapterDao = database.chapterDao(),
        imageAssetDao = database.imageAssetDao(),
        mediaManager = mediaManager,
    )
    val imageRepository: ImageRepository = LocalImageRepository(database.imageAssetDao(), database.bookDao(), mediaManager)
    val bookmarkRepository: BookmarkRepository = LocalBookmarkRepository(database.bookmarkDao())
    val searchService: SearchService = LocalSearchService(
        database.bookDao(),
        database.chapterDao(),
        database.writingEntryDao(),
        database.bookmarkDao(),
    )
    val exportService: LibraryExportService = LocalLibraryExportService(
        database = database,
        bookDao = database.bookDao(),
        chapterDao = database.chapterDao(),
        entryDao = database.writingEntryDao(),
        bookmarkDao = database.bookmarkDao(),
        context = appContext,
    )
    val sampleSeeder = SampleLibrarySeeder(
        bookRepository = bookRepository,
        chapterRepository = chapterRepository,
        writingEntryRepository = writingEntryRepository,
        bookmarkRepository = bookmarkRepository,
        settingsRepository = settingsRepository,
    )

    val apiService: AkhorApiService = AkhorNetworkClient.createApiService(authRepository)
    val syncManager: FolioSyncManager = FolioSyncManager(
        database = database,
        settingsRepository = settingsRepository,
        authRepository = authRepository,
        apiService = apiService,
        mediaManager = mediaManager,
    )

    fun scheduleSyncIfSignedIn(isSignedIn: Boolean) {
        if (!isSignedIn) return
        runCatching { SyncWorker.enqueueOneTime(appContext) }
    }

    fun enablePeriodicSyncIfSignedIn(isSignedIn: Boolean) {
        if (!isSignedIn) return
        runCatching { SyncWorker.schedulePeriodic(appContext) }
    }

    fun cancelAllCloudSync() {
        runCatching { SyncWorker.cancelAll(appContext) }
    }
}

object FolioContainerHolder {
    @Volatile
    private var instance: FolioContainer? = null

    fun getOrCreate(context: Context): FolioContainer {
        return instance ?: synchronized(this) {
            instance ?: FolioContainer(context.applicationContext).also { instance = it }
        }
    }
}
