package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.FolderCopy
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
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
import com.example.ui.theme.FolioReaderDarkBg
import com.example.ui.theme.FolioReaderLightBg
import com.example.ui.theme.FolioSepiaBackground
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

    val ext = LocalFolioColors.current
    var showAuthorDialog by remember { mutableStateOf(false) }
    var showClearConfirm by remember { mutableStateOf(false) }
    val reading = preferences.readingPreferences

    val chipColors = FilterChipDefaults.filterChipColors(
        selectedContainerColor = MaterialTheme.colorScheme.primary,
        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        labelColor = MaterialTheme.colorScheme.onSurface,
    )

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 116.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            item {
                Column {
                    Text(
                        text = "Settings",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Tailor your private reading room and writing studio.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ext.secondaryText,
                    )
                }
            }

            // Personal Section
            item {
                SettingsSectionCard(
                    title = "Personal",
                    icon = Icons.Rounded.Person,
                    iconBg = ext.primarySoft,
                    iconTint = MaterialTheme.colorScheme.primary,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { showAuthorDialog = true }
                            .padding(vertical = 8.dp, horizontal = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Default Author Name",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = preferences.authorDisplayName.ifBlank { "Me" },
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.secondaryText,
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = ext.primarySoft,
                        ) {
                            Text(
                                text = "Edit",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                            )
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = ext.border)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onOpenBookmarks() }
                            .padding(vertical = 8.dp, horizontal = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(ext.amberSoft),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Bookmark,
                                    contentDescription = null,
                                    tint = ext.amber,
                                    modifier = Modifier.size(17.dp),
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Private Bookmarks & Notes",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    text = "$bookmarksCount saved passages",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ext.secondaryText,
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "Open bookmarks",
                            tint = ext.secondaryText,
                        )
                    }
                }
            }

            // Appearance Section
            item {
                SettingsSectionCard(
                    title = "Appearance",
                    icon = Icons.Rounded.Palette,
                    iconBg = ext.peachSoft,
                    iconTint = ext.coral,
                ) {
                    Text(
                        text = "App Theme",
                        style = MaterialTheme.typography.labelLarge,
                        color = ext.secondaryText,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AppThemeMode.entries.forEach { mode ->
                            FilterChip(
                                selected = preferences.appThemeMode == mode,
                                onClick = { onSetAppThemeMode(mode) },
                                label = { Text(mode.label) },
                                shape = RoundedCornerShape(12.dp),
                                colors = chipColors,
                                border = null,
                                modifier = Modifier.testTag("settings_theme_${mode.name.lowercase()}"),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Reading Paper Theme",
                        style = MaterialTheme.typography.labelLarge,
                        color = ext.secondaryText,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ReadingTheme.entries.forEach { rt ->
                            val swatchColor = when (rt) {
                                ReadingTheme.LIGHT -> FolioReaderLightBg
                                ReadingTheme.SEPIA -> FolioSepiaBackground
                                ReadingTheme.DARK -> FolioReaderDarkBg
                            }
                            FilterChip(
                                selected = reading.readingTheme == rt,
                                onClick = { onUpdateReadingPrefs(reading.copy(readingTheme = rt)) },
                                leadingIcon = {
                                    Box(
                                        modifier = Modifier
                                            .size(14.dp)
                                            .clip(CircleShape)
                                            .background(swatchColor)
                                            .border(1.dp, ext.border, CircleShape)
                                    )
                                },
                                label = { Text(rt.label) },
                                shape = RoundedCornerShape(12.dp),
                                colors = chipColors,
                                border = null,
                            )
                        }
                    }
                }
            }

            // Reading Defaults Section
            item {
                SettingsSectionCard(
                    title = "Reading Defaults",
                    icon = Icons.Rounded.MenuBook,
                    iconBg = ext.skySoft,
                    iconTint = ext.skyAccent,
                ) {
                    Text(
                        text = "Default Font Family",
                        style = MaterialTheme.typography.labelLarge,
                        color = ext.secondaryText,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        ReadingFontOption.entries.forEach { fontOpt ->
                            FilterChip(
                                selected = reading.fontFamily == fontOpt,
                                onClick = { onUpdateReadingPrefs(reading.copy(fontFamily = fontOpt)) },
                                label = { Text(fontOpt.label) },
                                shape = RoundedCornerShape(12.dp),
                                colors = chipColors,
                                border = null,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Default Font Size",
                            style = MaterialTheme.typography.labelLarge,
                            color = ext.secondaryText,
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = ext.primarySoft,
                        ) {
                            Text(
                                text = "${reading.fontSizeSp.toInt()} sp",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            )
                        }
                    }
                    Slider(
                        value = reading.fontSizeSp.coerceIn(13f, 28f),
                        onValueChange = { onUpdateReadingPrefs(reading.copy(fontSizeSp = it)) },
                        valueRange = 13f..28f,
                        colors = SliderDefaults.colors(
                            thumbColor = MaterialTheme.colorScheme.primary,
                            activeTrackColor = MaterialTheme.colorScheme.primary,
                            inactiveTrackColor = ext.primarySoft,
                        ),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { onUpdateReadingPrefs(reading.copy(fontSizeSp = (reading.fontSizeSp - 1.5f).coerceAtLeast(13f))) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f),
                        ) { Text("A−") }
                        OutlinedButton(
                            onClick = { onUpdateReadingPrefs(reading.copy(fontSizeSp = 18f)) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f),
                        ) { Text("Reset") }
                        OutlinedButton(
                            onClick = { onUpdateReadingPrefs(reading.copy(fontSizeSp = (reading.fontSizeSp + 1.5f).coerceAtMost(28f))) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f),
                        ) { Text("A+") }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Line Spacing",
                        style = MaterialTheme.typography.labelLarge,
                        color = ext.secondaryText,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        LineHeightOption.entries.forEach { lh ->
                            FilterChip(
                                selected = reading.lineHeight == lh,
                                onClick = { onUpdateReadingPrefs(reading.copy(lineHeight = lh)) },
                                label = { Text(lh.label) },
                                shape = RoundedCornerShape(12.dp),
                                colors = chipColors,
                                border = null,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Reading Width",
                        style = MaterialTheme.typography.labelLarge,
                        color = ext.secondaryText,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ReadingWidthOption.entries.forEach { rw ->
                            FilterChip(
                                selected = reading.readingWidth == rw,
                                onClick = { onUpdateReadingPrefs(reading.copy(readingWidth = rw)) },
                                label = { Text(rw.label) },
                                shape = RoundedCornerShape(12.dp),
                                colors = chipColors,
                                border = null,
                            )
                        }
                    }
                }
            }

            // Library Preferences Section
            item {
                SettingsSectionCard(
                    title = "Library Preferences",
                    icon = Icons.Rounded.AutoStories,
                    iconBg = ext.mintSoft,
                    iconTint = ext.mintAccent,
                ) {
                    Text(
                        text = "Default Layout",
                        style = MaterialTheme.typography.labelLarge,
                        color = ext.secondaryText,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        LibraryViewMode.entries.forEach { mode ->
                            FilterChip(
                                selected = preferences.libraryViewMode == mode,
                                onClick = { onSetLibraryViewMode(mode) },
                                label = { Text(mode.label) },
                                shape = RoundedCornerShape(12.dp),
                                colors = chipColors,
                                border = null,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Default Sorting",
                        style = MaterialTheme.typography.labelLarge,
                        color = ext.secondaryText,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        LibrarySortOption.entries.forEach { sort ->
                            FilterChip(
                                selected = preferences.defaultLibrarySort == sort,
                                onClick = { onSetLibrarySort(sort) },
                                label = { Text(sort.label) },
                                shape = RoundedCornerShape(12.dp),
                                colors = chipColors,
                                border = null,
                            )
                        }
                    }
                }
            }

            // Storage & Local Backup Section
            item {
                SettingsSectionCard(
                    title = "Storage & Local Backup",
                    icon = Icons.Rounded.FolderCopy,
                    iconBg = ext.amberSoft,
                    iconTint = ext.amber,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = ext.primarySoft,
                            modifier = Modifier.weight(1f),
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "Library Database",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = formatReadableBytes(storageStats.databaseSizeBytes),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = "${storageStats.totalBooksCount} books stored",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ext.secondaryText,
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = ext.skySoft,
                            modifier = Modifier.weight(1f),
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "Stored Images",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ext.skyAccent,
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = formatReadableBytes(storageStats.imageStorageBytes),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = "${storageStats.totalImagesCount} media files",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ext.secondaryText,
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Button(
                            onClick = onExportBackupJson,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .testTag("settings_export_backup"),
                        ) {
                            Icon(Icons.Rounded.FileDownload, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Export")
                        }
                        Button(
                            onClick = onImportBackupJson,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ext.primarySoft,
                                contentColor = MaterialTheme.colorScheme.primary,
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .testTag("settings_import_backup"),
                        ) {
                            Icon(Icons.Rounded.FileUpload, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Import")
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Tip: Individual books can also be exported as PDF, HTML, or TXT from each book's details menu.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.secondaryText,
                    )

                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = ext.border)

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
                            Icon(
                                imageVector = Icons.Rounded.DeleteSweep,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Start Empty", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }

            // Privacy Statement Card
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = ext.primarySoft,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = "Private library",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Private & Personal",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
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
        }
    }

    if (showAuthorDialog) {
        var nameDraft by remember { mutableStateOf(preferences.authorDisplayName) }
        AlertDialog(
            onDismissRequest = { showAuthorDialog = false },
            shape = RoundedCornerShape(22.dp),
            title = { Text("Default Author Name", fontWeight = FontWeight.SemiBold) },
            text = {
                OutlinedTextField(
                    value = nameDraft,
                    onValueChange = { nameDraft = it },
                    label = { Text("Pen Name / Author") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSetAuthorName(nameDraft)
                        showAuthorDialog = false
                    },
                    shape = RoundedCornerShape(12.dp),
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showAuthorDialog = false }) { Text("Cancel") }
            },
        )
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            shape = RoundedCornerShape(22.dp),
            title = { Text("Clear Entire Library?", fontWeight = FontWeight.SemiBold) },
            text = { Text("This removes all sample and saved books, entries, and bookmarks so you can begin with an empty bookshelf.") },
            confirmButton = {
                Button(
                    onClick = {
                        showClearConfirm = false
                        onClearAllData()
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                ) { Text("Clear Library") }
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
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    content: @Composable () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(iconBg),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(19.dp),
                    )
                }
                Spacer(modifier = Modifier.width(11.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            content()
        }
    }
}
