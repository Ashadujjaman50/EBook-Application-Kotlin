package com.ashadujjaman.akhor.ui.screens

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.FormatListBulleted
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.TextFormat
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.core.view.WindowCompat
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ashadujjaman.akhor.domain.model.BlockType
import com.ashadujjaman.akhor.domain.model.BookWithStats
import com.ashadujjaman.akhor.domain.model.Bookmark
import com.ashadujjaman.akhor.domain.model.LineHeightOption
import com.ashadujjaman.akhor.domain.model.ReadingFontOption
import com.ashadujjaman.akhor.domain.model.ReadingPreferences
import com.ashadujjaman.akhor.domain.model.ReadingTheme
import com.ashadujjaman.akhor.domain.model.ReadingWidthOption
import com.ashadujjaman.akhor.domain.model.RichContentUtils
import com.ashadujjaman.akhor.ui.components.FullscreenImageDialog
import com.ashadujjaman.akhor.ui.components.RichBlockReadOnlyView
import com.ashadujjaman.akhor.ui.theme.AkhorReaderDarkAccent
import com.ashadujjaman.akhor.ui.theme.AkhorReaderDarkBg
import com.ashadujjaman.akhor.ui.theme.AkhorReaderDarkBorder
import com.ashadujjaman.akhor.ui.theme.AkhorReaderDarkChrome
import com.ashadujjaman.akhor.ui.theme.AkhorReaderDarkSecondary
import com.ashadujjaman.akhor.ui.theme.AkhorReaderDarkText
import com.ashadujjaman.akhor.ui.theme.AkhorReaderLightAccent
import com.ashadujjaman.akhor.ui.theme.AkhorReaderLightBg
import com.ashadujjaman.akhor.ui.theme.AkhorReaderLightBorder
import com.ashadujjaman.akhor.ui.theme.AkhorReaderLightChrome
import com.ashadujjaman.akhor.ui.theme.AkhorReaderLightSecondary
import com.ashadujjaman.akhor.ui.theme.AkhorReaderLightText
import com.ashadujjaman.akhor.ui.theme.AkhorSepiaAccent
import com.ashadujjaman.akhor.ui.theme.AkhorSepiaBackground
import com.ashadujjaman.akhor.ui.theme.AkhorSepiaBorder
import com.ashadujjaman.akhor.ui.theme.AkhorSepiaSecondaryText
import com.ashadujjaman.akhor.ui.theme.AkhorSepiaSurface
import com.ashadujjaman.akhor.ui.theme.AkhorSepiaText
import com.ashadujjaman.akhor.ui.theme.AkhorTheme
import com.ashadujjaman.akhor.ui.theme.containsBengaliScript
import com.ashadujjaman.akhor.ui.theme.resolveEditorialFontFamily
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, FlowPreview::class)
@Composable
fun ReadingModeScreen(
    bookWithStats: BookWithStats?,
    initialChapterId: String?,
    readingPrefs: ReadingPreferences,
    bookBookmarks: List<Bookmark>,
    onUpdateReadingPrefs: (ReadingPreferences) -> Unit,
    onProgressUpdated: (bookId: String, chapterId: String, progress: Float) -> Unit,
    onAddBookmark: (chapterId: String, chapterTitle: String, progress: Float, excerpt: String, note: String) -> Unit,
    onNavigateBack: () -> Unit,
    onOpenEditor: (bookId: String, chapterId: String) -> Unit,
) {
    if (bookWithStats == null || bookWithStats.chapters.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("No readable chapters yet.")
                Spacer(modifier = Modifier.height(12.dp))
                Button(onClick = onNavigateBack) { Text("Back") }
            }
        }
        return
    }

    val book = bookWithStats.book
    val chapters = bookWithStats.chapters.sortedBy { it.chapterNumber }
    var currentChapterId by remember(initialChapterId, chapters) {
        mutableStateOf(
            initialChapterId?.takeIf { id -> chapters.any { it.id == id } }
                ?: book.lastReadChapterId?.takeIf { id -> chapters.any { it.id == id } }
                ?: chapters.first().id
        )
    }

    val currentIndex = chapters.indexOfFirst { it.id == currentChapterId }.coerceAtLeast(0)
    val currentChapter = chapters[currentIndex]
    val scrollState = rememberScrollState()

    var pendingRestoreFraction by remember(book.id) {
        val initialFraction = if (currentChapter.id == book.lastReadChapterId && book.lastReadProgress > 0f) {
            (book.lastReadProgress * chapters.size.coerceAtLeast(1) - currentIndex).coerceIn(0f, 1f)
        } else {
            null
        }
        mutableStateOf(initialFraction?.takeIf { it > 0.02f })
    }
    var hasUserScrolled by remember(currentChapter.id) { mutableStateOf(false) }

    var showChrome by remember { mutableStateOf(true) }
    var showTocSheet by remember { mutableStateOf(false) }
    var showAppearanceSheet by remember { mutableStateOf(false) }
    var showBookmarkDialog by remember { mutableStateOf(false) }
    var showBookmarksListSheet by remember { mutableStateOf(false) }
    var fullscreenImage by remember { mutableStateOf<Pair<String, String?>?>(null) }

    LaunchedEffect(currentChapter.id, pendingRestoreFraction, scrollState.maxValue) {
        val targetFraction = pendingRestoreFraction
        if (targetFraction != null) {
            if (scrollState.maxValue > 0) {
                scrollState.scrollTo((targetFraction * scrollState.maxValue).roundToInt())
                pendingRestoreFraction = null
            }
        } else {
            scrollState.scrollTo(0)
        }
    }

    LaunchedEffect(scrollState.isScrollInProgress) {
        if (scrollState.isScrollInProgress) {
            hasUserScrolled = true
        }
    }

    val chapterProgress = if (scrollState.maxValue > 0) {
        (scrollState.value.toFloat() / scrollState.maxValue.toFloat()).coerceIn(0f, 1f)
    } else {
        1f
    }
    val overallProgress = ((currentIndex.toFloat() + chapterProgress) / chapters.size.coerceAtLeast(1).toFloat())
        .coerceIn(0f, 1f)

    LaunchedEffect(currentChapter.id) {
        snapshotFlow { overallProgress }
            .distinctUntilChanged()
            .debounce(700L)
            .collect { progress ->
                val isWaitingForRestore = pendingRestoreFraction != null
                val shouldPersist = !isWaitingForRestore && (
                    hasUserScrolled ||
                        scrollState.value > 0 ||
                        currentChapter.id != book.lastReadChapterId ||
                        book.lastReadProgress == 0f
                    )
                if (shouldPersist) {
                    onProgressUpdated(book.id, currentChapter.id, progress)
                }
            }
    }

    val palette = remember(readingPrefs.readingTheme) {
        when (readingPrefs.readingTheme) {
            ReadingTheme.LIGHT -> ReaderPalette(
                background = AkhorReaderLightBg,
                chromeSurface = AkhorReaderLightChrome,
                text = AkhorReaderLightText,
                secondary = AkhorReaderLightSecondary,
                border = AkhorReaderLightBorder,
                accent = AkhorReaderLightAccent,
                onAccent = Color.White,
                selectedContainer = Color(0xFFDCE5D8),
                progressColor = AkhorReaderLightAccent,
            )
            ReadingTheme.SEPIA -> ReaderPalette(
                background = AkhorSepiaBackground,
                chromeSurface = AkhorSepiaSurface,
                text = AkhorSepiaText,
                secondary = AkhorSepiaSecondaryText,
                border = AkhorSepiaBorder,
                accent = AkhorSepiaAccent,
                onAccent = Color.White,
                selectedContainer = AkhorSepiaBorder,
                progressColor = AkhorSepiaAccent,
            )
            ReadingTheme.DARK -> ReaderPalette(
                background = AkhorReaderDarkBg,
                chromeSurface = AkhorReaderDarkChrome,
                text = AkhorReaderDarkText,
                secondary = AkhorReaderDarkSecondary,
                border = AkhorReaderDarkBorder,
                accent = AkhorReaderDarkAccent,
                onAccent = AkhorReaderDarkBg,
                selectedContainer = Color(0xFF344337),
                progressColor = AkhorReaderDarkAccent,
            )
        }
    }

    val isLightReaderSurface = readingPrefs.readingTheme != ReadingTheme.DARK
    val view = LocalView.current
    val latestAppIsDark by rememberUpdatedState(AkhorTheme.colors.isDark)
    if (!view.isInEditMode) {
        SideEffect {
            val window = view.context.findActivity()?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = isLightReaderSurface
                    isAppearanceLightNavigationBars = isLightReaderSurface
                }
            }
        }
        DisposableEffect(view) {
            onDispose {
                val window = view.context.findActivity()?.window
                if (window != null) {
                    WindowCompat.getInsetsController(window, view).apply {
                        isAppearanceLightStatusBars = !latestAppIsDark
                        isAppearanceLightNavigationBars = !latestAppIsDark
                    }
                }
            }
        }
    }

    val titleFont = resolveEditorialFontFamily(
        fontKey = readingPrefs.fontFamily.fontKey,
        containsBengali = currentChapter.title.containsBengaliScript(),
    )

    CompositionLocalProvider(LocalContentColor provides palette.text) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) { showChrome = !showChrome }
            .testTag("reading_surface"),
    ) {
        // Real Book-Page Reading Canvas (zero cards around text!)
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 700.dp)
                    .verticalScroll(scrollState)
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(
                        horizontal = readingPrefs.readingWidth.horizontalPaddingDp.dp,
                        vertical = 82.dp,
                    ),
            ) {
                if (book.bookType.isChapterBased) {
                    Text(
                        text = "CHAPTER ${currentChapter.chapterNumber}",
                        color = palette.accent,
                        fontSize = 11.sp,
                        letterSpacing = 1.8.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                }
                Text(
                    text = currentChapter.title,
                    fontFamily = titleFont,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = (readingPrefs.fontSizeSp + 8f).sp,
                    lineHeight = ((readingPrefs.fontSizeSp + 8f) * 1.35f).sp,
                    color = palette.text,
                )
                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = palette.border)
                Spacer(modifier = Modifier.height(20.dp))

                var orderedNum = 0
                currentChapter.blocks.forEach { block ->
                    if (block.type == BlockType.ORDERED_LIST) orderedNum++ else orderedNum = 0
                    RichBlockReadOnlyView(
                        block = block,
                        orderedIndex = orderedNum,
                        baseFontSizeSp = readingPrefs.fontSizeSp,
                        lineHeightMultiplier = readingPrefs.lineHeight.multiplier,
                        lineSpacingSp = readingPrefs.lineSpacingSp,
                        defaultFontKey = readingPrefs.fontFamily.fontKey,
                        textColor = palette.text,
                        secondaryColor = palette.secondary,
                        accentColor = palette.accent,
                        dividerColor = palette.border,
                        onImageTap = { uri, cap -> fullscreenImage = uri to cap },
                    )
                }

                Spacer(modifier = Modifier.height(40.dp))
                HorizontalDivider(color = palette.border)
                Spacer(modifier = Modifier.height(20.dp))

                // End-of-Chapter Navigation
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (currentIndex > 0) {
                        OutlinedButton(
                            onClick = { currentChapterId = chapters[currentIndex - 1].id },
                            border = BorderStroke(1.dp, palette.border),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp), tint = palette.text)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Previous", color = palette.text)
                        }
                    } else {
                        Spacer(modifier = Modifier.width(1.dp))
                    }

                    if (currentIndex < chapters.lastIndex) {
                        Button(
                            onClick = { currentChapterId = chapters[currentIndex + 1].id },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.accent,
                                contentColor = palette.onAccent,
                            ),
                        ) {
                            Text("Next Chapter")
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    } else {
                        Text(
                            text = "End of Book ✦",
                            color = palette.accent,
                            style = MaterialTheme.typography.titleSmall,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(54.dp))
            }
        }

        // Subtle Always-Visible Hairline Progress Indicator when Chrome is Hidden
        if (!showChrome) {
            LinearProgressIndicator(
                progress = { overallProgress },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .height(2.5.dp),
                color = palette.progressColor,
                trackColor = palette.border.copy(alpha = 0.4f),
            )
        }

        // Minimal Floating Top Bar
        AnimatedVisibility(
            visible = showChrome,
            enter = fadeIn() + slideInVertically { -it },
            exit = fadeOut() + slideOutVertically { -it },
            modifier = Modifier.align(Alignment.TopCenter),
        ) {
            Surface(
                color = palette.chromeSurface.copy(alpha = 0.96f),
                shadowElevation = 5.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = palette.text)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = book.title,
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.secondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = currentChapter.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = palette.text,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    IconButton(
                        onClick = { showBookmarkDialog = true },
                        modifier = Modifier.testTag("reader_bookmark_button"),
                    ) {
                        Icon(Icons.Outlined.BookmarkAdd, contentDescription = "Bookmark position", tint = palette.text)
                    }
                    IconButton(
                        onClick = { onOpenEditor(book.id, currentChapter.id) },
                        modifier = Modifier.testTag("reader_edit_button"),
                    ) {
                        Icon(Icons.Rounded.Edit, contentDescription = "Edit chapter", tint = palette.accent)
                    }
                }
            }
        }

        // Minimal Floating Bottom Reading Controls
        AnimatedVisibility(
            visible = showChrome,
            enter = fadeIn() + slideInVertically { it },
            exit = fadeOut() + slideOutVertically { it },
            modifier = Modifier.align(Alignment.BottomCenter),
        ) {
            Surface(
                color = palette.chromeSurface.copy(alpha = 0.96f),
                shadowElevation = 10.dp,
                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 18.dp, vertical = 12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        LinearProgressIndicator(
                            progress = { overallProgress },
                            modifier = Modifier
                                .weight(1f)
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp)),
                            color = palette.progressColor,
                            trackColor = palette.border,
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "${(overallProgress * 100).toInt()}%",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.secondary,
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(
                            onClick = { if (currentIndex > 0) currentChapterId = chapters[currentIndex - 1].id },
                            enabled = currentIndex > 0,
                        ) {
                            Icon(
                                Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Previous Chapter",
                                tint = if (currentIndex > 0) palette.text else palette.secondary.copy(alpha = 0.35f),
                            )
                        }

                        IconButton(
                            onClick = { showTocSheet = true },
                            modifier = Modifier.testTag("reader_toc_button"),
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.FormatListBulleted, contentDescription = "Table of Contents", tint = palette.text)
                        }

                        IconButton(
                            onClick = { showBookmarksListSheet = true },
                            modifier = Modifier.testTag("reader_bookmarks_list_button"),
                        ) {
                            Icon(Icons.Rounded.Bookmark, contentDescription = "Saved Bookmarks", tint = palette.progressColor)
                        }

                        IconButton(
                            onClick = { showAppearanceSheet = true },
                            modifier = Modifier.testTag("reader_typography_button"),
                        ) {
                            Icon(Icons.Rounded.TextFormat, contentDescription = "Reading customization", tint = palette.text)
                        }

                        IconButton(
                            onClick = { if (currentIndex < chapters.lastIndex) currentChapterId = chapters[currentIndex + 1].id },
                            enabled = currentIndex < chapters.lastIndex,
                        ) {
                            Icon(
                                Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = "Next Chapter",
                                tint = if (currentIndex < chapters.lastIndex) palette.text else palette.secondary.copy(alpha = 0.35f),
                            )
                        }
                    }
                }
            }
        }
    }

    if (showTocSheet) {
        ModalBottomSheet(
            onDismissRequest = { showTocSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = palette.chromeSurface,
            contentColor = palette.text,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
            ) {
                Text(
                    text = "Table of Contents",
                    style = MaterialTheme.typography.headlineSmall,
                    color = palette.text,
                )
                Spacer(modifier = Modifier.height(12.dp))
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(chapters, key = { it.id }) { ch ->
                        val isCurrent = ch.id == currentChapter.id
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isCurrent) palette.selectedContainer else Color.Transparent,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    currentChapterId = ch.id
                                    showTocSheet = false
                                },
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "${ch.chapterNumber}. ${ch.title}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (isCurrent) palette.accent else palette.text,
                                    modifier = Modifier.weight(1f),
                                )
                                Text(
                                    text = "${ch.wordCount} words",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.secondary,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAppearanceSheet) {
        ReadingCustomizationSheet(
            prefs = readingPrefs,
            palette = palette,
            onUpdate = onUpdateReadingPrefs,
            onDismiss = { showAppearanceSheet = false },
        )
    }

    if (showBookmarkDialog) {
        var noteText by remember { mutableStateOf("") }
        val excerpt = remember(currentChapter.id) {
            RichContentUtils.toPlainText(currentChapter.blocks).take(140)
        }
        AlertDialog(
            onDismissRequest = { showBookmarkDialog = false },
            containerColor = palette.chromeSurface,
            titleContentColor = palette.text,
            textContentColor = palette.text,
            title = { Text("Save Private Bookmark", color = palette.text) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "${currentChapter.title} · ${(overallProgress * 100).toInt()}% progress",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.accent,
                    )
                    OutlinedTextField(
                        value = noteText,
                        onValueChange = { noteText = it },
                        label = { Text("Personal Note (optional)") },
                        placeholder = { Text("Jot a private thought or reminder…") },
                        minLines = 2,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = palette.text,
                            unfocusedTextColor = palette.text,
                            focusedBorderColor = palette.accent,
                            unfocusedBorderColor = palette.border,
                            focusedLabelColor = palette.accent,
                            unfocusedLabelColor = palette.secondary,
                            cursorColor = palette.accent,
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAddBookmark(currentChapter.id, currentChapter.title, overallProgress, excerpt, noteText)
                        showBookmarkDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.accent,
                        contentColor = palette.onAccent,
                    ),
                ) { Text("Save Bookmark") }
            },
            dismissButton = {
                TextButton(onClick = { showBookmarkDialog = false }) {
                    Text("Cancel", color = palette.secondary)
                }
            },
        )
    }

    if (showBookmarksListSheet) {
        ModalBottomSheet(
            onDismissRequest = { showBookmarksListSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = palette.chromeSurface,
            contentColor = palette.text,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
            ) {
                Text(
                    text = "Book Bookmarks & Notes",
                    style = MaterialTheme.typography.headlineSmall,
                    color = palette.text,
                )
                Spacer(modifier = Modifier.height(12.dp))
                if (bookBookmarks.isEmpty()) {
                    Text(
                        text = "No bookmarks saved in this book yet. Tap the bookmark icon at the top while reading.",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.secondary,
                    )
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(bookBookmarks, key = { it.id }) { bm ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = palette.background,
                                border = BorderStroke(1.dp, palette.border),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        val targetIdx = chapters.indexOfFirst { it.id == bm.chapterId }.coerceAtLeast(0)
                                        val chFraction = (bm.positionPercent * chapters.size.coerceAtLeast(1) - targetIdx)
                                            .coerceIn(0f, 1f)
                                        pendingRestoreFraction = chFraction.takeIf { it > 0.02f }
                                        currentChapterId = bm.chapterId
                                        showBookmarksListSheet = false
                                    },
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = "${bm.chapterTitle} · ${(bm.positionPercent * 100).toInt()}%",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = palette.text,
                                    )
                                    if (bm.note.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = bm.note,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = palette.accent,
                                        )
                                    }
                                    if (bm.excerpt.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = bm.excerpt,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = palette.secondary,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    fullscreenImage?.let { (uri, caption) ->
        FullscreenImageDialog(
            imageUri = uri,
            caption = caption,
            onDismiss = { fullscreenImage = null },
        )
    }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReadingCustomizationSheet(
    prefs: ReadingPreferences,
    palette: ReaderPalette? = null,
    onUpdate: (ReadingPreferences) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = AkhorTheme.colors
    val sheetBg = palette?.chromeSurface ?: colors.surface
    val sheetText = palette?.text ?: colors.textPrimary
    val sheetSecondary = palette?.secondary ?: colors.textSecondary
    val sheetBorder = palette?.border ?: colors.border
    val sheetAccent = palette?.accent ?: colors.primary
    val sheetOnAccent = palette?.onAccent ?: colors.primaryForeground
    val sheetSelectedContainer = palette?.selectedContainer ?: colors.softSurface

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = sheetBg,
        contentColor = sheetText,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text("Reading Appearance", style = MaterialTheme.typography.headlineSmall, color = sheetText)

            // Paper Themes
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Reading Theme", style = MaterialTheme.typography.labelLarge, color = sheetSecondary)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    ReadingTheme.entries.forEach { theme ->
                        val bg = when (theme) {
                            ReadingTheme.LIGHT -> AkhorReaderLightBg
                            ReadingTheme.SEPIA -> AkhorSepiaBackground
                            ReadingTheme.DARK -> AkhorReaderDarkBg
                        }
                        val fg = when (theme) {
                            ReadingTheme.LIGHT -> AkhorReaderLightText
                            ReadingTheme.SEPIA -> AkhorSepiaText
                            ReadingTheme.DARK -> AkhorReaderDarkText
                        }
                        val selected = prefs.readingTheme == theme
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = bg,
                            border = BorderStroke(
                                width = if (selected) 2.5.dp else 1.dp,
                                color = if (selected) sheetAccent else sheetBorder,
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onUpdate(prefs.copy(readingTheme = theme)) },
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = theme.label,
                                    color = fg,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                )
                            }
                        }
                    }
                }
            }

            // Font Size Slider + A− / Reset / A+
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Font Size", style = MaterialTheme.typography.labelLarge, color = sheetSecondary)
                    Text("${prefs.fontSizeSp.toInt()} sp", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = sheetText)
                }
                Slider(
                    value = prefs.fontSizeSp,
                    onValueChange = { onUpdate(prefs.copy(fontSizeSp = it)) },
                    valueRange = 13f..28f,
                    colors = SliderDefaults.colors(
                        thumbColor = sheetAccent,
                        activeTrackColor = sheetAccent,
                        inactiveTrackColor = sheetBorder,
                    ),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = { onUpdate(prefs.copy(fontSizeSp = (prefs.fontSizeSp - 1.5f).coerceAtLeast(13f))) },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, sheetBorder),
                        modifier = Modifier.weight(1f).testTag("reader_font_decrease"),
                    ) { Text("A−", color = sheetText) }
                    OutlinedButton(
                        onClick = { onUpdate(prefs.copy(fontSizeSp = 18f)) },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, sheetBorder),
                        modifier = Modifier.weight(1f).testTag("reader_font_reset"),
                    ) { Text("Reset", color = sheetText) }
                    OutlinedButton(
                        onClick = { onUpdate(prefs.copy(fontSizeSp = (prefs.fontSizeSp + 1.5f).coerceAtMost(28f))) },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, sheetBorder),
                        modifier = Modifier.weight(1f).testTag("reader_font_increase"),
                    ) { Text("A+", color = sheetText) }
                }
            }

            // Font Family
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Font Family", style = MaterialTheme.typography.labelLarge, color = sheetSecondary)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    ReadingFontOption.entries.forEach { fontOpt ->
                        val selected = prefs.fontFamily == fontOpt
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) sheetSelectedContainer else Color.Transparent,
                            border = BorderStroke(
                                1.dp,
                                if (selected) sheetAccent else sheetBorder,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onUpdate(prefs.copy(fontFamily = fontOpt)) },
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = fontOpt.label,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (selected) sheetAccent else sheetText,
                                )
                                Text(
                                    text = fontOpt.sampleText,
                                    fontFamily = resolveEditorialFontFamily(fontOpt.fontKey, fontOpt.sampleText.containsBengaliScript()),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = sheetSecondary,
                                )
                            }
                        }
                    }
                }
            }

            // Line Spacing in sp
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Line Spacing", style = MaterialTheme.typography.labelLarge, color = sheetSecondary)
                    Text(
                        text = "${prefs.lineSpacingSp.toInt()} sp",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = sheetAccent,
                    )
                }
                Slider(
                    value = prefs.lineSpacingSp.coerceIn(18f, 36f),
                    onValueChange = { sp ->
                        val snapped = kotlin.math.round(sp).coerceIn(18f, 36f)
                        onUpdate(
                            prefs.copy(
                                lineSpacingSp = snapped,
                                lineHeight = LineHeightOption.fromSpacingSp(snapped),
                            )
                        )
                    },
                    valueRange = 18f..36f,
                    steps = 17,
                    colors = SliderDefaults.colors(
                        thumbColor = sheetAccent,
                        activeTrackColor = sheetAccent,
                        inactiveTrackColor = sheetBorder,
                    ),
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    LineHeightOption.entries.forEach { opt ->
                        val sel = kotlin.math.abs(prefs.lineSpacingSp - opt.defaultSp) < 1f
                        FilterChip(
                            selected = sel,
                            onClick = {
                                onUpdate(
                                    prefs.copy(
                                        lineHeight = opt,
                                        lineSpacingSp = opt.defaultSp,
                                    )
                                )
                            },
                            label = { Text(opt.label) },
                            shape = RoundedCornerShape(10.dp),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = sel,
                                borderColor = sheetBorder,
                                selectedBorderColor = sheetAccent,
                            ),
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = Color.Transparent,
                                labelColor = sheetText,
                                selectedContainerColor = sheetAccent,
                                selectedLabelColor = sheetOnAccent,
                            ),
                        )
                    }
                }
            }

            // Reading Width
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Reading Width", style = MaterialTheme.typography.labelLarge, color = sheetSecondary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ReadingWidthOption.entries.forEach { opt ->
                        val sel = prefs.readingWidth == opt
                        FilterChip(
                            selected = sel,
                            onClick = { onUpdate(prefs.copy(readingWidth = opt)) },
                            label = { Text(opt.label) },
                            shape = RoundedCornerShape(10.dp),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = sel,
                                borderColor = sheetBorder,
                                selectedBorderColor = sheetAccent,
                            ),
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = Color.Transparent,
                                labelColor = sheetText,
                                selectedContainerColor = sheetAccent,
                                selectedLabelColor = sheetOnAccent,
                            ),
                        )
                    }
                }
            }
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

data class ReaderPalette(
    val background: Color,
    val chromeSurface: Color,
    val text: Color,
    val secondary: Color,
    val border: Color,
    val accent: Color,
    val onAccent: Color,
    val selectedContainer: Color,
    val progressColor: Color,
)
