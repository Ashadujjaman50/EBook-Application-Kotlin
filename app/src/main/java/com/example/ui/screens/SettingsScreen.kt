package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.AppPreferences
import com.example.domain.model.AppThemeMode
import com.example.domain.model.LibrarySortOption
import com.example.domain.model.LibraryViewMode
import com.example.domain.model.LineHeightOption
import com.example.domain.model.ReadingFontOption
import com.example.domain.model.ReadingPreferences
import com.example.domain.model.ReadingTheme
import com.example.domain.model.ReadingWidthOption
import com.example.domain.model.StorageUsageStats
import com.example.ui.components.formatReadableBytes
import com.example.ui.theme.LocalFolioColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    preferences: AppPreferences,
    storageStats: StorageUsageStats,
    bookmarksCount: Int,
    onRefreshStorage: () -> Unit,
    onSetAuthorName: (String) -> Unit,
    onSetAppThemeMode: (AppThemeMode) -> Unit,
    onUpdateReadingPrefs: (ReadingPreferences) -> Unit,
    onSetLibrarySort: (LibrarySortOption) -> Unit,
    onSetLibraryViewMode: (LibraryViewMode) -> Unit,
    onOpenBookmarks: () -> Unit,
    onExportBackupJson: () -> Unit,
    onImportBackupJson: () -> Unit,
    onRestoreSampleBooks: () -> Unit,
    onClearAllData: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LaunchedEffect(Unit) { onRefreshStorage() }

    var showAuthorDialog by remember { mutableStateOf(false) }
    var showClearConfirm by remember { mutableStateOf(false) }
    val reading = preferences.readingPreferences

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 700.dp),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            item {
                Column {
                    Text(
                        text = "Settings",
                        style = MaterialTheme.typography.headlineLarge,
                    )
                    Text(
                        text = "Tailor your private reading room and writing studio.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = LocalFolioColors.current.secondaryText,
                    )
                }
            }

            // Author & Bookmarks Quick Row
            item {
                SettingsSectionCard(title = "Personal") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showAuthorDialog = true }
                            .padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text("Default Author Name", style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = preferences.authorDisplayName.ifBlank { "Me" },
                                style = MaterialTheme.typography.bodySmall,
                                color = LocalFolioColors.current.secondaryText,
                            )
                        }
                        Text("Edit", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = LocalFolioColors.current.border)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenBookmarks() }
                            .padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Bookmark, contentDescription = null, tint = LocalFolioColors.current.accent, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Private Bookmarks & Notes", style = MaterialTheme.typography.titleSmall)
                        }
                        Text("$bookmarksCount saved", style = MaterialTheme.typography.labelMedium, color = LocalFolioColors.current.secondaryText)
                    }
                }
            }

            // Appearance Section
            item {
                SettingsSectionCard(title = "Appearance") {
                    Text("App Theme", style = MaterialTheme.typography.labelLarge, color = LocalFolioColors.current.secondaryText)
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AppThemeMode.entries.forEach { mode ->
                            FilterChip(
                                selected = preferences.appThemeMode == mode,
                                onClick = { onSetAppThemeMode(mode) },
                                label = { Text(mode.label) },
                                modifier = Modifier.testTag("settings_theme_${mode.name.lowercase()}"),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Reading Paper Theme", style = MaterialTheme.typography.labelLarge, color = LocalFolioColors.current.secondaryText)
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ReadingTheme.entries.forEach { rt ->
                            FilterChip(
                                selected = reading.readingTheme == rt,
                                onClick = { onUpdateReadingPrefs(reading.copy(readingTheme = rt)) },
                                label = { Text(rt.label) },
                            )
                        }
                    }
                }
            }

            // Reading Settings
            item {
                SettingsSectionCard(title = "Reading Defaults") {
                    Text("Default Font Family", style = MaterialTheme.typography.labelLarge, color = LocalFolioColors.current.secondaryText)
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        ReadingFontOption.entries.forEach { fontOpt ->
                            FilterChip(
                                selected = reading.fontFamily == fontOpt,
                                onClick = { onUpdateReadingPrefs(reading.copy(fontFamily = fontOpt)) },
                                label = { Text(fontOpt.label) },
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Default Font Size", style = MaterialTheme.typography.labelLarge, color = LocalFolioColors.current.secondaryText)
                        Text("${reading.fontSizeSp.toInt()} sp", style = MaterialTheme.typography.labelMedium)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { onUpdateReadingPrefs(reading.copy(fontSizeSp = (reading.fontSizeSp - 1.5f).coerceAtLeast(13f))) },
                            modifier = Modifier.weight(1f),
                        ) { Text("A−") }
                        OutlinedButton(
                            onClick = { onUpdateReadingPrefs(reading.copy(fontSizeSp = 18f)) },
                            modifier = Modifier.weight(1f),
                        ) { Text("Reset") }
                        OutlinedButton(
                            onClick = { onUpdateReadingPrefs(reading.copy(fontSizeSp = (reading.fontSizeSp + 1.5f).coerceAtMost(28f))) },
                            modifier = Modifier.weight(1f),
                        ) { Text("A+") }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Line Spacing", style = MaterialTheme.typography.labelLarge, color = LocalFolioColors.current.secondaryText)
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        LineHeightOption.entries.forEach { lh ->
                            FilterChip(
                                selected = reading.lineHeight == lh,
                                onClick = { onUpdateReadingPrefs(reading.copy(lineHeight = lh)) },
                                label = { Text(lh.label) },
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Reading Width", style = MaterialTheme.typography.labelLarge, color = LocalFolioColors.current.secondaryText)
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ReadingWidthOption.entries.forEach { rw ->
                            FilterChip(
                                selected = reading.readingWidth == rw,
                                onClick = { onUpdateReadingPrefs(reading.copy(readingWidth = rw)) },
                                label = { Text(rw.label) },
                            )
                        }
                    }
                }
            }

            // Library Settings
            item {
                SettingsSectionCard(title = "Library Preferences") {
                    Text("Default Layout", style = MaterialTheme.typography.labelLarge, color = LocalFolioColors.current.secondaryText)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        LibraryViewMode.entries.forEach { mode ->
                            FilterChip(
                                selected = preferences.libraryViewMode == mode,
                                onClick = { onSetLibraryViewMode(mode) },
                                label = { Text(mode.label) },
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Default Sorting", style = MaterialTheme.typography.labelLarge, color = LocalFolioColors.current.secondaryText)
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        LibrarySortOption.entries.forEach { sort ->
                            FilterChip(
                                selected = preferences.defaultLibrarySort == sort,
                                onClick = { onSetLibrarySort(sort) },
                                label = { Text(sort.label) },
                            )
                        }
                    }
                }
            }

            // Storage, Backup, & Sample Library Management
            item {
                SettingsSectionCard(title = "Storage & Local Backup") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column {
                            Text("Library Database", style = MaterialTheme.typography.labelMedium, color = LocalFolioColors.current.secondaryText)
                            Text(
                                text = "${formatReadableBytes(storageStats.databaseSizeBytes)} · ${storageStats.totalBooksCount} books",
                                style = MaterialTheme.typography.titleSmall,
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Stored Images", style = MaterialTheme.typography.labelMedium, color = LocalFolioColors.current.secondaryText)
                            Text(
                                text = "${formatReadableBytes(storageStats.imageStorageBytes)} · ${storageStats.totalImagesCount} files",
                                style = MaterialTheme.typography.titleSmall,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedButton(
                            onClick = onExportBackupJson,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("settings_export_backup"),
                        ) {
                            Icon(Icons.Rounded.FileDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Export Backup")
                        }
                        OutlinedButton(
                            onClick = onImportBackupJson,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("settings_import_backup"),
                        ) {
                            Icon(Icons.Rounded.FileUpload, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Import Backup")
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Tip: Individual books can also be exported as PDF, HTML, or TXT from each book's details menu. Cloud sync & EPUB export are architecturally prepared for a future release.",
                        style = MaterialTheme.typography.bodySmall,
                        color = LocalFolioColors.current.secondaryText,
                    )

                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = LocalFolioColors.current.border)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        TextButton(
                            onClick = onRestoreSampleBooks,
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(Icons.Rounded.Restore, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Load Samples")
                        }
                        TextButton(
                            onClick = { showClearConfirm = true },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("settings_clear_library"),
                        ) {
                            Icon(Icons.Rounded.DeleteSweep, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Start Empty", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }

            // Privacy Statement Card
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = LocalFolioColors.current.primarySoft,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = "Private library",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Private & Personal",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = stringResource(R.string.privacy_statement),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.86f),
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(28.dp)) }
        }
    }

    if (showAuthorDialog) {
        var nameDraft by remember { mutableStateOf(preferences.authorDisplayName) }
        AlertDialog(
            onDismissRequest = { showAuthorDialog = false },
            title = { Text("Default Author Name") },
            text = {
                OutlinedTextField(
                    value = nameDraft,
                    onValueChange = { nameDraft = it },
                    label = { Text("Pen Name / Author") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                Button(onClick = {
                    onSetAuthorName(nameDraft)
                    showAuthorDialog = false
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showAuthorDialog = false }) { Text("Cancel") }
            },
        )
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            title = { Text("Clear Entire Library?") },
            text = { Text("This removes all sample and saved books, entries, and bookmarks so you can begin with an empty bookshelf.") },
            confirmButton = {
                Button(onClick = {
                    showClearConfirm = false
                    onClearAllData()
                }) { Text("Clear Library") }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) { Text("Cancel") }
            },
        )
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    content: @Composable () -> Unit,
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, LocalFolioColors.current.border),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}
