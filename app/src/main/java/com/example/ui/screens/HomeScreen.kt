package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Create
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.model.BookStatus
import com.example.domain.model.BookWithStats
import com.example.domain.model.WritingStats
import com.example.ui.components.BookCoverView
import com.example.ui.components.formatRelativeDate
import com.example.ui.theme.LocalFolioColors
import com.example.ui.theme.containsBengaliScript
import com.example.ui.theme.parseHexColorOrNull
import com.example.ui.theme.resolveEditorialFontFamily

@Composable
fun HomeScreen(
    authorName: String,
    isDarkTheme: Boolean,
    booksWithStats: List<BookWithStats>,
    continueReading: BookWithStats?,
    writingStats: WritingStats,
    bookmarksCount: Int,
    onToggleTheme: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenBookmarks: () -> Unit,
    onOpenBookDetails: (String) -> Unit,
    onContinueReading: (bookId: String, chapterId: String?) -> Unit,
    onCreateNewBook: () -> Unit,
    onWriteShortStory: () -> Unit,
    onContinueWriting: () -> Unit,
    onCreateJournalEntry: () -> Unit,
    onViewAllLibrary: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val activeBooks = remember(booksWithStats) {
        booksWithStats.filter { it.book.status != BookStatus.ARCHIVED }
    }
    val recentlyUpdated = remember(activeBooks) {
        activeBooks.sortedByDescending { it.book.updatedAt }.take(6)
    }
    val bookshelfRows = remember(activeBooks) {
        activeBooks.take(6).chunked(2)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp),
        ) {
            // Atmospheric Indigo -> Royal Purple Hero Banner with Overlapping Continue Reading Card
            item {
                HomeHeroWithContinueCard(
                    authorName = authorName,
                    isDarkTheme = isDarkTheme,
                    continueReading = continueReading,
                    onToggleTheme = onToggleTheme,
                    onOpenSearch = onOpenSearch,
                    onContinueReading = {
                        if (continueReading != null) {
                            val chId = continueReading.book.lastReadChapterId
                                ?: continueReading.chapters.firstOrNull()?.id
                            onContinueReading(continueReading.book.id, chId)
                        }
                    },
                    onOpenBookDetails = {
                        continueReading?.let { onOpenBookDetails(it.book.id) }
                    },
                )
            }

            if (activeBooks.isEmpty()) {
                item {
                    Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                        EmptyBookshelfCard(onCreateFirstBook = onCreateNewBook)
                    }
                }
            } else {
                // Quick Actions Row
                item {
                    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                        HomeSectionHeader(title = "Quick Actions")
                        Spacer(modifier = Modifier.height(12.dp))
                        QuickActionsStrip(
                            onWriteShortStory = onWriteShortStory,
                            onCreateNewBook = onCreateNewBook,
                            onContinueWriting = onContinueWriting,
                            onCreateJournalEntry = onCreateJournalEntry,
                        )
                    }
                }

                // My Creative Journey (Pastel Statistic Cards)
                item {
                    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            HomeSectionHeader(title = "My Creative Journey")
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = LocalFolioColors.current.amberSoft,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .clickable { onOpenBookmarks() }
                                    .testTag("home_bookmarks_button"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.BookmarkBorder,
                                        contentDescription = null,
                                        tint = LocalFolioColors.current.amber,
                                        modifier = Modifier.size(15.dp),
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "$bookmarksCount Bookmarks",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        CreativeJourneyStatsGrid(stats = writingStats)
                    }
                }

                // Recently Updated Horizontal Book Carousel
                if (recentlyUpdated.isNotEmpty()) {
                    item {
                        Column {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                HomeSectionHeader(title = "Recently Updated")
                                TextButton(onClick = onViewAllLibrary) {
                                    Text("View All", color = MaterialTheme.colorScheme.primary)
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 20.dp),
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                            ) {
                                items(recentlyUpdated, key = { it.book.id }) { item ->
                                    RecentBookCarouselCard(
                                        bookWithStats = item,
                                        onClick = { onOpenBookDetails(item.book.id) },
                                    )
                                }
                            }
                        }
                    }
                }

                // My Bookshelf Personal Grid
                item {
                    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            HomeSectionHeader(title = "My Bookshelf")
                            Text(
                                text = "${activeBooks.size} ${if (activeBooks.size == 1) "book" else "books"}",
                                style = MaterialTheme.typography.labelMedium,
                                color = LocalFolioColors.current.secondaryText,
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            bookshelfRows.forEach { rowBooks ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                                ) {
                                    rowBooks.forEach { item ->
                                        HomeBookshelfTile(
                                            bookWithStats = item,
                                            onClick = { onOpenBookDetails(item.book.id) },
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                    if (rowBooks.size == 1) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeHeroWithContinueCard(
    authorName: String,
    isDarkTheme: Boolean,
    continueReading: BookWithStats?,
    onToggleTheme: () -> Unit,
    onOpenSearch: () -> Unit,
    onContinueReading: () -> Unit,
    onOpenBookDetails: () -> Unit,
) {
    val ext = LocalFolioColors.current
    val greetingName = authorName.trim().takeIf { it.isNotBlank() && !it.equals("Me", ignoreCase = true) } ?: "Storyteller"
    val initial = greetingName.first().uppercaseChar().toString()

    Box(modifier = Modifier.fillMaxWidth()) {
        // Curved Indigo -> Royal Purple Hero Surface with Subtle Floating Literary Motifs
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(if (continueReading != null) 256.dp else 210.dp)
                .clip(RoundedCornerShape(bottomStart = 30.dp, bottomEnd = 30.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(ext.heroStart, ext.heroEnd),
                        start = Offset(0f, 0f),
                        end = Offset(900f, 520f),
                    )
                )
        ) {
            // Subtle artistic literary background shapes
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    color = Color.White.copy(alpha = 0.08f),
                    radius = size.width * 0.34f,
                    center = Offset(size.width * 0.92f, size.height * 0.16f),
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.06f),
                    radius = size.width * 0.24f,
                    center = Offset(size.width * 0.08f, size.height * 0.78f),
                )
                // Delicate open-book wing silhouette at center-top
                val cx = size.width * 0.5f
                val cy = size.height * 0.76f
                val leftPage = Path().apply {
                    moveTo(cx, cy)
                    quadraticTo(cx - 38f, cy - 22f, cx - 76f, cy - 8f)
                }
                val rightPage = Path().apply {
                    moveTo(cx, cy)
                    quadraticTo(cx + 38f, cy - 22f, cx + 76f, cy - 8f)
                }
                drawPath(leftPage, color = Color.White.copy(alpha = 0.16f), style = Stroke(width = 3f))
                drawPath(rightPage, color = Color.White.copy(alpha = 0.16f), style = Stroke(width = 3f))
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.2f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                            modifier = Modifier.size(40.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = initial,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "FOLIO",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFFFE4A8),
                                letterSpacing = 1.6.sp,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "Personal Library",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.8f),
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        IconButton(
                            onClick = onOpenSearch,
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.15f))
                                .testTag("home_search_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = "Search library and chapters",
                                tint = Color.White,
                            )
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        IconButton(
                            onClick = onToggleTheme,
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.15f))
                                .testTag("home_theme_toggle"),
                        ) {
                            Icon(
                                imageVector = if (isDarkTheme) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                                contentDescription = if (isDarkTheme) "Switch to Light Mode" else "Switch to Dark Mode",
                                tint = Color.White,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = "Hello, $greetingName ✨",
                    style = MaterialTheme.typography.headlineLarge,
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Your little world of stories awaits.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.86f),
                )
            }
        }

        // Overlapping Floating Continue Reading Card
        if (continueReading != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 188.dp, start = 20.dp, end = 20.dp)
            ) {
                ContinueReadingEditorialCard(
                    bookWithStats = continueReading,
                    onContinue = onContinueReading,
                    onOpenDetails = onOpenBookDetails,
                )
            }
        }
    }
}

@Composable
private fun ContinueReadingEditorialCard(
    bookWithStats: BookWithStats,
    onContinue: () -> Unit,
    onOpenDetails: () -> Unit,
) {
    val ext = LocalFolioColors.current
    val book = bookWithStats.book
    val lastChapter = bookWithStats.chapters.find { it.id == book.lastReadChapterId }
        ?: bookWithStats.chapters.firstOrNull()
    val progress = book.lastReadProgress.coerceIn(0f, 1f)
    val coverTint = parseHexColorOrNull(book.coverColorHex) ?: MaterialTheme.colorScheme.primary
    val titleFont = resolveEditorialFontFamily(
        fontKey = if (book.title.containsBengaliScript()) "NOTO_SERIF_BENGALI" else "LORA_SERIF",
        containsBengali = book.title.containsBengaliScript(),
    )

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 10.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onOpenDetails() }
            .testTag("continue_reading_card"),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            coverTint.copy(alpha = 0.10f),
                            MaterialTheme.colorScheme.surface,
                        )
                    )
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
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
                    modifier = Modifier.width(86.dp),
                )

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = ext.peachSoft,
                        ) {
                            Text(
                                text = "CONTINUE READING",
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = ext.coral,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = book.title,
                        fontFamily = titleFont,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )

                    if (lastChapter != null) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Ch. ${lastChapter.chapterNumber} · ${lastChapter.title}",
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = resolveEditorialFontFamily(
                                if (lastChapter.title.containsBengaliScript()) "NOTO_SANS_BENGALI" else "PLUS_JAKARTA_SANS",
                                lastChapter.title.containsBengaliScript()
                            ),
                            color = ext.secondaryText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        LinearProgressIndicator(
                            progress = { if (progress > 0f) progress else 0.06f },
                            modifier = Modifier
                                .weight(1f)
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = ext.amber,
                            trackColor = ext.amberSoft,
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${(progress * 100).toInt()}%",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = ext.secondaryText,
                        )
                    }

                    Spacer(modifier = Modifier.height(11.dp))

                    Button(
                        onClick = onContinue,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        modifier = Modifier
                            .height(38.dp)
                            .testTag("continue_reading_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Continue Reading", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickActionsStrip(
    onWriteShortStory: () -> Unit,
    onCreateNewBook: () -> Unit,
    onContinueWriting: () -> Unit,
    onCreateJournalEntry: () -> Unit,
) {
    val ext = LocalFolioColors.current
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            PastelQuickActionButton(
                title = "Create a Novel",
                subtitle = "Chaptered book",
                icon = Icons.Rounded.Add,
                iconBg = ext.primarySoft,
                iconTint = MaterialTheme.colorScheme.primary,
                onClick = onCreateNewBook,
                testTag = "quick_create_book",
                modifier = Modifier.weight(1f),
            )
            PastelQuickActionButton(
                title = "Continue Writing",
                subtitle = "Resume latest",
                icon = Icons.Rounded.HistoryEdu,
                iconBg = ext.peachSoft,
                iconTint = ext.coral,
                onClick = onContinueWriting,
                testTag = "quick_continue_writing",
                modifier = Modifier.weight(1f),
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            PastelQuickActionButton(
                title = "Write a Story",
                subtitle = "Continuous page",
                icon = Icons.Rounded.Create,
                iconBg = ext.skySoft,
                iconTint = ext.skyAccent,
                onClick = onWriteShortStory,
                testTag = "quick_short_story",
                modifier = Modifier.weight(1f),
            )
            PastelQuickActionButton(
                title = "Journal Entry",
                subtitle = "Private diary",
                icon = Icons.Rounded.EditNote,
                iconBg = ext.mintSoft,
                iconTint = ext.mintAccent,
                onClick = onCreateJournalEntry,
                testTag = "quick_journal_entry",
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun PastelQuickActionButton(
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp,
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .testTag(testTag),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = iconBg,
                modifier = Modifier.size(40.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = LocalFolioColors.current.secondaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun CreativeJourneyStatsGrid(stats: WritingStats) {
    val ext = LocalFolioColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        PastelStatPill(
            value = stats.totalBooks.toString(),
            label = "Books",
            bg = ext.primarySoft,
            accent = MaterialTheme.colorScheme.primary,
            modifier = Modifier.weight(1f),
        )
        PastelStatPill(
            value = stats.totalChapters.toString(),
            label = "Chapters",
            bg = ext.skySoft,
            accent = ext.skyAccent,
            modifier = Modifier.weight(1f),
        )
        PastelStatPill(
            value = formatWordCountCompact(stats.totalWords),
            label = "Words",
            bg = ext.peachSoft,
            accent = ext.coral,
            modifier = Modifier.weight(1f),
        )
        PastelStatPill(
            value = stats.totalEntries.toString(),
            label = "Notes",
            bg = ext.mintSoft,
            accent = ext.mintAccent,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun PastelStatPill(
    value: String,
    label: String,
    bg: Color,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = bg,
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = accent,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f),
            )
        }
    }
}

@Composable
private fun RecentBookCarouselCard(
    bookWithStats: BookWithStats,
    onClick: () -> Unit,
) {
    val book = bookWithStats.book
    val titleFont = resolveEditorialFontFamily(
        fontKey = if (book.title.containsBengaliScript()) "NOTO_SERIF_BENGALI" else "LORA_SERIF",
        containsBengali = book.title.containsBengaliScript(),
    )

    Column(
        modifier = Modifier
            .width(132.dp)
            .clickable { onClick() },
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
        Spacer(modifier = Modifier.height(9.dp))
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
            text = "${bookWithStats.wordCount} words · ${formatRelativeDate(book.updatedAt)}",
            style = MaterialTheme.typography.labelSmall,
            color = LocalFolioColors.current.secondaryText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun HomeBookshelfTile(
    bookWithStats: BookWithStats,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val ext = LocalFolioColors.current
    val book = bookWithStats.book
    val titleFont = resolveEditorialFontFamily(
        fontKey = if (book.title.containsBengaliScript()) "NOTO_SERIF_BENGALI" else "LORA_SERIF",
        containsBengali = book.title.containsBengaliScript(),
    )

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 3.dp,
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable { onClick() },
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            BookCoverView(
                title = book.title,
                subtitle = book.subtitle,
                authorName = book.authorName,
                coverTemplate = book.coverTemplate,
                coverColorHex = book.coverColorHex,
                coverImageUri = book.coverImageUri,
                compact = true,
                badgeText = book.status.label,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = book.title,
                fontFamily = titleFont,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "${book.genre.label} · ${bookWithStats.chapterCount} ch",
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
}

@Composable
private fun EmptyBookshelfCard(onCreateFirstBook: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 4.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_empty_bookshelf),
                contentDescription = "Empty personal bookshelf illustration",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(186.dp)
                    .clip(RoundedCornerShape(16.dp)),
            )
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = "Your stories begin here.",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Create your first book and give your imagination a home.",
                style = MaterialTheme.typography.bodyMedium,
                color = LocalFolioColors.current.secondaryText,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(20.dp))
            Button(
                onClick = onCreateFirstBook,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .height(50.dp)
                    .testTag("empty_create_first_book_button"),
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Create Your First Book")
            }
        }
    }
}

@Composable
private fun HomeSectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onBackground,
    )
}

private fun formatWordCountCompact(words: Int): String {
    return when {
        words >= 10_000 -> "${words / 1000}k"
        words >= 1_000 -> String.format("%.1fk", words / 1000f)
        else -> words.toString()
    }
}
