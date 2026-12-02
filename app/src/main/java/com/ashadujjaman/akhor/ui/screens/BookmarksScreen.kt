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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ashadujjaman.akhor.domain.model.Bookmark
import com.ashadujjaman.akhor.ui.components.AkhorDialog
import com.ashadujjaman.akhor.ui.components.EmptyState
import com.ashadujjaman.akhor.ui.components.formatRelativeDate
import com.ashadujjaman.akhor.ui.theme.AkhorTheme
import com.ashadujjaman.akhor.ui.theme.containsBengaliScript
import com.ashadujjaman.akhor.ui.theme.resolveEditorialFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookmarksScreen(
    bookmarks: List<Bookmark>,
    onOpenBookmark: (bookId: String, chapterId: String) -> Unit,
    onUpdateNote: (Bookmark, String) -> Unit,
    onDeleteBookmark: (String) -> Unit,
    onNavigateBack: () -> Unit,
) {
    val colors = AkhorTheme.colors
    var editingBookmark by remember { mutableStateOf<Bookmark?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Bookmarks & Notes",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.textPrimary,
                        )
                        if (bookmarks.isNotEmpty()) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = colors.softSurface,
                            ) {
                                Text(
                                    text = "${bookmarks.size}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.primary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                )
                            }
                        }
                    }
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
            if (bookmarks.isEmpty()) {
                Box(modifier = Modifier.widthIn(max = 560.dp).padding(horizontal = 20.dp, vertical = 32.dp)) {
                    EmptyState(
                        title = "No bookmarks saved yet.",
                        message = "While reading any chapter, tap the bookmark icon to save your favorite passages and private reflections.",
                        icon = Icons.Rounded.Bookmark,
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 720.dp),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(bookmarks, key = { it.id }) { bm ->
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = colors.surface,
                            border = BorderStroke(1.dp, colors.border),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .clickable { onOpenBookmark(bm.bookId, bm.chapterId) },
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(colors.softSurface),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Bookmark,
                                                contentDescription = null,
                                                tint = colors.primary,
                                                modifier = Modifier.size(20.dp),
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = bm.bookTitle,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = colors.textPrimary,
                                                fontFamily = resolveEditorialFontFamily(
                                                    if (bm.bookTitle.containsBengaliScript()) "NOTO_SERIF_BENGALI" else "LORA_SERIF",
                                                    bm.bookTitle.containsBengaliScript(),
                                                ),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            ) {
                                                Text(
                                                    text = "${bm.chapterTitle} · ${formatRelativeDate(bm.createdAt)}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = colors.textSecondary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f, fill = false),
                                                )
                                                Surface(
                                                    shape = RoundedCornerShape(6.dp),
                                                    color = colors.softSurface,
                                                ) {
                                                    Text(
                                                        text = "${(bm.positionPercent * 100).toInt()}%",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = colors.primary,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    Row {
                                        IconButton(onClick = { editingBookmark = bm }) {
                                            Icon(
                                                imageVector = Icons.Rounded.Edit,
                                                contentDescription = "Edit note",
                                                tint = colors.primary,
                                                modifier = Modifier.size(19.dp),
                                            )
                                        }
                                        IconButton(onClick = { onDeleteBookmark(bm.id) }) {
                                            Icon(
                                                imageVector = Icons.Rounded.DeleteOutline,
                                                contentDescription = "Delete bookmark",
                                                tint = colors.textSecondary,
                                                modifier = Modifier.size(19.dp),
                                            )
                                        }
                                    }
                                }

                                if (bm.note.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = colors.softSurface,
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Text(
                                            text = bm.note,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = colors.textPrimary,
                                            fontWeight = FontWeight.Medium,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        )
                                    }
                                }

                                if (bm.excerpt.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = colors.writingPaper,
                                        border = BorderStroke(1.dp, colors.border),
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Text(
                                            text = "“${bm.excerpt}”",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontFamily = resolveEditorialFontFamily(
                                                if (bm.excerpt.containsBengaliScript()) "NOTO_SERIF_BENGALI" else "LORA_SERIF",
                                                bm.excerpt.containsBengaliScript(),
                                            ),
                                            color = colors.textSecondary,
                                            maxLines = 3,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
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

    editingBookmark?.let { bm ->
        var noteDraft by remember(bm.id) { mutableStateOf(bm.note) }
        AkhorDialog(
            title = "Edit Reading Note",
            onDismissRequest = { editingBookmark = null },
            confirmText = "Save",
            onConfirm = {
                onUpdateNote(bm, noteDraft)
                editingBookmark = null
            },
        ) {
            OutlinedTextField(
                value = noteDraft,
                onValueChange = { noteDraft = it },
                label = { Text("Private Note") },
                minLines = 2,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
