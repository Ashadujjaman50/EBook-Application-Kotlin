package com.ashadujjaman.akhor.ui.screens

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.ViewList
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.Collections
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.FolderCopy
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.VpnKey
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ashadujjaman.akhor.BuildConfig
import com.ashadujjaman.akhor.R
import com.ashadujjaman.akhor.data.local.LocalMediaManager
import com.ashadujjaman.akhor.data.remote.DeviceSessionDto
import com.ashadujjaman.akhor.data.sync.CloudSyncStatus
import com.ashadujjaman.akhor.data.sync.SyncUiState
import com.ashadujjaman.akhor.domain.model.AppPreferences
import com.ashadujjaman.akhor.domain.model.AppThemeMode
import com.ashadujjaman.akhor.domain.model.AuthUser
import com.ashadujjaman.akhor.domain.model.BookWithStats
import com.ashadujjaman.akhor.domain.model.ImageAsset
import com.ashadujjaman.akhor.domain.model.LibrarySortOption
import com.ashadujjaman.akhor.domain.model.LibraryViewMode
import com.ashadujjaman.akhor.domain.model.LineHeightOption
import com.ashadujjaman.akhor.domain.model.ReadingFontOption
import com.ashadujjaman.akhor.domain.model.ReadingPreferences
import com.ashadujjaman.akhor.domain.model.ReadingTheme
import com.ashadujjaman.akhor.domain.model.ReadingWidthOption
import com.ashadujjaman.akhor.domain.model.StorageUsageStats
import com.ashadujjaman.akhor.domain.model.WritingEntry
import com.ashadujjaman.akhor.ui.components.AkhorDialog
import com.ashadujjaman.akhor.ui.components.AkhorLogo
import com.ashadujjaman.akhor.ui.components.AkhorUserAvatar
import com.ashadujjaman.akhor.ui.components.ChangeLockPinDialog
import com.ashadujjaman.akhor.ui.components.DeviceManagementDialog
import com.ashadujjaman.akhor.ui.components.GalleryManagerSheet
import com.ashadujjaman.akhor.ui.components.LinkWebQrScannerDialog
import com.ashadujjaman.akhor.ui.components.LockPinSetupOrDisableDialog
import com.ashadujjaman.akhor.ui.components.formatReadableBytes
import com.ashadujjaman.akhor.ui.components.formatRelativeDate
import com.ashadujjaman.akhor.ui.theme.AkhorReaderDarkBg
import com.ashadujjaman.akhor.ui.theme.AkhorReaderDarkBorder
import com.ashadujjaman.akhor.ui.theme.AkhorReaderDarkText
import com.ashadujjaman.akhor.ui.theme.AkhorReaderLightBg
import com.ashadujjaman.akhor.ui.theme.AkhorReaderLightBorder
import com.ashadujjaman.akhor.ui.theme.AkhorReaderLightText
import com.ashadujjaman.akhor.ui.theme.AkhorSepiaBackground
import com.ashadujjaman.akhor.ui.theme.AkhorSepiaBorder
import com.ashadujjaman.akhor.ui.theme.AkhorSepiaText
import com.ashadujjaman.akhor.ui.theme.AkhorTheme
import com.ashadujjaman.akhor.ui.theme.containsBengaliScript
import com.ashadujjaman.akhor.ui.theme.resolveEditorialFontFamily
import com.ashadujjaman.akhor.ui.theme.resolveUiFontFamily

@Composable
fun SettingsScreen(
    preferences: AppPreferences,
    storageStats: StorageUsageStats,
    bookmarksCount: Int,
    authUser: AuthUser = preferences.authUser,
    isAuthBusy: Boolean = false,
    authError: String? = null,
    onSignInWithGoogle: () -> Unit = {},
    onSignOut: () -> Unit = {},
    syncState: SyncUiState = SyncUiState(),
    onSyncNow: () -> Unit = {},
    onVerifyWebQr: suspend (String, String) -> Result<Unit> = { _, _ -> Result.success(Unit) },
    onLoadDevices: suspend () -> Result<List<DeviceSessionDto>> = { Result.success(emptyList()) },
    onRemoveDevice: suspend (String, String?) -> Result<Unit> = { _, _ -> Result.success(Unit) },
    unsyncedBooks: List<BookWithStats> = emptyList(),
    unsyncedEntries: List<WritingEntry> = emptyList(),
    onSyncSelected: (bookIds: Set<String>, entryIds: Set<String>) -> Unit = { _, _ -> },
    onEnableLockWithPin: suspend (String) -> String? = { null },
    onDisableLockWithPin: suspend (String) -> Boolean = { true },
    onChangeLockPin: suspend (String, String) -> Boolean = { _, _ -> true },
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
    mediaManager: LocalMediaManager? = null,
    galleryImages: List<ImageAsset> = emptyList(),
    onSaveGalleryImage: suspend (Bitmap, String) -> ImageAsset? = { _, _ -> null },
    onUpdateGalleryImage: suspend (String, Bitmap, String) -> ImageAsset? = { _, _, _ -> null },
    onDeleteGalleryImage: (String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    LaunchedEffect(Unit) { onRefreshStorage() }

    val colors = AkhorTheme.colors
    var showAuthorDialog by remember { mutableStateOf(false) }
    var showClearConfirm by remember { mutableStateOf(false) }
    var showSignOutConfirm by remember { mutableStateOf(false) }
    var showSyncSelectionDialog by remember { mutableStateOf(false) }
    var showLockPinSetupDialog by remember { mutableStateOf<Boolean?>(null) }
    var showChangePinDialog by remember { mutableStateOf(false) }
    var showGallerySheet by remember { mutableStateOf(false) }
    val reading = preferences.readingPreferences

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .testTag("settings_lazy_list"),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 116.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Page Header
            item {
                Column(modifier = Modifier.padding(bottom = 4.dp)) {
                    Text(
                        text = "Settings",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.textPrimary,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Reading room, writing studio & cloud sync",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary,
                    )
                }
            }

            // 1. Account & Cloud Sync Hero Card
            item {
                SettingsAccountCard(
                    authUser = authUser,
                    isAuthBusy = isAuthBusy,
                    authError = authError,
                    syncState = syncState,
                    onSignInWithGoogle = onSignInWithGoogle,
                    onSignOut = { showSignOutConfirm = true },
                    onSyncNow = {
                        if (unsyncedBooks.isNotEmpty() || unsyncedEntries.isNotEmpty()) {
                            showSyncSelectionDialog = true
                        } else {
                            onSyncNow()
                        }
                    },
                    onVerifyWebQr = onVerifyWebQr,
                    isLockEnabled = preferences.isLockEnabled,
                    onLoadDevices = onLoadDevices,
                    onRemoveDevice = onRemoveDevice,
                )
            }

            // 2. Workspace & Privacy (Grouped Settings List Card)
            item {
                SettingsGroupHeader(title = "Workspace & privacy")
                Spacer(modifier = Modifier.height(8.dp))
                SettingsGroupedCard {
                    // Row 1: Private Book Lock
                    if (!authUser.isSignedIn) {
                        SettingsActionRow(
                            icon = Icons.Rounded.LockOpen,
                            title = "Private Book Lock",
                            subtitle = "Protect private shelves with a PIN after signing in",
                            trailingContent = {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = colors.softSurface,
                                    modifier = Modifier.testTag("settings_lock_login_required_badge"),
                                ) {
                                    Text(
                                        text = "Sign-In required",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.primary,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    )
                                }
                            },
                        )
                    } else {
                        SettingsActionRow(
                            icon = if (preferences.isLockEnabled) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
                            title = "Private Lock Mode",
                            subtitle = if (preferences.isLockEnabled) {
                                "Active · PIN hides Private shelf in My Library"
                            } else {
                                "Off · Require a PIN for Private books"
                            },
                            trailingContent = {
                                Switch(
                                    checked = preferences.isLockEnabled,
                                    onCheckedChange = { wantEnable -> showLockPinSetupDialog = wantEnable },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = colors.primaryForeground,
                                        checkedTrackColor = colors.primary,
                                        uncheckedThumbColor = colors.textSecondary,
                                        uncheckedTrackColor = colors.surfaceElevated,
                                        uncheckedBorderColor = colors.border,
                                    ),
                                    modifier = Modifier.testTag("settings_lock_mode_switch"),
                                )
                            },
                        )

                        if (preferences.isLockEnabled) {
                            HorizontalDivider(color = colors.border)
                            SettingsActionRow(
                                icon = Icons.Rounded.VpnKey,
                                title = "Change Lock PIN",
                                subtitle = "Update your 4–8 digit Private shelf PIN",
                                onClick = { showChangePinDialog = true },
                                modifier = Modifier.testTag("settings_change_pin_row"),
                                trailingContent = {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                        contentDescription = null,
                                        tint = colors.textSecondary,
                                    )
                                },
                            )
                        }
                    }

                    HorizontalDivider(color = colors.border)

                    // Row 2: Default Author Name
                    SettingsActionRow(
                        icon = Icons.Rounded.Person,
                        title = "Default Author Name",
                        subtitle = preferences.authorDisplayName.ifBlank { "Me" },
                        onClick = { showAuthorDialog = true },
                        trailingContent = {
                            SettingsPillTag(text = "Edit")
                        },
                    )

                    HorizontalDivider(color = colors.border)

                    // Row 3: Private Bookmarks & Notes
                    SettingsActionRow(
                        icon = Icons.Rounded.Bookmark,
                        title = "Private Bookmarks & Notes",
                        subtitle = "$bookmarksCount saved passages",
                        onClick = onOpenBookmarks,
                        trailingContent = {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = "Open bookmarks",
                                tint = colors.textSecondary,
                            )
                        },
                    )

                    HorizontalDivider(color = colors.border)

                    // Row 4: Media Gallery / Upload Folder
                    SettingsActionRow(
                        icon = Icons.Rounded.Collections,
                        title = "Media Upload Folder",
                        subtitle = "Crop, filter & reuse cover and chapter images",
                        onClick = if (mediaManager != null) ({ showGallerySheet = true }) else null,
                        modifier = Modifier.testTag("settings_gallery_row"),
                        trailingContent = {
                            SettingsPillTag(
                                text = if (galleryImages.isEmpty()) "Open" else "${galleryImages.size} photos",
                            )
                        },
                    )
                }
            }

            // 3. Appearance & Reading Studio
            item {
                Spacer(modifier = Modifier.height(4.dp))
                SettingsGroupHeader(title = "Appearance & reading")
                Spacer(modifier = Modifier.height(8.dp))

                // Theme & Paper Card
                SettingsSectionCard(
                    title = "Theme & Paper",
                    icon = Icons.Rounded.Palette,
                ) {
                    Text(
                        text = "App Theme",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.textSecondary,
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    // Single-row uniform segmented selector (zero wrapping)
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = colors.surfaceElevated,
                        border = BorderStroke(1.dp, colors.border),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            AppThemeMode.entries.forEach { mode ->
                                val selected = preferences.appThemeMode == mode
                                val shortLabel = when (mode) {
                                    AppThemeMode.SYSTEM -> "System"
                                    AppThemeMode.LIGHT -> "Light"
                                    AppThemeMode.DARK -> "Dark"
                                }
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (selected) colors.primary else Color.Transparent,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(36.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { onSetAppThemeMode(mode) }
                                        .testTag("settings_theme_${mode.name.lowercase()}"),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = shortLabel,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                            color = if (selected) colors.primaryForeground else colors.textSecondary,
                                            maxLines = 1,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Reading Paper",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.textSecondary,
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    // Single-row tactile paper swatches
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ReadingTheme.entries.forEach { rt ->
                            val (bg, ink, borderTint) = when (rt) {
                                ReadingTheme.LIGHT -> Triple(AkhorReaderLightBg, AkhorReaderLightText, AkhorReaderLightBorder)
                                ReadingTheme.SEPIA -> Triple(AkhorSepiaBackground, AkhorSepiaText, AkhorSepiaBorder)
                                ReadingTheme.DARK -> Triple(AkhorReaderDarkBg, AkhorReaderDarkText, AkhorReaderDarkBorder)
                            }
                            val selected = reading.readingTheme == rt
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) colors.softSurface.copy(alpha = 0.7f) else colors.surfaceElevated,
                                border = BorderStroke(
                                    width = if (selected) 1.5.dp else 1.dp,
                                    color = if (selected) colors.primary else colors.border,
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onUpdateReadingPrefs(reading.copy(readingTheme = rt)) },
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(32.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(bg)
                                            .border(1.dp, borderTint, RoundedCornerShape(8.dp)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        ) {
                                            Text(
                                                text = "অAa",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = ink,
                                            )
                                            if (selected) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Check,
                                                    contentDescription = null,
                                                    tint = if (rt == ReadingTheme.DARK) Color(0xFFA3B9A2) else colors.primary,
                                                    modifier = Modifier.size(14.dp),
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        text = rt.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                        color = if (selected) colors.primary else colors.textSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Reading Studio & Typography Card
            item {
                SettingsSectionCard(
                    title = "Reading Defaults",
                    icon = Icons.AutoMirrored.Rounded.MenuBook,
                ) {
                    // Live Specimen Preview (tactile literary craft moment)
                    LiveReaderSpecimenCard(reading = reading)

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Font Family",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.textSecondary,
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    // Even 2x3 Grid (eliminates ragged 3-line chip wrap)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ReadingFontOption.entries.chunked(2).forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                pair.forEach { fontOpt ->
                                    val selected = reading.fontFamily == fontOpt
                                    val sampleFamily = resolveEditorialFontFamily(
                                        fontKey = fontOpt.fontKey,
                                        containsBengali = fontOpt.sampleText.containsBengaliScript(),
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (selected) colors.softSurface else colors.surfaceElevated,
                                        border = BorderStroke(
                                            width = if (selected) 1.5.dp else 1.dp,
                                            color = if (selected) colors.primary else colors.border,
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable { onUpdateReadingPrefs(reading.copy(fontFamily = fontOpt)) },
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalArrangement = Arrangement.spacedBy(2.dp),
                                        ) {
                                            Text(
                                                text = fontOpt.label,
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                                color = if (selected) colors.primary else colors.textPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Text(
                                                text = fontOpt.sampleText,
                                                fontFamily = sampleFamily,
                                                fontSize = 11.sp,
                                                color = colors.textSecondary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Font Size with clean inline stepper + slider
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(
                                text = "Font Size",
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.textPrimary,
                            )
                            Text(
                                text = "Default reader body size",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textSecondary,
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            StepperIconButton(
                                icon = Icons.Rounded.Remove,
                                contentDescription = "Decrease font size",
                                onClick = {
                                    onUpdateReadingPrefs(
                                        reading.copy(fontSizeSp = (reading.fontSizeSp - 1.5f).coerceAtLeast(13f))
                                    )
                                },
                            )
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = colors.softSurface,
                                modifier = Modifier.clickable {
                                    onUpdateReadingPrefs(reading.copy(fontSizeSp = 18f))
                                },
                            ) {
                                Text(
                                    text = "${reading.fontSizeSp.toInt()} sp",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.primary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                )
                            }
                            StepperIconButton(
                                icon = Icons.Rounded.Add,
                                contentDescription = "Increase font size",
                                onClick = {
                                    onUpdateReadingPrefs(
                                        reading.copy(fontSizeSp = (reading.fontSizeSp + 1.5f).coerceAtMost(28f))
                                    )
                                },
                            )
                        }
                    }
                    Slider(
                        value = reading.fontSizeSp.coerceIn(13f, 28f),
                        onValueChange = { onUpdateReadingPrefs(reading.copy(fontSizeSp = it)) },
                        valueRange = 13f..28f,
                        colors = SliderDefaults.colors(
                            thumbColor = colors.primary,
                            activeTrackColor = colors.primary,
                            inactiveTrackColor = colors.softSurface,
                        ),
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Line Spacing with clean inline stepper + slider + single-row presets
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(
                                text = "Line Spacing",
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.textPrimary,
                            )
                            Text(
                                text = "Tap value to reset to 24 sp",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textSecondary,
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            StepperIconButton(
                                icon = Icons.Rounded.Remove,
                                contentDescription = "Decrease line spacing",
                                modifier = Modifier.testTag("settings_line_spacing_minus"),
                                onClick = {
                                    val nextSp = (reading.lineSpacingSp - 1f).coerceAtLeast(18f)
                                    onUpdateReadingPrefs(
                                        reading.copy(
                                            lineSpacingSp = nextSp,
                                            lineHeight = LineHeightOption.fromSpacingSp(nextSp),
                                        )
                                    )
                                },
                            )
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = colors.softSurface,
                                modifier = Modifier
                                    .testTag("settings_line_spacing_value")
                                    .clickable {
                                        onUpdateReadingPrefs(
                                            reading.copy(
                                                lineSpacingSp = LineHeightOption.NORMAL.defaultSp,
                                                lineHeight = LineHeightOption.NORMAL,
                                            )
                                        )
                                    },
                            ) {
                                Text(
                                    text = "${reading.lineSpacingSp.toInt()} sp",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.primary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                )
                            }
                            StepperIconButton(
                                icon = Icons.Rounded.Add,
                                contentDescription = "Increase line spacing",
                                modifier = Modifier.testTag("settings_line_spacing_plus"),
                                onClick = {
                                    val nextSp = (reading.lineSpacingSp + 1f).coerceAtMost(36f)
                                    onUpdateReadingPrefs(
                                        reading.copy(
                                            lineSpacingSp = nextSp,
                                            lineHeight = LineHeightOption.fromSpacingSp(nextSp),
                                        )
                                    )
                                },
                            )
                        }
                    }
                    Slider(
                        value = reading.lineSpacingSp.coerceIn(18f, 36f),
                        onValueChange = { sp ->
                            val snapped = kotlin.math.round(sp).coerceIn(18f, 36f)
                            onUpdateReadingPrefs(
                                reading.copy(
                                    lineSpacingSp = snapped,
                                    lineHeight = LineHeightOption.fromSpacingSp(snapped),
                                )
                            )
                        },
                        valueRange = 18f..36f,
                        steps = 17,
                        colors = SliderDefaults.colors(
                            thumbColor = colors.primary,
                            activeTrackColor = colors.primary,
                            inactiveTrackColor = colors.softSurface,
                        ),
                        modifier = Modifier.testTag("settings_line_spacing_slider"),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        LineHeightOption.entries.forEach { lh ->
                            val selected = kotlin.math.abs(reading.lineSpacingSp - lh.defaultSp) < 1f
                            SelectableOptionTile(
                                label = lh.label,
                                selected = selected,
                                onClick = {
                                    onUpdateReadingPrefs(
                                        reading.copy(
                                            lineHeight = lh,
                                            lineSpacingSp = lh.defaultSp,
                                        )
                                    )
                                },
                                fontSizeSp = 11,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Reading Width",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.textSecondary,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ReadingWidthOption.entries.forEach { rw ->
                            SelectableOptionTile(
                                label = rw.label,
                                selected = reading.readingWidth == rw,
                                onClick = { onUpdateReadingPrefs(reading.copy(readingWidth = rw)) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }

            // 4. Library & Data Section
            item {
                Spacer(modifier = Modifier.height(4.dp))
                SettingsGroupHeader(title = "Library & data")
                Spacer(modifier = Modifier.height(8.dp))

                SettingsSectionCard(
                    title = "Library Preferences",
                    icon = Icons.Rounded.AutoStories,
                ) {
                    Text(
                        text = "Default Layout",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.textSecondary,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        LibraryViewMode.entries.forEach { mode ->
                            val selected = preferences.libraryViewMode == mode
                            val icon = if (mode == LibraryViewMode.GRID) {
                                Icons.Rounded.GridView
                            } else {
                                Icons.AutoMirrored.Rounded.ViewList
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) colors.primary else colors.surfaceElevated,
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = if (selected) Color.Transparent else colors.border,
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onSetLibraryViewMode(mode) },
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        tint = if (selected) colors.primaryForeground else colors.textSecondary,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = mode.label,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                        color = if (selected) colors.primaryForeground else colors.textPrimary,
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Default Sorting",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.textSecondary,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        LibrarySortOption.entries.chunked(2).forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                pair.forEach { sort ->
                                    SelectableOptionTile(
                                        label = sort.label,
                                        selected = preferences.defaultLibrarySort == sort,
                                        onClick = { onSetLibrarySort(sort) },
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Storage & Backup Card
            item {
                SettingsSectionCard(
                    title = "Storage & Local Backup",
                    icon = Icons.Rounded.FolderCopy,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        StorageStatTile(
                            label = "Library Database",
                            value = formatReadableBytes(storageStats.databaseSizeBytes),
                            caption = "${storageStats.totalBooksCount} books stored",
                            modifier = Modifier.weight(1f),
                        )
                        StorageStatTile(
                            label = "Stored Images",
                            value = formatReadableBytes(storageStats.imageStorageBytes),
                            caption = "${storageStats.totalImagesCount} media files",
                            modifier = Modifier.weight(1f),
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Button(
                            onClick = onExportBackupJson,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.primary,
                                contentColor = colors.primaryForeground,
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .testTag("settings_export_backup"),
                        ) {
                            Icon(Icons.Rounded.FileDownload, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Export")
                        }
                        OutlinedButton(
                            onClick = onImportBackupJson,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, colors.border),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = colors.surfaceElevated,
                                contentColor = colors.primary,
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
                        text = "Tip: Individual books can also be exported as PDF, HTML, or TXT from Book Details.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary,
                    )

                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = colors.border)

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
                                tint = colors.error,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Start Empty", color = colors.error)
                        }
                    }
                }
            }

            // 5. Colophon: About AKHOR + Private & Personal Assurance
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = colors.surface,
                    border = BorderStroke(1.dp, colors.border),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            AkhorLogo(size = 44.dp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "AKHOR (অক্ষর) · v${BuildConfig.VERSION_NAME}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontFamily = resolveUiFontFamily(containsBengali = true),
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.textPrimary,
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = stringResource(R.string.tagline_bn) + " · " + stringResource(R.string.tagline_en),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontFamily = resolveUiFontFamily(containsBengali = true),
                                    color = colors.primary,
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "A calm personal room where stories are written, memories are preserved, and books are read.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary,
                        )
                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = colors.border)
                        Row(verticalAlignment = Alignment.Top) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = "Private library",
                                tint = colors.primary,
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Private & Personal",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.primary,
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = stringResource(R.string.privacy_statement),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textSecondary,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAuthorDialog) {
        var nameDraft by remember { mutableStateOf(preferences.authorDisplayName) }
        AkhorDialog(
            title = "Default Author Name",
            onDismissRequest = { showAuthorDialog = false },
            confirmText = "Save",
            onConfirm = {
                onSetAuthorName(nameDraft)
                showAuthorDialog = false
            },
        ) {
            OutlinedTextField(
                value = nameDraft,
                onValueChange = { nameDraft = it },
                label = { Text("Pen Name / Author") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }

    if (showClearConfirm) {
        AkhorDialog(
            title = "Clear Entire Library?",
            onDismissRequest = { showClearConfirm = false },
            confirmText = "Clear Library",
            isDestructive = true,
            onConfirm = {
                showClearConfirm = false
                onClearAllData()
            },
        ) {
            Text(
                "This removes all sample and saved books, entries, and bookmarks so you can begin with an empty bookshelf.",
                color = colors.textSecondary,
            )
        }
    }

    if (showSignOutConfirm) {
        AkhorDialog(
            title = "Sign out of Google?",
            onDismissRequest = { showSignOutConfirm = false },
            confirmText = "Sign Out",
            dismissText = "Stay Signed In",
            confirmTag = "settings_confirm_sign_out_button",
            onConfirm = {
                showSignOutConfirm = false
                onSignOut()
            },
        ) {
            Text(
                "You will continue in Guest Mode. Offline books remain on this device, and cloud sync pauses until you sign in again.",
                color = colors.textSecondary,
            )
        }
    }

    if (showSyncSelectionDialog) {
        SyncSelectionDialog(
            unsyncedBooks = unsyncedBooks,
            unsyncedEntries = unsyncedEntries,
            onDismiss = { showSyncSelectionDialog = false },
            onConfirmSync = { selectedBooks, selectedEntries ->
                showSyncSelectionDialog = false
                onSyncSelected(selectedBooks, selectedEntries)
            },
        )
    }

    showLockPinSetupDialog?.let { enabling ->
        LockPinSetupOrDisableDialog(
            isEnabling = enabling,
            onDismiss = { showLockPinSetupDialog = null },
            onConfirmEnable = onEnableLockWithPin,
            onConfirmDisable = onDisableLockWithPin,
        )
    }

    if (showChangePinDialog) {
        ChangeLockPinDialog(
            onDismiss = { showChangePinDialog = false },
            onConfirmChange = onChangeLockPin,
        )
    }

    if (showGallerySheet && mediaManager != null) {
        GalleryManagerSheet(
            uploadImages = galleryImages,
            mediaManager = mediaManager,
            onSaveCustomizedNewImage = onSaveGalleryImage,
            onUpdateCustomizedImage = onUpdateGalleryImage,
            onDeleteImage = onDeleteGalleryImage,
            onDismiss = { showGallerySheet = false },
        )
    }
}

@Composable
private fun SettingsAccountCard(
    authUser: AuthUser,
    isAuthBusy: Boolean,
    authError: String?,
    syncState: SyncUiState,
    onSignInWithGoogle: () -> Unit,
    onSignOut: () -> Unit,
    onSyncNow: () -> Unit,
    onVerifyWebQr: suspend (String, String) -> Result<Unit>,
    isLockEnabled: Boolean,
    onLoadDevices: suspend () -> Result<List<DeviceSessionDto>>,
    onRemoveDevice: suspend (String, String?) -> Result<Unit>,
) {
    val colors = AkhorTheme.colors
    var showQrScanner by remember { mutableStateOf(false) }
    var showDeviceManager by remember { mutableStateOf(false) }
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.border),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            if (authUser.isSignedIn) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AkhorUserAvatar(authUser = authUser, size = 48.dp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = authUser.effectiveName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (!authUser.email.isNullOrBlank()) {
                            Text(
                                text = authUser.email,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = colors.softSurface,
                        ) {
                            Text(
                                text = "Signed in with Google",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.primary,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = colors.surfaceElevated,
                    border = BorderStroke(1.dp, colors.border),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        val syncIcon = when (syncState.status) {
                            CloudSyncStatus.SYNCED -> Icons.Rounded.CloudDone
                            CloudSyncStatus.ERROR, CloudSyncStatus.GUEST_OFFLINE -> Icons.Rounded.CloudOff
                            else -> Icons.Rounded.CloudSync
                        }
                        val syncTitle = when (syncState.status) {
                            CloudSyncStatus.SYNCING -> "Syncing with cloud…"
                            CloudSyncStatus.SYNCED -> "Cloud Sync active"
                            CloudSyncStatus.ERROR -> "Sync paused (retry online)"
                            CloudSyncStatus.IDLE -> "Ready for Cloud Sync"
                            CloudSyncStatus.GUEST_OFFLINE -> "Offline-only"
                        }
                        val syncSubtitle = when {
                            syncState.status == CloudSyncStatus.ERROR && !syncState.lastError.isNullOrBlank() ->
                                syncState.lastError
                            syncState.lastSyncedAt > 0L ->
                                "Last synced ${formatRelativeDate(syncState.lastSyncedAt)}"
                            else -> "Tap Sync Now or sync individual books"
                        }
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (syncState.status == CloudSyncStatus.ERROR) {
                                        colors.warning.copy(alpha = 0.14f)
                                    } else {
                                        colors.softSurface
                                    }
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = syncIcon,
                                contentDescription = null,
                                tint = if (syncState.status == CloudSyncStatus.ERROR) colors.warning else colors.primary,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = syncTitle,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Medium,
                                color = colors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = syncSubtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = colors.softSurface,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(enabled = syncState.status != CloudSyncStatus.SYNCING) { onSyncNow() }
                                .testTag("settings_sync_now_button"),
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (syncState.status == CloudSyncStatus.SYNCING) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp,
                                        color = colors.primary,
                                    )
                                } else {
                                    Text(
                                        text = "Sync Now",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = colors.primary,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = { showDeviceManager = true },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, colors.border),
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                            .testTag("settings_device_management_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Devices,
                            contentDescription = null,
                            tint = colors.textPrimary,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Devices",
                            color = colors.textPrimary,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                        )
                    }

                    OutlinedButton(
                        onClick = { showQrScanner = true },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, colors.primary.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                            .testTag("settings_link_web_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.QrCodeScanner,
                            contentDescription = null,
                            tint = colors.primary,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Link Web",
                            color = colors.primary,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedButton(
                    onClick = onSignOut,
                    enabled = !isAuthBusy,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, colors.border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(42.dp)
                        .testTag("settings_sign_out_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Logout,
                        contentDescription = null,
                        tint = colors.textSecondary,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Sign out (Continue as Guest)",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.textPrimary,
                    )
                }
                if (showQrScanner) {
                    LinkWebQrScannerDialog(
                        onDismiss = { showQrScanner = false },
                        onVerifyQr = onVerifyWebQr,
                    )
                }
                if (showDeviceManager) {
                    DeviceManagementDialog(
                        isLockEnabled = isLockEnabled,
                        onDismiss = { showDeviceManager = false },
                        onLoadDevices = onLoadDevices,
                        onRemoveDevice = onRemoveDevice,
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(colors.softSurface),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Person,
                            contentDescription = null,
                            tint = colors.primary,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Guest Mode",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.textPrimary,
                        )
                        Text(
                            text = "Guest books stay private & offline on this device. Sign in with Google for Cloud Sync & Private Lock.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary,
                        )
                    }
                }

                if (!authError.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = colors.warning.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, colors.warning.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = authError,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textPrimary,
                            modifier = Modifier.padding(10.dp),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = onSignInWithGoogle,
                    enabled = !isAuthBusy,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.surfaceElevated,
                        contentColor = colors.textPrimary,
                    ),
                    border = BorderStroke(1.dp, colors.border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                        .testTag("settings_google_signin_button"),
                ) {
                    if (isAuthBusy) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = colors.primary,
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Connecting to Google…")
                    } else {
                        GoogleGMark(modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Sign in with Google",
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LiveReaderSpecimenCard(reading: ReadingPreferences) {
    val (bg, ink, borderTint) = when (reading.readingTheme) {
        ReadingTheme.LIGHT -> Triple(AkhorReaderLightBg, AkhorReaderLightText, AkhorReaderLightBorder)
        ReadingTheme.SEPIA -> Triple(AkhorSepiaBackground, AkhorSepiaText, AkhorSepiaBorder)
        ReadingTheme.DARK -> Triple(AkhorReaderDarkBg, AkhorReaderDarkText, AkhorReaderDarkBorder)
    }
    val previewSize = (reading.fontSizeSp * 0.82f).coerceIn(12f, 22f).sp
    val previewLineHeight = (reading.lineSpacingSp * 0.82f).coerceIn(16f, 28f).sp
    val sideInset = when (reading.readingWidth) {
        ReadingWidthOption.NARROW -> 22.dp
        ReadingWidthOption.COMFORTABLE -> 14.dp
        ReadingWidthOption.WIDE -> 8.dp
    }
    val bnFamily = resolveEditorialFontFamily(reading.fontFamily.fontKey, containsBengali = true)
    val enFamily = resolveEditorialFontFamily(reading.fontFamily.fontKey, containsBengali = false)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .border(1.dp, borderTint, RoundedCornerShape(14.dp))
            .padding(horizontal = sideInset, vertical = 14.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "নিজের লেখা, নিজের পৃথিবী",
                fontFamily = bnFamily,
                fontSize = previewSize,
                lineHeight = previewLineHeight,
                color = ink,
            )
            Text(
                text = "Every quiet page keeps a world alive.",
                fontFamily = enFamily,
                fontSize = (previewSize.value * 0.9f).sp,
                lineHeight = previewLineHeight,
                color = ink.copy(alpha = 0.78f),
            )
        }
    }
}

@Composable
private fun SettingsGroupHeader(title: String) {
    val colors = AkhorTheme.colors
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Medium,
        color = colors.textSecondary,
        modifier = Modifier.padding(start = 4.dp, top = 4.dp),
    )
}

@Composable
private fun SettingsGroupedCard(
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = AkhorTheme.colors
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.border),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp), content = content)
    }
}

@Composable
private fun SettingsActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    trailingContent: @Composable () -> Unit,
) {
    val colors = AkhorTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(colors.softSurface),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = colors.primary,
                modifier = Modifier.size(18.dp),
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Medium,
                color = colors.textPrimary,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        trailingContent()
    }
}

@Composable
private fun SettingsPillTag(text: String) {
    val colors = AkhorTheme.colors
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = colors.softSurface,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = colors.primary,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
        )
    }
}

@Composable
private fun StepperIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AkhorTheme.colors
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = colors.surfaceElevated,
        border = BorderStroke(1.dp, colors.border),
        modifier = modifier
            .size(30.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable { onClick() },
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = colors.textPrimary,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

@Composable
private fun SelectableOptionTile(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    fontSizeSp: Int = 12,
) {
    val colors = AkhorTheme.colors
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) colors.primary else colors.surfaceElevated,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) Color.Transparent else colors.border,
        ),
        modifier = modifier
            .height(38.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() },
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 8.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                fontSize = fontSizeSp.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                color = if (selected) colors.primaryForeground else colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun StorageStatTile(
    label: String,
    value: String,
    caption: String,
    modifier: Modifier = Modifier,
) {
    val colors = AkhorTheme.colors
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = colors.surfaceElevated,
        border = BorderStroke(1.dp, colors.border),
        modifier = modifier,
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = colors.primary,
                fontWeight = FontWeight.Medium,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = colors.textPrimary,
            )
            Text(
                text = caption,
                style = MaterialTheme.typography.labelSmall,
                color = colors.textSecondary,
            )
        }
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    icon: ImageVector,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = AkhorTheme.colors
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.border),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(colors.softSurface),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = colors.primary,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textPrimary,
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            content()
        }
    }
}

@Composable
private fun SyncSelectionDialog(
    unsyncedBooks: List<BookWithStats>,
    unsyncedEntries: List<WritingEntry>,
    onDismiss: () -> Unit,
    onConfirmSync: (Set<String>, Set<String>) -> Unit,
) {
    val colors = AkhorTheme.colors
    var selectedBookIds by remember(unsyncedBooks) {
        mutableStateOf(unsyncedBooks.map { it.book.id }.toSet())
    }
    var selectedEntryIds by remember(unsyncedEntries) {
        mutableStateOf(unsyncedEntries.map { it.id }.toSet())
    }
    val allSelected = selectedBookIds.size == unsyncedBooks.size &&
        selectedEntryIds.size == unsyncedEntries.size

    AkhorDialog(
        title = "Sync to Cloud",
        onDismissRequest = onDismiss,
        confirmText = "Sync",
        confirmEnabled = selectedBookIds.isNotEmpty() || selectedEntryIds.isNotEmpty(),
        confirmTag = "settings_sync_dialog_confirm",
        onConfirm = { onConfirmSync(selectedBookIds, selectedEntryIds) },
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Select books and scene notes to upload",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                    modifier = Modifier.weight(1f),
                )
                TextButton(
                    onClick = {
                        if (allSelected) {
                            selectedBookIds = emptySet()
                            selectedEntryIds = emptySet()
                        } else {
                            selectedBookIds = unsyncedBooks.map { it.book.id }.toSet()
                            selectedEntryIds = unsyncedEntries.map { it.id }.toSet()
                        }
                    },
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                ) {
                    Text(
                        text = if (allSelected) "Clear all" else "Select all",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.primary,
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 320.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (unsyncedBooks.isNotEmpty()) {
                    Text(
                        text = "Books",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.primary,
                    )
                    unsyncedBooks.forEach { item ->
                        val checked = item.book.id in selectedBookIds
                        SyncSelectionItemRow(
                            icon = Icons.Rounded.AutoStories,
                            title = item.book.title.ifBlank { "Untitled Book" },
                            subtitle = "${item.book.bookType.label} · ${if (item.book.userId == "local_user") "Guest offline" else "Pending sync"}",
                            checked = checked,
                            testTag = "sync_select_book_${item.book.id}",
                            onToggle = {
                                selectedBookIds = if (checked) {
                                    selectedBookIds - item.book.id
                                } else {
                                    selectedBookIds + item.book.id
                                }
                            },
                        )
                    }
                }

                if (unsyncedEntries.isNotEmpty()) {
                    if (unsyncedBooks.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(4.dp))
                    }
                    Text(
                        text = "Scene Notes",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.primary,
                    )
                    unsyncedEntries.forEach { entry ->
                        val checked = entry.id in selectedEntryIds
                        SyncSelectionItemRow(
                            icon = Icons.Rounded.Description,
                            title = entry.title.ifBlank { "Untitled ${entry.entryType.label}" },
                            subtitle = "${entry.entryType.label} · ${if (entry.userId == "local_user") "Guest offline" else "Pending sync"}",
                            checked = checked,
                            testTag = "sync_select_entry_${entry.id}",
                            onToggle = {
                                selectedEntryIds = if (checked) {
                                    selectedEntryIds - entry.id
                                } else {
                                    selectedEntryIds + entry.id
                                }
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SyncSelectionItemRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    testTag: String,
    onToggle: () -> Unit,
) {
    val colors = AkhorTheme.colors
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (checked) colors.softSurface.copy(alpha = 0.7f) else colors.surfaceElevated,
        border = BorderStroke(
            width = 1.dp,
            color = if (checked) colors.primary.copy(alpha = 0.45f) else colors.border,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { onToggle() }
            .testTag(testTag),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Checkbox(
                checked = checked,
                onCheckedChange = { onToggle() },
                colors = CheckboxDefaults.colors(
                    checkedColor = colors.primary,
                    checkmarkColor = colors.primaryForeground,
                    uncheckedColor = colors.textSecondary,
                ),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(colors.surface),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = colors.primary,
                    modifier = Modifier.size(16.dp),
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontFamily = resolveUiFontFamily(title.containsBengaliScript()),
                    fontWeight = FontWeight.Medium,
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
