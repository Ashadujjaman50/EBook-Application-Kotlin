package com.example.data

import android.content.Context
import com.example.data.local.DataStoreSettingsRepository
import com.example.data.local.FolioDatabase
import com.example.data.local.LocalBookRepository
import com.example.data.local.LocalBookmarkRepository
import com.example.data.local.LocalChapterRepository
import com.example.data.local.LocalImageRepository
import com.example.data.local.LocalLibraryExportService
import com.example.data.local.LocalMediaManager
import com.example.data.local.LocalSearchService
import com.example.data.local.LocalWritingEntryRepository
import com.example.data.local.SampleLibrarySeeder
import com.example.data.repository.BookRepository
import com.example.data.repository.BookmarkRepository
import com.example.data.repository.ChapterRepository
import com.example.data.repository.ImageRepository
import com.example.data.repository.LibraryExportService
import com.example.data.repository.SearchService
import com.example.data.repository.SettingsRepository
import com.example.data.repository.WritingEntryRepository

/**
 * Lightweight dependency container providing abstract repository interfaces
 * so the UI and ViewModels remain decoupled from storage implementation.
 */
class FolioContainer(context: Context) {
    private val appContext = context.applicationContext
    private val database = FolioDatabase.getInstance(appContext)

    val mediaManager = LocalMediaManager(appContext)
    val settingsRepository: SettingsRepository = DataStoreSettingsRepository(appContext)
    val bookRepository: BookRepository = LocalBookRepository(database.bookDao(), database.chapterDao())
    val chapterRepository: ChapterRepository = LocalChapterRepository(database.chapterDao(), database.bookDao())
    val writingEntryRepository: WritingEntryRepository = LocalWritingEntryRepository(database.writingEntryDao())
    val imageRepository: ImageRepository = LocalImageRepository(database.imageAssetDao(), database.bookDao(), mediaManager)
    val bookmarkRepository: BookmarkRepository = LocalBookmarkRepository(database.bookmarkDao())
    val searchService: SearchService = LocalSearchService(
        database.bookDao(),
        database.chapterDao(),
        database.writingEntryDao(),
        database.bookmarkDao(),
    )
    val exportService: LibraryExportService = LocalLibraryExportService(
        database.bookDao(),
        database.chapterDao(),
        database.writingEntryDao(),
        database.bookmarkDao(),
    )
    val sampleSeeder = SampleLibrarySeeder(
        bookRepository = bookRepository,
        chapterRepository = chapterRepository,
        writingEntryRepository = writingEntryRepository,
        bookmarkRepository = bookmarkRepository,
        settingsRepository = settingsRepository,
    )
}
