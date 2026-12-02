package com.ashadujjaman.akhor.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Create
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ashadujjaman.akhor.R
import com.ashadujjaman.akhor.domain.model.AuthUser
import com.ashadujjaman.akhor.domain.model.BookStatus
import com.ashadujjaman.akhor.domain.model.BookWithStats
import com.ashadujjaman.akhor.domain.model.WritingEntry
import com.ashadujjaman.akhor.domain.model.WritingStats
import com.ashadujjaman.akhor.ui.components.AppHeader
import com.ashadujjaman.akhor.ui.components.BookCardGrid
import com.ashadujjaman.akhor.ui.components.BookCoverView
import com.ashadujjaman.akhor.ui.components.ContinueReadingCard
import com.ashadujjaman.akhor.ui.components.EmptyState
import com.ashadujjaman.akhor.ui.components.formatRelativeDate
import com.ashadujjaman.akhor.ui.theme.AkhorTheme
import com.ashadujjaman.akhor.ui.theme.containsBengaliScript
import com.ashadujjaman.akhor.ui.theme.resolveEditorialFontFamily
import com.ashadujjaman.akhor.ui.theme.resolveUiFontFamily
import java.util.Locale

@Composable
fun HomeScreen(
    authorName: String,
    isDarkTheme: Boolean,
    authUser: AuthUser = AuthUser(),
    booksWithStats: List<BookWithStats>,
    writingEntries: List<WritingEntry> = emptyList(),
    continueReading: BookWithStats?,
    writingStats: WritingStats,
    bookmarksCount: Int,
    onToggleTheme: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenSettings: () -> Unit = {},
    onOpenBookmarks: () -> Unit,
    onOpenBookDetails: (String) -> Unit,
    onOpenWritingEntry: (String) -> Unit = {},
    onContinueReading: (bookId: String, chapterId: String?) -> Unit,
    onCreateNewBook: () -> Unit,
    onWriteShortStory: () -> Unit,
    onContinueWriting: () -> Unit,
    onCreateJournalEntry: () -> Unit,
    onViewAllLibrary: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AkhorTheme.colors
    val activeBooks = remember(booksWithStats) {
        booksWithStats.filter { it.book.status != BookStatus.ARCHIVED && !it.book.isLocked }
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
            .background(colors.background),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 12.dp,
                bottom = 104.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(22.dp),
        ) {
            // Top Brand Header
            item {
                AppHeader(
                    isDarkTheme = isDarkTheme,
                    onOpenSearch = onOpenSearch,
                    onToggleTheme = onToggleTheme,
                    authUser = authUser,
                    modifier = Modifier.statusBarsPadding(),
                )
            }

            // Calm Sage Green Welcome Hero Card
            item {
                SageWelcomeHeroCard(
                    authorName = authorName,
                    onCreateNewBook = onCreateNewBook,
                )
            }

            // Continue Reading Card
            if (continueReading != null) {
                item {
                    ContinueReadingCard(
                        bookWithStats = continueReading,
                        onContinue = {
                            val chId = continueReading.book.lastReadChapterId
                                ?: continueReading.chapters.firstOrNull()?.id
                            onContinueReading(continueReading.book.id, chId)
                        },
                        onOpenDetails = { onOpenBookDetails(continueReading.book.id) },
                    )
                }
            }

            if (activeBooks.isEmpty()) {
                item {
                    EmptyState(
                        title = "তোমার প্রথম গল্পের অপেক্ষায়",
                        message = stringResource(R.string.empty_bookshelf_message),
                        illustrationResId = R.drawable.img_empty_bookshelf,
                        actionLabel = stringResource(R.string.empty_bookshelf_cta),
                        onAction = onCreateNewBook,
                        actionTestTag = "empty_create_first_book_button",
                    )
                }
            } else {
                // Quick Actions
                item {
                    Column {
                        HomeSectionHeader(title = "Quick Actions")
                        Spacer(modifier = Modifier.height(10.dp))
                        QuickActionsStrip(
                            onWriteShortStory = onWriteShortStory,
                            onCreateNewBook = onCreateNewBook,
                            onContinueWriting = onContinueWriting,
                            onCreateJournalEntry = onCreateJournalEntry,
                        )
                    }
                }

                // Writing Statistics (Total Books, Total Chapters, Total Words + Bookmarks Pill)
                item {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            HomeSectionHeader(title = "Writing Statistics")
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = colors.softSurface,
                                border = BorderStroke(1.dp, colors.border),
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
                                        tint = colors.primary,
                                        modifier = Modifier.size(15.dp),
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = "$bookmarksCount Bookmarks",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = colors.textPrimary,
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        WritingStatsRow(stats = writingStats)
                    }
                }

                // Recent Writing (Clean Document-Style Cards)
                if (recentlyUpdated.isNotEmpty() || writingEntries.isNotEmpty()) {
                    item {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                HomeSectionHeader(title = "Recent Writing")
                                TextButton(onClick = onViewAllLibrary) {
                                    Text("View All", color = colors.primary)
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            val recentDocuments = remember(recentlyUpdated, writingEntries) {
                                (
                                    recentlyUpdated.map { item ->
                                        HomeRecentDocItem(
                                            key = "book_${item.book.id}",
                                            title = item.book.title,
                                            contentType = item.book.bookType.label,
                                            wordCount = item.wordCount,
                                            updatedAtMs = item.book.updatedAt,
                                            onClick = { onOpenBookDetails(item.book.id) },
                                        )
                                    } + writingEntries.map { entry ->
                                        HomeRecentDocItem(
                                            key = "entry_${entry.id}",
                                            title = entry.title,
                                            contentType = entry.entryType.label,
                                            wordCount = entry.wordCount,
                                            updatedAtMs = entry.updatedAt,
                                            onClick = { onOpenWritingEntry(entry.id) },
                                        )
                                    }
                                    )
                                    .sortedByDescending { it.updatedAtMs }
                                    .take(3)
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                recentDocuments.forEach { doc ->
                                    RecentDocumentCard(
                                        title = doc.title,
                                        contentType = doc.contentType,
                                        wordCount = doc.wordCount,
                                        updatedAtMs = doc.updatedAtMs,
                                        onClick = doc.onClick,
                                        modifier = Modifier.testTag("home_recent_writing_card"),
                                    )
                                }
                            }
                        }
                    }
                }

                // Recently Updated Cover Carousel
                if (recentlyUpdated.isNotEmpty()) {
                    item {
                        Column {
                            HomeSectionHeader(title = "Recently Updated")
                            Spacer(modifier = Modifier.height(10.dp))
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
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

                // My Bookshelf (Two-Column Mobile Grid)
                item {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            HomeSectionHeader(title = "My Bookshelf")
                            Text(
                                text = "${activeBooks.size} ${if (activeBooks.size == 1) "book" else "books"}",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.textSecondary,
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            bookshelfRows.forEach { rowBooks ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                                ) {
                                    rowBooks.forEach { item ->
                                        BookCardGrid(
                                            bookWithStats = item,
                                            badgeText = item.book.status.label,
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
private fun SageWelcomeHeroCard(
    authorName: String,
    onCreateNewBook: () -> Unit,
) {
    val colors = AkhorTheme.colors
    val greetingName = authorName.trim().takeIf { it.isNotBlank() && !it.equals("Me", ignoreCase = true) }
    val heroText = Color(0xFFF5F5EF)

    Surface(
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, colors.border.copy(alpha = 0.4f)),
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(colors.heroStart, colors.heroEnd),
                        start = Offset(0f, 0f),
                        end = Offset(860f, 440f),
                    )
                )
        ) {
            // Subtle botanical & literary line art
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    color = Color(0xFFDCE5D8).copy(alpha = 0.10f),
                    radius = size.width * 0.34f,
                    center = Offset(size.width * 0.92f, size.height * 0.18f),
                )
                drawCircle(
                    color = Color(0xFFDCE5D8).copy(alpha = 0.07f),
                    radius = size.width * 0.22f,
                    center = Offset(size.width * 0.12f, size.height * 0.88f),
                )
                val cx = size.width * 0.80f
                val cy = size.height * 0.78f
                val leftWing = Path().apply {
                    moveTo(cx, cy)
                    quadraticTo(cx - 32f, cy - 18f, cx - 64f, cy - 6f)
                }
                val rightWing = Path().apply {
                    moveTo(cx, cy)
                    quadraticTo(cx + 32f, cy - 18f, cx + 64f, cy - 6f)
                }
                drawPath(leftWing, color = Color(0xFFF5F5EF).copy(alpha = 0.18f), style = Stroke(width = 2.5f))
                drawPath(rightWing, color = Color(0xFFF5F5EF).copy(alpha = 0.18f), style = Stroke(width = 2.5f))
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp, vertical = 22.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color.White.copy(alpha = 0.14f),
                ) {
                    Text(
                        text = if (greetingName != null) "স্বাগতম, $greetingName" else "Your Stories. Your Private World.",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = resolveUiFontFamily(greetingName != null),
                        color = heroText.copy(alpha = 0.92f),
                        letterSpacing = 0.5.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = stringResource(R.string.home_headline),
                    style = MaterialTheme.typography.headlineMedium,
                    fontFamily = resolveUiFontFamily(containsBengali = true),
                    fontWeight = FontWeight.SemiBold,
                    color = heroText,
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = stringResource(R.string.home_supporting),
                    style = MaterialTheme.typography.bodyMedium,
                    fontFamily = resolveUiFontFamily(containsBengali = true),
                    color = heroText.copy(alpha = 0.88f),
                )

                Spacer(modifier = Modifier.height(18.dp))

                Button(
                    onClick = onCreateNewBook,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFF5F5EF),
                        contentColor = Color(0xFF252B26),
                    ),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                    modifier = Modifier
                        .height(44.dp)
                        .testTag("home_hero_write_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Create,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.home_primary_cta),
                        fontFamily = resolveUiFontFamily(containsBengali = true),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                    )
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
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            SageQuickActionButton(
                title = "Create a Novel",
                subtitle = "Chaptered book",
                icon = Icons.Rounded.Add,
                onClick = onCreateNewBook,
                testTag = "quick_create_book",
                modifier = Modifier.weight(1f),
            )
            SageQuickActionButton(
                title = "Continue Writing",
                subtitle = "Resume latest",
                icon = Icons.Rounded.HistoryEdu,
                onClick = onContinueWriting,
                testTag = "quick_continue_writing",
                modifier = Modifier.weight(1f),
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            SageQuickActionButton(
                title = "Write a Story",
                subtitle = "Single canvas",
                icon = Icons.Rounded.Create,
                onClick = onWriteShortStory,
                testTag = "quick_short_story",
                modifier = Modifier.weight(1f),
            )
            SageQuickActionButton(
                title = "Journal Entry",
                subtitle = "Private diary",
                icon = Icons.Rounded.EditNote,
                onClick = onCreateJournalEntry,
                testTag = "quick_journal_entry",
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun SageQuickActionButton(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    val colors = AkhorTheme.colors
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.border),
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
                color = colors.softSurface,
                modifier = Modifier.size(40.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = colors.primary,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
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
private fun WritingStatsRow(stats: WritingStats) {
    val colors = AkhorTheme.colors
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.border),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            StatColumn(value = stats.totalBooks.toString(), label = "Total Books")
            Box(modifier = Modifier.width(1.dp).height(28.dp).background(colors.border))
            StatColumn(value = stats.totalChapters.toString(), label = "Total Chapters")
            Box(modifier = Modifier.width(1.dp).height(28.dp).background(colors.border))
            StatColumn(value = formatWordCountCompact(stats.totalWords), label = "Total Words")
        }
    }
}

@Composable
private fun StatColumn(value: String, label: String) {
    val colors = AkhorTheme.colors
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = colors.primary,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = colors.textSecondary,
        )
    }
}

@Composable
private fun RecentDocumentCard(
    title: String,
    contentType: String,
    wordCount: Int,
    updatedAtMs: Long,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AkhorTheme.colors
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.border),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() },
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = RoundedCornerShape(11.dp),
                color = colors.softSurface,
                modifier = Modifier.size(40.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Description,
                        contentDescription = null,
                        tint = colors.primary,
                        modifier = Modifier.size(19.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontFamily = resolveEditorialFontFamily(
                        if (title.containsBengaliScript()) "NOTO_SERIF_BENGALI" else "LORA_SERIF",
                        title.containsBengaliScript(),
                    ),
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "$contentType · $wordCount words · ${formatRelativeDate(updatedAtMs)}",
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
private fun RecentBookCarouselCard(
    bookWithStats: BookWithStats,
    onClick: () -> Unit,
) {
    val colors = AkhorTheme.colors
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
            color = colors.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = "${bookWithStats.wordCount} words · ${formatRelativeDate(book.updatedAt)}",
            style = MaterialTheme.typography.labelSmall,
            color = colors.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun HomeSectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        color = AkhorTheme.colors.textPrimary,
    )
}

private data class HomeRecentDocItem(
    val key: String,
    val title: String,
    val contentType: String,
    val wordCount: Int,
    val updatedAtMs: Long,
    val onClick: () -> Unit,
)

private fun formatWordCountCompact(words: Int): String {
    return when {
        words >= 10_000 -> "${words / 1000}k"
        words >= 1_000 -> String.format(Locale.US, "%.1fk", words / 1000f)
        else -> words.toString()
    }
}
