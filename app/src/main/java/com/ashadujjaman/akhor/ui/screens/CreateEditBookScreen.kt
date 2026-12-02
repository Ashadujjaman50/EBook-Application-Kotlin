package com.ashadujjaman.akhor.ui.screens

import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.ashadujjaman.akhor.data.local.LocalMediaManager
import com.ashadujjaman.akhor.domain.model.Book
import com.ashadujjaman.akhor.domain.model.BookGenre
import com.ashadujjaman.akhor.domain.model.BookStatus
import com.ashadujjaman.akhor.domain.model.BookType
import com.ashadujjaman.akhor.domain.model.CoverTemplate
import com.ashadujjaman.akhor.domain.model.ImageAsset
import com.ashadujjaman.akhor.ui.components.BookCoverView
import com.ashadujjaman.akhor.ui.components.CoverDesignerSheet
import com.ashadujjaman.akhor.ui.theme.AkhorTheme

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CreateEditBookScreen(
    existingBook: Book?,
    defaultBookType: BookType = BookType.NOVEL,
    defaultAuthorName: String = "Me",
    onPickCoverUri: (Uri, (String?) -> Unit) -> Unit,
    galleryImages: List<ImageAsset> = emptyList(),
    mediaManager: LocalMediaManager? = null,
    onSaveGalleryImage: (suspend (Bitmap, String) -> ImageAsset?)? = null,
    onNavigateBack: () -> Unit,
    onSaveBook: (
        title: String,
        subtitle: String,
        description: String,
        genre: BookGenre,
        bookType: BookType,
        coverTemplate: CoverTemplate,
        coverColorHex: String,
        coverImageUri: String?,
        authorName: String,
        status: BookStatus,
    ) -> Unit,
) {
    val colors = AkhorTheme.colors
    val isEditing = existingBook != null

    var title by remember(existingBook) { mutableStateOf(existingBook?.title ?: "") }
    var subtitle by remember(existingBook) { mutableStateOf(existingBook?.subtitle ?: "") }
    var description by remember(existingBook) { mutableStateOf(existingBook?.description ?: "") }
    var authorName by remember(existingBook) { mutableStateOf(existingBook?.authorName ?: defaultAuthorName) }
    var bookType by remember(existingBook) { mutableStateOf(existingBook?.bookType ?: defaultBookType) }
    var genre by remember(existingBook) {
        mutableStateOf(
            existingBook?.genre ?: if (defaultBookType == BookType.PERSONAL_JOURNAL || defaultBookType == BookType.DIARY) {
                BookGenre.PERSONAL
            } else {
                BookGenre.LITERARY_FICTION
            }
        )
    }
    var status by remember(existingBook) { mutableStateOf(existingBook?.status ?: BookStatus.IN_PROGRESS) }
    var coverTemplate by remember(existingBook) {
        mutableStateOf(existingBook?.coverTemplate ?: CoverTemplate.CLASSIC_SPINE)
    }
    var coverColorHex by remember(existingBook) { mutableStateOf(existingBook?.coverColorHex ?: "#596B58") }
    var coverImageUri by remember(existingBook) { mutableStateOf(existingBook?.coverImageUri) }
    var showCoverDesigner by remember { mutableStateOf(false) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = colors.surface,
        unfocusedContainerColor = colors.surface,
        unfocusedBorderColor = colors.border,
        focusedBorderColor = colors.primary,
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (isEditing) "Edit Book Details" else "Create New Book",
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.textPrimary,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = colors.textPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = colors.background,
                ),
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
                    .widthIn(max = 640.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = colors.surface,
                    border = BorderStroke(1.dp, colors.border),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(18.dp),
                    ) {
                        BookCoverView(
                            title = title.ifBlank { "Untitled Story" },
                            subtitle = subtitle,
                            authorName = authorName.ifBlank { "Me" },
                            coverTemplate = coverTemplate,
                            coverColorHex = coverColorHex,
                            coverImageUri = coverImageUri,
                            modifier = Modifier.width(114.dp),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Book Cover",
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.textPrimary,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Pick a botanical template, Sage & earth palette, or personal photo.",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary,
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            OutlinedButton(
                                onClick = { showCoverDesigner = true },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("customize_cover_button"),
                            ) {
                                Icon(Icons.Rounded.Palette, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Customize Cover")
                            }
                        }
                    }
                }

                // Story Details Fields
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Book Title") },
                    placeholder = { Text("e.g., শেষ বিকেলের গল্প or The Quiet Shore") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("book_title_input"),
                )

                OutlinedTextField(
                    value = subtitle,
                    onValueChange = { subtitle = it },
                    label = { Text("Subtitle (optional)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth(),
                )

                OutlinedTextField(
                    value = authorName,
                    onValueChange = { authorName = it },
                    label = { Text("Author Name (optional)") },
                    placeholder = { Text("Me") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth(),
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Short Description (optional)") },
                    minLines = 3,
                    maxLines = 5,
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth(),
                )

                // Book Type Selection
                Column {
                    Text(
                        text = "Book Type",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.textSecondary,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        BookType.entries.forEach { type ->
                            val selected = bookType == type
                            FilterChip(
                                selected = selected,
                                onClick = { bookType = type },
                                label = { Text(type.label) },
                                shape = RoundedCornerShape(12.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = colors.primary,
                                    selectedLabelColor = colors.primaryForeground,
                                    containerColor = colors.surface,
                                    labelColor = colors.textSecondary,
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = colors.border,
                                    selectedBorderColor = Color.Transparent,
                                ),
                            )
                        }
                    }
                }

                // Genre Selection
                Column {
                    Text(
                        text = "Genre",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.textSecondary,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        BookGenre.entries.forEach { g ->
                            val selected = genre == g
                            FilterChip(
                                selected = selected,
                                onClick = { genre = g },
                                label = { Text(g.label) },
                                shape = RoundedCornerShape(12.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = colors.primary,
                                    selectedLabelColor = colors.primaryForeground,
                                    containerColor = colors.surface,
                                    labelColor = colors.textSecondary,
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = colors.border,
                                    selectedBorderColor = Color.Transparent,
                                ),
                            )
                        }
                    }
                }

                // Status Selection
                Column {
                    Text(
                        text = "Status",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.textSecondary,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        BookStatus.entries.forEach { st ->
                            val selected = status == st
                            FilterChip(
                                selected = selected,
                                onClick = { status = st },
                                label = { Text(st.label) },
                                shape = RoundedCornerShape(12.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = colors.primary,
                                    selectedLabelColor = colors.primaryForeground,
                                    containerColor = colors.surface,
                                    labelColor = colors.textSecondary,
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = colors.border,
                                    selectedBorderColor = Color.Transparent,
                                ),
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Button(
                    onClick = {
                        onSaveBook(
                            title,
                            subtitle,
                            description,
                            genre,
                            bookType,
                            coverTemplate,
                            coverColorHex,
                            coverImageUri,
                            authorName,
                            status,
                        )
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.primary,
                        contentColor = colors.primaryForeground,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("save_book_button"),
                ) {
                    Text(
                        text = if (isEditing) "Save Changes" else "Create Book & Start Writing",
                        style = MaterialTheme.typography.titleSmall,
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    if (showCoverDesigner) {
        CoverDesignerSheet(
            title = title,
            subtitle = subtitle,
            authorName = authorName,
            initialTemplate = coverTemplate,
            initialColorHex = coverColorHex,
            initialImageUri = coverImageUri,
            onPickImageUri = onPickCoverUri,
            uploadImages = galleryImages,
            mediaManager = mediaManager,
            onSaveCustomizedUploadImage = onSaveGalleryImage,
            onDismiss = { showCoverDesigner = false },
            onApply = { template, colorHex, imageUri ->
                coverTemplate = template
                coverColorHex = colorHex
                coverImageUri = imageUri
                showCoverDesigner = false
            },
        )
    }
}
