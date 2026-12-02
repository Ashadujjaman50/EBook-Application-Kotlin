package com.ashadujjaman.akhor.ui.viewmodel

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.ashadujjaman.akhor.data.FolioContainer
import com.ashadujjaman.akhor.data.repository.GoogleSignInResult
import com.ashadujjaman.akhor.domain.model.AppPreferences
import com.ashadujjaman.akhor.domain.model.AppThemeMode
import com.ashadujjaman.akhor.domain.model.AuthUser
import com.ashadujjaman.akhor.domain.model.Book
import com.ashadujjaman.akhor.domain.model.BookGenre
import com.ashadujjaman.akhor.domain.model.BookStatus
import com.ashadujjaman.akhor.domain.model.BookType
import com.ashadujjaman.akhor.domain.model.BookWithStats
import com.ashadujjaman.akhor.domain.model.Bookmark
import com.ashadujjaman.akhor.domain.model.Chapter
import com.ashadujjaman.akhor.domain.model.CoverTemplate
import com.ashadujjaman.akhor.domain.model.ImageAsset
import com.ashadujjaman.akhor.domain.model.LibrarySortOption
import com.ashadujjaman.akhor.domain.model.LibraryViewMode
import com.ashadujjaman.akhor.domain.model.ReadingPreferences
import com.ashadujjaman.akhor.domain.model.RichBlock
import com.ashadujjaman.akhor.domain.model.RichContentUtils
import com.ashadujjaman.akhor.domain.model.SearchResult
import com.ashadujjaman.akhor.domain.model.StorageUsageStats
import com.ashadujjaman.akhor.domain.model.WritingEntry
import com.ashadujjaman.akhor.domain.model.WritingEntryType
import com.ashadujjaman.akhor.domain.model.WritingStats
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

class FolioViewModel(
    val container: FolioContainer,
) : ViewModel() {

    val preferencesOrNull: StateFlow<AppPreferences?> = container.settingsRepository.preferencesFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val preferences: StateFlow<AppPreferences> = preferencesOrNull
        .filterNotNull()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppPreferences())

    private val _isAuthBusy = MutableStateFlow(false)
    val isAuthBusy: StateFlow<Boolean> = _isAuthBusy.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    private val _isPrivateUnlocked = MutableStateFlow(false)
    val isPrivateUnlocked: StateFlow<Boolean> = _isPrivateUnlocked.asStateFlow()

    val booksWithStats: StateFlow<List<BookWithStats>> = container.bookRepository.observeBooksWithStats()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val writingEntries: StateFlow<List<WritingEntry>> = container.writingEntryRepository.observeAllEntries()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bookmarks: StateFlow<List<Bookmark>> = container.bookmarkRepository.observeAllBookmarks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val galleryImages: StateFlow<List<ImageAsset>> = container.imageRepository.observeGalleryImages()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val writingStats: StateFlow<WritingStats> = combine(booksWithStats, writingEntries) { books, entries ->
        val activeBooks = books.filter { it.book.status != BookStatus.ARCHIVED && !it.book.isLocked }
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
        val active = books.filter { it.book.status != BookStatus.ARCHIVED && !it.book.isLocked }
        val byPref = prefs.lastReadBookId?.let { id -> active.find { it.book.id == id } }
        byPref ?: active.firstOrNull { it.book.lastReadProgress > 0f } ?: active.firstOrNull()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _storageStats = MutableStateFlow(StorageUsageStats())
    val storageStats: StateFlow<StorageUsageStats> = _storageStats.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _rawSearchResults = MutableStateFlow<List<SearchResult>>(emptyList())
    val searchResults: StateFlow<List<SearchResult>> = combine(
        _rawSearchResults,
        booksWithStats,
        preferences,
        _isPrivateUnlocked,
    ) { results, books, prefs, unlocked ->
        val lockedBookIds = books.filter { it.book.isLocked }.map { it.book.id }.toSet()
        val canSeeLocked = prefs.authUser.isSignedIn && (!prefs.isLockEnabled || unlocked)
        if (canSeeLocked || lockedBookIds.isEmpty()) {
            results
        } else {
            results.filter { it.bookId == null || it.bookId !in lockedBookIds }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    init {
        viewModelScope.launch {
            container.sampleSeeder.seedIfFirstLaunch()
            container.authRepository.currentSignedInUser()?.let { firebaseUser ->
                val stored = container.settingsRepository.preferencesFlow.first()
                if (!stored.authUser.isSignedIn || stored.authUser.uid != firebaseUser.uid) {
                    container.settingsRepository.setAuthUser(firebaseUser)
                }
            }
            refreshStorageStats()
        }
    }

    // --- Optional Google Authentication ---

    fun signInWithGoogle(activityContext: Context) {
        if (_isAuthBusy.value) return
        _isAuthBusy.value = true
        _authError.value = null
        viewModelScope.launch {
            when (val result = container.authRepository.signInWithGoogle(activityContext)) {
                is GoogleSignInResult.Success -> {
                    container.settingsRepository.setAuthUser(result.user)
                    container.settingsRepository.setAuthPromptCompleted(true)
                    val currentAuthor = preferences.value.authorDisplayName
                    val googleName = result.user.displayName?.trim()
                    if (!googleName.isNullOrBlank() && (currentAuthor.isBlank() || currentAuthor == "Me")) {
                        container.settingsRepository.setAuthorDisplayName(googleName)
                    }
                    showMessage("Signed in as ${result.user.effectiveName}")
                }
                is GoogleSignInResult.Cancelled -> Unit
                is GoogleSignInResult.Error -> {
                    _authError.value = result.message
                    showMessage(result.message)
                }
            }
            _isAuthBusy.value = false
        }
    }

    fun continueAsGuest() {
        _authError.value = null
        viewModelScope.launch {
            container.settingsRepository.setAuthUser(AuthUser(isSignedIn = false))
            container.settingsRepository.setAuthPromptCompleted(true)
        }
    }

    fun signOut() {
        if (_isAuthBusy.value) return
        _isAuthBusy.value = true
        _authError.value = null
        _isPrivateUnlocked.value = false
        viewModelScope.launch {
            container.authRepository.signOut()
            container.settingsRepository.setAuthUser(AuthUser(isSignedIn = false))
            container.settingsRepository.setAuthPromptCompleted(true)
            showMessage("Signed out. Continuing in Guest Mode.")
            _isAuthBusy.value = false
        }
    }

    // --- Private Lock Mode & Shelf Security (Signed-in users only) ---

    suspend fun enableLockWithPin(pin: String): String? {
        if (!preferences.value.authUser.isSignedIn) {
            return "Sign in with Google to use Lock Mode."
        }
        val clean = pin.trim()
        if (clean.length !in 4..8 || !clean.all { it.isDigit() }) {
            return "PIN must be 4 to 8 digits."
        }
        container.settingsRepository.enableLockWithPin(clean)
        _isPrivateUnlocked.value = true
        showMessage("Private Lock Mode enabled")
        return null
    }

    suspend fun disableLockWithPin(pin: String): Boolean {
        if (!preferences.value.authUser.isSignedIn) return false
        val ok = container.settingsRepository.disableLockWithPin(pin.trim())
        if (ok) {
            _isPrivateUnlocked.value = false
            showMessage("Private Lock Mode disabled")
        }
        return ok
    }

    suspend fun changeLockPin(currentPin: String, newPin: String): Boolean {
        if (!preferences.value.authUser.isSignedIn) return false
        val cleanNew = newPin.trim()
        if (cleanNew.length !in 4..8 || !cleanNew.all { it.isDigit() }) return false
        val ok = container.settingsRepository.changeLockPin(currentPin.trim(), cleanNew)
        if (ok) {
            showMessage("Lock PIN updated")
        }
        return ok
    }

    suspend fun unlockPrivateBooks(pin: String): Boolean {
        if (!preferences.value.authUser.isSignedIn) return false
        val ok = container.settingsRepository.verifyLockPin(pin.trim())
        if (ok) {
            _isPrivateUnlocked.value = true
        }
        return ok
    }

    fun lockPrivateBooks() {
        _isPrivateUnlocked.value = false
    }

    fun setBookLocked(bookId: String, locked: Boolean) {
        if (!preferences.value.authUser.isSignedIn) {
            showMessage("Sign in with Google to use the Private Lock feature")
            return
        }
        viewModelScope.launch {
            val target = booksWithStats.value.find { it.book.id == bookId }?.book
            container.bookRepository.setBookLocked(bookId, locked)
            if (locked) {
                showMessage("Moved to Private (kept in ${target?.genre?.label ?: "original category"})")
            } else {
                showMessage("Removed from Private (${target?.genre?.label ?: "category"} restored)")
            }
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
                        type = com.ashadujjaman.akhor.domain.model.BlockType.HEADING_2,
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
            coverColorHex = "#596B58",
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

    // --- Pre-loaded Gallery (Upload Folder) ---

    suspend fun saveGalleryImage(bitmap: Bitmap, label: String): ImageAsset? {
        val saved = container.imageRepository.saveGalleryBitmap(bitmap, label)
        if (saved != null) {
            refreshStorageStats()
            showMessage("Saved \"$label\" to Upload folder")
        }
        return saved
    }

    suspend fun updateGalleryImage(assetId: String, bitmap: Bitmap, label: String): ImageAsset? {
        val updated = container.imageRepository.updateGalleryBitmap(assetId, bitmap, label)
        if (updated != null) {
            refreshStorageStats()
            showMessage("Updated \"$label\" in Upload folder")
        }
        return updated
    }

    fun deleteGalleryImage(assetId: String) {
        viewModelScope.launch {
            container.imageRepository.deleteImageAsset(assetId)
            refreshStorageStats()
            showMessage("Removed image from Upload folder")
        }
    }

    // --- Search ---

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
        viewModelScope.launch {
            _rawSearchResults.value = container.searchService.search(query)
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
        val books = booksWithStats.value.filter { it.book.status != BookStatus.ARCHIVED && !it.book.isLocked }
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
