package com.ashadujjaman.akhor.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.click
import androidx.compose.ui.test.doubleClick
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.performScrollToNode
import com.ashadujjaman.akhor.R
import com.ashadujjaman.akhor.domain.model.AppPreferences
import com.ashadujjaman.akhor.domain.model.AuthUser
import com.ashadujjaman.akhor.domain.model.Book
import com.ashadujjaman.akhor.domain.model.BookGenre
import com.ashadujjaman.akhor.domain.model.BookStatus
import com.ashadujjaman.akhor.domain.model.BookWithStats
import com.ashadujjaman.akhor.domain.model.Chapter
import com.ashadujjaman.akhor.domain.model.ImageAsset
import com.ashadujjaman.akhor.domain.model.LibrarySortOption
import com.ashadujjaman.akhor.domain.model.LibraryViewMode
import com.ashadujjaman.akhor.domain.model.ReadingFontOption
import com.ashadujjaman.akhor.domain.model.ReadingPreferences
import com.ashadujjaman.akhor.domain.model.ReadingTheme
import com.ashadujjaman.akhor.domain.model.RichBlock
import com.ashadujjaman.akhor.domain.model.StorageUsageStats
import com.ashadujjaman.akhor.domain.model.TextSpanStyle
import com.ashadujjaman.akhor.domain.model.WritingEntry
import com.ashadujjaman.akhor.domain.model.WritingStats
import com.ashadujjaman.akhor.ui.screens.AuthWelcomeScreen
import com.ashadujjaman.akhor.ui.screens.BookDetailsScreen
import com.ashadujjaman.akhor.ui.screens.HomeScreen
import com.ashadujjaman.akhor.ui.screens.LibraryScreen
import com.ashadujjaman.akhor.ui.screens.ReadingModeScreen
import com.ashadujjaman.akhor.ui.screens.SettingsScreen
import com.ashadujjaman.akhor.ui.theme.AkhorReaderDarkText
import com.ashadujjaman.akhor.ui.theme.AkhorReaderLightText
import com.ashadujjaman.akhor.ui.theme.AkhorSepiaText
import com.ashadujjaman.akhor.ui.theme.AkhorTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import androidx.test.core.app.ApplicationProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.text.TextLayoutResult
import android.content.Context
import androidx.core.content.ContextCompat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h891dp")
class EditorViewModelAndUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `AkhorTheme provides exact Sage and Cream light and dark tokens`() {
        var lightBg: Color? = null
        var lightPrimary: Color? = null
        var darkBg: Color? = null
        var darkPrimary: Color? = null

        composeRule.setContent {
            AkhorTheme(darkTheme = false) {
                lightBg = AkhorTheme.colors.background
                lightPrimary = AkhorTheme.colors.primary
            }
            AkhorTheme(darkTheme = true) {
                darkBg = AkhorTheme.colors.background
                darkPrimary = AkhorTheme.colors.primary
            }
        }

        assertEquals(Color(0xFFF5F5EF), lightBg)
        assertEquals(Color(0xFF596B58), lightPrimary)
        assertEquals(Color(0xFF18201B), darkBg)
        assertEquals(Color(0xFFA3B9A2), darkPrimary)
    }

    @Test
    fun `HomeScreen renders AKHOR branding, Bengali hero copy, and dispatches actions`() {
        val sampleBook = BookWithStats(
            book = Book(
                id = "b1",
                title = "নীল আকাশের নিচে",
                genre = BookGenre.ROMANCE,
                status = BookStatus.IN_PROGRESS,
                lastReadChapterId = "c1",
                lastReadProgress = 0.5f,
            ),
            chapterCount = 1,
            wordCount = 240,
            chapters = listOf(Chapter(id = "c1", bookId = "b1", title = "প্রথম দেখা", chapterNumber = 1)),
        )
        var continueClicked = false
        var createClicked = false
        var heroWriteClicked = false

        composeRule.setContent {
            AkhorTheme(darkTheme = false) {
                HomeScreen(
                    authorName = "Hanif",
                    isDarkTheme = false,
                    booksWithStats = listOf(sampleBook),
                    continueReading = sampleBook,
                    writingStats = WritingStats(totalBooks = 1, totalChapters = 1, totalWords = 240),
                    bookmarksCount = 2,
                    onToggleTheme = {},
                    onOpenSearch = {},
                    onOpenBookmarks = {},
                    onOpenBookDetails = {},
                    onContinueReading = { _, _ -> continueClicked = true },
                    onCreateNewBook = { createClicked = true; heroWriteClicked = true },
                    onWriteShortStory = {},
                    onContinueWriting = {},
                    onCreateJournalEntry = {},
                    onViewAllLibrary = {},
                )
            }
        }

        composeRule.onNodeWithText("AKHOR").assertIsDisplayed()
        composeRule.onNodeWithText("তোমার গল্পের জগতে ফিরে এসো।").assertIsDisplayed()
        composeRule.onNodeWithTag("home_hero_write_button").performClick()
        assertTrue(heroWriteClicked)

        composeRule.onNodeWithTag("continue_reading_button").performScrollTo().performClick()
        assertTrue(continueClicked)

        createClicked = false
        composeRule.onNodeWithTag("quick_create_book").performScrollTo().performClick()
        assertTrue(createClicked)
    }

    @Test
    fun `HomeScreen renders cleanly in Deep Forest Dark Mode`() {
        composeRule.setContent {
            AkhorTheme(darkTheme = true) {
                HomeScreen(
                    authorName = "Me",
                    isDarkTheme = true,
                    booksWithStats = emptyList(),
                    continueReading = null,
                    writingStats = WritingStats(),
                    bookmarksCount = 0,
                    onToggleTheme = {},
                    onOpenSearch = {},
                    onOpenBookmarks = {},
                    onOpenBookDetails = {},
                    onContinueReading = { _, _ -> },
                    onCreateNewBook = {},
                    onWriteShortStory = {},
                    onContinueWriting = {},
                    onCreateJournalEntry = {},
                    onViewAllLibrary = {},
                )
            }
        }

        composeRule.onNodeWithText("AKHOR").assertIsDisplayed()
        composeRule.onNodeWithTag("empty_create_first_book_button").assertIsDisplayed()
    }

    @Test
    fun `LibraryScreen filters books by search query`() {
        val books = listOf(
            BookWithStats(Book(id = "b1", title = "Alpha Novel", status = BookStatus.IN_PROGRESS), 1, 100),
            BookWithStats(Book(id = "b2", title = "Beta Diary", status = BookStatus.DRAFT), 1, 50),
        )
        composeRule.setContent {
            AkhorTheme {
                LibraryScreen(
                    booksWithStats = books,
                    viewMode = LibraryViewMode.GRID,
                    sortOption = LibrarySortOption.RECENTLY_UPDATED,
                    onViewModeChange = {},
                    onSortOptionChange = {},
                    onOpenBookDetails = {},
                    onCreateNewBook = {},
                )
            }
        }

        composeRule.onNodeWithTag("library_book_card_b1").assertIsDisplayed()
        composeRule.onNodeWithTag("library_book_card_b2").assertIsDisplayed()
        composeRule.onNodeWithTag("library_add_book_fab").assertDoesNotExist()

        composeRule.onNodeWithTag("library_search_input").performTextInput("Beta")
        composeRule.onNodeWithTag("library_book_card_b2").assertIsDisplayed()
        composeRule.onNodeWithTag("library_book_card_b1").assertDoesNotExist()
    }

    @Test
    fun `ReadingModeScreen updates font size via Appearance sheet`() {
        val bookWithStats = BookWithStats(
            book = Book(id = "b1", title = "Reader Book"),
            chapterCount = 1,
            wordCount = 20,
            chapters = listOf(
                Chapter(
                    id = "c1",
                    bookId = "b1",
                    title = "Chapter One",
                    chapterNumber = 1,
                    blocks = listOf(RichBlock(text = "Once upon a quiet evening.")),
                )
            ),
        )
        var latestPrefs = ReadingPreferences(fontSizeSp = 18f)

        composeRule.setContent {
            AkhorTheme {
                ReadingModeScreen(
                    bookWithStats = bookWithStats,
                    initialChapterId = "c1",
                    readingPrefs = latestPrefs,
                    bookBookmarks = emptyList(),
                    onUpdateReadingPrefs = { latestPrefs = it },
                    onProgressUpdated = { _, _, _ -> },
                    onAddBookmark = { _, _, _, _, _ -> },
                    onNavigateBack = {},
                    onOpenEditor = { _, _ -> },
                )
            }
        }

        composeRule.onNodeWithTag("reader_typography_button").performClick()
        composeRule.onNodeWithTag("reader_font_increase").performClick()
        assertEquals(19.5f, latestPrefs.fontSizeSp, 0.01f)
    }

    @Test
    fun `app icon and splash logo resources resolve cleanly`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        listOf(
            R.mipmap.ic_launcher,
            R.mipmap.ic_launcher_round,
            R.drawable.ic_launcher_background_img,
            R.drawable.ic_launcher_foreground_img,
            R.drawable.ic_launcher_monochrome_img,
            R.drawable.akhor_splash_logo,
            R.drawable.akhor_splash_logo_night,
            R.drawable.ic_splash_window_icon,
            R.drawable.ic_splash_window_icon_night,
            R.drawable.akhor_brand_mark,
            R.drawable.akhor_brand_mark_night,
            R.drawable.splash_background,
            R.drawable.splash_background_night,
        ).forEach { resId ->
            assertNotNull("Expected drawable/mipmap resource $resId to resolve", ContextCompat.getDrawable(context, resId))
        }
    }

    @Test
    fun `ReadingModeScreen preserves high-contrast text independently of App Light or Dark mode`() {
        val sampleText = "বৃষ্টির শব্দে তার ঘুম ভেঙে গেল। জানালার পাশে দাঁড়িয়ে সে দূরের আকাশের দিকে তাকাল।"
        val bookWithStats = BookWithStats(
            book = Book(id = "b_contrast", title = "নীল আকাশের নিচে"),
            chapterCount = 1,
            wordCount = 24,
            chapters = listOf(
                Chapter(
                    id = "c1",
                    bookId = "b_contrast",
                    title = "শেষ বিকেলের বৃষ্টি",
                    chapterNumber = 1,
                    blocks = listOf(
                        RichBlock(
                            text = sampleText,
                            spans = listOf(TextSpanStyle(start = 0, end = 31, bold = true)),
                        ),
                    ),
                )
            ),
        )

        var readingThemeState by mutableStateOf(ReadingTheme.DARK)
        var appDarkThemeState by mutableStateOf(false)

        composeRule.setContent {
            AkhorTheme(darkTheme = appDarkThemeState) {
                ReadingModeScreen(
                    bookWithStats = bookWithStats,
                    initialChapterId = "c1",
                    readingPrefs = ReadingPreferences(
                        readingTheme = readingThemeState,
                        fontFamily = ReadingFontOption.NOTO_SERIF_BENGALI,
                    ),
                    bookBookmarks = emptyList(),
                    onUpdateReadingPrefs = {},
                    onProgressUpdated = { _, _, _ -> },
                    onAddBookmark = { _, _, _, _, _ -> },
                    onNavigateBack = {},
                    onOpenEditor = { _, _ -> },
                )
            }
        }

        fun resolvedBodyColor(): Color {
            val node = composeRule.onNodeWithText(sampleText, useUnmergedTree = true).fetchSemanticsNode()
            val results = mutableListOf<TextLayoutResult>()
            node.config[SemanticsActions.GetTextLayoutResult].action?.invoke(results)
            val layout = results.first()
            assertEquals(sampleText, layout.layoutInput.text.text)
            return layout.layoutInput.style.color
        }

        // Case 1: App Light + Reading Night Ink -> text MUST be AkhorReaderDarkText (#D7E0D4)
        assertEquals(AkhorReaderDarkText, resolvedBodyColor())

        // Case 2: App Dark + Reading Paper Light -> text MUST be AkhorReaderLightText (#252B26)
        appDarkThemeState = true
        readingThemeState = ReadingTheme.LIGHT
        composeRule.waitForIdle()
        assertEquals(AkhorReaderLightText, resolvedBodyColor())

        // Case 3: App Dark + Reading Warm Sepia -> text MUST be AkhorSepiaText (#3B2E22)
        readingThemeState = ReadingTheme.SEPIA
        composeRule.waitForIdle()
        assertEquals(AkhorSepiaText, resolvedBodyColor())
    }

    @Test
    fun `AuthWelcomeScreen offers Google Sign-In and optional Guest skip`() {
        var googleClicked = false
        var guestClicked = false

        composeRule.setContent {
            AkhorTheme {
                AuthWelcomeScreen(
                    isSigningIn = false,
                    errorMessage = null,
                    onGoogleSignIn = { googleClicked = true },
                    onContinueAsGuest = { guestClicked = true },
                )
            }
        }

        composeRule.onNodeWithTag("auth_google_signin_button").assertIsDisplayed().performClick()
        assertTrue(googleClicked)

        composeRule.onNodeWithTag("auth_skip_button").assertIsDisplayed().performClick()
        assertTrue(guestClicked)
    }

    @Test
    fun `SettingsScreen transitions cleanly between Guest Mode and Google signed-in user`() {
        var authState by mutableStateOf(AuthUser(isSignedIn = false))
        var signInClicked = false
        var signOutClicked = false

        composeRule.setContent {
            AkhorTheme {
                SettingsScreen(
                    preferences = AppPreferences(authUser = authState),
                    storageStats = StorageUsageStats(),
                    bookmarksCount = 0,
                    authUser = authState,
                    onSignInWithGoogle = { signInClicked = true },
                    onSignOut = { signOutClicked = true },
                    onRefreshStorage = {},
                    onSetAuthorName = {},
                    onSetAppThemeMode = {},
                    onUpdateReadingPrefs = {},
                    onSetLibrarySort = {},
                    onSetLibraryViewMode = {},
                    onOpenBookmarks = {},
                    onExportBackupJson = {},
                    onImportBackupJson = {},
                    onRestoreSampleBooks = {},
                    onClearAllData = {},
                )
            }
        }

        composeRule.onNodeWithText("Guest Mode").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_google_signin_button").performClick()
        assertTrue(signInClicked)

        authState = AuthUser(
            uid = "uid_google_1",
            displayName = "Ashadujjaman",
            email = "ashad@example.com",
            isSignedIn = true,
        )
        composeRule.waitForIdle()

        composeRule.onNodeWithText("Ashadujjaman").assertIsDisplayed()
        composeRule.onNodeWithText("Signed in with Google").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_sign_out_button").performClick()
        assertTrue(signOutClicked)
    }

    @Test
    fun `HomeScreen hides top settings button and caps Recent Writing to 3 cards`() {
        val books = (1..3).map { i ->
            BookWithStats(
                book = Book(id = "b$i", title = "Book $i", updatedAt = 1000L * i),
                chapterCount = 1,
                wordCount = 50,
            )
        }
        val entries = (1..2).map { i ->
            WritingEntry(id = "e$i", title = "Entry $i", updatedAt = 5000L + i)
        }

        composeRule.setContent {
            AkhorTheme {
                HomeScreen(
                    authorName = "Hanif",
                    isDarkTheme = false,
                    booksWithStats = books,
                    writingEntries = entries,
                    continueReading = null,
                    writingStats = WritingStats(totalBooks = 3, totalChapters = 3, totalWords = 150),
                    bookmarksCount = 0,
                    onToggleTheme = {},
                    onOpenSearch = {},
                    onOpenSettings = {},
                    onOpenBookmarks = {},
                    onOpenBookDetails = {},
                    onContinueReading = { _, _ -> },
                    onCreateNewBook = {},
                    onWriteShortStory = {},
                    onContinueWriting = {},
                    onCreateJournalEntry = {},
                    onViewAllLibrary = {},
                )
            }
        }

        composeRule.onNodeWithTag("home_settings_button").assertDoesNotExist()
        composeRule.onNodeWithTag("home_search_button").assertIsDisplayed()
        composeRule.onNodeWithText("Recent Writing").performScrollTo()
        assertEquals(3, composeRule.onAllNodesWithTag("home_recent_writing_card").fetchSemanticsNodes().size)
    }

    @Test
    fun `BookDetailsScreen opens standard Book Options bottom sheet menu`() {
        val bookWithStats = BookWithStats(
            book = Book(id = "b_menu", title = "নীল আকাশের নিচে", status = BookStatus.IN_PROGRESS),
            chapterCount = 1,
            wordCount = 120,
            chapters = listOf(Chapter(id = "c1", bookId = "b_menu", title = "Chapter 1", chapterNumber = 1)),
        )
        var editClicked = false

        composeRule.setContent {
            AkhorTheme {
                BookDetailsScreen(
                    bookWithStats = bookWithStats,
                    onNavigateBack = {},
                    onReadBook = {},
                    onEditBookDetails = { editClicked = true },
                    onUpdateBook = {},
                    onPickCoverUri = { _, _ -> },
                    onAddChapter = {},
                    onEditChapter = {},
                    onRenameChapter = { _, _ -> },
                    onReorderChapters = {},
                    onDeleteChapter = {},
                    onToggleArchive = {},
                    onDeleteBook = {},
                    onExportBook = { _, _ -> },
                )
            }
        }

        composeRule.onNodeWithTag("book_details_more_button").performClick()
        composeRule.onNodeWithTag("book_options_sheet").assertIsDisplayed()
        composeRule.onNodeWithText("Change Cover").assertIsDisplayed()
        composeRule.onNodeWithText("Export Book").assertIsDisplayed()
        composeRule.onNodeWithText("Delete Book").assertIsDisplayed()
        composeRule.onNodeWithText("Edit Book Details").performClick()
        assertTrue(editClicked)
    }

    @Test
    fun `Private category and Lock settings are exclusive to signed-in users`() {
        var signedIn by mutableStateOf(false)
        var lockEnabled by mutableStateOf(false)
        var privateUnlocked by mutableStateOf(false)

        val publicBook = BookWithStats(Book(id = "b_pub", title = "Public Novel", genre = BookGenre.MYSTERY, isLocked = false), 1, 80)
        val privateBook = BookWithStats(Book(id = "b_priv", title = "Private Diary", genre = BookGenre.ROMANCE, isLocked = true), 1, 90)

        composeRule.setContent {
            AkhorTheme {
                LibraryScreen(
                    booksWithStats = listOf(publicBook, privateBook),
                    viewMode = LibraryViewMode.GRID,
                    sortOption = LibrarySortOption.RECENTLY_UPDATED,
                    onViewModeChange = {},
                    onSortOptionChange = {},
                    onOpenBookDetails = {},
                    onCreateNewBook = {},
                    isSignedIn = signedIn,
                    isLockEnabled = lockEnabled,
                    isPrivateUnlocked = privateUnlocked,
                )
            }
        }

        // Guest: Private category chip is hidden & locked book is hidden from shelf
        composeRule.onNodeWithTag("library_category_private").assertDoesNotExist()
        composeRule.onNodeWithTag("library_book_card_b_pub").assertIsDisplayed()
        composeRule.onNodeWithTag("library_book_card_b_priv").assertDoesNotExist()

        // Signed in + Lock Mode active & locked
        signedIn = true
        lockEnabled = true
        privateUnlocked = false
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("library_category_private").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("library_private_locked_card").assertIsDisplayed()
        composeRule.onNodeWithTag("library_book_card_b_priv").assertDoesNotExist()

        // Unlock Private category -> locked book appears while preserving its original genre label
        privateUnlocked = true
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("library_book_card_b_priv").assertIsDisplayed()
        composeRule.onNodeWithText("Romance").assertIsDisplayed()
    }

    @Test
    fun `SettingsScreen Lock Mode toggle requires PIN and Confirm PIN only for signed-in users`() {
        var isSignedIn by mutableStateOf(false)
        var enabledPin: String? = null

        composeRule.setContent {
            AkhorTheme {
                SettingsScreen(
                    preferences = AppPreferences(
                        authUser = AuthUser(uid = "u1", displayName = "User", isSignedIn = isSignedIn),
                        isLockEnabled = false,
                    ),
                    storageStats = StorageUsageStats(),
                    bookmarksCount = 0,
                    onEnableLockWithPin = { pin -> enabledPin = pin; null },
                    onRefreshStorage = {},
                    onSetAuthorName = {},
                    onSetAppThemeMode = {},
                    onUpdateReadingPrefs = {},
                    onSetLibrarySort = {},
                    onSetLibraryViewMode = {},
                    onOpenBookmarks = {},
                    onExportBackupJson = {},
                    onImportBackupJson = {},
                    onRestoreSampleBooks = {},
                    onClearAllData = {},
                )
            }
        }

        composeRule.onNodeWithTag("settings_lock_login_required_badge").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("settings_lock_mode_switch").assertDoesNotExist()

        isSignedIn = true
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_lock_mode_switch").performScrollTo().performClick()

        // Mismatch shows inline error; matching PIN enables lock
        composeRule.onNodeWithTag("lock_pin_input").performTextInput("1234")
        composeRule.onNodeWithTag("lock_confirm_pin_input").performTextInput("9999")
        composeRule.onNodeWithText("Enable Lock").performClick()
        composeRule.onNodeWithTag("lock_pin_error").assertIsDisplayed()

        composeRule.onNodeWithTag("lock_confirm_pin_input").performTextReplacement("1234")
        composeRule.onNodeWithText("Enable Lock").performClick()
        assertEquals("1234", enabledPin)
    }

    @Test
    fun `BookDetailsScreen opens upgraded Export bottom sheet and dispatches format`() {
        val bookWithStats = BookWithStats(
            book = Book(id = "b_exp", title = "নীল আকাশের নিচে", status = BookStatus.IN_PROGRESS),
            chapterCount = 1,
            wordCount = 120,
            chapters = listOf(Chapter(id = "c1", bookId = "b_exp", title = "Chapter 1", chapterNumber = 1)),
        )
        var exportedFormat: String? = null

        composeRule.setContent {
            AkhorTheme {
                BookDetailsScreen(
                    bookWithStats = bookWithStats,
                    onNavigateBack = {},
                    onReadBook = {},
                    onEditBookDetails = {},
                    onUpdateBook = {},
                    onPickCoverUri = { _, _ -> },
                    onAddChapter = {},
                    onEditChapter = {},
                    onRenameChapter = { _, _ -> },
                    onReorderChapters = {},
                    onDeleteChapter = {},
                    onToggleArchive = {},
                    onDeleteBook = {},
                    onExportBook = { _, fmt -> exportedFormat = fmt },
                )
            }
        }

        composeRule.onNodeWithTag("book_details_more_button").performClick()
        composeRule.onNodeWithText("Export Book").performClick()

        composeRule.onNodeWithTag("export_book_sheet").assertIsDisplayed()
        composeRule.onNodeWithText("Export as Formatted HTML").assertIsDisplayed()
        composeRule.onNodeWithText("Export as Plain Text (TXT)").assertIsDisplayed()
        composeRule.onNodeWithText("Export as PDF Document").performClick()
        assertEquals("PDF", exportedFormat)
    }

    @Test
    fun `WritingEditorScreen moves cursor focus to newly created paragraph on Enter`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val container = com.ashadujjaman.akhor.data.FolioContainer(context)
        val book = Book(id = "ed_focus_b", title = "Focus Book")
        val chapter = Chapter(
            id = "ed_focus_ch",
            bookId = "ed_focus_b",
            title = "Chapter 1",
            chapterNumber = 1,
            blocks = listOf(
                RichBlock(
                    id = "first_blk",
                    type = com.ashadujjaman.akhor.domain.model.BlockType.PARAGRAPH,
                    text = "First line",
                )
            ),
        )
        kotlinx.coroutines.runBlocking {
            container.bookRepository.upsertBook(book)
            container.chapterRepository.upsertChapter(chapter)
        }
        val vm = com.ashadujjaman.akhor.ui.viewmodel.EditorViewModel(container)
        vm.loadChapter("ed_focus_b", "ed_focus_ch")
        val deadline = System.currentTimeMillis() + 5_000L
        while (vm.uiState.value.isLoading && System.currentTimeMillis() < deadline) {
            org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle()
            Thread.sleep(15)
        }

        composeRule.setContent {
            AkhorTheme {
                com.ashadujjaman.akhor.ui.screens.WritingEditorScreen(
                    editorViewModel = vm,
                    mediaManager = container.mediaManager,
                    defaultFontKey = "LORA_SERIF",
                    galleryImages = emptyList(),
                    onNavigateBack = {},
                    onOpenReader = null,
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("editor_text_block_first_blk").performClick()
        composeRule.onNodeWithTag("editor_text_block_first_blk").performTextInput("\nSecond line")
        composeRule.waitUntil(timeoutMillis = 3_000L) {
            vm.uiState.value.blocks.size >= 2 &&
                vm.uiState.value.blocks[1].text == "Second line"
        }

        val blocks = vm.uiState.value.blocks
        assertEquals(2, blocks.size)
        assertEquals("First line", blocks[0].text)
        assertEquals("Second line", blocks[1].text)
        val newBlockId = blocks[1].id
        assertEquals(newBlockId, vm.uiState.value.activeBlockId)
        composeRule.onNodeWithTag("editor_text_block_first_blk").assertIsFocused()
    }

    @Test
    fun `WritingEditorScreen selects full word cleanly on double-tap and handles blank lines`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val container = com.ashadujjaman.akhor.data.FolioContainer(context)
        val book = Book(id = "ed_dt_b", title = "DoubleTap Book")
        val chapter = Chapter(
            id = "ed_dt_ch",
            bookId = "ed_dt_b",
            title = "Chapter 1",
            chapterNumber = 1,
            blocks = listOf(
                RichBlock(
                    id = "dt_blk1",
                    type = com.ashadujjaman.akhor.domain.model.BlockType.PARAGRAPH,
                    text = "Hello Notebook world",
                ),
            ),
        )
        kotlinx.coroutines.runBlocking {
            container.bookRepository.upsertBook(book)
            container.chapterRepository.upsertChapter(chapter)
        }
        val vm = com.ashadujjaman.akhor.ui.viewmodel.EditorViewModel(container)
        vm.loadChapter("ed_dt_b", "ed_dt_ch")
        val deadline = System.currentTimeMillis() + 5_000L
        while (vm.uiState.value.isLoading && System.currentTimeMillis() < deadline) {
            org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle()
            Thread.sleep(15)
        }

        composeRule.setContent {
            AkhorTheme {
                com.ashadujjaman.akhor.ui.screens.WritingEditorScreen(
                    editorViewModel = vm,
                    mediaManager = container.mediaManager,
                    defaultFontKey = "LORA_SERIF",
                    galleryImages = emptyList(),
                    onNavigateBack = {},
                    onOpenReader = null,
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("editor_text_block_dt_blk1").performTouchInput {
            doubleClick(androidx.compose.ui.geometry.Offset(6f, 5f))
        }
        composeRule.waitUntil(timeoutMillis = 2_000L) {
            !vm.uiState.value.activeSectionSelection.collapsed
        }
        composeRule.waitForIdle()

        val sel = vm.uiState.value.activeSectionSelection
        val txt = vm.uiState.value.blocks.first().text
        val selectedWord = txt.substring(sel.min, sel.max)
        assertEquals("Hello", selectedWord)
        assertEquals(0, sel.min)
        assertEquals("Hello".length, sel.max)
    }

    @Test
    fun `InsertImagePreviewSheet shows Default and Upload folders with expanded scenes`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val mediaManager = com.ashadujjaman.akhor.data.local.LocalMediaManager(context)
        val uploadAsset = ImageAsset(
            id = "up_1",
            localUri = com.ashadujjaman.akhor.data.local.LocalMediaManager.DRAWABLE_EVENING_TEA,
            fileName = "My Tea Scene.jpg",
        )

        composeRule.setContent {
            AkhorTheme {
                com.ashadujjaman.akhor.ui.screens.InsertImagePreviewSheet(
                    mediaManager = mediaManager,
                    uploadImages = listOf(uploadAsset),
                    onImportGalleryUri = { _, _ -> },
                    onImportCameraFile = { _, _ -> },
                    onDismiss = {},
                    onConfirmInsert = { _, _, _, _ -> },
                )
            }
        }

        composeRule.onNodeWithTag("folder_card_default").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("default_plate_Autumn Study").assertIsDisplayed()
        composeRule.onNodeWithTag("default_plate_Misty River").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("folder_back_button").performClick()
        composeRule.onNodeWithTag("folder_card_upload").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("upload_asset_up_1").assertIsDisplayed()
    }

    @Test
    fun `SettingsScreen shows Gallery section for Guest users`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val mediaManager = com.ashadujjaman.akhor.data.local.LocalMediaManager(context)

        composeRule.setContent {
            AkhorTheme {
                SettingsScreen(
                    preferences = AppPreferences(authUser = AuthUser(isSignedIn = false)),
                    storageStats = StorageUsageStats(),
                    bookmarksCount = 0,
                    onRefreshStorage = {},
                    onSetAuthorName = {},
                    onSetAppThemeMode = {},
                    onUpdateReadingPrefs = {},
                    onSetLibrarySort = {},
                    onSetLibraryViewMode = {},
                    onOpenBookmarks = {},
                    onExportBackupJson = {},
                    onImportBackupJson = {},
                    onRestoreSampleBooks = {},
                    onClearAllData = {},
                    mediaManager = mediaManager,
                )
            }
        }

        composeRule.onNodeWithTag("settings_gallery_row").performScrollTo().assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("gallery_add_photo_button").assertIsDisplayed()
    }

    @Test
    fun `SettingsScreen controls Line Spacing in sp and syncs presets`() {
        var latestPrefs by mutableStateOf(ReadingPreferences(lineSpacingSp = 24f))

        composeRule.setContent {
            AkhorTheme {
                SettingsScreen(
                    preferences = AppPreferences(readingPreferences = latestPrefs),
                    storageStats = StorageUsageStats(),
                    bookmarksCount = 0,
                    onRefreshStorage = {},
                    onSetAuthorName = {},
                    onSetAppThemeMode = {},
                    onUpdateReadingPrefs = { latestPrefs = it },
                    onSetLibrarySort = {},
                    onSetLibraryViewMode = {},
                    onOpenBookmarks = {},
                    onExportBackupJson = {},
                    onImportBackupJson = {},
                    onRestoreSampleBooks = {},
                    onClearAllData = {},
                )
            }
        }

        composeRule.onNodeWithTag("settings_lazy_list")
            .performScrollToNode(hasTestTag("settings_line_spacing_value"))
        composeRule.onNodeWithText("24 sp").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_line_spacing_minus").performScrollTo().performClick()
        assertEquals(23f, latestPrefs.lineSpacingSp, 0.01f)

        composeRule.onNodeWithText("Compact (21 sp)").performScrollTo().performClick()
        assertEquals(21f, latestPrefs.lineSpacingSp, 0.01f)
        assertEquals(com.ashadujjaman.akhor.domain.model.LineHeightOption.COMPACT, latestPrefs.lineHeight)
    }
}
