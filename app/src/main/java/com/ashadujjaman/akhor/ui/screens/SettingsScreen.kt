package com.ashadujjaman.akhor.ui.screens

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Collections
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.FolderCopy
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.VpnKey
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import com.ashadujjaman.akhor.BuildConfig
import com.ashadujjaman.akhor.R
import com.ashadujjaman.akhor.data.local.LocalMediaManager
import com.ashadujjaman.akhor.domain.model.AppPreferences
import com.ashadujjaman.akhor.domain.model.AppThemeMode
import com.ashadujjaman.akhor.domain.model.AuthUser
import com.ashadujjaman.akhor.domain.model.ImageAsset
import com.ashadujjaman.akhor.domain.model.LibrarySortOption
import com.ashadujjaman.akhor.domain.model.LibraryViewMode
import com.ashadujjaman.akhor.domain.model.LineHeightOption
import com.ashadujjaman.akhor.domain.model.ReadingFontOption
import com.ashadujjaman.akhor.domain.model.ReadingPreferences
import com.ashadujjaman.akhor.domain.model.ReadingTheme
import com.ashadujjaman.akhor.domain.model.ReadingWidthOption
import com.ashadujjaman.akhor.domain.model.StorageUsageStats
import com.ashadujjaman.akhor.ui.components.AkhorDialog
import com.ashadujjaman.akhor.ui.components.AkhorLogo
import com.ashadujjaman.akhor.ui.components.AkhorUserAvatar
import com.ashadujjaman.akhor.ui.components.ChangeLockPinDialog
import com.ashadujjaman.akhor.ui.components.GalleryManagerSheet
import com.ashadujjaman.akhor.ui.components.LockPinSetupOrDisableDialog
import com.ashadujjaman.akhor.ui.components.formatReadableBytes
import com.ashadujjaman.akhor.ui.theme.AkhorReaderDarkBg
import com.ashadujjaman.akhor.ui.theme.AkhorReaderLightBg
import com.ashadujjaman.akhor.ui.theme.AkhorSepiaBackground
import com.ashadujjaman.akhor.ui.theme.AkhorTheme
import com.ashadujjaman.akhor.ui.theme.resolveUiFontFamily

@OptIn(ExperimentalLayoutApi::class)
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
    var showLockPinSetupDialog by remember { mutableStateOf<Boolean?>(null) } // true=enable, false=disable
    var showChangePinDialog by remember { mutableStateOf(false) }
    var showGallerySheet by remember { mutableStateOf(false) }
    val reading = preferences.readingPreferences

    val chipColors = FilterChipDefaults.filterChipColors(
        selectedContainerColor = colors.primary,
        selectedLabelColor = colors.primaryForeground,
        containerColor = colors.surfaceElevated,
        labelColor = colors.textPrimary,
    )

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
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            item {
                Column {
                    Text(
                        text = "Settings",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Tailor your private reading room and writing studio.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary,
                    )
                }
            }

            // Optional Google Account Section
            item {
                SettingsSectionCard(
                    title = "Account (Optional)",
                    icon = Icons.Rounded.AccountCircle,
                ) {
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
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.textPrimary,
                                )
                                if (!authUser.email.isNullOrBlank()) {
                                    Text(
                                        text = authUser.email,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.textSecondary,
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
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
                        OutlinedButton(
                            onClick = onSignOut,
                            enabled = !isAuthBusy,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, colors.border),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp)
                                .testTag("settings_sign_out_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Logout,
                                contentDescription = null,
                                tint = colors.textPrimary,
                                modifier = Modifier.size(17.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Sign out (Continue as Guest)", color = colors.textPrimary)
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = colors.softSurface,
                                modifier = Modifier.size(44.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Person,
                                        contentDescription = null,
                                        tint = colors.primary,
                                        modifier = Modifier.size(22.dp),
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Guest Mode",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.textPrimary,
                                )
                                Text(
                                    text = "Sign in with Google anytime — your stories already work completely offline without logging in.",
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

            // Private Lock Mode Section (exclusively for signed-in Google users)
            item {
                SettingsSectionCard(
                    title = "Private Book Lock",
                    icon = if (preferences.isLockEnabled && authUser.isSignedIn) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
                ) {
                    if (!authUser.isSignedIn) {
                        Text(
                            text = "Exclusive to signed-in accounts. Sign in with Google above to set a PIN and lock private books inside My Library.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary,
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = colors.softSurface,
                            modifier = Modifier.testTag("settings_lock_login_required_badge"),
                        ) {
                            Text(
                                text = "Google Sign-In required to unlock this feature",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.primary,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            )
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Lock Mode",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.textPrimary,
                                )
                                Text(
                                    text = if (preferences.isLockEnabled) {
                                        "Active · PIN protects the Private category in My Library."
                                    } else {
                                        "Off · Turn on with a PIN to hide and lock Private books."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textSecondary,
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Switch(
                                checked = preferences.isLockEnabled,
                                onCheckedChange = { wantEnable ->
                                    showLockPinSetupDialog = wantEnable
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = colors.primaryForeground,
                                    checkedTrackColor = colors.primary,
                                    uncheckedThumbColor = colors.textSecondary,
                                    uncheckedTrackColor = colors.surfaceElevated,
                                    uncheckedBorderColor = colors.border,
                                ),
                                modifier = Modifier.testTag("settings_lock_mode_switch"),
                            )
                        }

                        if (preferences.isLockEnabled) {
                            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = colors.border)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { showChangePinDialog = true }
                                    .padding(vertical = 6.dp, horizontal = 4.dp)
                                    .testTag("settings_change_pin_row"),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(colors.softSurface),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.VpnKey,
                                            contentDescription = null,
                                            tint = colors.primary,
                                            modifier = Modifier.size(17.dp),
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = "Change Lock PIN",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = colors.textPrimary,
                                        )
                                        Text(
                                            text = "Update your 4–8 digit Private shelf PIN",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.textSecondary,
                                        )
                                    }
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = colors.textSecondary,
                                )
                            }
                        }
                    }
                }
            }

            // Personal Section
            item {
                SettingsSectionCard(
                    title = "Personal",
                    icon = Icons.Rounded.Person,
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
                                color = colors.textPrimary,
                            )
                            Text(
                                text = preferences.authorDisplayName.ifBlank { "Me" },
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary,
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = colors.softSurface,
                        ) {
                            Text(
                                text = "Edit",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.primary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                            )
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = colors.border)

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
                                    .background(colors.softSurface),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Bookmark,
                                    contentDescription = null,
                                    tint = colors.primary,
                                    modifier = Modifier.size(17.dp),
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Private Bookmarks & Notes",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.textPrimary,
                                )
                                Text(
                                    text = "$bookmarksCount saved passages",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.textSecondary,
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "Open bookmarks",
                            tint = colors.textSecondary,
                        )
                    }
                }
            }

            // Gallery Section (Upload Folder — available for both signed-in and guest writers)
            item {
                SettingsSectionCard(
                    title = "Gallery",
                    icon = Icons.Rounded.Collections,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(enabled = mediaManager != null) { showGallerySheet = true }
                            .padding(vertical = 8.dp, horizontal = 4.dp)
                            .testTag("settings_gallery_row"),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Pre-loaded Upload Folder",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.textPrimary,
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Load, crop, filter & save reusable images for chapters and covers (${galleryImages.size} saved).",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary,
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = colors.softSurface,
                        ) {
                            Text(
                                text = if (galleryImages.isEmpty()) "Open" else "${galleryImages.size} photos",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.primary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            )
                        }
                    }
                }
            }

            // Appearance Section
            item {
                SettingsSectionCard(
                    title = "Appearance",
                    icon = Icons.Rounded.Palette,
                ) {
                    Text(
                        text = "App Theme",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.textSecondary,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AppThemeMode.entries.forEach { mode ->
                            val selected = preferences.appThemeMode == mode
                            FilterChip(
                                selected = selected,
                                onClick = { onSetAppThemeMode(mode) },
                                label = { Text(mode.label) },
                                shape = RoundedCornerShape(12.dp),
                                colors = chipColors,
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = colors.border,
                                    selectedBorderColor = Color.Transparent,
                                ),
                                modifier = Modifier.testTag("settings_theme_${mode.name.lowercase()}"),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Reading Paper Theme",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.textSecondary,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ReadingTheme.entries.forEach { rt ->
                            val swatchColor = when (rt) {
                                ReadingTheme.LIGHT -> AkhorReaderLightBg
                                ReadingTheme.SEPIA -> AkhorSepiaBackground
                                ReadingTheme.DARK -> AkhorReaderDarkBg
                            }
                            val selected = reading.readingTheme == rt
                            FilterChip(
                                selected = selected,
                                onClick = { onUpdateReadingPrefs(reading.copy(readingTheme = rt)) },
                                leadingIcon = {
                                    Box(
                                        modifier = Modifier
                                            .size(14.dp)
                                            .clip(CircleShape)
                                            .background(swatchColor)
                                            .border(1.dp, colors.border, CircleShape)
                                    )
                                },
                                label = { Text(rt.label) },
                                shape = RoundedCornerShape(12.dp),
                                colors = chipColors,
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
            }

            // Reading Defaults Section
            item {
                SettingsSectionCard(
                    title = "Reading Defaults",
                    icon = Icons.AutoMirrored.Rounded.MenuBook,
                ) {
                    Text(
                        text = "Default Font Family",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.textSecondary,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        ReadingFontOption.entries.forEach { fontOpt ->
                            val selected = reading.fontFamily == fontOpt
                            FilterChip(
                                selected = selected,
                                onClick = { onUpdateReadingPrefs(reading.copy(fontFamily = fontOpt)) },
                                label = { Text(fontOpt.label) },
                                shape = RoundedCornerShape(12.dp),
                                colors = chipColors,
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = colors.border,
                                    selectedBorderColor = Color.Transparent,
                                ),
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
                            color = colors.textSecondary,
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = colors.softSurface,
                        ) {
                            Text(
                                text = "${reading.fontSizeSp.toInt()} sp",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.primary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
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
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { onUpdateReadingPrefs(reading.copy(fontSizeSp = (reading.fontSizeSp - 1.5f).coerceAtLeast(13f))) },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, colors.border),
                            modifier = Modifier.weight(1f),
                        ) { Text("A−") }
                        OutlinedButton(
                            onClick = { onUpdateReadingPrefs(reading.copy(fontSizeSp = 18f)) },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, colors.border),
                            modifier = Modifier.weight(1f),
                        ) { Text("Reset") }
                        OutlinedButton(
                            onClick = { onUpdateReadingPrefs(reading.copy(fontSizeSp = (reading.fontSizeSp + 1.5f).coerceAtMost(28f))) },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, colors.border),
                            modifier = Modifier.weight(1f),
                        ) { Text("A+") }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Line Spacing",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.textSecondary,
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = colors.softSurface,
                        ) {
                            Text(
                                text = "${reading.lineSpacingSp.toInt()} sp",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.primary,
                                modifier = Modifier
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                                    .testTag("settings_line_spacing_value"),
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
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = {
                                val nextSp = (reading.lineSpacingSp - 1f).coerceAtLeast(18f)
                                onUpdateReadingPrefs(
                                    reading.copy(
                                        lineSpacingSp = nextSp,
                                        lineHeight = LineHeightOption.fromSpacingSp(nextSp),
                                    )
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, colors.border),
                            modifier = Modifier.weight(1f).testTag("settings_line_spacing_minus"),
                        ) { Text("−1 sp") }
                        OutlinedButton(
                            onClick = {
                                onUpdateReadingPrefs(
                                    reading.copy(
                                        lineSpacingSp = LineHeightOption.NORMAL.defaultSp,
                                        lineHeight = LineHeightOption.NORMAL,
                                    )
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, colors.border),
                            modifier = Modifier.weight(1f),
                        ) { Text("Reset") }
                        OutlinedButton(
                            onClick = {
                                val nextSp = (reading.lineSpacingSp + 1f).coerceAtMost(36f)
                                onUpdateReadingPrefs(
                                    reading.copy(
                                        lineSpacingSp = nextSp,
                                        lineHeight = LineHeightOption.fromSpacingSp(nextSp),
                                    )
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, colors.border),
                            modifier = Modifier.weight(1f).testTag("settings_line_spacing_plus"),
                        ) { Text("+1 sp") }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        LineHeightOption.entries.forEach { lh ->
                            val selected = kotlin.math.abs(reading.lineSpacingSp - lh.defaultSp) < 1f
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    onUpdateReadingPrefs(
                                        reading.copy(
                                            lineHeight = lh,
                                            lineSpacingSp = lh.defaultSp,
                                        )
                                    )
                                },
                                label = { Text(lh.label) },
                                shape = RoundedCornerShape(12.dp),
                                colors = chipColors,
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = colors.border,
                                    selectedBorderColor = Color.Transparent,
                                ),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Reading Width",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.textSecondary,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ReadingWidthOption.entries.forEach { rw ->
                            val selected = reading.readingWidth == rw
                            FilterChip(
                                selected = selected,
                                onClick = { onUpdateReadingPrefs(reading.copy(readingWidth = rw)) },
                                label = { Text(rw.label) },
                                shape = RoundedCornerShape(12.dp),
                                colors = chipColors,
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
            }

            // Library Preferences Section
            item {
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
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        LibraryViewMode.entries.forEach { mode ->
                            val selected = preferences.libraryViewMode == mode
                            FilterChip(
                                selected = selected,
                                onClick = { onSetLibraryViewMode(mode) },
                                label = { Text(mode.label) },
                                shape = RoundedCornerShape(12.dp),
                                colors = chipColors,
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = colors.border,
                                    selectedBorderColor = Color.Transparent,
                                ),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Default Sorting",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.textSecondary,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        LibrarySortOption.entries.forEach { sort ->
                            val selected = preferences.defaultLibrarySort == sort
                            FilterChip(
                                selected = selected,
                                onClick = { onSetLibrarySort(sort) },
                                label = { Text(sort.label) },
                                shape = RoundedCornerShape(12.dp),
                                colors = chipColors,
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
            }

            // Storage & Local Backup Section
            item {
                SettingsSectionCard(
                    title = "Storage & Local Backup",
                    icon = Icons.Rounded.FolderCopy,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = colors.softSurface,
                            modifier = Modifier.weight(1f),
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "Library Database",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.primary,
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = formatReadableBytes(storageStats.databaseSizeBytes),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textPrimary,
                                )
                                Text(
                                    text = "${storageStats.totalBooksCount} books stored",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.textSecondary,
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = colors.creamNeutral,
                            modifier = Modifier.weight(1f),
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "Stored Images",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.primary,
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = formatReadableBytes(storageStats.imageStorageBytes),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textPrimary,
                                )
                                Text(
                                    text = "${storageStats.totalImagesCount} media files",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.textSecondary,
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
                        Button(
                            onClick = onImportBackupJson,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.softSurface,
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
                        text = "Tip: Individual books can also be exported as PDF, HTML, or TXT from each book's details menu.",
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

            // Privacy Statement Card
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = colors.softSurface,
                    border = BorderStroke(1.dp, colors.border),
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
                                .background(colors.primary.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = "Private library",
                                tint = colors.primary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Private & Personal",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.primary,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = stringResource(R.string.privacy_statement),
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textPrimary.copy(alpha = 0.88f),
                            )
                        }
                    }
                }
            }

            // Application Information Card
            item {
                SettingsSectionCard(
                    title = "Application Information",
                    icon = Icons.Rounded.Info,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        AkhorLogo(size = 48.dp)
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "AKHOR (অক্ষর) · v${BuildConfig.VERSION_NAME}",
                                style = MaterialTheme.typography.titleSmall,
                                fontFamily = resolveUiFontFamily(containsBengali = true),
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary,
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = stringResource(R.string.tagline_bn) + " · " + stringResource(R.string.tagline_en),
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = resolveUiFontFamily(containsBengali = true),
                                color = colors.primary,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "A peaceful personal world where stories are written, memories are preserved, and books are read.",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary,
                            )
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
private fun SettingsSectionCard(
    title: String,
    icon: ImageVector,
    content: @Composable () -> Unit,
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
                        .size(36.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(colors.softSurface),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = colors.primary,
                        modifier = Modifier.size(19.dp),
                    )
                }
                Spacer(modifier = Modifier.width(11.dp))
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
