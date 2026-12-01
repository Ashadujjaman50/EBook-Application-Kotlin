package com.example.ui.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.FolioContainer
import com.example.domain.model.AppPreferences
import com.example.domain.model.AppThemeMode
import com.example.domain.model.Book
import com.example.domain.model.BookGenre
import com.example.domain.model.BookStatus
import com.example.domain.model.BookType
import com.example.domain.model.BookWithStats
import com.example.domain.model.Bookmark
import com.example.domain.model.Chapter
import com.example.domain.model.CoverTemplate
import com.example.domain.model.LibrarySortOption
import com.example.domain.model.LibraryViewMode
import com.example.domain.model.ReadingPreferences
import com.example.domain.model.RichBlock
import com.example.domain.model.RichContentUtils
import com.example.domain.model.SearchResult
import com.example.domain.model.StorageUsageStats
import com.example.domain.model.WritingEntry
import com.example.domain.model.WritingEntryType
import com.example.domain.model.WritingStats
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

class FolioViewModel(
    val container: FolioContainer,
) : ViewModel() {

    val preferences: StateFlow<AppPreferences> = container.settingsRepository.preferencesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppPreferences())

    val booksWithStats: StateFlow<List<BookWithStats>> = container.bookRepository.observeBooksWithStats()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val writingEntries: StateFlow<List<WritingEntry>> = container.writingEntryRepository.observeAllEntries()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bookmarks: StateFlow<List<Bookmark>> = container.bookmarkRepository.observeAllBookmarks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val writingStats: StateFlow<WritingStats> = combine(booksWithStats, writingEntries) { books, entries ->
        val activeBooks = books.filter { it.book.status != BookStatus.ARCHIVED }
        val totalChapters = activeBooks.sumOf { it.chapterCount }
        val totalWords = activeBooks.sumOf { it.wordCount } + entries.sumOf { it.wordCount }
        val recentBook = activeBooks.maxByOrNull { it.book.updatedAt }?.book
        WritingStats(
            totalBooks = activeBooks.size,
            totalChapters = totalChapters,
            totalWords = totalWords,
            totalEntries = entries.size,
            recentlyEditedBook = recentBook,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), WritingStats())

    val continueReadingBook: StateFlow<BookWithStats?> = combine(booksWithStats, preferences) { books, prefs ->
        val active = books.filter { it.book.status != BookStatus.ARCHIVED }
        val byPref = prefs.lastReadBookId?.let { id -> active.find { it.book.id == id } }
        byPref ?: active.firstOrNull { it.book.lastReadProgress > 0f } ?: active.firstOrNull()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _storageStats = MutableStateFlow(StorageUsageStats())
    val storageStats: StateFlow<StorageUsageStats> = _storageStats.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchResults = MutableStateFlow<List<SearchResult>>(emptyList())
    val searchResults: StateFlow<List<SearchResult>> = _searchResults.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    init {
        viewModelScope.launch {
            container.sampleSeeder.seedIfFirstLaunch()
            refreshStorageStats()
        }
    }

    fun showMessage(message: String) {
        _snackbarMessage.value = message
    }

    fun consumeMessage() {
        _snackbarMessage.value = null
    }

    fun refreshStorageStats() {
        viewModelScope.launch {
            _storageStats.value = container.imageRepository.calculateStorageUsage()
        }
    }

    // --- Book Operations ---

    suspend fun createBook(
        title: String,
        subtitle: String,
        description: String,
        genre: BookGenre,
        bookType: BookType,
        coverTemplate: CoverTemplate,
        coverColorHex: String,
        coverImageUri: String?,
        authorName: String,
        status: BookStatus,
        initialChapterTitle: String? = null,
    ): Pair<String, String> {
        val now = System.currentTimeMillis()
        val bookId = UUID.randomUUID().toString()
        val firstChapterId = UUID.randomUUID().toString()
        val finalTitle = title.trim().ifBlank { "Untitled Story" }
        val finalAuthor = authorName.trim().ifBlank { preferences.value.authorDisplayName.ifBlank { "Me" } }

        val book = Book(
            id = bookId,
            title = finalTitle,
            subtitle = subtitle.trim(),
            description = description.trim(),
            genre = genre,
            bookType = bookType,
            coverTemplate = if (!coverImageUri.isNullOrBlank()) CoverTemplate.CUSTOM_IMAGE else coverTemplate,
            coverColorHex = coverColorHex,
            coverImageUri = coverImageUri,
            authorName = finalAuthor,
            status = status,
            lastEditedChapterId = firstChapterId,
            createdAt = now,
            updatedAt = now,
        )
        val defaultChapterName = initialChapterTitle ?: when (bookType) {
            BookType.SHORT_STORY -> finalTitle
            BookType.PERSONAL_JOURNAL, BookType.DIARY -> "Entry 1"
            BookType.POETRY -> "Poem 1"
            else -> "Chapter 1"
        }
        val chapter = Chapter(
            id = firstChapterId,
            bookId = bookId,
            title = defaultChapterName,
            chapterNumber = 1,
            blocks = listOf(RichBlock.emptyParagraph()),
            createdAt = now,
            updatedAt = now,
        )
        container.bookRepository.upsertBook(book)
        container.chapterRepository.upsertChapter(chapter)
        container.settingsRepository.setLastEdited(bookId, firstChapterId)
        refreshStorageStats()
        return bookId to firstChapterId
    }

    fun updateBook(book: Book) {
        viewModelScope.launch {
            container.bookRepository.upsertBook(book.copy(updatedAt = System.currentTimeMillis()))
            showMessage("Book details updated")
        }
    }

    fun toggleArchiveBook(book: Book) {
        viewModelScope.launch {
            val newStatus = if (book.status == BookStatus.ARCHIVED) BookStatus.IN_PROGRESS else BookStatus.ARCHIVED
            container.bookRepository.upsertBook(
                book.copy(status = newStatus, updatedAt = System.currentTimeMillis())
            )
            showMessage(if (newStatus == BookStatus.ARCHIVED) "Moved to Archive" else "Restored from Archive")
        }
    }

    fun deleteBook(bookId: String) {
        viewModelScope.launch {
            container.bookRepository.deleteBook(bookId)
            refreshStorageStats()
            showMessage("Book deleted")
        }
    }

    suspend fun importCoverImage(uri: Uri, bookId: String? = null): String? {
        val asset = container.imageRepository.importFromUri(uri, bookId = bookId, chapterId = null)
        refreshStorageStats()
        return asset?.localUri
    }

    // --- Chapter Operations ---

    suspend fun addChapter(bookId: String, title: String): Chapter {
        val existing = container.chapterRepository.getChaptersForBook(bookId)
        val nextNumber = (existing.maxOfOrNull { it.chapterNumber } ?: 0) + 1
        val now = System.currentTimeMillis()
        val chapter = Chapter(
            id = UUID.randomUUID().toString(),
            bookId = bookId,
            title = title.trim().ifBlank { "Chapter $nextNumber" },
            chapterNumber = nextNumber,
            blocks = listOf(RichBlock.emptyParagraph()),
            createdAt = now,
            updatedAt = now,
        )
        container.chapterRepository.upsertChapter(chapter)
        return chapter
    }

    fun renameChapter(chapter: Chapter, newTitle: String) {
        if (newTitle.isBlank()) return
        viewModelScope.launch {
            container.chapterRepository.upsertChapter(
                chapter.copy(title = newTitle.trim(), updatedAt = System.currentTimeMillis())
            )
            showMessage("Chapter renamed")
        }
    }

    fun reorderChapters(bookId: String, orderedChapterIds: List<String>) {
        viewModelScope.launch {
            container.chapterRepository.reorderChapters(bookId, orderedChapterIds)
        }
    }

    fun deleteChapter(chapterId: String) {
        viewModelScope.launch {
            container.chapterRepository.deleteChapter(chapterId)
            showMessage("Chapter removed")
        }
    }

    // --- Mode C: Standalone Writing Entries ---

    suspend fun createWritingEntry(
        title: String = "",
        type: WritingEntryType = WritingEntryType.PARAGRAPH,
    ): WritingEntry {
        val existing = writingEntries.value
        val now = System.currentTimeMillis()
        val entry = WritingEntry(
            id = UUID.randomUUID().toString(),
            title = title.trim().ifBlank { "Untitled ${type.label}" },
            blocks = listOf(RichBlock.emptyParagraph()),
            entryType = type,
            sortOrder = existing.size,
            wordCount = 0,
            createdAt = now,
            updatedAt = now,
        )
        container.writingEntryRepository.upsertEntry(entry)
        return entry
    }

    fun reorderWritingEntries(orderedIds: List<String>) {
        viewModelScope.launch {
            container.writingEntryRepository.reorderEntries(orderedIds)
        }
    }

    fun deleteWritingEntry(entryId: String) {
        viewModelScope.launch {
            container.writingEntryRepository.deleteEntry(entryId)
            showMessage("Writing entry deleted")
        }
    }

    suspend fun combineEntriesIntoBook(entryIds: List<String>, bookTitle: String): String? {
        val selected = writingEntries.value.filter { it.id in entryIds }
        if (selected.isEmpty()) return null

        val now = System.currentTimeMillis()
        val bookId = UUID.randomUUID().toString()
        val firstChapterId = UUID.randomUUID().toString()
        val combinedBlocks = mutableListOf<RichBlock>()

        selected.forEachIndexed { idx, entry ->
            if (idx > 0) combinedBlocks.add(RichBlock.dividerBlock())
            if (entry.title.isNotBlank()) {
                combinedBlocks.add(
                    RichBlock(
                        type = com.example.domain.model.BlockType.HEADING_2,
                        text = entry.title,
                    )
                )
            }
            combinedBlocks.addAll(entry.blocks.map { it.copy(id = UUID.randomUUID().toString()) })
        }

        val book = Book(
            id = bookId,
            title = bookTitle.trim().ifBlank { "Combined Anthology" },
            description = "Compiled from ${selected.size} writing entries.",
            genre = BookGenre.LITERARY_FICTION,
            bookType = BookType.SHORT_STORY,
            coverTemplate = CoverTemplate.EDITORIAL_FRAME,
            coverColorHex = "#3D5A4C",
            authorName = preferences.value.authorDisplayName.ifBlank { "Me" },
            status = BookStatus.DRAFT,
            lastEditedChapterId = firstChapterId,
            createdAt = now,
            updatedAt = now,
        )
        val chapter = Chapter(
            id = firstChapterId,
            bookId = bookId,
            title = book.title,
            chapterNumber = 1,
            blocks = combinedBlocks,
            wordCount = RichContentUtils.countWords(combinedBlocks),
            characterCount = RichContentUtils.countCharacters(combinedBlocks),
            createdAt = now,
            updatedAt = now,
        )
        container.bookRepository.upsertBook(book)
        container.chapterRepository.upsertChapter(chapter)
        showMessage("Combined ${selected.size} entries into \"${book.title}\"")
        return bookId
    }

    // --- Reading & Bookmarks ---

    fun updateReadingProgress(bookId: String, chapterId: String, progress: Float) {
        viewModelScope.launch {
            container.bookRepository.updateReadingPosition(bookId, chapterId, progress)
            container.settingsRepository.setLastRead(bookId, chapterId)
            if (progress >= 0.92f) {
                container.chapterRepository.markChapterRead(chapterId, true)
            }
        }
    }

    fun addBookmark(
        bookId: String,
        chapterId: String,
        bookTitle: String,
        chapterTitle: String,
        positionPercent: Float,
        excerpt: String,
        note: String,
    ) {
        viewModelScope.launch {
            val bookmark = Bookmark(
                id = UUID.randomUUID().toString(),
                bookId = bookId,
                chapterId = chapterId,
                bookTitle = bookTitle,
                chapterTitle = chapterTitle,
                positionPercent = positionPercent,
                excerpt = excerpt.take(180),
                note = note.trim(),
                createdAt = System.currentTimeMillis(),
            )
            container.bookmarkRepository.upsertBookmark(bookmark)
            showMessage("Bookmark saved")
        }
    }

    fun updateBookmarkNote(bookmark: Bookmark, newNote: String) {
        viewModelScope.launch {
            container.bookmarkRepository.upsertBookmark(bookmark.copy(note = newNote.trim()))
            showMessage("Note updated")
        }
    }

    fun deleteBookmark(bookmarkId: String) {
        viewModelScope.launch {
            container.bookmarkRepository.deleteBookmark(bookmarkId)
            showMessage("Bookmark removed")
        }
    }

    // --- Preferences ---

    fun setAppThemeMode(mode: AppThemeMode) {
        viewModelScope.launch { container.settingsRepository.setAppThemeMode(mode) }
    }

    fun cycleQuickTheme(currentlyDark: Boolean) {
        setAppThemeMode(if (currentlyDark) AppThemeMode.LIGHT else AppThemeMode.DARK)
    }

    fun updateReadingPreferences(prefs: ReadingPreferences) {
        viewModelScope.launch { container.settingsRepository.updateReadingPreferences(prefs) }
    }

    fun setDefaultLibrarySort(sort: LibrarySortOption) {
        viewModelScope.launch { container.settingsRepository.setDefaultLibrarySort(sort) }
    }

    fun setLibraryViewMode(mode: LibraryViewMode) {
        viewModelScope.launch { container.settingsRepository.setLibraryViewMode(mode) }
    }

    fun setAuthorDisplayName(name: String) {
        viewModelScope.launch { container.settingsRepository.setAuthorDisplayName(name) }
    }

    // --- Search ---

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
        viewModelScope.launch {
            _searchResults.value = container.searchService.search(query)
        }
    }

    // --- Backup, Export, & Sample Data ---

    fun clearAllLibraryData() {
        viewModelScope.launch {
            container.bookRepository.deleteAllBooks()
            container.writingEntryRepository.deleteAllEntries()
            container.bookmarkRepository.deleteAllBookmarks()
            refreshStorageStats()
            showMessage("Library cleared. Your bookshelf is ready for its first story.")
        }
    }

    fun restoreSampleLibrary() {
        viewModelScope.launch {
            container.sampleSeeder.seedSampleLibrary()
            refreshStorageStats()
            showMessage("Sample stories restored")
        }
    }

    suspend fun getContinueWritingTarget(): Pair<String, String>? {
        val prefs = preferences.first()
        val books = booksWithStats.value.filter { it.book.status != BookStatus.ARCHIVED }
        if (books.isEmpty()) return null

        val targetBook = prefs.lastEditedBookId?.let { id -> books.find { it.book.id == id } }
            ?: books.maxByOrNull { it.book.updatedAt }
            ?: return null

        val targetChapterId = targetBook.book.lastEditedChapterId
            ?.takeIf { chId -> targetBook.chapters.any { it.id == chId } }
            ?: targetBook.chapters.lastOrNull()?.id
            ?: addChapter(targetBook.book.id, "Chapter 1").id

        return targetBook.book.id to targetChapterId
    }

    companion object {
        fun factory(container: FolioContainer): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return FolioViewModel(container) as T
                }
            }
    }
}
