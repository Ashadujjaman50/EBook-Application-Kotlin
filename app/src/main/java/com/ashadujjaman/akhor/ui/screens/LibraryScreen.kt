package com.ashadujjaman.akhor.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.automirrored.rounded.ViewList
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ashadujjaman.akhor.R
import com.ashadujjaman.akhor.domain.model.BookGenre
import com.ashadujjaman.akhor.domain.model.BookStatus
import com.ashadujjaman.akhor.domain.model.BookType
import com.ashadujjaman.akhor.domain.model.BookWithStats
import com.ashadujjaman.akhor.domain.model.LibraryFilterOption
import com.ashadujjaman.akhor.domain.model.LibrarySortOption
import com.ashadujjaman.akhor.domain.model.LibraryViewMode
import com.ashadujjaman.akhor.ui.components.BookCardGrid
import com.ashadujjaman.akhor.ui.components.BookCardList
import com.ashadujjaman.akhor.ui.components.EmptyState
import com.ashadujjaman.akhor.ui.components.LockPinSetupOrDisableDialog
import com.ashadujjaman.akhor.ui.components.SearchBar
import com.ashadujjaman.akhor.ui.components.VerifyPinUnlockDialog
import com.ashadujjaman.akhor.ui.components.resolveBookCloudSyncState
import com.ashadujjaman.akhor.ui.theme.AkhorTheme

@Composable
fun LibraryScreen(
    booksWithStats: List<BookWithStats>,
    viewMode: LibraryViewMode,
    sortOption: LibrarySortOption,
    onViewModeChange: (LibraryViewMode) -> Unit,
    onSortOptionChange: (LibrarySortOption) -> Unit,
    onOpenBookDetails: (String) -> Unit,
    onCreateNewBook: () -> Unit,
    isSignedIn: Boolean = false,
    signedInUid: String? = null,
    syncingBookIds: Set<String> = emptySet(),
    onSyncBook: (String) -> Unit = {},
    isLockEnabled: Boolean = false,
    isPrivateUnlocked: Boolean = false,
    onVerifyPinToUnlock: suspend (String) -> Boolean = { true },
    onEnableLockWithPin: suspend (String) -> String? = { null },
    onLockPrivateNow: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val colors = AkhorTheme.colors
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf(LibraryFilterOption.ALL) }
    var selectedGenre by remember { mutableStateOf<BookGenre?>(null) }
    var isPrivateSelected by rememberSaveable { mutableStateOf(false) }
    var showSortMenu by remember { mutableStateOf(false) }
    var showUnlockDialog by remember { mutableStateOf(false) }
    var showEnableLockDialog by remember { mutableStateOf(false) }

    LaunchedEffect(isSignedIn) {
        if (!isSignedIn && isPrivateSelected) {
            isPrivateSelected = false
        }
    }

    val publicBooks = remember(booksWithStats) {
        booksWithStats.filter { !it.book.isLocked }
    }
    val privateBooks = remember(booksWithStats) {
        booksWithStats.filter { it.book.isLocked }
    }

    val availableGenres = remember(publicBooks) {
        publicBooks.map { it.book.genre }.distinct()
    }

    val filteredBooks = remember(
        publicBooks,
        privateBooks,
        searchQuery,
        selectedFilter,
        selectedGenre,
        isPrivateSelected,
        isSignedIn,
        isLockEnabled,
        isPrivateUnlocked,
        sortOption,
    ) {
        val baseList = if (isPrivateSelected && isSignedIn) {
            if (isLockEnabled && !isPrivateUnlocked) emptyList() else privateBooks
        } else {
            val byFilter = publicBooks.filter { item ->
                val b = item.book
                when (selectedFilter) {
                    LibraryFilterOption.ALL -> b.status != BookStatus.ARCHIVED
                    LibraryFilterOption.NOVELS -> b.bookType == BookType.NOVEL && b.status != BookStatus.ARCHIVED
                    LibraryFilterOption.SHORT_STORIES ->
                        (b.bookType == BookType.SHORT_STORY || b.bookType == BookType.STORY_COLLECTION) && b.status != BookStatus.ARCHIVED
                    LibraryFilterOption.JOURNALS ->
                        (b.bookType == BookType.PERSONAL_JOURNAL || b.bookType == BookType.DIARY) && b.status != BookStatus.ARCHIVED
                    LibraryFilterOption.DRAFTS -> b.status == BookStatus.DRAFT
                    LibraryFilterOption.COMPLETED -> b.status == BookStatus.COMPLETED
                    LibraryFilterOption.ARCHIVED -> b.status == BookStatus.ARCHIVED
                }
            }
            if (selectedGenre == null) {
                byFilter
            } else {
                byFilter.filter { it.book.genre == selectedGenre }
            }
        }
        val bySearch = if (searchQuery.isBlank()) {
            baseList
        } else {
            val q = searchQuery.trim()
            baseList.filter { item ->
                item.book.title.contains(q, ignoreCase = true) ||
                    item.book.subtitle.contains(q, ignoreCase = true) ||
                    item.book.description.contains(q, ignoreCase = true) ||
                    item.book.genre.label.contains(q, ignoreCase = true)
            }
        }
        when (sortOption) {
            LibrarySortOption.RECENTLY_UPDATED -> bySearch.sortedByDescending { it.book.updatedAt }
            LibrarySortOption.RECENTLY_CREATED -> bySearch.sortedByDescending { it.book.createdAt }
            LibrarySortOption.TITLE -> bySearch.sortedBy { it.book.title.lowercase() }
            LibrarySortOption.WORD_COUNT -> bySearch.sortedByDescending { it.wordCount }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 860.dp)
                .align(Alignment.TopCenter),
        ) {
            // Clean Editorial Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "My Library",
                        style = MaterialTheme.typography.headlineLarge,
                        color = colors.textPrimary,
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = colors.softSurface,
                        border = BorderStroke(1.dp, colors.border),
                    ) {
                        Text(
                            text = "${filteredBooks.size}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = colors.primary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = colors.surface,
                            border = BorderStroke(1.dp, colors.border),
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { showSortMenu = true }
                                .testTag("library_sort_button"),
                        ) {
                            Box(modifier = Modifier.padding(10.dp)) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Sort,
                                    contentDescription = "Sort books",
                                    tint = colors.primary,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                        DropdownMenu(
                            expanded = showSortMenu,
                            onDismissRequest = { showSortMenu = false },
                        ) {
                            LibrarySortOption.entries.forEach { option ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = option.label,
                                            fontWeight = if (option == sortOption) FontWeight.SemiBold else FontWeight.Normal,
                                            color = if (option == sortOption) colors.primary else colors.textPrimary,
                                        )
                                    },
                                    onClick = {
                                        onSortOptionChange(option)
                                        showSortMenu = false
                                    },
                                )
                            }
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = colors.surface,
                        border = BorderStroke(1.dp, colors.border),
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                val next = if (viewMode == LibraryViewMode.GRID) LibraryViewMode.LIST else LibraryViewMode.GRID
                                onViewModeChange(next)
                            }
                            .testTag("library_view_toggle"),
                    ) {
                        Box(modifier = Modifier.padding(10.dp)) {
                            Icon(
                                imageVector = if (viewMode == LibraryViewMode.GRID) Icons.AutoMirrored.Rounded.ViewList else Icons.Rounded.GridView,
                                contentDescription = "Toggle Grid or List view",
                                tint = colors.primary,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }

            // Search Input
            SearchBar(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                placeholder = "Search titles, genres, descriptions…",
                testTag = "library_search_input",
                modifier = Modifier.padding(horizontal = 20.dp),
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Type & Status Filters (Sage active)
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(LibraryFilterOption.entries) { filter ->
                    val selected = !isPrivateSelected && selectedFilter == filter
                    FilterChip(
                        selected = selected,
                        onClick = {
                            isPrivateSelected = false
                            selectedFilter = filter
                        },
                        label = {
                            Text(
                                text = filter.label,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = colors.primary,
                            selectedLabelColor = colors.primaryForeground,
                            containerColor = colors.surface,
                            labelColor = colors.textSecondary,
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = colors.border,
                            selectedBorderColor = Color.Transparent,
                        ),
                    )
                }
            }

            // Category / Genre Filters Row (includes Private / Lock category for signed-in users)
            if (availableGenres.size > 1 || isSignedIn) {
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    item {
                        val allGenresSelected = selectedGenre == null && !isPrivateSelected
                        FilterChip(
                            selected = allGenresSelected,
                            onClick = {
                                isPrivateSelected = false
                                selectedGenre = null
                            },
                            label = { Text("All Genres") },
                            shape = RoundedCornerShape(10.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = colors.softSurface,
                                selectedLabelColor = colors.primary,
                                containerColor = Color.Transparent,
                                labelColor = colors.textSecondary,
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = allGenresSelected,
                                borderColor = colors.border,
                                selectedBorderColor = colors.primary.copy(alpha = 0.35f),
                            ),
                        )
                    }
                    if (isSignedIn) {
                        item {
                            val showUnlockedIcon = !isLockEnabled || isPrivateUnlocked
                            FilterChip(
                                selected = isPrivateSelected,
                                onClick = {
                                    isPrivateSelected = true
                                    selectedGenre = null
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = if (showUnlockedIcon) Icons.Rounded.LockOpen else Icons.Rounded.Lock,
                                        contentDescription = null,
                                        modifier = Modifier.size(15.dp),
                                    )
                                },
                                label = {
                                    Text(
                                        text = if (showUnlockedIcon) "Private (${privateBooks.size})" else "Private",
                                        fontWeight = if (isPrivateSelected) FontWeight.SemiBold else FontWeight.Medium,
                                    )
                                },
                                shape = RoundedCornerShape(10.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = colors.primary,
                                    selectedLabelColor = colors.primaryForeground,
                                    selectedLeadingIconColor = colors.primaryForeground,
                                    containerColor = colors.surface,
                                    labelColor = colors.primary,
                                    iconColor = colors.primary,
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = isPrivateSelected,
                                    borderColor = colors.primary.copy(alpha = 0.35f),
                                    selectedBorderColor = Color.Transparent,
                                ),
                                modifier = Modifier.testTag("library_category_private"),
                            )
                        }
                    }
                    items(availableGenres) { genre ->
                        val selected = !isPrivateSelected && selectedGenre == genre
                        FilterChip(
                            selected = selected,
                            onClick = {
                                isPrivateSelected = false
                                selectedGenre = if (selected) null else genre
                            },
                            label = { Text(genre.label) },
                            shape = RoundedCornerShape(10.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = colors.softSurface,
                                selectedLabelColor = colors.primary,
                                containerColor = Color.Transparent,
                                labelColor = colors.textSecondary,
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = colors.border,
                                selectedBorderColor = colors.primary.copy(alpha = 0.35f),
                            ),
                        )
                    }
                }
            }

            if (isPrivateSelected && isSignedIn) {
                Spacer(modifier = Modifier.height(10.dp))
                when {
                    isLockEnabled && !isPrivateUnlocked -> {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = colors.surface,
                            border = BorderStroke(1.dp, colors.border),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp)
                                .testTag("library_private_locked_card"),
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = colors.softSurface,
                                    modifier = Modifier.size(52.dp),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.Lock,
                                            contentDescription = null,
                                            tint = colors.primary,
                                            modifier = Modifier.size(26.dp),
                                        )
                                    }
                                }
                                Text(
                                    text = "Private Category Locked",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.textPrimary,
                                )
                                Text(
                                    text = "Enter your PIN to access books moved to Private. Their original genre stays preserved.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textSecondary,
                                )
                                Button(
                                    onClick = { showUnlockDialog = true },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = colors.primary,
                                        contentColor = colors.primaryForeground,
                                    ),
                                    modifier = Modifier.testTag("library_unlock_private_button"),
                                ) {
                                    Text("Unlock with PIN")
                                }
                            }
                        }
                    }
                    isLockEnabled && isPrivateUnlocked -> {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = colors.softSurface,
                            border = BorderStroke(1.dp, colors.border),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "Private unlocked · Open any book to return it to its category",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.primary,
                                    modifier = Modifier.weight(1f),
                                )
                                TextButton(
                                    onClick = onLockPrivateNow,
                                    modifier = Modifier.testTag("library_lock_now_button"),
                                ) {
                                    Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(15.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Lock")
                                }
                            }
                        }
                    }
                    !isLockEnabled -> {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = colors.surface,
                            border = BorderStroke(1.dp, colors.border),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "Lock Mode is Off. Set a PIN to password-protect Private books.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textSecondary,
                                    modifier = Modifier.weight(1f),
                                )
                                TextButton(
                                    onClick = { showEnableLockDialog = true },
                                    modifier = Modifier.testTag("library_enable_lock_button"),
                                ) {
                                    Text("Set PIN")
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Bookshelf Content
            if (isPrivateSelected && isSignedIn && isLockEnabled && !isPrivateUnlocked) {
                Spacer(modifier = Modifier.height(16.dp))
            } else if (filteredBooks.isEmpty()) {
                Box(modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)) {
                    EmptyState(
                        title = when {
                            isPrivateSelected -> "No books in Private yet."
                            searchQuery.isNotBlank() || selectedGenre != null -> "No stories found."
                            else -> "Your stories begin here."
                        },
                        message = when {
                            isPrivateSelected -> "Open any book and choose 'Move to Private (Lock)' from its menu. Its original genre stays intact."
                            searchQuery.isNotBlank() || selectedGenre != null -> "Try another title, genre, or filter."
                            else -> "Create your first book and give your imagination a home."
                        },
                        illustrationResId = R.drawable.img_empty_bookshelf,
                        actionLabel = if (isPrivateSelected) "Back to All Books" else "Create Your First Book",
                        onAction = {
                            if (isPrivateSelected) isPrivateSelected = false else onCreateNewBook()
                        },
                    )
                }
            } else if (viewMode == LibraryViewMode.GRID) {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 152.dp),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 112.dp, top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    items(filteredBooks, key = { it.book.id }) { item ->
                        BookCardGrid(
                            bookWithStats = item,
                            onClick = { onOpenBookDetails(item.book.id) },
                            cloudSyncState = resolveBookCloudSyncState(
                                book = item.book,
                                isSignedIn = isSignedIn,
                                signedInUid = signedInUid,
                                isBookSyncing = item.book.id in syncingBookIds,
                            ),
                            onSyncClick = { onSyncBook(item.book.id) },
                            testTag = "library_book_card_${item.book.id}",
                        )
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 112.dp, top = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    items(filteredBooks, key = { it.book.id }) { item ->
                        BookCardList(
                            bookWithStats = item,
                            onClick = { onOpenBookDetails(item.book.id) },
                            cloudSyncState = resolveBookCloudSyncState(
                                book = item.book,
                                isSignedIn = isSignedIn,
                                signedInUid = signedInUid,
                                isBookSyncing = item.book.id in syncingBookIds,
                            ),
                            onSyncClick = { onSyncBook(item.book.id) },
                            testTag = "library_book_card_${item.book.id}",
                        )
                    }
                }
            }
        }
    }

    if (showUnlockDialog) {
        VerifyPinUnlockDialog(
            onDismiss = { showUnlockDialog = false },
            onVerifyPin = onVerifyPinToUnlock,
        )
    }

    if (showEnableLockDialog) {
        LockPinSetupOrDisableDialog(
            isEnabling = true,
            onDismiss = { showEnableLockDialog = false },
            onConfirmEnable = onEnableLockWithPin,
            onConfirmDisable = { false },
        )
    }
}
