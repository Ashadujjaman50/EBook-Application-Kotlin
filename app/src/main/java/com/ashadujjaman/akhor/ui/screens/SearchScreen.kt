package com.ashadujjaman.akhor.ui.screens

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ashadujjaman.akhor.domain.model.BookWithStats
import com.ashadujjaman.akhor.domain.model.SearchResult
import com.ashadujjaman.akhor.domain.model.SearchResultType
import com.ashadujjaman.akhor.ui.components.BookCoverView
import com.ashadujjaman.akhor.ui.components.EmptyState
import com.ashadujjaman.akhor.ui.components.SearchBar
import com.ashadujjaman.akhor.ui.theme.AkhorTheme
import com.ashadujjaman.akhor.ui.theme.containsBengaliScript
import com.ashadujjaman.akhor.ui.theme.resolveEditorialFontFamily
import com.ashadujjaman.akhor.ui.theme.resolveUiFontFamily

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SearchScreen(
    query: String,
    results: List<SearchResult>,
    booksWithStats: List<BookWithStats>,
    onQueryChange: (String) -> Unit,
    onResultClick: (SearchResult) -> Unit,
    onOpenBookDetails: (String) -> Unit,
    onNavigateBack: () -> Unit,
) {
    val colors = AkhorTheme.colors
    val focusManager = LocalFocusManager.current
    val booksById = remember(booksWithStats) { booksWithStats.associateBy { it.book.id } }

    // Local in-memory recent searches seeded from the user's own private books so discovery stays personal
    val initialRecent = remember(booksWithStats) {
        buildList {
            booksWithStats.take(3).forEach { bws ->
                val shortTitle = bws.book.title.trim()
                if (shortTitle.isNotEmpty() && shortTitle !in this) add(shortTitle)
            }
            booksWithStats.map { it.book.genre.label }.distinct().take(2).forEach { genreLabel ->
                if (genreLabel !in this) add(genreLabel)
            }
        }
    }
    val recentSearches = remember {
        mutableStateListOf<String>().apply { addAll(initialRecent) }
    }

    fun recordRecent(term: String) {
        val cleaned = term.trim()
        if (cleaned.length >= 2) {
            recentSearches.removeAll { it.equals(cleaned, ignoreCase = true) }
            recentSearches.add(0, cleaned)
            if (recentSearches.size > 6) {
                recentSearches.removeAt(recentSearches.lastIndex)
            }
        }
    }

    val distinctGenres = remember(booksWithStats) {
        booksWithStats.map { it.book.genre }.distinct()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Search Library",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.textPrimary,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = colors.textPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = colors.background),
            )
        },
        containerColor = colors.background,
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
                SearchBar(
                    query = query,
                    onQueryChange = onQueryChange,
                    placeholder = "Search titles, chapters, notes, or phrases…",
                    onSearchAction = {
                        recordRecent(query)
                        focusManager.clearFocus()
                    },
                    testTag = "global_search_input",
                )

                Spacer(modifier = Modifier.height(18.dp))

                if (query.isBlank()) {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(22.dp),
                        contentPadding = PaddingValues(bottom = 32.dp),
                    ) {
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
                                            fontWeight = FontWeight.SemiBold,
                                            color = colors.textPrimary,
                                        )
                                        TextButton(onClick = { recentSearches.clear() }) {
                                            Text(
                                                text = "Clear All",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = colors.textSecondary,
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        recentSearches.toList().forEach { term ->
                                            Surface(
                                                shape = RoundedCornerShape(12.dp),
                                                color = colors.surface,
                                                border = BorderStroke(1.dp, colors.border),
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    modifier = Modifier
                                                        .clickable {
                                                            onQueryChange(term)
                                                            recordRecent(term)
                                                        }
                                                        .padding(start = 12.dp, end = 6.dp, top = 7.dp, bottom = 7.dp),
                                                ) {
                                                    Text(
                                                        text = term,
                                                        style = MaterialTheme.typography.labelMedium,
                                                        color = colors.textPrimary,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                        modifier = Modifier.widthIn(max = 170.dp),
                                                    )
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Box(
                                                        modifier = Modifier
                                                            .size(24.dp)
                                                            .clip(CircleShape)
                                                            .clickable { recentSearches.remove(term) },
                                                        contentAlignment = Alignment.Center,
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Rounded.Close,
                                                            contentDescription = "Remove $term",
                                                            tint = colors.textSecondary,
                                                            modifier = Modifier.size(14.dp),
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        if (booksWithStats.isNotEmpty()) {
                            item {
                                Column {
                                    Text(
                                        text = "Your Books",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = colors.textPrimary,
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    val pairs = remember(booksWithStats) { booksWithStats.take(8).chunked(2) }
                                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                        pairs.forEach { rowItems ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                            ) {
                                                rowItems.forEach { bws ->
                                                    CompactSearchBookTile(
                                                        bookWithStats = bws,
                                                        onClick = { onOpenBookDetails(bws.book.id) },
                                                        modifier = Modifier.weight(1f),
                                                    )
                                                }
                                                if (rowItems.size == 1) {
                                                    Spacer(modifier = Modifier.weight(1f))
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        if (distinctGenres.isNotEmpty()) {
                            item {
                                Column {
                                    Text(
                                        text = "Browse by Genre",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = colors.textPrimary,
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        distinctGenres.forEach { genre ->
                                            Surface(
                                                shape = RoundedCornerShape(14.dp),
                                                color = colors.softSurface,
                                                border = BorderStroke(1.dp, colors.border),
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(14.dp))
                                                    .clickable {
                                                        onQueryChange(genre.label)
                                                        recordRecent(genre.label)
                                                    },
                                            ) {
                                                Text(
                                                    text = genre.label,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = colors.primary,
                                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else if (results.isEmpty()) {
                    EmptyState(
                        title = "No stories found.",
                        message = "Try another title, character name, or keyword.",
                        icon = Icons.Rounded.Search,
                        modifier = Modifier.padding(top = 18.dp),
                    )
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "${results.size} ${if (results.size == 1) "match" else "matches"} found",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.textSecondary,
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
                                    recordRecent(query)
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
private fun CompactSearchBookTile(
    bookWithStats: BookWithStats,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AkhorTheme.colors
    val book = bookWithStats.book
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.border),
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() },
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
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
                    color = colors.textPrimary,
                    fontFamily = resolveEditorialFontFamily(
                        if (book.title.containsBengaliScript()) "NOTO_SERIF_BENGALI" else "LORA_SERIF",
                        book.title.containsBengaliScript(),
                    ),
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = book.genre.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textSecondary,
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
    val colors = AkhorTheme.colors
    val highlightBg = colors.softSurface
    val highlightFg = colors.primary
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
        SearchResultType.BOOK -> colors.softSurface to colors.primary
        SearchResultType.CHAPTER -> colors.creamNeutral to colors.primary
        SearchResultType.BOOKMARK -> colors.warningSoft to colors.warning
        SearchResultType.ENTRY -> colors.successSoft to colors.success
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.border),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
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
                    cornerRadius = 8.dp,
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
                        color = colors.textPrimary,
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
                        shape = RoundedCornerShape(8.dp),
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
                        color = colors.primary,
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = snippetAnnotated,
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = resolveUiFontFamily(result.snippet.containsBengaliScript()),
                    color = colors.textSecondary,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
