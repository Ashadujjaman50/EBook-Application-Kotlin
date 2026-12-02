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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Create
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.material.icons.rounded.LibraryAdd
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ashadujjaman.akhor.domain.model.BookStatus
import com.ashadujjaman.akhor.domain.model.BookWithStats
import com.ashadujjaman.akhor.domain.model.WritingEntry
import com.ashadujjaman.akhor.domain.model.WritingEntryType
import com.ashadujjaman.akhor.ui.components.AkhorDialog
import com.ashadujjaman.akhor.ui.components.BookCoverView
import com.ashadujjaman.akhor.ui.components.WritingEntryCard
import com.ashadujjaman.akhor.ui.components.formatRelativeDate
import com.ashadujjaman.akhor.ui.theme.AkhorTheme
import com.ashadujjaman.akhor.ui.theme.containsBengaliScript
import com.ashadujjaman.akhor.ui.theme.resolveEditorialFontFamily

@Composable
fun StudioHubScreen(
    booksWithStats: List<BookWithStats>,
    writingEntries: List<WritingEntry>,
    onContinueLastDraft: () -> Unit,
    onCreateChapterBook: () -> Unit,
    onCreateContinuousStory: () -> Unit,
    onCreateJournalBook: () -> Unit,
    onOpenBookChapterEditor: (bookId: String, chapterId: String) -> Unit,
    onOpenBookDetails: (bookId: String) -> Unit,
    onCreateWritingEntry: (WritingEntryType) -> Unit,
    onOpenWritingEntry: (entryId: String) -> Unit,
    onReorderWritingEntries: (List<String>) -> Unit,
    onDeleteWritingEntry: (String) -> Unit,
    onCombineEntriesIntoBook: (entryIds: List<String>, title: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AkhorTheme.colors
    val activeBooks = booksWithStats
        .filter { it.book.status != BookStatus.ARCHIVED }
        .sortedByDescending { it.book.updatedAt }
    val latestBook = activeBooks.firstOrNull()

    var isSelectingForCombine by remember { mutableStateOf(false) }
    var selectedEntryIds by remember { mutableStateOf(setOf<String>()) }
    var showCombineDialog by remember { mutableStateOf(false) }
    var deletingEntry by remember { mutableStateOf<WritingEntry?>(null) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 740.dp),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            item {
                Column {
                    Text(
                        text = "Writing Studio",
                        style = MaterialTheme.typography.headlineLarge,
                        color = colors.textPrimary,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Your quiet creative desk for novels, stories, and private drafts.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary,
                    )
                }
            }

            // Sage Resume Manuscript Hero Card
            if (latestBook != null) {
                item {
                    val lastChapter = latestBook.chapters.find { it.id == latestBook.book.lastEditedChapterId }
                        ?: latestBook.chapters.lastOrNull()
                    val heroText = Color(0xFFF5F5EF)

                    Surface(
                        shape = RoundedCornerShape(22.dp),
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
                                        end = Offset(800f, 400f),
                                    )
                                )
                                .padding(18.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                BookCoverView(
                                    title = latestBook.book.title,
                                    authorName = latestBook.book.authorName,
                                    coverTemplate = latestBook.book.coverTemplate,
                                    coverColorHex = latestBook.book.coverColorHex,
                                    coverImageUri = latestBook.book.coverImageUri,
                                    compact = true,
                                    modifier = Modifier.width(74.dp),
                                )
                                Spacer(modifier = Modifier.width(16.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "RESUME MANUSCRIPT",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFDCE5D8),
                                        letterSpacing = 1.2.sp,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = latestBook.book.title,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontFamily = resolveEditorialFontFamily(
                                            if (latestBook.book.title.containsBengaliScript()) "NOTO_SERIF_BENGALI" else "LORA_SERIF",
                                            latestBook.book.title.containsBengaliScript(),
                                        ),
                                        color = heroText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    if (lastChapter != null) {
                                        Text(
                                            text = "${lastChapter.title} · ${lastChapter.wordCount} words",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = heroText.copy(alpha = 0.85f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Button(
                                        onClick = onContinueLastDraft,
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color(0xFFF5F5EF),
                                            contentColor = Color(0xFF252B26),
                                        ),
                                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                                        modifier = Modifier
                                            .height(38.dp)
                                            .testTag("studio_resume_draft_button"),
                                    ) {
                                        Icon(Icons.Rounded.HistoryEdu, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Open Editor", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Writing Modes
            item {
                Text(
                    text = "Start Something New",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textPrimary,
                )
                Spacer(modifier = Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    StudioModeCard(
                        title = "Chapter-Based Book",
                        subtitle = "Mode A · Novels, poetry, or story collections organized in chapters",
                        icon = Icons.Rounded.AutoStories,
                        onClick = onCreateChapterBook,
                        testTag = "studio_mode_chapter_book",
                    )
                    StudioModeCard(
                        title = "Continuous Short Story",
                        subtitle = "Mode B · Uninterrupted single-canvas writing without chapter breaks",
                        icon = Icons.Rounded.Create,
                        onClick = onCreateContinuousStory,
                        testTag = "studio_mode_continuous_story",
                    )
                    StudioModeCard(
                        title = "Personal Journal or Diary",
                        subtitle = "Mode B · Private reflections, daily thoughts, and inline memories",
                        icon = Icons.Rounded.EditNote,
                        onClick = onCreateJournalBook,
                        testTag = "studio_mode_journal",
                    )
                }
            }

            // Active Manuscripts quick-open
            if (activeBooks.isNotEmpty()) {
                item {
                    Text(
                        text = "Your Manuscripts",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.textPrimary,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        activeBooks.take(4).forEach { item ->
                            val targetChapter = item.chapters.find { it.id == item.book.lastEditedChapterId }
                                ?: item.chapters.lastOrNull()
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = colors.surface,
                                border = BorderStroke(1.dp, colors.border),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable {
                                        if (targetChapter != null) {
                                            onOpenBookChapterEditor(item.book.id, targetChapter.id)
                                        } else {
                                            onOpenBookDetails(item.book.id)
                                        }
                                    },
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    BookCoverView(
                                        title = item.book.title,
                                        authorName = item.book.authorName,
                                        coverTemplate = item.book.coverTemplate,
                                        coverColorHex = item.book.coverColorHex,
                                        coverImageUri = item.book.coverImageUri,
                                        compact = true,
                                        modifier = Modifier.width(44.dp),
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.book.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontFamily = resolveEditorialFontFamily(
                                                if (item.book.title.containsBengaliScript()) "NOTO_SERIF_BENGALI" else "LORA_SERIF",
                                                item.book.title.containsBengaliScript(),
                                            ),
                                            color = colors.textPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = "${item.book.bookType.label} · ${item.wordCount} words · ${formatRelativeDate(item.book.updatedAt)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.textSecondary,
                                        )
                                    }
                                    TextButton(onClick = { onOpenBookDetails(item.book.id) }) {
                                        Text("Chapters", color = colors.primary)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Mode C: Paragraph & Standalone Writing Entries
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Paragraph & Scene Notes",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.textPrimary,
                        )
                        Text(
                            text = "Mode C · Save loose passages, reorder, or combine into a book",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary,
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = colors.softSurface,
                        border = BorderStroke(1.dp, colors.border),
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onCreateWritingEntry(WritingEntryType.PARAGRAPH) }
                            .testTag("studio_new_entry_button"),
                    ) {
                        Box(modifier = Modifier.padding(10.dp)) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "New writing entry",
                                tint = colors.primary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }

                if (writingEntries.size >= 2) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                isSelectingForCombine = !isSelectingForCombine
                                if (!isSelectingForCombine) selectedEntryIds = emptySet()
                            },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, colors.border),
                        ) {
                            Icon(Icons.Rounded.LibraryAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isSelectingForCombine) "Cancel Combine" else "Combine into Story")
                        }
                        if (isSelectingForCombine && selectedEntryIds.isNotEmpty()) {
                            Button(
                                onClick = { showCombineDialog = true },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = colors.primary,
                                    contentColor = colors.primaryForeground,
                                ),
                            ) {
                                Text("Combine (${selectedEntryIds.size})")
                            }
                        }
                    }
                }
            }

            if (writingEntries.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = colors.surface,
                        border = BorderStroke(1.dp, colors.border),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = "Capture stray paragraphs, scene sparks, or poem lines here without creating a full book.",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary,
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            OutlinedButton(
                                onClick = { onCreateWritingEntry(WritingEntryType.PARAGRAPH) },
                                shape = RoundedCornerShape(12.dp),
                            ) {
                                Text("New Writing Entry")
                            }
                        }
                    }
                }
            } else {
                itemsIndexed(writingEntries, key = { _, e -> e.id }) { index, entry ->
                    val isSelected = entry.id in selectedEntryIds
                    WritingEntryCard(
                        entry = entry,
                        isSelecting = isSelectingForCombine,
                        isSelected = isSelected,
                        canMoveUp = index > 0,
                        canMoveDown = index < writingEntries.lastIndex,
                        onClick = {
                            if (isSelectingForCombine) {
                                selectedEntryIds = if (isSelected) {
                                    selectedEntryIds - entry.id
                                } else {
                                    selectedEntryIds + entry.id
                                }
                            } else {
                                onOpenWritingEntry(entry.id)
                            }
                        },
                        onMoveUp = {
                            if (index > 0) {
                                val ids = writingEntries.map { it.id }.toMutableList()
                                val tmp = ids[index - 1]
                                ids[index - 1] = ids[index]
                                ids[index] = tmp
                                onReorderWritingEntries(ids)
                            }
                        },
                        onMoveDown = {
                            if (index < writingEntries.lastIndex) {
                                val ids = writingEntries.map { it.id }.toMutableList()
                                val tmp = ids[index + 1]
                                ids[index + 1] = ids[index]
                                ids[index] = tmp
                                onReorderWritingEntries(ids)
                            }
                        },
                        onDelete = { deletingEntry = entry },
                    )
                }
            }
        }
    }

    if (showCombineDialog) {
        var newTitle by remember { mutableStateOf("") }
        AkhorDialog(
            title = "Combine into a Story",
            onDismissRequest = { showCombineDialog = false },
            confirmText = "Create Book",
            onConfirm = {
                val orderedSelected = writingEntries.map { it.id }.filter { it in selectedEntryIds }
                onCombineEntriesIntoBook(orderedSelected, newTitle)
                showCombineDialog = false
                isSelectingForCombine = false
                selectedEntryIds = emptySet()
            },
        ) {
            OutlinedTextField(
                value = newTitle,
                onValueChange = { newTitle = it },
                label = { Text("New Book / Story Title") },
                placeholder = { Text("Compiled Anthology") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }

    deletingEntry?.let { entry ->
        AkhorDialog(
            title = "Delete Writing Entry?",
            onDismissRequest = { deletingEntry = null },
            confirmText = "Delete",
            isDestructive = true,
            onConfirm = {
                onDeleteWritingEntry(entry.id)
                deletingEntry = null
            },
        ) {
            Text("Permanently remove \"${entry.title}\"?", color = colors.textSecondary)
        }
    }
}

@Composable
private fun StudioModeCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    testTag: String,
) {
    val colors = AkhorTheme.colors
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.border),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .testTag(testTag),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = colors.softSurface,
                modifier = Modifier.size(44.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = colors.primary,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textPrimary,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                )
            }
        }
    }
}
