package com.ashadujjaman.akhor.ui.screens

import android.graphics.Bitmap
import android.net.Uri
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.Unarchive
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ashadujjaman.akhor.data.local.LocalMediaManager
import com.ashadujjaman.akhor.domain.model.Book
import com.ashadujjaman.akhor.domain.model.BookStatus
import com.ashadujjaman.akhor.domain.model.BookWithStats
import com.ashadujjaman.akhor.domain.model.Chapter
import com.ashadujjaman.akhor.domain.model.ImageAsset
import com.ashadujjaman.akhor.ui.components.AkhorDialog
import com.ashadujjaman.akhor.ui.components.BookCloudSyncBadge
import com.ashadujjaman.akhor.ui.components.BookCloudSyncState
import com.ashadujjaman.akhor.ui.components.BookCoverView
import com.ashadujjaman.akhor.ui.components.ChapterListItem
import com.ashadujjaman.akhor.ui.components.CoverDesignerSheet
import com.ashadujjaman.akhor.ui.components.LockPinSetupOrDisableDialog
import com.ashadujjaman.akhor.ui.components.PrimaryButton
import com.ashadujjaman.akhor.ui.components.SecondaryButton
import com.ashadujjaman.akhor.ui.components.VerifyPinUnlockDialog
import com.ashadujjaman.akhor.ui.components.formatRelativeDate
import com.ashadujjaman.akhor.ui.components.resolveBookCloudSyncState
import com.ashadujjaman.akhor.ui.theme.AkhorTheme
import com.ashadujjaman.akhor.ui.theme.containsBengaliScript
import com.ashadujjaman.akhor.ui.theme.resolveEditorialFontFamily
import com.ashadujjaman.akhor.ui.theme.resolveUiFontFamily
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
    isSignedIn: Boolean = false,
    signedInUid: String? = null,
    isBookSyncing: Boolean = false,
    onSyncBook: () -> Unit = {},
    isLockEnabled: Boolean = false,
    isPrivateUnlocked: Boolean = false,
    onSetBookLocked: (bookId: String, locked: Boolean) -> Unit = { _, _ -> },
    onVerifyPinToUnlock: suspend (String) -> Boolean = { true },
    onEnableLockWithPin: suspend (String) -> String? = { null },
    galleryImages: List<ImageAsset> = emptyList(),
    mediaManager: LocalMediaManager? = null,
    onSaveGalleryImage: (suspend (Bitmap, String) -> ImageAsset?)? = null,
) {
    val colors = AkhorTheme.colors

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
            },
            containerColor = colors.background,
        ) { pad ->
            Box(Modifier.fillMaxSize().padding(pad), contentAlignment = Alignment.Center) {
                Text("Book not found.", color = colors.textSecondary)
            }
        }
        return
    }

    val book = bookWithStats.book
    val chapters = bookWithStats.chapters.sortedBy { it.chapterNumber }

    var showMoreMenu by remember { mutableStateOf(false) }
    var showAddChapterDialog by remember { mutableStateOf(false) }
    var renamingChapter by remember { mutableStateOf<Chapter?>(null) }
    var deletingChapter by remember { mutableStateOf<Chapter?>(null) }
    var showDeleteBookDialog by remember { mutableStateOf(false) }
    var showCoverDesigner by remember { mutableStateOf(false) }
    var showExportDialog by remember { mutableStateOf(false) }
    var showSetupPinAndLockBook by remember { mutableStateOf(false) }
    var showVerifyPinDialog by remember { mutableStateOf(false) }
    var isReorderMode by remember { mutableStateOf(false) }
    var expandDescription by remember { mutableStateOf(false) }

    // Hard lock guard if someone opens a locked book while unauthenticated or before unlocking with PIN
    if (book.isLocked && (!isSignedIn || (isLockEnabled && !isPrivateUnlocked))) {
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
                modifier = Modifier.fillMaxSize().padding(pad).padding(24.dp),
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
                            Icon(Icons.Rounded.Lock, contentDescription = null, tint = colors.primary, modifier = Modifier.size(32.dp))
                        }
                    }
                    Text(
                        text = if (!isSignedIn) "Sign in to view this Private book" else "Private Book Locked",
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.textPrimary,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = if (!isSignedIn) {
                            "Lock features are exclusive to signed-in Google accounts. Sign in via Settings."
                        } else {
                            "Enter your PIN to open this Private book."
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
        return
    }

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
            .background(colors.background),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Serene Sage Cover Hero Header
            item {
                val titleFont = resolveEditorialFontFamily(
                    if (book.title.containsBengaliScript()) "NOTO_SERIF_BENGALI" else "PLAYFAIR_DISPLAY",
                    book.title.containsBengaliScript(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    colors.softSurface.copy(alpha = 0.65f),
                                    colors.softSurface.copy(alpha = 0.22f),
                                    colors.background,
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
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = colors.surface,
                                border = BorderStroke(1.dp, colors.border),
                                modifier = Modifier.size(44.dp),
                            ) {
                                IconButton(onClick = onNavigateBack) {
                                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = colors.textPrimary)
                                }
                            }

                            Text(
                                text = book.bookType.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.textSecondary,
                                fontWeight = FontWeight.Medium,
                            )

                            Surface(
                                shape = CircleShape,
                                color = colors.surface,
                                border = BorderStroke(1.dp, colors.border),
                                modifier = Modifier.size(44.dp),
                            ) {
                                IconButton(
                                    onClick = { showMoreMenu = true },
                                    modifier = Modifier.testTag("book_details_more_button"),
                                ) {
                                    Icon(Icons.Rounded.MoreVert, contentDescription = "More book options", tint = colors.textPrimary)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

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
                            color = colors.textPrimary,
                            textAlign = TextAlign.Center,
                        )

                        if (book.subtitle.isNotBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = book.subtitle,
                                fontFamily = titleFont,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.textSecondary,
                                textAlign = TextAlign.Center,
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "By ${book.authorName.ifBlank { "Me" }} · ${book.genre.label}",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary,
                        )
                        Text(
                            text = "Created ${dateFormatter.format(Date(book.createdAt))} · Updated ${formatRelativeDate(book.updatedAt)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textSecondary.copy(alpha = 0.85f),
                        )

                        if (book.lastReadProgress > 0f) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(0.75f),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                LinearProgressIndicator(
                                    progress = { book.lastReadProgress.coerceIn(0f, 1f) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(5.dp)
                                        .clip(RoundedCornerShape(3.dp)),
                                    color = colors.primary,
                                    trackColor = colors.softSurface,
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "${(book.lastReadProgress * 100).toInt()}%",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.textSecondary,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Clean 3-Metric Editorial Bar
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = colors.surface,
                            border = BorderStroke(1.dp, colors.border),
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
                                    accent = colors.primary,
                                )
                                Box(modifier = Modifier.width(1.dp).height(28.dp).background(colors.border))
                                DetailsMetricColumn(
                                    value = chapters.size.toString(),
                                    label = if (chapters.size == 1) "Chapter" else "Chapters",
                                    accent = colors.primary,
                                )
                                Box(modifier = Modifier.width(1.dp).height(28.dp).background(colors.border))
                                DetailsMetricColumn(
                                    value = book.status.label,
                                    label = "Status",
                                    accent = colors.success,
                                )
                            }
                        }
                    }
                }
            }

            // Primary Actions Bar
            item {
                val cloudSyncState = resolveBookCloudSyncState(
                    book = book,
                    isSignedIn = isSignedIn,
                    signedInUid = signedInUid,
                    isBookSyncing = isBookSyncing,
                )
                val compactButtonPadding = if (cloudSyncState != BookCloudSyncState.HIDDEN) {
                    PaddingValues(horizontal = 12.dp, vertical = 12.dp)
                } else {
                    PaddingValues(horizontal = 18.dp, vertical = 12.dp)
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    PrimaryButton(
                        text = "Continue Writing",
                        icon = Icons.Rounded.Edit,
                        onClick = { editChapterId?.let(onEditChapter) ?: run { showAddChapterDialog = true } },
                        contentPadding = compactButtonPadding,
                        modifier = Modifier
                            .weight(1.22f)
                            .height(50.dp)
                            .testTag("book_continue_writing_button"),
                    )

                    if (cloudSyncState != BookCloudSyncState.HIDDEN) {
                        BookCloudSyncBadge(
                            state = cloudSyncState,
                            onSyncClick = onSyncBook,
                            size = 48.dp,
                            cornerRadius = 14.dp,
                            testTag = "book_details_sync_button",
                        )
                    }

                    SecondaryButton(
                        text = "Read Book",
                        icon = Icons.AutoMirrored.Rounded.MenuBook,
                        enabled = readChapterId != null,
                        onClick = { readChapterId?.let(onReadBook) },
                        contentPadding = compactButtonPadding,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("book_read_button"),
                    )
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
                            color = colors.textPrimary,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = book.description,
                            style = MaterialTheme.typography.bodyMedium,
                            fontFamily = resolveUiFontFamily(book.description.containsBengaliScript()),
                            color = colors.textSecondary,
                            maxLines = if (expandDescription) Int.MAX_VALUE else 4,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (book.description.length > 150) {
                            TextButton(
                                onClick = { expandDescription = !expandDescription },
                                contentPadding = PaddingValues(0.dp),
                            ) {
                                Text(if (expandDescription) "Show Less" else "Show More", color = colors.primary)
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
                        color = colors.textPrimary,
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
                            color = colors.softSurface,
                            border = BorderStroke(1.dp, colors.border),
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
                                    tint = colors.primary,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Add Chapter",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.primary,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    }
                }
            }

            if (chapters.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = colors.surface,
                        border = BorderStroke(1.dp, colors.border),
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
                                color = colors.textPrimary,
                                textAlign = TextAlign.Center,
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            PrimaryButton(
                                text = "Write First Chapter",
                                onClick = { showAddChapterDialog = true },
                            )
                        }
                    }
                }
            } else {
                itemsIndexed(chapters, key = { _, ch -> ch.id }) { index, chapter ->
                    Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                        ChapterListItem(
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

    if (showAddChapterDialog) {
        var chapterTitle by remember { mutableStateOf("") }
        AkhorDialog(
            title = "New Chapter",
            onDismissRequest = { showAddChapterDialog = false },
            confirmText = "Create",
            confirmTag = "confirm_add_chapter_button",
            onConfirm = {
                onAddChapter(chapterTitle.ifBlank { "Chapter ${chapters.size + 1}" })
                showAddChapterDialog = false
            },
        ) {
            OutlinedTextField(
                value = chapterTitle,
                onValueChange = { chapterTitle = it },
                label = { Text("Chapter Title") },
                placeholder = { Text("Chapter ${chapters.size + 1}") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().testTag("new_chapter_title_input"),
            )
        }
    }

    renamingChapter?.let { ch ->
        var newTitle by remember(ch.id) { mutableStateOf(ch.title) }
        AkhorDialog(
            title = "Rename Chapter",
            onDismissRequest = { renamingChapter = null },
            confirmText = "Save",
            onConfirm = {
                onRenameChapter(ch, newTitle)
                renamingChapter = null
            },
        ) {
            OutlinedTextField(
                value = newTitle,
                onValueChange = { newTitle = it },
                label = { Text("Chapter Title") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }

    deletingChapter?.let { ch ->
        AkhorDialog(
            title = "Delete Chapter?",
            onDismissRequest = { deletingChapter = null },
            confirmText = "Delete",
            isDestructive = true,
            onConfirm = {
                onDeleteChapter(ch.id)
                deletingChapter = null
            },
        ) {
            Text("\"${ch.title}\" and all its content will be permanently removed.", color = colors.textSecondary)
        }
    }

    if (showDeleteBookDialog) {
        AkhorDialog(
            title = "Delete Book?",
            onDismissRequest = { showDeleteBookDialog = false },
            confirmText = "Delete Permanently",
            isDestructive = true,
            onConfirm = {
                showDeleteBookDialog = false
                onDeleteBook(book.id)
                onNavigateBack()
            },
        ) {
            Text(
                "Delete \"${book.title}\" along with all ${chapters.size} chapters? This cannot be undone.",
                color = colors.textSecondary,
            )
        }
    }

    if (showExportDialog) {
        ModalBottomSheet(
            onDismissRequest = { showExportDialog = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = colors.surface,
            contentColor = colors.textPrimary,
            dragHandle = { BottomSheetDefaults.DragHandle(color = colors.border) },
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp)
                    .testTag("export_book_sheet"),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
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
                        modifier = Modifier.width(46.dp),
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Export \"${book.title}\"",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "Choose a format for offline reading or archival",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary,
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = colors.background,
                    border = BorderStroke(1.dp, colors.border),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column {
                        BookOptionRow(
                            icon = Icons.Rounded.PictureAsPdf,
                            title = "Export as PDF Document",
                            subtitle = "Formatted pages with cover & embedded story images",
                            onClick = { showExportDialog = false; onExportBook(book.id, "PDF") },
                        )
                        HorizontalDivider(color = colors.border, modifier = Modifier.padding(horizontal = 14.dp))
                        BookOptionRow(
                            icon = Icons.Rounded.Code,
                            title = "Export as Formatted HTML",
                            subtitle = "Styled web manuscript for desktop & browsers",
                            onClick = { showExportDialog = false; onExportBook(book.id, "HTML") },
                        )
                        HorizontalDivider(color = colors.border, modifier = Modifier.padding(horizontal = 14.dp))
                        BookOptionRow(
                            icon = Icons.Rounded.Description,
                            title = "Export as Plain Text (TXT)",
                            subtitle = "Lightweight universal text manuscript",
                            onClick = { showExportDialog = false; onExportBook(book.id, "TXT") },
                        )
                    }
                }
            }
        }
    }

    if (showCoverDesigner) {
        CoverDesignerSheet(
            title = book.title,
            subtitle = book.subtitle,
            authorName = book.authorName,
            initialTemplate = book.coverTemplate,
            initialColorHex = book.coverColorHex,
            initialImageUri = book.coverImageUri,
            onPickImageUri = onPickCoverUri,
            uploadImages = galleryImages,
            mediaManager = mediaManager,
            onSaveCustomizedUploadImage = onSaveGalleryImage,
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

    if (showMoreMenu) {
        val isArchived = book.status == BookStatus.ARCHIVED
        ModalBottomSheet(
            onDismissRequest = { showMoreMenu = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = colors.surface,
            contentColor = colors.textPrimary,
            dragHandle = { BottomSheetDefaults.DragHandle(color = colors.border) },
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp)
                    .testTag("book_options_sheet"),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Header preview of active book
                Row(
                    modifier = Modifier.fillMaxWidth(),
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
                        modifier = Modifier.width(46.dp),
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = book.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "${book.bookType.label} · ${chapters.size} ${if (chapters.size == 1) "chapter" else "chapters"}",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.textSecondary,
                        )
                    }
                }

                // Primary Actions Group
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = colors.background,
                    border = BorderStroke(1.dp, colors.border),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column {
                        BookOptionRow(
                            icon = Icons.Rounded.Edit,
                            title = "Edit Book Details",
                            subtitle = "Update title, genre, type, or synopsis",
                            onClick = { showMoreMenu = false; onEditBookDetails() },
                        )
                        HorizontalDivider(color = colors.border, modifier = Modifier.padding(horizontal = 14.dp))
                        BookOptionRow(
                            icon = Icons.Rounded.Palette,
                            title = "Change Cover",
                            subtitle = "Customize cover template, color, or image",
                            onClick = { showMoreMenu = false; showCoverDesigner = true },
                        )
                        HorizontalDivider(color = colors.border, modifier = Modifier.padding(horizontal = 14.dp))
                        BookOptionRow(
                            icon = Icons.Rounded.FileDownload,
                            title = "Export Book",
                            subtitle = "Save manuscript as PDF, HTML, or TXT",
                            onClick = { showMoreMenu = false; showExportDialog = true },
                        )
                        HorizontalDivider(color = colors.border, modifier = Modifier.padding(horizontal = 14.dp))
                        BookOptionRow(
                            icon = if (isArchived) Icons.Rounded.Unarchive else Icons.Rounded.Archive,
                            title = if (isArchived) "Restore from Archive" else "Archive Book",
                            subtitle = if (isArchived) "Return this book to your active shelf" else "Move out of your active bookshelf",
                            onClick = { showMoreMenu = false; onToggleArchive(book) },
                        )
                        if (isSignedIn) {
                            HorizontalDivider(color = colors.border, modifier = Modifier.padding(horizontal = 14.dp))
                            BookOptionRow(
                                icon = if (book.isLocked) Icons.Rounded.LockOpen else Icons.Rounded.Lock,
                                title = if (book.isLocked) "Remove from Private" else "Move to Private",
                                subtitle = if (book.isLocked) {
                                    "Return book to ${book.genre.label} shelf"
                                } else {
                                    "Hide in Private category (${book.genre.label} kept)"
                                },
                                onClick = {
                                    showMoreMenu = false
                                    if (book.isLocked) {
                                        onSetBookLocked(book.id, false)
                                    } else if (isLockEnabled) {
                                        onSetBookLocked(book.id, true)
                                    } else {
                                        showSetupPinAndLockBook = true
                                    }
                                },
                            )
                        }
                    }
                }

                // Destructive Delete Action
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = colors.error.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, colors.error.copy(alpha = 0.28f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { showMoreMenu = false; showDeleteBookDialog = true },
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(11.dp),
                            color = colors.error.copy(alpha = 0.14f),
                            modifier = Modifier.size(38.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = null,
                                    tint = colors.error,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Delete Book",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.error,
                            )
                            Text(
                                text = "Permanently remove this book and its chapters",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary,
                            )
                        }
                    }
                }
            }
        }
    }

    if (showSetupPinAndLockBook) {
        LockPinSetupOrDisableDialog(
            isEnabling = true,
            onDismiss = { showSetupPinAndLockBook = false },
            onConfirmEnable = { pin ->
                val err = onEnableLockWithPin(pin)
                if (err == null) {
                    onSetBookLocked(book.id, true)
                }
                err
            },
            onConfirmDisable = { false },
        )
    }
}

@Composable
private fun BookOptionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    val colors = AkhorTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            shape = RoundedCornerShape(11.dp),
            color = colors.softSurface,
            modifier = Modifier.size(38.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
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
                fontWeight = FontWeight.SemiBold,
                color = colors.textPrimary,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary,
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = colors.textSecondary,
            modifier = Modifier.size(20.dp),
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
            color = AkhorTheme.colors.textSecondary,
        )
    }
}
