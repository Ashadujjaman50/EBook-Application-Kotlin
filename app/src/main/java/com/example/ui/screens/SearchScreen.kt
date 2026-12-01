package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.model.BookWithStats
import com.example.domain.model.SearchResult
import com.example.domain.model.SearchResultType
import com.example.ui.components.BookCoverView
import com.example.ui.theme.LocalFolioColors
import com.example.ui.theme.containsBengaliScript
import com.example.ui.theme.resolveEditorialFontFamily

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SearchScreen(
    query: String,
    results: List<SearchResult>,
    booksWithStats: List<BookWithStats> = emptyList(),
    onQueryChange: (String) -> Unit,
    onResultClick: (SearchResult) -> Unit,
    onOpenBookDetails: (String) -> Unit = {},
    onNavigateBack: () -> Unit,
) {
    val ext = LocalFolioColors.current

    // Private in-session recent search history seeded subtly from the user's own library keywords
    val recentSearches = remember(booksWithStats.isNotEmpty()) {
        mutableStateListOf<String>().apply {
            booksWithStats.take(4).forEach { bws ->
                val shortTitle = bws.book.title.trim()
                if (shortTitle.isNotEmpty() && !contains(shortTitle)) {
                    add(shortTitle)
                }
            }
        }
    }

    val recordSearch: (String) -> Unit = { term ->
        val trimmed = term.trim()
        if (trimmed.length >= 2) {
            recentSearches.removeAll { it.equals(trimmed, ignoreCase = true) }
            recentSearches.add(0, trimmed)
            if (recentSearches.size > 6) {
                recentSearches.removeAt(recentSearches.lastIndex)
            }
        }
    }

    val booksById = remember(booksWithStats) {
        booksWithStats.associateBy { it.book.id }
    }

    val libraryGenres = remember(booksWithStats) {
        booksWithStats.map { it.book.genre }.distinct()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Search Library",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp)
                    .padding(horizontal = 20.dp),
            ) {
                // Rounded elevated pill search bar
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 4.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    OutlinedTextField(
                        value = query,
                        onValueChange = onQueryChange,
                        placeholder = {
                            Text(
                                text = "Search titles, chapters, notes, or phrases…",
                                color = ext.secondaryText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                        singleLine = true,
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        },
                        trailingIcon = {
                            if (query.isNotEmpty()) {
                                IconButton(onClick = { onQueryChange("") }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Clear search",
                                        tint = ext.secondaryText,
                                    )
                                }
                            }
                        },
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(
                            onSearch = { recordSearch(query) },
                        ),
                        shape = RoundedCornerShape(18.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                            focusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.55f),
                            unfocusedBorderColor = Color.Transparent,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("global_search_input"),
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (query.isBlank()) {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(20.dp),
                        contentPadding = PaddingValues(bottom = 32.dp),
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        // Dismissible Recent Searches section
                        if (recentSearches.isNotEmpty()) {
                            item {
                                Column {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = "Recent",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onBackground,
                                        )
                                        TextButton(
                                            onClick = { recentSearches.clear() },
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                        ) {
                                            Text(
                                                text = "Clear All",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = MaterialTheme.colorScheme.primary,
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        recentSearches.forEach { term ->
                                            RecentSearchChip(
                                                label = term,
                                                onSelect = { onQueryChange(term) },
                                                onDismiss = { recentSearches.remove(term) },
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Private Library Discovery: 2-column thumbnail grid of the user's own books
                        if (booksWithStats.isNotEmpty()) {
                            item {
                                Text(
                                    text = "Your Books",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onBackground,
                                )
                            }

                            val bookPairs = booksWithStats.chunked(2)
                            items(bookPairs) { pair ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    pair.forEach { bws ->
                                        CompactBookDiscoveryCard(
                                            bookWithStats = bws,
                                            onClick = { onOpenBookDetails(bws.book.id) },
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                    if (pair.size == 1) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }

                        // Genre quick-filter pills from the user's own bookshelf
                        if (libraryGenres.isNotEmpty()) {
                            item {
                                Column {
                                    Text(
                                        text = "Browse by Genre",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onBackground,
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    val genreTints = listOf(
                                        ext.primarySoft to MaterialTheme.colorScheme.primary,
                                        ext.peachSoft to ext.coral,
                                        ext.mintSoft to ext.mintAccent,
                                        ext.skySoft to ext.skyAccent,
                                        ext.amberSoft to ext.amber,
                                    )
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        libraryGenres.forEachIndexed { idx, genre ->
                                            val (bg, fg) = genreTints[idx % genreTints.size]
                                            Surface(
                                                shape = RoundedCornerShape(14.dp),
                                                color = bg,
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(14.dp))
                                                    .clickable {
                                                        recordSearch(genre.label)
                                                        onQueryChange(genre.label)
                                                    },
                                            ) {
                                                Text(
                                                    text = genre.label,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = fg,
                                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Gentle tip when library is completely empty
                        if (booksWithStats.isEmpty()) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    shadowElevation = 2.dp,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 12.dp),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(28.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(56.dp)
                                                .clip(CircleShape)
                                                .background(ext.primarySoft),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Search,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(28.dp),
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(14.dp))
                                        Text(
                                            text = "Search your private library",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = "Find titles, chapters, story passages, Bengali phrases, or bookmark notes the moment you start writing.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = ext.secondaryText,
                                            textAlign = TextAlign.Center,
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else if (results.isEmpty()) {
                    // Warm empty search state
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface,
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 20.dp),
                    ) {
                        Column(
                            modifier = Modifier.padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(60.dp)
                                    .clip(CircleShape)
                                    .background(ext.peachSoft),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SearchOff,
                                    contentDescription = null,
                                    tint = ext.coral,
                                    modifier = Modifier.size(30.dp),
                                )
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = "No stories found.",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Try another title or keyword.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = ext.secondaryText,
                                textAlign = TextAlign.Center,
                            )
                            Spacer(modifier = Modifier.height(18.dp))
                            Button(
                                onClick = { onQueryChange("") },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                ),
                            ) {
                                Text("Clear Search")
                            }
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "${results.size} ${if (results.size == 1) "match" else "matches"} found",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = ext.secondaryText,
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 32.dp),
                    ) {
                        items(results, key = { it.id }) { item ->
                            val matchedBook = item.bookId?.let { booksById[it] }
                            SearchResultCard(
                                result = item,
                                matchedBook = matchedBook,
                                onClick = {
                                    recordSearch(query)
                                    onResultClick(item)
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RecentSearchChip(
    label: String,
    onSelect: () -> Unit,
    onDismiss: () -> Unit,
) {
    val ext = LocalFolioColors.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, ext.border),
        shadowElevation = 1.dp,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .defaultMinSize(minHeight = 40.dp)
                .clickable { onSelect() }
                .padding(start = 12.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                fontFamily = resolveEditorialFontFamily(
                    if (label.containsBengaliScript()) "NOTO_SANS_BENGALI" else "PLUS_JAKARTA_SANS",
                    label.containsBengaliScript(),
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.widthIn(max = 180.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .clickable { onDismiss() },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Remove $label",
                    tint = ext.secondaryText,
                    modifier = Modifier.size(14.dp),
                )
            }
        }
    }
}

@Composable
private fun CompactBookDiscoveryCard(
    bookWithStats: BookWithStats,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val ext = LocalFolioColors.current
    val book = bookWithStats.book
    val titleIsBengali = book.title.containsBengaliScript()

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp,
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() },
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BookCoverView(
                title = book.title,
                authorName = book.authorName,
                coverTemplate = book.coverTemplate,
                coverColorHex = book.coverColorHex,
                coverImageUri = book.coverImageUri,
                compact = true,
                cornerRadius = 8.dp,
                modifier = Modifier.width(46.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = book.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = resolveEditorialFontFamily(
                        if (titleIsBengali) "NOTO_SERIF_BENGALI" else "LORA_SERIF",
                        titleIsBengali,
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = book.genre.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = ext.secondaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun SearchResultCard(
    result: SearchResult,
    matchedBook: BookWithStats?,
    onClick: () -> Unit,
) {
    val ext = LocalFolioColors.current
    val highlightBg = ext.primarySoft
    val highlightFg = MaterialTheme.colorScheme.primary
    val snippetAnnotated = remember(result.snippet, result.query, highlightBg, highlightFg) {
        buildAnnotatedString {
            append(result.snippet)
            val q = result.query.trim()
            if (q.isNotEmpty()) {
                var startIdx = 0
                while (startIdx < result.snippet.length) {
                    val found = result.snippet.indexOf(q, startIndex = startIdx, ignoreCase = true)
                    if (found < 0) break
                    addStyle(
                        style = SpanStyle(
                            background = highlightBg,
                            color = highlightFg,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        start = found,
                        end = found + q.length,
                    )
                    startIdx = found + q.length
                }
            }
        }
    }

    val (badgeBg, badgeFg) = when (result.type) {
        SearchResultType.BOOK -> ext.primarySoft to MaterialTheme.colorScheme.primary
        SearchResultType.CHAPTER -> ext.skySoft to ext.skyAccent
        SearchResultType.BOOKMARK -> ext.amberSoft to ext.amber
        SearchResultType.ENTRY -> ext.mintSoft to ext.mintAccent
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable { onClick() },
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top,
        ) {
            if (matchedBook != null) {
                BookCoverView(
                    title = matchedBook.book.title,
                    authorName = matchedBook.book.authorName,
                    coverTemplate = matchedBook.book.coverTemplate,
                    coverColorHex = matchedBook.book.coverColorHex,
                    coverImageUri = matchedBook.book.coverImageUri,
                    compact = true,
                    cornerRadius = 7.dp,
                    modifier = Modifier.width(44.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = result.bookTitle,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = resolveEditorialFontFamily(
                            if (result.bookTitle.containsBengaliScript()) "NOTO_SERIF_BENGALI" else "LORA_SERIF",
                            result.bookTitle.containsBengaliScript(),
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = badgeBg,
                    ) {
                        Text(
                            text = result.type.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = badgeFg,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                }
                if (result.chapterTitle.isNotBlank()) {
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = result.chapterTitle,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = snippetAnnotated,
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = resolveEditorialFontFamily(
                        if (result.snippet.containsBengaliScript()) "NOTO_SANS_BENGALI" else "PLUS_JAKARTA_SANS",
                        result.snippet.containsBengaliScript(),
                    ),
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
