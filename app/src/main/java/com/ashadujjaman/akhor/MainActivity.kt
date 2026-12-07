package com.ashadujjaman.akhor

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.LibraryBooks
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.LibraryBooks
import androidx.compose.material.icons.outlined.Create
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Create
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
import com.ashadujjaman.akhor.data.FolioContainer
import com.ashadujjaman.akhor.data.FolioContainerHolder
import com.ashadujjaman.akhor.domain.model.AppPreferences
import com.ashadujjaman.akhor.domain.model.AppThemeMode
import com.ashadujjaman.akhor.domain.model.BookType
import com.ashadujjaman.akhor.domain.model.SearchResultType
import com.ashadujjaman.akhor.domain.model.SyncStatus
import com.ashadujjaman.akhor.ui.components.PrimaryButton
import com.ashadujjaman.akhor.ui.components.VerifyPinUnlockDialog
import com.ashadujjaman.akhor.ui.screens.AuthWelcomeScreen
import com.ashadujjaman.akhor.ui.screens.BookDetailsScreen
import com.ashadujjaman.akhor.ui.screens.BookmarksScreen
import com.ashadujjaman.akhor.ui.screens.CreateEditBookScreen
import com.ashadujjaman.akhor.ui.screens.HomeScreen
import com.ashadujjaman.akhor.ui.screens.LibraryScreen
import com.ashadujjaman.akhor.ui.screens.ReadingModeScreen
import com.ashadujjaman.akhor.ui.screens.SearchScreen
import com.ashadujjaman.akhor.ui.screens.SettingsScreen
import com.ashadujjaman.akhor.ui.screens.StudioHubScreen
import com.ashadujjaman.akhor.ui.screens.WritingEditorScreen
import com.ashadujjaman.akhor.ui.theme.AkhorTheme
import com.ashadujjaman.akhor.ui.viewmodel.EditorViewModel
import com.ashadujjaman.akhor.ui.viewmodel.FolioViewModel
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
    LIBRARY(FolioRoutes.LIBRARY, "Library", Icons.AutoMirrored.Rounded.LibraryBooks, Icons.AutoMirrored.Outlined.LibraryBooks),
    STUDIO(FolioRoutes.STUDIO, "Studio", Icons.Rounded.Create, Icons.Outlined.Create),
    SETTINGS(FolioRoutes.SETTINGS, "Settings", Icons.Rounded.Settings, Icons.Outlined.Settings),
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = FolioContainerHolder.getOrCreate(applicationContext)
        setContent {
            FolioApp(container = container)
        }
    }
}

@Composable
private fun FolioApp(container: FolioContainer) {
    val folioViewModel: FolioViewModel = viewModel(factory = FolioViewModel.factory(container))
    val preferencesOrNull by folioViewModel.preferencesOrNull.collectAsStateWithLifecycle()
    val preferences = preferencesOrNull ?: AppPreferences()
    val isAuthBusy by folioViewModel.isAuthBusy.collectAsStateWithLifecycle()
    val authError by folioViewModel.authError.collectAsStateWithLifecycle()
    val isPrivateUnlocked by folioViewModel.isPrivateUnlocked.collectAsStateWithLifecycle()
    val booksWithStats by folioViewModel.booksWithStats.collectAsStateWithLifecycle()
    val writingEntries by folioViewModel.writingEntries.collectAsStateWithLifecycle()
    val bookmarks by folioViewModel.bookmarks.collectAsStateWithLifecycle()
    val galleryImages by folioViewModel.galleryImages.collectAsStateWithLifecycle()
    val writingStats by folioViewModel.writingStats.collectAsStateWithLifecycle()
    val continueReading by folioViewModel.continueReadingBook.collectAsStateWithLifecycle()
    val storageStats by folioViewModel.storageStats.collectAsStateWithLifecycle()
    val searchQuery by folioViewModel.searchQuery.collectAsStateWithLifecycle()
    val searchResults by folioViewModel.searchResults.collectAsStateWithLifecycle()
    val syncState by folioViewModel.syncState.collectAsStateWithLifecycle()
    val syncingBookIds by folioViewModel.syncingBookIds.collectAsStateWithLifecycle()
    val snackbarMessage by folioViewModel.snackbarMessage.collectAsStateWithLifecycle()

    val isDarkTheme = when (preferences.appThemeMode) {
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    AkhorTheme(darkTheme = isDarkTheme) {
        val colors = AkhorTheme.colors
        val context = LocalContext.current

        if (preferencesOrNull == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(colors.background),
            )
            return@AkhorTheme
        }

        if (!preferences.hasCompletedAuthPrompt && !preferences.authUser.isSignedIn) {
            AuthWelcomeScreen(
                isSigningIn = isAuthBusy,
                errorMessage = authError,
                onGoogleSignIn = { folioViewModel.signInWithGoogle(context) },
                onContinueAsGuest = { folioViewModel.continueAsGuest() },
            )
            return@AkhorTheme
        }

        val navController = rememberNavController()
        val snackbarHostState = remember { SnackbarHostState() }
        val scope = rememberCoroutineScope()

        LaunchedEffect(snackbarMessage) {
            snackbarMessage?.let { msg ->
                snackbarHostState.showSnackbar(msg)
                folioViewModel.consumeMessage()
            }
        }

        // Export / Import SAF Launchers
        var pendingExportBookId by rememberSaveable { mutableStateOf<String?>(null) }
        var showBackupPinPrompt by rememberSaveable { mutableStateOf(false) }

        val exportBackupLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.CreateDocument("application/json")
        ) { uri ->
            if (uri != null) {
                scope.launch {
                    val canIncludeLocked = preferences.authUser.isSignedIn &&
                        (!preferences.isLockEnabled || isPrivateUnlocked)
                    val json = container.exportService.exportLibraryBackupJson(includeLocked = canIncludeLocked)
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openOutputStream(uri)?.use { it.write(json.toByteArray()) }
                    }
                    val hadProtectedBooks = !canIncludeLocked && booksWithStats.any { it.book.isLocked }
                    folioViewModel.showMessage(
                        if (hadProtectedBooks) {
                            "Backup saved (Private books excluded)"
                        } else {
                            "Library backup saved"
                        }
                    )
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
                        res.onSuccess {
                            folioViewModel.refreshStorageStats()
                            folioViewModel.showMessage("Library backup imported")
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
            val targetBookId = pendingExportBookId
            if (uri != null && targetBookId != null) {
                scope.launch {
                    val bytes = container.exportService.exportBookAsPdfBytes(targetBookId)
                    if (bytes != null) {
                        withContext(Dispatchers.IO) {
                            context.contentResolver.openOutputStream(uri)?.use { it.write(bytes) }
                        }
                        folioViewModel.showMessage("PDF exported")
                    }
                }
            }
            pendingExportBookId = null
        }

        val exportHtmlLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.CreateDocument("text/html")
        ) { uri ->
            val targetBookId = pendingExportBookId
            if (uri != null && targetBookId != null) {
                scope.launch {
                    val html = container.exportService.exportBookAsHtml(targetBookId)
                    if (html != null) {
                        withContext(Dispatchers.IO) {
                            context.contentResolver.openOutputStream(uri)?.use { it.write(html.toByteArray()) }
                        }
                        folioViewModel.showMessage("HTML exported")
                    }
                }
            }
            pendingExportBookId = null
        }

        val exportTxtLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.CreateDocument("text/plain")
        ) { uri ->
            val targetBookId = pendingExportBookId
            if (uri != null && targetBookId != null) {
                scope.launch {
                    val txt = container.exportService.exportBookAsText(targetBookId)
                    if (txt != null) {
                        withContext(Dispatchers.IO) {
                            context.contentResolver.openOutputStream(uri)?.use { it.write(txt.toByteArray()) }
                        }
                        folioViewModel.showMessage("TXT exported")
                    }
                }
            }
            pendingExportBookId = null
        }

        val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
        androidx.compose.runtime.DisposableEffect(lifecycleOwner) {
            val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
                if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                    folioViewModel.syncIfSignedInOnResume()
                }
            }
            lifecycleOwner.lifecycle.addObserver(observer)
            onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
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

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.background),
        ) {
            val useNavigationRail = maxWidth >= 600.dp

            Row(modifier = Modifier.fillMaxSize()) {
                if (useNavigationRail && isTopLevelRoute) {
                    NavigationRail(
                        containerColor = colors.surface,
                        header = {
                            Spacer(modifier = Modifier.height(8.dp))
                            FloatingActionButton(
                                onClick = { navController.navigate(FolioRoutes.createBook(BookType.NOVEL)) },
                                containerColor = colors.primary,
                                contentColor = colors.primaryForeground,
                                elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 2.dp),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.testTag("nav_write_action"),
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = "Create New Book")
                            }
                        },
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
                                    selectedIconColor = colors.primary,
                                    selectedTextColor = colors.primary,
                                    indicatorColor = colors.softSurface,
                                    unselectedIconColor = colors.textSecondary,
                                    unselectedTextColor = colors.textSecondary,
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
                                    authUser = preferences.authUser,
                                    booksWithStats = booksWithStats,
                                    writingEntries = writingEntries,
                                    continueReading = continueReading,
                                    writingStats = writingStats,
                                    bookmarksCount = bookmarks.size,
                                    onToggleTheme = { folioViewModel.cycleQuickTheme(isDarkTheme) },
                                    onOpenSearch = { navController.navigate(FolioRoutes.SEARCH) },
                                    onOpenSettings = { navigateToTab(FolioRoutes.SETTINGS) },
                                    onOpenBookmarks = { navController.navigate(FolioRoutes.BOOKMARKS) },
                                    onOpenBookDetails = { bookId -> navController.navigate(FolioRoutes.bookDetails(bookId)) },
                                    onOpenWritingEntry = { entryId -> navController.navigate(FolioRoutes.editorEntry(entryId)) },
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
                                    isSignedIn = preferences.authUser.isSignedIn,
                                    signedInUid = preferences.authUser.uid,
                                    syncingBookIds = syncingBookIds,
                                    onSyncBook = { id -> folioViewModel.syncBook(id) },
                                    isLockEnabled = preferences.isLockEnabled,
                                    isPrivateUnlocked = isPrivateUnlocked,
                                    onVerifyPinToUnlock = { pin -> folioViewModel.unlockPrivateBooks(pin) },
                                    onEnableLockWithPin = { pin -> folioViewModel.enableLockWithPin(pin) },
                                    onLockPrivateNow = { folioViewModel.lockPrivateBooks() },
                                )
                            }

                            composable(FolioRoutes.STUDIO) {
                                val studioBooks = if (preferences.authUser.isSignedIn && (!preferences.isLockEnabled || isPrivateUnlocked)) {
                                    booksWithStats
                                } else {
                                    booksWithStats.filter { !it.book.isLocked }
                                }
                                StudioHubScreen(
                                    booksWithStats = studioBooks,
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
                                val currentUid = preferences.authUser.uid
                                val unsyncedBooks = if (preferences.authUser.isSignedIn) {
                                    booksWithStats.filter {
                                        it.book.userId != currentUid || it.book.syncStatus != SyncStatus.SYNCED
                                    }
                                } else {
                                    emptyList()
                                }
                                val unsyncedEntries = if (preferences.authUser.isSignedIn) {
                                    writingEntries.filter {
                                        it.userId != currentUid || it.syncStatus != SyncStatus.SYNCED
                                    }
                                } else {
                                    emptyList()
                                }
                                SettingsScreen(
                                    preferences = preferences,
                                    storageStats = storageStats,
                                    bookmarksCount = bookmarks.size,
                                    authUser = preferences.authUser,
                                    isAuthBusy = isAuthBusy,
                                    authError = authError,
                                    onSignInWithGoogle = { folioViewModel.signInWithGoogle(context) },
                                    onSignOut = { folioViewModel.signOut() },
                                    syncState = syncState,
                                    onSyncNow = { folioViewModel.syncNow() },
                                    onVerifyWebQr = { sId, token -> folioViewModel.verifyWebQrLogin(sId, token) },
                                    onLoadDevices = { folioViewModel.fetchActiveDevices() },
                                    onRemoveDevice = { dId, pin -> folioViewModel.removeRemoteDevice(dId, pin) },
                                    unsyncedBooks = unsyncedBooks,
                                    unsyncedEntries = unsyncedEntries,
                                    onSyncSelected = { bIds, eIds -> folioViewModel.syncSelectedItems(bIds, eIds) },
                                    onEnableLockWithPin = { pin -> folioViewModel.enableLockWithPin(pin) },
                                    onDisableLockWithPin = { pin -> folioViewModel.disableLockWithPin(pin) },
                                    onChangeLockPin = { cur, next -> folioViewModel.changeLockPin(cur, next) },
                                    onRefreshStorage = { folioViewModel.refreshStorageStats() },
                                    onSetAuthorName = { folioViewModel.setAuthorDisplayName(it) },
                                    onSetAppThemeMode = { folioViewModel.setAppThemeMode(it) },
                                    onUpdateReadingPrefs = { folioViewModel.updateReadingPreferences(it) },
                                    onSetLibrarySort = { folioViewModel.setDefaultLibrarySort(it) },
                                    onSetLibraryViewMode = { folioViewModel.setLibraryViewMode(it) },
                                    onOpenBookmarks = { navController.navigate(FolioRoutes.BOOKMARKS) },
                                    onExportBackupJson = {
                                        val hasLocked = booksWithStats.any { it.book.isLocked }
                                        val needsPinForBackup = hasLocked &&
                                            preferences.authUser.isSignedIn &&
                                            preferences.isLockEnabled &&
                                            !isPrivateUnlocked
                                        if (needsPinForBackup) {
                                            showBackupPinPrompt = true
                                        } else {
                                            exportBackupLauncher.launch("akhor_library_backup.json")
                                        }
                                    },
                                    onImportBackupJson = { importBackupLauncher.launch(arrayOf("application/json", "*/*")) },
                                    onRestoreSampleBooks = { folioViewModel.restoreSampleLibrary() },
                                    onClearAllData = { folioViewModel.clearAllLibraryData() },
                                    mediaManager = container.mediaManager,
                                    galleryImages = galleryImages,
                                    onSaveGalleryImage = { bmp, label -> folioViewModel.saveGalleryImage(bmp, label) },
                                    onUpdateGalleryImage = { id, bmp, label -> folioViewModel.updateGalleryImage(id, bmp, label) },
                                    onDeleteGalleryImage = { id -> folioViewModel.deleteGalleryImage(id) },
                                )
                            }

                            composable(FolioRoutes.SEARCH) {
                                val searchableBooks = if (preferences.authUser.isSignedIn && (!preferences.isLockEnabled || isPrivateUnlocked)) {
                                    booksWithStats
                                } else {
                                    booksWithStats.filter { !it.book.isLocked }
                                }
                                SearchScreen(
                                    query = searchQuery,
                                    results = searchResults,
                                    booksWithStats = searchableBooks,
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
                                    galleryImages = galleryImages,
                                    mediaManager = container.mediaManager,
                                    onSaveGalleryImage = { bmp, label -> folioViewModel.saveGalleryImage(bmp, label) },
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
                                        pendingExportBookId = id
                                        val safeName = (bookWithStats?.book?.title ?: "book")
                                            .take(24)
                                            .replace(Regex("[^A-Za-z0-9\\u0980-\\u09FF._-]"), "_")
                                            .ifBlank { "book" }
                                        when (format) {
                                            "PDF" -> exportPdfLauncher.launch("$safeName.pdf")
                                            "HTML" -> exportHtmlLauncher.launch("$safeName.html")
                                            else -> exportTxtLauncher.launch("$safeName.txt")
                                        }
                                    },
                                    isSignedIn = preferences.authUser.isSignedIn,
                                    signedInUid = preferences.authUser.uid,
                                    isBookSyncing = bookId in syncingBookIds,
                                    onSyncBook = {
                                        folioViewModel.syncBook(bookId) { newId ->
                                            navController.navigate(FolioRoutes.bookDetails(newId)) {
                                                popUpTo(FolioRoutes.bookDetails(bookId)) { inclusive = true }
                                            }
                                        }
                                    },
                                    isLockEnabled = preferences.isLockEnabled,
                                    isPrivateUnlocked = isPrivateUnlocked,
                                    onSetBookLocked = { id, locked -> folioViewModel.setBookLocked(id, locked) },
                                    onVerifyPinToUnlock = { pin -> folioViewModel.unlockPrivateBooks(pin) },
                                    onEnableLockWithPin = { pin -> folioViewModel.enableLockWithPin(pin) },
                                    galleryImages = galleryImages,
                                    mediaManager = container.mediaManager,
                                    onSaveGalleryImage = { bmp, label -> folioViewModel.saveGalleryImage(bmp, label) },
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
                                val targetBook = booksWithStats.find { it.book.id == bookId }?.book
                                val isBlocked = targetBook != null && targetBook.isLocked &&
                                    (!preferences.authUser.isSignedIn || (preferences.isLockEnabled && !isPrivateUnlocked))
                                if (isBlocked) {
                                    LockedBookRouteGuard(
                                        isSignedIn = preferences.authUser.isSignedIn,
                                        onNavigateBack = { navController.popBackStack() },
                                        onVerifyPinToUnlock = { pin -> folioViewModel.unlockPrivateBooks(pin) },
                                    )
                                } else {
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
                                        defaultLineSpacingSp = preferences.readingPreferences.lineSpacingSp,
                                        galleryImages = galleryImages,
                                        onSaveGalleryImage = { bmp, label -> folioViewModel.saveGalleryImage(bmp, label) },
                                        onNavigateBack = { navController.popBackStack() },
                                        onOpenReader = { bId, chId -> navController.navigate(FolioRoutes.reader(bId, chId)) },
                                    )
                                }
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
                                    defaultLineSpacingSp = preferences.readingPreferences.lineSpacingSp,
                                    galleryImages = galleryImages,
                                    onSaveGalleryImage = { bmp, label -> folioViewModel.saveGalleryImage(bmp, label) },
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
                                val isBlocked = bookWithStats != null && bookWithStats.book.isLocked &&
                                    (!preferences.authUser.isSignedIn || (preferences.isLockEnabled && !isPrivateUnlocked))
                                if (isBlocked) {
                                    LockedBookRouteGuard(
                                        isSignedIn = preferences.authUser.isSignedIn,
                                        onNavigateBack = { navController.popBackStack() },
                                        onVerifyPinToUnlock = { pin -> folioViewModel.unlockPrivateBooks(pin) },
                                    )
                                } else {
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

                        if (showBackupPinPrompt) {
                            VerifyPinUnlockDialog(
                                title = "Unlock Private Books for Backup",
                                subtitle = "Enter your PIN to include locked Private books in the backup.",
                                onDismiss = { showBackupPinPrompt = false },
                                onVerifyPin = { pin -> folioViewModel.unlockPrivateBooks(pin) },
                                onUnlocked = {
                                    exportBackupLauncher.launch("akhor_library_backup.json")
                                },
                            )
                        }

                        val pendingRemoteDeletions by folioViewModel.pendingRemoteDeletions.collectAsStateWithLifecycle()
                        if (pendingRemoteDeletions.isNotEmpty()) {
                            androidx.compose.material3.AlertDialog(
                                onDismissRequest = { folioViewModel.keepRemoteDeletionsOffline() },
                                title = { androidx.compose.material3.Text("Deleted from Web / Cloud") },
                                text = {
                                    androidx.compose.foundation.layout.Column {
                                        androidx.compose.material3.Text(
                                            "The following items were deleted on Web/Cloud. Permanently delete them from this app or keep them offline?"
                                        )
                                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))
                                        pendingRemoteDeletions.take(8).forEach { item ->
                                            val kind = when (item.entityType) {
                                                "BOOK" -> "Book"
                                                "CHAPTER" -> "Chapter"
                                                else -> "Story"
                                            }
                                            androidx.compose.material3.Text("• $kind: ${item.title}")
                                        }
                                        if (pendingRemoteDeletions.size > 8) {
                                            androidx.compose.material3.Text("...and ${pendingRemoteDeletions.size - 8} more")
                                        }
                                    }
                                },
                                confirmButton = {
                                    androidx.compose.material3.TextButton(
                                        onClick = { folioViewModel.confirmPermanentRemoteDeletions() }
                                    ) {
                                        androidx.compose.material3.Text("Permanently Delete")
                                    }
                                },
                                dismissButton = {
                                    androidx.compose.material3.TextButton(
                                        onClick = { folioViewModel.keepRemoteDeletionsOffline() }
                                    ) {
                                        androidx.compose.material3.Text("Keep Offline")
                                    }
                                },
                            )
                        }
                    }

                    // Sage & Cream bottom navigation with prominent central Create Book (+) action
                    if (!useNavigationRail && isTopLevelRoute) {
                        AkhorBottomNavigationBar(
                            currentRoute = currentRoute,
                            onSelectTab = navigateToTab,
                            onCentralWriteClick = {
                                navController.navigate(FolioRoutes.createBook(BookType.NOVEL))
                            },
                            modifier = Modifier.align(Alignment.BottomCenter),
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LockedBookRouteGuard(
    isSignedIn: Boolean,
    onNavigateBack: () -> Unit,
    onVerifyPinToUnlock: suspend (String) -> Boolean,
) {
    val colors = AkhorTheme.colors
    var showVerifyPinDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Private Book") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = colors.textPrimary)
                    }
                },
            )
        },
        containerColor = colors.background,
    ) { pad ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(pad)
                .padding(24.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = colors.softSurface,
                    modifier = Modifier.size(64.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = colors.primary,
                            modifier = Modifier.size(32.dp),
                        )
                    }
                }
                Text(
                    text = if (!isSignedIn) "Sign in to open this Private book" else "Private Book Locked",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.textPrimary,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = if (!isSignedIn) {
                        "Lock features are exclusive to signed-in Google accounts. Sign in via Settings."
                    } else {
                        "Enter your PIN to read or edit this Private book."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary,
                    textAlign = TextAlign.Center,
                )
                if (isSignedIn) {
                    PrimaryButton(
                        text = "Unlock with PIN",
                        onClick = { showVerifyPinDialog = true },
                    )
                }
            }
        }
    }

    if (showVerifyPinDialog) {
        VerifyPinUnlockDialog(
            onDismiss = { showVerifyPinDialog = false },
            onVerifyPin = onVerifyPinToUnlock,
        )
    }
}

@Composable
private fun AkhorBottomNavigationBar(
    currentRoute: String?,
    onSelectTab: (String) -> Unit,
    onCentralWriteClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AkhorTheme.colors
    Surface(
        color = colors.surface,
        shadowElevation = 4.dp,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.fillMaxWidth().navigationBarsPadding()) {
            HorizontalDivider(color = colors.border, thickness = 1.dp)
            Row(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .align(Alignment.CenterHorizontally)
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BottomNavItem(
                    tab = MainTab.HOME,
                    selected = currentRoute == MainTab.HOME.route,
                    onClick = { onSelectTab(MainTab.HOME.route) },
                    modifier = Modifier.weight(1f),
                )
                BottomNavItem(
                    tab = MainTab.LIBRARY,
                    selected = currentRoute == MainTab.LIBRARY.route,
                    onClick = { onSelectTab(MainTab.LIBRARY.route) },
                    modifier = Modifier.weight(1f),
                )

                // Prominent Central Sage Write Action
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = colors.primary,
                    border = BorderStroke(1.dp, colors.softSurface.copy(alpha = 0.4f)),
                    shadowElevation = 3.dp,
                    modifier = Modifier
                        .padding(horizontal = 6.dp)
                        .height(46.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onCentralWriteClick() }
                        .testTag("nav_write_action"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Create New Book",
                            tint = colors.primaryForeground,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                }

                BottomNavItem(
                    tab = MainTab.STUDIO,
                    selected = currentRoute == MainTab.STUDIO.route,
                    onClick = { onSelectTab(MainTab.STUDIO.route) },
                    modifier = Modifier.weight(1f),
                )
                BottomNavItem(
                    tab = MainTab.SETTINGS,
                    selected = currentRoute == MainTab.SETTINGS.route,
                    onClick = { onSelectTab(MainTab.SETTINGS.route) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun BottomNavItem(
    tab: MainTab,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AkhorTheme.colors
    val itemColor by animateColorAsState(
        targetValue = if (selected) colors.primary else colors.textSecondary,
        label = "navItemColor",
    )
    val pillColor by animateColorAsState(
        targetValue = if (selected) colors.softSurface else Color.Transparent,
        label = "navPillColor",
    )
    val interactionSource = remember { MutableInteractionSource() }

    Column(
        modifier = modifier
            .heightIn(min = 50.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
            ) { onClick() }
            .padding(vertical = 3.dp)
            .testTag("nav_tab_${tab.route}"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(pillColor)
                .padding(horizontal = 12.dp, vertical = 3.dp),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                contentDescription = tab.label,
                tint = itemColor,
                modifier = Modifier.size(21.dp),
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
