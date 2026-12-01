package com.example.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.automirrored.rounded.ViewList
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.BookStatus
import com.example.domain.model.BookType
import com.example.domain.model.BookWithStats
import com.example.domain.model.LibraryFilterOption
import com.example.domain.model.LibrarySortOption
import com.example.domain.model.LibraryViewMode
import com.example.ui.components.BookCoverView
import com.example.ui.components.formatRelativeDate
import com.example.ui.theme.LocalFolioColors
import com.example.ui.theme.containsBengaliScript
import com.example.ui.theme.resolveEditorialFontFamily

@Composable
fun LibraryScreen(
    booksWithStats: List<BookWithStats>,
    viewMode: LibraryViewMode,
    sortOption: LibrarySortOption,
    onViewModeChange: (LibraryViewMode) -> Unit,
    onSortOptionChange: (LibrarySortOption) -> Unit,
    onOpenBookDetails: (String) -> Unit,
    onCreateNewBook: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val ext = LocalFolioColors.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf(LibraryFilterOption.ALL) }
    var showSortMenu by remember { mutableStateOf(false) }

    val filteredBooks = remember(booksWithStats, searchQuery, selectedFilter, sortOption) {
        val byFilter = booksWithStats.filter { item ->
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
        val bySearch = if (searchQuery.isBlank()) {
            byFilter
        } else {
            val q = searchQuery.trim()
            byFilter.filter { item ->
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
            .background(MaterialTheme.colorScheme.background),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 860.dp)
                .align(Alignment.TopCenter),
        ) {
            // Editorial Header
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
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = ext.primarySoft,
                    ) {
                        Text(
                            text = "${filteredBooks.size}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Box {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface,
                            shadowElevation = 2.dp,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { showSortMenu = true }
                                .testTag("library_sort_button"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Sort,
                                    contentDescription = "Sort books",
                                    tint = MaterialTheme.colorScheme.primary,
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
                                            color = if (option == sortOption) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.onSurface,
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
                        color = MaterialTheme.colorScheme.surface,
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                val next = if (viewMode == LibraryViewMode.GRID) LibraryViewMode.LIST else LibraryViewMode.GRID
                                onViewModeChange(next)
                            }
                            .testTag("library_view_toggle"),
                    ) {
                        Box(modifier = Modifier.padding(8.dp)) {
                            Icon(
                                imageVector = if (viewMode == LibraryViewMode.GRID) Icons.AutoMirrored.Rounded.ViewList else Icons.Rounded.GridView,
                                contentDescription = "Toggle Grid or List view",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }

            // Rounded Editorial Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search titles, genres, descriptions…") },
                singleLine = true,
                leadingIcon = {
                    Icon(
                        Icons.Rounded.Search,
                        contentDescription = null,
                        tint = ext.secondaryText,
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                        }
                    }
                },
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = Color.Transparent,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .testTag("library_search_input"),
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Vibrant Filter Chips
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(LibraryFilterOption.entries) { filter ->
                    val selected = selectedFilter == filter
                    FilterChip(
                        selected = selected,
                        onClick = { selectedFilter = filter },
                        label = {
                            Text(
                                text = filter.label,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                            containerColor = MaterialTheme.colorScheme.surface,
                            labelColor = ext.secondaryText,
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = ext.border,
                            selectedBorderColor = Color.Transparent,
                        ),
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Bookshelf Content
            if (filteredBooks.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 28.dp, vertical = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface,
                        shadowElevation = 3.dp,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_empty_bookshelf),
                                contentDescription = "Empty library illustration",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .width(210.dp)
                                    .height(142.dp)
                                    .clip(RoundedCornerShape(14.dp)),
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = if (searchQuery.isNotBlank()) "No stories found."
                                else "Your stories begin here.",
                                style = MaterialTheme.typography.titleLarge,
                                textAlign = TextAlign.Center,
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = if (searchQuery.isNotBlank()) "Try another title, genre, or keyword."
                                else "Create your first book and give your imagination a home.",
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.secondaryText,
                                textAlign = TextAlign.Center,
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = onCreateNewBook,
                                shape = RoundedCornerShape(12.dp),
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Create Your First Book")
                            }
                        }
                    }
                }
            } else if (viewMode == LibraryViewMode.GRID) {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 152.dp),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 112.dp, top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    items(filteredBooks, key = { it.book.id }) { item ->
                        LibraryBookGridCard(
                            bookWithStats = item,
                            onClick = { onOpenBookDetails(item.book.id) },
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
                        LibraryBookListCard(
                            bookWithStats = item,
                            onClick = { onOpenBookDetails(item.book.id) },
                        )
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = onCreateNewBook,
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            shape = CircleShape,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 92.dp)
                .testTag("library_add_book_fab"),
        ) {
            Icon(Icons.Rounded.Add, contentDescription = "Create New Book")
        }
    }
}

@Composable
private fun LibraryBookGridCard(
    bookWithStats: BookWithStats,
    onClick: () -> Unit,
) {
    val ext = LocalFolioColors.current
    val book = bookWithStats.book
    val titleFont = resolveEditorialFontFamily(
        fontKey = if (book.title.containsBengaliScript()) "NOTO_SERIF_BENGALI" else "LORA_SERIF",
        containsBengali = book.title.containsBengaliScript(),
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("library_book_card_${book.id}"),
    ) {
        BookCoverView(
            title = book.title,
            subtitle = book.subtitle,
            authorName = book.authorName,
            coverTemplate = book.coverTemplate,
            coverColorHex = book.coverColorHex,
            coverImageUri = book.coverImageUri,
            compact = true,
            badgeText = book.genre.label,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = book.title,
            fontFamily = titleFont,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = "${bookWithStats.chapterCount} ch · ${bookWithStats.wordCount} words",
            style = MaterialTheme.typography.labelSmall,
            color = ext.secondaryText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (book.lastReadProgress > 0f) {
            Spacer(modifier = Modifier.height(7.dp))
            LinearProgressIndicator(
                progress = { book.lastReadProgress.coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp)),
                color = ext.amber,
                trackColor = ext.amberSoft,
            )
        }
    }
}

@Composable
private fun LibraryBookListCard(
    bookWithStats: BookWithStats,
    onClick: () -> Unit,
) {
    val ext = LocalFolioColors.current
    val book = bookWithStats.book
    val titleFont = resolveEditorialFontFamily(
        fontKey = if (book.title.containsBengaliScript()) "NOTO_SERIF_BENGALI" else "LORA_SERIF",
        containsBengali = book.title.containsBengaliScript(),
    )

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() },
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BookCoverView(
                    title = book.title,
                    subtitle = book.subtitle,
                    authorName = book.authorName,
                    coverTemplate = book.coverTemplate,
                    coverColorHex = book.coverColorHex,
                    coverImageUri = book.coverImageUri,
                    compact = true,
                    modifier = Modifier.width(64.dp),
                )
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = book.genre.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = ext.coral,
                        )
                        Surface(
                            color = when (book.status) {
                                BookStatus.COMPLETED -> ext.mintSoft
                                BookStatus.IN_PROGRESS -> ext.primarySoft
                                else -> ext.skySoft
                            },
                            shape = RoundedCornerShape(20.dp),
                        ) {
                            Text(
                                text = book.status.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = when (book.status) {
                                    BookStatus.COMPLETED -> ext.mintAccent
                                    BookStatus.IN_PROGRESS -> MaterialTheme.colorScheme.primary
                                    else -> ext.skyAccent
                                },
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = book.title,
                        fontFamily = titleFont,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (book.description.isNotBlank()) {
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = book.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.secondaryText,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${bookWithStats.chapterCount} chapters · ${bookWithStats.wordCount} words · ${formatRelativeDate(book.updatedAt)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.secondaryText,
                    )
                }
            }
            HorizontalDivider(color = ext.border.copy(alpha = 0.4f))
        }
    }
}
