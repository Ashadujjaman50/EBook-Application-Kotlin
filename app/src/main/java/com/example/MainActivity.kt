package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.LibraryBooks
import androidx.compose.material.icons.automirrored.rounded.LibraryBooks
import androidx.compose.material.icons.outlined.Create
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Create
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.FolioContainer
import com.example.domain.model.AppThemeMode
import com.example.domain.model.BookType
import com.example.domain.model.SearchResultType
import com.example.ui.screens.BookDetailsScreen
import com.example.ui.screens.BookmarksScreen
import com.example.ui.screens.CreateEditBookScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.ReadingModeScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StudioHubScreen
import com.example.ui.screens.WritingEditorScreen
import com.example.ui.theme.FolioTheme
import com.example.ui.theme.LocalFolioColors
import com.example.ui.viewmodel.EditorViewModel
import com.example.ui.viewmodel.FolioViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private object FolioRoutes {
    const val HOME = "home"
    const val LIBRARY = "library"
    const val STUDIO = "studio"
    const val SETTINGS = "settings"
    const val SEARCH = "search"
    const val BOOKMARKS = "bookmarks"
    const val CREATE_BOOK = "create_book?type={type}&editBookId={editBookId}"
    const val BOOK_DETAILS = "book_details/{bookId}"
    const val EDITOR_CHAPTER = "editor_chapter/{bookId}/{chapterId}"
    const val EDITOR_ENTRY = "editor_entry/{entryId}"
    const val READER = "reader/{bookId}?chapterId={chapterId}"

    fun createBook(type: BookType = BookType.NOVEL, editBookId: String? = null): String {
        val editPart = editBookId.orEmpty()
        return "create_book?type=${type.name}&editBookId=$editPart"
    }

    fun bookDetails(bookId: String): String = "book_details/$bookId"
    fun editorChapter(bookId: String, chapterId: String): String = "editor_chapter/$bookId/$chapterId"
    fun editorEntry(entryId: String): String = "editor_entry/$entryId"
    fun reader(bookId: String, chapterId: String? = null): String =
        if (chapterId.isNullOrBlank()) "reader/$bookId?chapterId=" else "reader/$bookId?chapterId=$chapterId"
}

private enum class MainTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
) {
    HOME(FolioRoutes.HOME, "Home", Icons.Rounded.Home, Icons.Outlined.Home),
    LIBRARY(FolioRoutes.LIBRARY, "My Library", Icons.AutoMirrored.Rounded.LibraryBooks, Icons.AutoMirrored.Outlined.LibraryBooks),
    STUDIO(FolioRoutes.STUDIO, "Studio", Icons.Rounded.Create, Icons.Outlined.Create),
    SETTINGS(FolioRoutes.SETTINGS, "Settings", Icons.Rounded.Settings, Icons.Outlined.Settings),
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = FolioContainer(applicationContext)
        setContent {
            FolioApp(container = container)
        }
    }
}

@Composable
private fun FolioApp(container: FolioContainer) {
    val folioViewModel: FolioViewModel = viewModel(factory = FolioViewModel.factory(container))
    val preferences by folioViewModel.preferences.collectAsStateWithLifecycle()
    val booksWithStats by folioViewModel.booksWithStats.collectAsStateWithLifecycle()
    val writingEntries by folioViewModel.writingEntries.collectAsStateWithLifecycle()
    val bookmarks by folioViewModel.bookmarks.collectAsStateWithLifecycle()
    val writingStats by folioViewModel.writingStats.collectAsStateWithLifecycle()
    val continueReading by folioViewModel.continueReadingBook.collectAsStateWithLifecycle()
    val storageStats by folioViewModel.storageStats.collectAsStateWithLifecycle()
    val searchQuery by folioViewModel.searchQuery.collectAsStateWithLifecycle()
    val searchResults by folioViewModel.searchResults.collectAsStateWithLifecycle()
    val snackbarMessage by folioViewModel.snackbarMessage.collectAsStateWithLifecycle()

    val isDarkTheme = when (preferences.appThemeMode) {
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    FolioTheme(darkTheme = isDarkTheme) {
        val navController = rememberNavController()
        val snackbarHostState = remember { SnackbarHostState() }
        val scope = rememberCoroutineScope()
        val context = LocalContext.current

        LaunchedEffect(snackbarMessage) {
            snackbarMessage?.let { msg ->
                snackbarHostState.showSnackbar(msg)
                folioViewModel.consumeMessage()
            }
        }

        // Export / Import SAF Launchers
        var pendingBookExport by remember { mutableStateOf<Pair<String, String>?>(null) }

        val exportBackupLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.CreateDocument("application/json")
        ) { uri ->
            if (uri != null) {
                scope.launch {
                    val json = container.exportService.exportLibraryBackupJson()
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openOutputStream(uri)?.use { it.write(json.toByteArray()) }
                    }
                    folioViewModel.showMessage("Complete library backup saved")
                }
            }
        }

        val importBackupLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.OpenDocument()
        ) { uri ->
            if (uri != null) {
                scope.launch {
                    val json = withContext(Dispatchers.IO) {
                        context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                    }
                    if (!json.isNullOrBlank()) {
                        val res = container.exportService.importLibraryBackupJson(json)
                        res.onSuccess { count ->
                            folioViewModel.refreshStorageStats()
                            folioViewModel.showMessage("Imported $count books from backup")
                        }.onFailure {
                            folioViewModel.showMessage("Could not read backup file")
                        }
                    }
                }
            }
        }

        val exportPdfLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.CreateDocument("application/pdf")
        ) { uri ->
            val target = pendingBookExport
            if (uri != null && target != null) {
                scope.launch {
                    val bytes = container.exportService.exportBookAsPdfBytes(target.first)
                    if (bytes != null) {
                        withContext(Dispatchers.IO) {
                            context.contentResolver.openOutputStream(uri)?.use { it.write(bytes) }
                        }
                        folioViewModel.showMessage("PDF exported successfully")
                    }
                }
            }
            pendingBookExport = null
        }

        val exportHtmlLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.CreateDocument("text/html")
        ) { uri ->
            val target = pendingBookExport
            if (uri != null && target != null) {
                scope.launch {
                    val html = container.exportService.exportBookAsHtml(target.first)
                    if (html != null) {
                        withContext(Dispatchers.IO) {
                            context.contentResolver.openOutputStream(uri)?.use { it.write(html.toByteArray()) }
                        }
                        folioViewModel.showMessage("HTML story exported")
                    }
                }
            }
            pendingBookExport = null
        }

        val exportTxtLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.CreateDocument("text/plain")
        ) { uri ->
            val target = pendingBookExport
            if (uri != null && target != null) {
                scope.launch {
                    val txt = container.exportService.exportBookAsText(target.first)
                    if (txt != null) {
                        withContext(Dispatchers.IO) {
                            context.contentResolver.openOutputStream(uri)?.use { it.write(txt.toByteArray()) }
                        }
                        folioViewModel.showMessage("TXT manuscript exported")
                    }
                }
            }
            pendingBookExport = null
        }

        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = navBackStackEntry?.destination?.route
        val isTopLevelRoute = currentRoute in MainTab.entries.map { it.route }
        val needsScaffoldStatusBarInset = currentRoute in listOf(
            FolioRoutes.LIBRARY,
            FolioRoutes.STUDIO,
            FolioRoutes.SETTINGS,
        )

        val navigateToTab: (String) -> Unit = { route ->
            navController.navigate(route) {
                popUpTo(FolioRoutes.HOME) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        }

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavigationRail = maxWidth >= 600.dp

            Row(modifier = Modifier.fillMaxSize()) {
                if (useNavigationRail && isTopLevelRoute) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars),
                    ) {
                        Spacer(modifier = Modifier.height(12.dp))
                        MainTab.entries.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label,
                                    )
                                },
                                label = { Text(tab.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = LocalFolioColors.current.primarySoft,
                                    unselectedIconColor = LocalFolioColors.current.secondaryText,
                                    unselectedTextColor = LocalFolioColors.current.secondaryText,
                                ),
                                modifier = Modifier.testTag("nav_tab_${tab.route}"),
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    Scaffold(
                        snackbarHost = {
                            SnackbarHost(
                                hostState = snackbarHostState,
                                modifier = Modifier.padding(
                                    bottom = if (!useNavigationRail && isTopLevelRoute) 86.dp else 0.dp
                                ),
                            )
                        },
                        containerColor = MaterialTheme.colorScheme.background,
                        contentWindowInsets = if (needsScaffoldStatusBarInset) WindowInsets.statusBars else WindowInsets(0, 0, 0, 0),
                    ) { innerPadding ->
                        NavHost(
                            navController = navController,
                            startDestination = FolioRoutes.HOME,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding),
                        ) {
                            composable(FolioRoutes.HOME) {
                                HomeScreen(
                                    authorName = preferences.authorDisplayName,
                                    isDarkTheme = isDarkTheme,
                                    booksWithStats = booksWithStats,
                                    continueReading = continueReading,
                                    writingStats = writingStats,
                                    bookmarksCount = bookmarks.size,
                                    onToggleTheme = { folioViewModel.cycleQuickTheme(isDarkTheme) },
                                    onOpenSearch = { navController.navigate(FolioRoutes.SEARCH) },
                                    onOpenBookmarks = { navController.navigate(FolioRoutes.BOOKMARKS) },
                                    onOpenBookDetails = { bookId -> navController.navigate(FolioRoutes.bookDetails(bookId)) },
                                    onContinueReading = { bookId, chId -> navController.navigate(FolioRoutes.reader(bookId, chId)) },
                                    onCreateNewBook = { navController.navigate(FolioRoutes.createBook(BookType.NOVEL)) },
                                    onWriteShortStory = { navController.navigate(FolioRoutes.createBook(BookType.SHORT_STORY)) },
                                    onContinueWriting = {
                                        scope.launch {
                                            val target = folioViewModel.getContinueWritingTarget()
                                            if (target != null) {
                                                navController.navigate(FolioRoutes.editorChapter(target.first, target.second))
                                            } else {
                                                navController.navigate(FolioRoutes.createBook(BookType.NOVEL))
                                            }
                                        }
                                    },
                                    onCreateJournalEntry = { navController.navigate(FolioRoutes.createBook(BookType.PERSONAL_JOURNAL)) },
                                    onViewAllLibrary = { navigateToTab(FolioRoutes.LIBRARY) },
                                )
                            }

                            composable(FolioRoutes.LIBRARY) {
                                LibraryScreen(
                                    booksWithStats = booksWithStats,
                                    viewMode = preferences.libraryViewMode,
                                    sortOption = preferences.defaultLibrarySort,
                                    onViewModeChange = { folioViewModel.setLibraryViewMode(it) },
                                    onSortOptionChange = { folioViewModel.setDefaultLibrarySort(it) },
                                    onOpenBookDetails = { bookId -> navController.navigate(FolioRoutes.bookDetails(bookId)) },
                                    onCreateNewBook = { navController.navigate(FolioRoutes.createBook(BookType.NOVEL)) },
                                )
                            }

                            composable(FolioRoutes.STUDIO) {
                                StudioHubScreen(
                                    booksWithStats = booksWithStats,
                                    writingEntries = writingEntries,
                                    onContinueLastDraft = {
                                        scope.launch {
                                            val target = folioViewModel.getContinueWritingTarget()
                                            if (target != null) {
                                                navController.navigate(FolioRoutes.editorChapter(target.first, target.second))
                                            } else {
                                                navController.navigate(FolioRoutes.createBook(BookType.NOVEL))
                                            }
                                        }
                                    },
                                    onCreateChapterBook = { navController.navigate(FolioRoutes.createBook(BookType.NOVEL)) },
                                    onCreateContinuousStory = { navController.navigate(FolioRoutes.createBook(BookType.SHORT_STORY)) },
                                    onCreateJournalBook = { navController.navigate(FolioRoutes.createBook(BookType.PERSONAL_JOURNAL)) },
                                    onOpenBookChapterEditor = { bookId, chId ->
                                        navController.navigate(FolioRoutes.editorChapter(bookId, chId))
                                    },
                                    onOpenBookDetails = { bookId -> navController.navigate(FolioRoutes.bookDetails(bookId)) },
                                    onCreateWritingEntry = { type ->
                                        scope.launch {
                                            val entry = folioViewModel.createWritingEntry(type = type)
                                            navController.navigate(FolioRoutes.editorEntry(entry.id))
                                        }
                                    },
                                    onOpenWritingEntry = { entryId -> navController.navigate(FolioRoutes.editorEntry(entryId)) },
                                    onReorderWritingEntries = { ids -> folioViewModel.reorderWritingEntries(ids) },
                                    onDeleteWritingEntry = { id -> folioViewModel.deleteWritingEntry(id) },
                                    onCombineEntriesIntoBook = { ids, title ->
                                        scope.launch {
                                            val newBookId = folioViewModel.combineEntriesIntoBook(ids, title)
                                            if (newBookId != null) {
                                                navController.navigate(FolioRoutes.bookDetails(newBookId))
                                            }
                                        }
                                    },
                                )
                            }

                            composable(FolioRoutes.SETTINGS) {
                                SettingsScreen(
                                    preferences = preferences,
                                    storageStats = storageStats,
                                    bookmarksCount = bookmarks.size,
                                    onRefreshStorage = { folioViewModel.refreshStorageStats() },
                                    onSetAuthorName = { folioViewModel.setAuthorDisplayName(it) },
                                    onSetAppThemeMode = { folioViewModel.setAppThemeMode(it) },
                                    onUpdateReadingPrefs = { folioViewModel.updateReadingPreferences(it) },
                                    onSetLibrarySort = { folioViewModel.setDefaultLibrarySort(it) },
                                    onSetLibraryViewMode = { folioViewModel.setLibraryViewMode(it) },
                                    onOpenBookmarks = { navController.navigate(FolioRoutes.BOOKMARKS) },
                                    onExportBackupJson = { exportBackupLauncher.launch("folio_library_backup.json") },
                                    onImportBackupJson = { importBackupLauncher.launch(arrayOf("application/json", "*/*")) },
                                    onRestoreSampleBooks = { folioViewModel.restoreSampleLibrary() },
                                    onClearAllData = { folioViewModel.clearAllLibraryData() },
                                )
                            }

                            composable(FolioRoutes.SEARCH) {
                                SearchScreen(
                                    query = searchQuery,
                                    results = searchResults,
                                    booksWithStats = booksWithStats,
                                    onQueryChange = { folioViewModel.onSearchQueryChange(it) },
                                    onResultClick = { result ->
                                        when (result.type) {
                                            SearchResultType.BOOK -> result.bookId?.let {
                                                navController.navigate(FolioRoutes.bookDetails(it))
                                            }
                                            SearchResultType.CHAPTER, SearchResultType.BOOKMARK -> {
                                                if (result.bookId != null && result.chapterId != null) {
                                                    navController.navigate(FolioRoutes.reader(result.bookId, result.chapterId))
                                                }
                                            }
                                            SearchResultType.ENTRY -> result.entryId?.let {
                                                navController.navigate(FolioRoutes.editorEntry(it))
                                            }
                                        }
                                    },
                                    onOpenBookDetails = { bookId ->
                                        navController.navigate(FolioRoutes.bookDetails(bookId))
                                    },
                                    onNavigateBack = { navController.popBackStack() },
                                )
                            }

                            composable(FolioRoutes.BOOKMARKS) {
                                BookmarksScreen(
                                    bookmarks = bookmarks,
                                    onOpenBookmark = { bookId, chapterId ->
                                        navController.navigate(FolioRoutes.reader(bookId, chapterId))
                                    },
                                    onUpdateNote = { bm, note -> folioViewModel.updateBookmarkNote(bm, note) },
                                    onDeleteBookmark = { id -> folioViewModel.deleteBookmark(id) },
                                    onNavigateBack = { navController.popBackStack() },
                                )
                            }

                            composable(
                                route = FolioRoutes.CREATE_BOOK,
                                arguments = listOf(
                                    navArgument("type") {
                                        type = NavType.StringType
                                        defaultValue = BookType.NOVEL.name
                                    },
                                    navArgument("editBookId") {
                                        type = NavType.StringType
                                        defaultValue = ""
                                    },
                                ),
                            ) { backStackEntry ->
                                val typeName = backStackEntry.arguments?.getString("type") ?: BookType.NOVEL.name
                                val defaultType = runCatching { BookType.valueOf(typeName) }.getOrDefault(BookType.NOVEL)
                                val editBookId = backStackEntry.arguments?.getString("editBookId").orEmpty()
                                val existingBook = if (editBookId.isNotBlank()) {
                                    booksWithStats.find { it.book.id == editBookId }?.book
                                } else {
                                    null
                                }

                                CreateEditBookScreen(
                                    existingBook = existingBook,
                                    defaultBookType = defaultType,
                                    defaultAuthorName = preferences.authorDisplayName,
                                    onPickCoverUri = { uri, cb ->
                                        scope.launch { cb(folioViewModel.importCoverImage(uri, existingBook?.id)) }
                                    },
                                    onNavigateBack = { navController.popBackStack() },
                                    onSaveBook = { title, subtitle, desc, genre, bookType, coverTemplate, coverColor, coverUri, author, status ->
                                        if (existingBook != null) {
                                            folioViewModel.updateBook(
                                                existingBook.copy(
                                                    title = title.trim().ifBlank { existingBook.title },
                                                    subtitle = subtitle.trim(),
                                                    description = desc.trim(),
                                                    genre = genre,
                                                    bookType = bookType,
                                                    coverTemplate = coverTemplate,
                                                    coverColorHex = coverColor,
                                                    coverImageUri = coverUri,
                                                    authorName = author.trim().ifBlank { "Me" },
                                                    status = status,
                                                )
                                            )
                                            navController.popBackStack()
                                        } else {
                                            scope.launch {
                                                val (newBookId, firstChapterId) = folioViewModel.createBook(
                                                    title = title,
                                                    subtitle = subtitle,
                                                    description = desc,
                                                    genre = genre,
                                                    bookType = bookType,
                                                    coverTemplate = coverTemplate,
                                                    coverColorHex = coverColor,
                                                    coverImageUri = coverUri,
                                                    authorName = author,
                                                    status = status,
                                                )
                                                navController.popBackStack()
                                                navController.navigate(FolioRoutes.editorChapter(newBookId, firstChapterId))
                                            }
                                        }
                                    },
                                )
                            }

                            composable(
                                route = FolioRoutes.BOOK_DETAILS,
                                arguments = listOf(navArgument("bookId") { type = NavType.StringType }),
                            ) { backStackEntry ->
                                val bookId = backStackEntry.arguments?.getString("bookId").orEmpty()
                                val bookWithStats = booksWithStats.find { it.book.id == bookId }

                                BookDetailsScreen(
                                    bookWithStats = bookWithStats,
                                    onNavigateBack = { navController.popBackStack() },
                                    onReadBook = { chId -> navController.navigate(FolioRoutes.reader(bookId, chId)) },
                                    onEditChapter = { chId -> navController.navigate(FolioRoutes.editorChapter(bookId, chId)) },
                                    onAddChapter = { title ->
                                        scope.launch {
                                            val ch = folioViewModel.addChapter(bookId, title)
                                            navController.navigate(FolioRoutes.editorChapter(bookId, ch.id))
                                        }
                                    },
                                    onRenameChapter = { ch, newTitle -> folioViewModel.renameChapter(ch, newTitle) },
                                    onReorderChapters = { ids -> folioViewModel.reorderChapters(bookId, ids) },
                                    onDeleteChapter = { chId -> folioViewModel.deleteChapter(chId) },
                                    onEditBookDetails = {
                                        bookWithStats?.book?.let { b ->
                                            navController.navigate(FolioRoutes.createBook(b.bookType, editBookId = b.id))
                                        }
                                    },
                                    onUpdateBook = { updated -> folioViewModel.updateBook(updated) },
                                    onPickCoverUri = { uri, cb ->
                                        scope.launch { cb(folioViewModel.importCoverImage(uri, bookId)) }
                                    },
                                    onToggleArchive = { b -> folioViewModel.toggleArchiveBook(b) },
                                    onDeleteBook = { id -> folioViewModel.deleteBook(id) },
                                    onExportBook = { id, format ->
                                        pendingBookExport = id to format
                                        val safeName = (bookWithStats?.book?.title ?: "book").take(24).replace(" ", "_")
                                        when (format) {
                                            "PDF" -> exportPdfLauncher.launch("$safeName.pdf")
                                            "HTML" -> exportHtmlLauncher.launch("$safeName.html")
                                            else -> exportTxtLauncher.launch("$safeName.txt")
                                        }
                                    },
                                )
                            }

                            composable(
                                route = FolioRoutes.EDITOR_CHAPTER,
                                arguments = listOf(
                                    navArgument("bookId") { type = NavType.StringType },
                                    navArgument("chapterId") { type = NavType.StringType },
                                ),
                            ) { backStackEntry ->
                                val bookId = backStackEntry.arguments?.getString("bookId").orEmpty()
                                val chapterId = backStackEntry.arguments?.getString("chapterId").orEmpty()
                                val editorVm: EditorViewModel = viewModel(
                                    viewModelStoreOwner = backStackEntry,
                                    factory = EditorViewModel.factory(container),
                                )
                                LaunchedEffect(bookId, chapterId) {
                                    editorVm.loadChapter(bookId, chapterId)
                                }
                                WritingEditorScreen(
                                    editorViewModel = editorVm,
                                    mediaManager = container.mediaManager,
                                    defaultFontKey = preferences.readingPreferences.fontFamily.fontKey,
                                    onNavigateBack = { navController.popBackStack() },
                                    onOpenReader = { bId, chId -> navController.navigate(FolioRoutes.reader(bId, chId)) },
                                )
                            }

                            composable(
                                route = FolioRoutes.EDITOR_ENTRY,
                                arguments = listOf(navArgument("entryId") { type = NavType.StringType }),
                            ) { backStackEntry ->
                                val entryId = backStackEntry.arguments?.getString("entryId").orEmpty()
                                val editorVm: EditorViewModel = viewModel(
                                    viewModelStoreOwner = backStackEntry,
                                    factory = EditorViewModel.factory(container),
                                )
                                LaunchedEffect(entryId) {
                                    editorVm.loadWritingEntry(entryId)
                                }
                                WritingEditorScreen(
                                    editorViewModel = editorVm,
                                    mediaManager = container.mediaManager,
                                    defaultFontKey = preferences.readingPreferences.fontFamily.fontKey,
                                    onNavigateBack = { navController.popBackStack() },
                                    onOpenReader = null,
                                )
                            }

                            composable(
                                route = FolioRoutes.READER,
                                arguments = listOf(
                                    navArgument("bookId") { type = NavType.StringType },
                                    navArgument("chapterId") {
                                        type = NavType.StringType
                                        defaultValue = ""
                                    },
                                ),
                            ) { backStackEntry ->
                                val bookId = backStackEntry.arguments?.getString("bookId").orEmpty()
                                val chapterId = backStackEntry.arguments?.getString("chapterId")?.ifBlank { null }
                                val bookWithStats = booksWithStats.find { it.book.id == bookId }
                                val bookBookmarks = bookmarks.filter { it.bookId == bookId }

                                ReadingModeScreen(
                                    bookWithStats = bookWithStats,
                                    initialChapterId = chapterId,
                                    readingPrefs = preferences.readingPreferences,
                                    bookBookmarks = bookBookmarks,
                                    onUpdateReadingPrefs = { folioViewModel.updateReadingPreferences(it) },
                                    onProgressUpdated = { bId, chId, progress ->
                                        folioViewModel.updateReadingProgress(bId, chId, progress)
                                    },
                                    onAddBookmark = { chId, chTitle, progress, excerpt, note ->
                                        bookWithStats?.book?.let { b ->
                                            folioViewModel.addBookmark(
                                                bookId = b.id,
                                                chapterId = chId,
                                                bookTitle = b.title,
                                                chapterTitle = chTitle,
                                                positionPercent = progress,
                                                excerpt = excerpt,
                                                note = note,
                                            )
                                        }
                                    },
                                    onNavigateBack = { navController.popBackStack() },
                                    onOpenEditor = { bId, chId ->
                                        navController.navigate(FolioRoutes.editorChapter(bId, chId))
                                    },
                                )
                            }
                        }
                    }

                    // Floating, softly elevated rounded bottom navigation dock on compact screens
                    if (!useNavigationRail && isTopLevelRoute) {
                        FloatingFolioBottomBar(
                            currentRoute = currentRoute,
                            onSelectTab = navigateToTab,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .navigationBarsPadding()
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FloatingFolioBottomBar(
    currentRoute: String?,
    onSelectTab: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val ext = LocalFolioColors.current
    Surface(
        shape = RoundedCornerShape(26.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.97f),
        shadowElevation = 10.dp,
        tonalElevation = 0.dp,
        modifier = modifier
            .widthIn(max = 460.dp)
            .fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MainTab.entries.forEach { tab ->
                val selected = currentRoute == tab.route
                val itemColor by animateColorAsState(
                    targetValue = if (selected) MaterialTheme.colorScheme.primary else ext.secondaryText,
                    label = "navItemColor",
                )
                val pillColor by animateColorAsState(
                    targetValue = if (selected) ext.primarySoft else Color.Transparent,
                    label = "navPillColor",
                )
                val interactionSource = remember { MutableInteractionSource() }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 52.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null,
                        ) { onSelectTab(tab.route) }
                        .padding(vertical = 4.dp)
                        .testTag("nav_tab_${tab.route}"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(pillColor)
                            .padding(horizontal = 14.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                            contentDescription = tab.label,
                            tint = itemColor,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 11.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        color = itemColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}
