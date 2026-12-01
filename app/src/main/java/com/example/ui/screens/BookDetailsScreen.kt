package com.example.ui.screens

import android.net.Uri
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.Unarchive
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.model.Book
import com.example.domain.model.BookStatus
import com.example.domain.model.BookWithStats
import com.example.domain.model.Chapter
import com.example.ui.components.BookCoverView
import com.example.ui.components.CoverDesignerSheet
import com.example.ui.components.formatRelativeDate
import com.example.ui.theme.LocalFolioColors
import com.example.ui.theme.containsBengaliScript
import com.example.ui.theme.parseHexColorOrNull
import com.example.ui.theme.resolveEditorialFontFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookDetailsScreen(
    bookWithStats: BookWithStats?,
    onNavigateBack: () -> Unit,
    onReadBook: (chapterId: String) -> Unit,
    onEditChapter: (chapterId: String) -> Unit,
    onAddChapter: (title: String) -> Unit,
    onRenameChapter: (Chapter, String) -> Unit,
    onReorderChapters: (List<String>) -> Unit,
    onDeleteChapter: (String) -> Unit,
    onEditBookDetails: () -> Unit,
    onUpdateBook: (Book) -> Unit,
    onPickCoverUri: (Uri, (String?) -> Unit) -> Unit,
    onToggleArchive: (Book) -> Unit,
    onDeleteBook: (String) -> Unit,
    onExportBook: (bookId: String, format: String) -> Unit,
) {
    if (bookWithStats == null) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Book") },
                    navigationIcon = {
                        IconButton(onClick = onNavigateBack) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                        }
                    },
                )
            }
        ) { pad ->
            Box(Modifier.fillMaxSize().padding(pad), contentAlignment = Alignment.Center) {
                Text("Book not found.")
            }
        }
        return
    }

    val ext = LocalFolioColors.current
    val book = bookWithStats.book
    val chapters = bookWithStats.chapters.sortedBy { it.chapterNumber }
    val coverAccent = parseHexColorOrNull(book.coverColorHex) ?: MaterialTheme.colorScheme.primary

    var showMoreMenu by remember { mutableStateOf(false) }
    var showAddChapterDialog by remember { mutableStateOf(false) }
    var renamingChapter by remember { mutableStateOf<Chapter?>(null) }
    var deletingChapter by remember { mutableStateOf<Chapter?>(null) }
    var showDeleteBookDialog by remember { mutableStateOf(false) }
    var showCoverDesigner by remember { mutableStateOf(false) }
    var showExportDialog by remember { mutableStateOf(false) }
    var isReorderMode by remember { mutableStateOf(false) }
    var expandDescription by remember { mutableStateOf(false) }

    val dateFormatter = remember { SimpleDateFormat("MMM d, yyyy", Locale.getDefault()) }

    val readChapterId = book.lastReadChapterId
        ?.takeIf { id -> chapters.any { it.id == id } }
        ?: chapters.firstOrNull()?.id
    val editChapterId = book.lastEditedChapterId
        ?.takeIf { id -> chapters.any { it.id == id } }
        ?: chapters.lastOrNull()?.id

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Atmospheric Cover Hero Header (inspired by reference middle screen)
            item {
                val titleFont = resolveEditorialFontFamily(
                    if (book.title.containsBengaliScript()) "NOTO_SERIF_BENGALI" else "PLAYFAIR_DISPLAY",
                    book.title.containsBengaliScript()
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    coverAccent.copy(alpha = 0.24f),
                                    coverAccent.copy(alpha = 0.08f),
                                    MaterialTheme.colorScheme.background,
                                )
                            )
                        )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        // Top Navigation Controls
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            IconButton(
                                onClick = onNavigateBack,
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.8f)),
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                            }

                            Text(
                                text = book.bookType.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = ext.secondaryText,
                                fontWeight = FontWeight.Medium,
                            )

                            Box {
                                IconButton(
                                    onClick = { showMoreMenu = true },
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.8f))
                                        .testTag("book_details_more_button"),
                                ) {
                                    Icon(Icons.Rounded.MoreVert, contentDescription = "More book options")
                                }
                                DropdownMenu(expanded = showMoreMenu, onDismissRequest = { showMoreMenu = false }) {
                                    DropdownMenuItem(
                                        text = { Text("Edit Book Details") },
                                        leadingIcon = { Icon(Icons.Rounded.Edit, contentDescription = null) },
                                        onClick = { showMoreMenu = false; onEditBookDetails() },
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Change Cover") },
                                        leadingIcon = { Icon(Icons.Rounded.Palette, contentDescription = null) },
                                        onClick = { showMoreMenu = false; showCoverDesigner = true },
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Export Book (PDF / HTML / TXT)") },
                                        leadingIcon = { Icon(Icons.Rounded.FileDownload, contentDescription = null) },
                                        onClick = { showMoreMenu = false; showExportDialog = true },
                                    )
                                    DropdownMenuItem(
                                        text = { Text(if (book.status == BookStatus.ARCHIVED) "Unarchive" else "Archive") },
                                        leadingIcon = {
                                            Icon(
                                                if (book.status == BookStatus.ARCHIVED) Icons.Rounded.Unarchive else Icons.Rounded.Archive,
                                                contentDescription = null,
                                            )
                                        },
                                        onClick = { showMoreMenu = false; onToggleArchive(book) },
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Delete Book", color = MaterialTheme.colorScheme.error) },
                                        leadingIcon = {
                                            Icon(
                                                Icons.Rounded.DeleteOutline,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.error,
                                            )
                                        },
                                        onClick = { showMoreMenu = false; showDeleteBookDialog = true },
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Focal Point Book Cover
                        BookCoverView(
                            title = book.title,
                            subtitle = book.subtitle,
                            authorName = book.authorName,
                            coverTemplate = book.coverTemplate,
                            coverColorHex = book.coverColorHex,
                            coverImageUri = book.coverImageUri,
                            modifier = Modifier
                                .width(156.dp)
                                .clickable { showCoverDesigner = true },
                        )

                        Spacer(modifier = Modifier.height(18.dp))

                        Text(
                            text = book.title,
                            fontFamily = titleFont,
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            textAlign = TextAlign.Center,
                        )

                        if (book.subtitle.isNotBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = book.subtitle,
                                fontFamily = titleFont,
                                style = MaterialTheme.typography.bodyMedium,
                                color = ext.secondaryText,
                                textAlign = TextAlign.Center,
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "By ${book.authorName.ifBlank { "Me" }} · ${book.genre.label}",
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.secondaryText,
                        )
                        Text(
                            text = "Created ${dateFormatter.format(Date(book.createdAt))} · Updated ${formatRelativeDate(book.updatedAt)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = ext.secondaryText.copy(alpha = 0.85f),
                        )

                        Spacer(modifier = Modifier.height(18.dp))

                        // Crisp 3-Metric Editorial Bar
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            shadowElevation = 3.dp,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 14.dp, horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceEvenly,
                            ) {
                                DetailsMetricColumn(
                                    value = bookWithStats.wordCount.toString(),
                                    label = "Words",
                                    accent = MaterialTheme.colorScheme.primary,
                                )
                                Box(
                                    modifier = Modifier
                                        .width(1.dp)
                                        .height(28.dp)
                                        .background(ext.border)
                                )
                                DetailsMetricColumn(
                                    value = chapters.size.toString(),
                                    label = if (chapters.size == 1) "Chapter" else "Chapters",
                                    accent = ext.coral,
                                )
                                Box(
                                    modifier = Modifier
                                        .width(1.dp)
                                        .height(28.dp)
                                        .background(ext.border)
                                )
                                DetailsMetricColumn(
                                    value = book.status.label,
                                    label = "Status",
                                    accent = ext.mintAccent,
                                )
                            }
                        }
                    }
                }
            }

            // Primary Actions Bar
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Button(
                        onClick = { editChapterId?.let(onEditChapter) ?: run { showAddChapterDialog = true } },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                        modifier = Modifier
                            .weight(1.25f)
                            .height(50.dp)
                            .testTag("book_continue_writing_button"),
                    ) {
                        Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Continue Writing")
                    }

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = ext.peachSoft,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(enabled = readChapterId != null) { readChapterId?.let(onReadBook) }
                            .testTag("book_read_button"),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            Icon(
                                Icons.AutoMirrored.Rounded.MenuBook,
                                contentDescription = null,
                                tint = ext.coral,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Read Book",
                                style = MaterialTheme.typography.labelLarge,
                                color = ext.coral,
                            )
                        }
                    }
                }
            }

            // Synopsis / Description
            if (book.description.isNotBlank()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                    ) {
                        Text(
                            text = "Synopsis",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = book.description,
                            style = MaterialTheme.typography.bodyMedium,
                            fontFamily = resolveEditorialFontFamily(
                                if (book.description.containsBengaliScript()) "NOTO_SANS_BENGALI" else "PLUS_JAKARTA_SANS",
                                book.description.containsBengaliScript()
                            ),
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.84f),
                            maxLines = if (expandDescription) Int.MAX_VALUE else 4,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (book.description.length > 150) {
                            TextButton(
                                onClick = { expandDescription = !expandDescription },
                                contentPadding = PaddingValues(0.dp),
                            ) {
                                Text(if (expandDescription) "Show Less" else "Show More")
                            }
                        }
                    }
                }
            }

            // Table of Contents Header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Chapters",
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (chapters.size > 1) {
                            TextButton(
                                onClick = { isReorderMode = !isReorderMode },
                                modifier = Modifier.testTag("toggle_reorder_chapters"),
                            ) {
                                Icon(Icons.Rounded.SwapVert, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (isReorderMode) "Done" else "Reorder")
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = ext.primarySoft,
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .clickable { showAddChapterDialog = true }
                                .testTag("add_chapter_button"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    Icons.Rounded.Add,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Add Chapter",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    }
                }
            }

            // Empty Chapters State or Connected Chapters List
            if (chapters.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = "Every great story begins with one chapter.",
                                style = MaterialTheme.typography.titleSmall,
                                textAlign = TextAlign.Center,
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = { showAddChapterDialog = true },
                                shape = RoundedCornerShape(12.dp),
                            ) {
                                Text("Write First Chapter")
                            }
                        }
                    }
                }
            } else {
                itemsIndexed(chapters, key = { _, ch -> ch.id }) { index, chapter ->
                    Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                        ChapterTimelineRow(
                            chapter = chapter,
                            isReorderMode = isReorderMode,
                            canMoveUp = index > 0,
                            canMoveDown = index < chapters.lastIndex,
                            onOpenEdit = { onEditChapter(chapter.id) },
                            onOpenRead = { onReadBook(chapter.id) },
                            onRename = { renamingChapter = chapter },
                            onDelete = { deletingChapter = chapter },
                            onMoveUp = {
                                if (index > 0) {
                                    val ids = chapters.map { it.id }.toMutableList()
                                    val temp = ids[index - 1]
                                    ids[index - 1] = ids[index]
                                    ids[index] = temp
                                    onReorderChapters(ids)
                                }
                            },
                            onMoveDown = {
                                if (index < chapters.lastIndex) {
                                    val ids = chapters.map { it.id }.toMutableList()
                                    val temp = ids[index + 1]
                                    ids[index + 1] = ids[index]
                                    ids[index] = temp
                                    onReorderChapters(ids)
                                }
                            },
                        )
                    }
                }
            }
        }
    }

    // Add Chapter Dialog
    if (showAddChapterDialog) {
        var chapterTitle by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddChapterDialog = false },
            title = { Text("New Chapter") },
            text = {
                OutlinedTextField(
                    value = chapterTitle,
                    onValueChange = { chapterTitle = it },
                    label = { Text("Chapter Title") },
                    placeholder = { Text("Chapter ${chapters.size + 1}") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("new_chapter_title_input"),
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAddChapter(chapterTitle.ifBlank { "Chapter ${chapters.size + 1}" })
                        showAddChapterDialog = false
                    },
                    modifier = Modifier.testTag("confirm_add_chapter_button"),
                ) { Text("Create") }
            },
            dismissButton = {
                TextButton(onClick = { showAddChapterDialog = false }) { Text("Cancel") }
            },
        )
    }

    // Rename Chapter Dialog
    renamingChapter?.let { ch ->
        var newTitle by remember(ch.id) { mutableStateOf(ch.title) }
        AlertDialog(
            onDismissRequest = { renamingChapter = null },
            title = { Text("Rename Chapter") },
            text = {
                OutlinedTextField(
                    value = newTitle,
                    onValueChange = { newTitle = it },
                    label = { Text("Chapter Title") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                Button(onClick = {
                    onRenameChapter(ch, newTitle)
                    renamingChapter = null
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { renamingChapter = null }) { Text("Cancel") }
            },
        )
    }

    // Confirm Delete Chapter
    deletingChapter?.let { ch ->
        AlertDialog(
            onDismissRequest = { deletingChapter = null },
            title = { Text("Delete Chapter?") },
            text = { Text("\"${ch.title}\" and all its content will be permanently removed.") },
            confirmButton = {
                Button(onClick = {
                    onDeleteChapter(ch.id)
                    deletingChapter = null
                }) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { deletingChapter = null }) { Text("Cancel") }
            },
        )
    }

    // Confirm Delete Book
    if (showDeleteBookDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteBookDialog = false },
            title = { Text("Delete Book?") },
            text = { Text("Delete \"${book.title}\" along with all ${chapters.size} chapters? This cannot be undone.") },
            confirmButton = {
                Button(onClick = {
                    showDeleteBookDialog = false
                    onDeleteBook(book.id)
                    onNavigateBack()
                }) { Text("Delete Permanently") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteBookDialog = false }) { Text("Cancel") }
            },
        )
    }

    // Export Book Options Dialog
    if (showExportDialog) {
        AlertDialog(
            onDismissRequest = { showExportDialog = false },
            title = { Text("Export \"${book.title}\"") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Export your manuscript cleanly for private offline reading or archival.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.secondaryText,
                    )
                    OutlinedButton(
                        onClick = { showExportDialog = false; onExportBook(book.id, "PDF") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text("Export as PDF Document") }
                    OutlinedButton(
                        onClick = { showExportDialog = false; onExportBook(book.id, "HTML") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text("Export as Formatted HTML") }
                    OutlinedButton(
                        onClick = { showExportDialog = false; onExportBook(book.id, "TXT") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text("Export as Plain Text (TXT)") }
                    Text(
                        text = "EPUB packaging is prepared in the export architecture for a future release.",
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.secondaryText,
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showExportDialog = false }) { Text("Close") }
            },
        )
    }

    // Cover Designer Sheet
    if (showCoverDesigner) {
        CoverDesignerSheet(
            title = book.title,
            subtitle = book.subtitle,
            authorName = book.authorName,
            initialTemplate = book.coverTemplate,
            initialColorHex = book.coverColorHex,
            initialImageUri = book.coverImageUri,
            onPickImageUri = onPickCoverUri,
            onDismiss = { showCoverDesigner = false },
            onApply = { template, colorHex, imageUri ->
                onUpdateBook(
                    book.copy(
                        coverTemplate = template,
                        coverColorHex = colorHex,
                        coverImageUri = imageUri,
                    )
                )
                showCoverDesigner = false
            },
        )
    }
}

@Composable
private fun DetailsMetricColumn(
    value: String,
    label: String,
    accent: Color,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = accent,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = LocalFolioColors.current.secondaryText,
        )
    }
}

@Composable
private fun ChapterTimelineRow(
    chapter: Chapter,
    isReorderMode: Boolean,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onOpenEdit: () -> Unit,
    onOpenRead: () -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
) {
    val ext = LocalFolioColors.current
    var showMenu by remember { mutableStateOf(false) }
    val titleFont = resolveEditorialFontFamily(
        if (chapter.title.containsBengaliScript()) "NOTO_SERIF_BENGALI" else "LORA_SERIF",
        chapter.title.containsBengaliScript()
    )

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable { onOpenEdit() }
            .testTag("chapter_item_${chapter.chapterNumber}"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (chapter.isRead) ext.mintSoft else ext.primarySoft,
                modifier = Modifier.size(40.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = chapter.chapterNumber.toString().padStart(2, '0'),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (chapter.isRead) ext.mintAccent else MaterialTheme.colorScheme.primary,
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = chapter.title,
                        fontFamily = titleFont,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    if (chapter.isRead) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Read",
                            tint = ext.mintAccent,
                            modifier = Modifier.size(15.dp),
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${chapter.wordCount} words · ${formatRelativeDate(chapter.updatedAt)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = ext.secondaryText,
                )
            }

            if (isReorderMode) {
                IconButton(onClick = onMoveUp, enabled = canMoveUp) {
                    Icon(Icons.Rounded.ArrowUpward, contentDescription = "Move chapter up")
                }
                IconButton(onClick = onMoveDown, enabled = canMoveDown) {
                    Icon(Icons.Rounded.ArrowDownward, contentDescription = "Move chapter down")
                }
            } else {
                IconButton(onClick = onOpenRead) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                        contentDescription = "Read chapter",
                        tint = ext.coral,
                    )
                }
                Box {
                    IconButton(onClick = { showMenu = true }) {
                        Icon(
                            Icons.Rounded.MoreVert,
                            contentDescription = "Chapter actions",
                            tint = ext.secondaryText,
                        )
                    }
                    DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                        DropdownMenuItem(
                            text = { Text("Edit in Studio") },
                            onClick = { showMenu = false; onOpenEdit() },
                        )
                        DropdownMenuItem(
                            text = { Text("Read Chapter") },
                            onClick = { showMenu = false; onOpenRead() },
                        )
                        DropdownMenuItem(
                            text = { Text("Rename") },
                            onClick = { showMenu = false; onRename() },
                        )
                        DropdownMenuItem(
                            text = { Text("Delete", color = MaterialTheme.colorScheme.error) },
                            onClick = { showMenu = false; onDelete() },
                        )
                    }
                }
            }
        }
    }
}
