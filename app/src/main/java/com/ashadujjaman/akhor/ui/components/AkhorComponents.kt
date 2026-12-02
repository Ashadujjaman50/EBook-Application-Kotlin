package com.ashadujjaman.akhor.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.CheckBox
import androidx.compose.material.icons.rounded.CheckBoxOutlineBlank
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.ashadujjaman.akhor.R
import com.ashadujjaman.akhor.domain.model.AuthUser
import com.ashadujjaman.akhor.domain.model.Book
import com.ashadujjaman.akhor.domain.model.BookStatus
import com.ashadujjaman.akhor.domain.model.BookWithStats
import com.ashadujjaman.akhor.domain.model.Chapter
import com.ashadujjaman.akhor.domain.model.RichContentUtils
import com.ashadujjaman.akhor.domain.model.SyncStatus
import com.ashadujjaman.akhor.domain.model.WritingEntry
import com.ashadujjaman.akhor.ui.theme.AkhorTheme
import com.ashadujjaman.akhor.ui.theme.containsBengaliScript
import com.ashadujjaman.akhor.ui.theme.resolveEditorialFontFamily
import com.ashadujjaman.akhor.ui.theme.resolveUiFontFamily

/**
 * AKHOR brand logo mark: stylized open book paired with Bengali 'অ' and botanical leaf crest.
 * Adapts cleanly between Light (#F5F5EF) and Deep Forest Dark / Sage surfaces.
 */
@Composable
fun AkhorLogo(
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    onSageBackground: Boolean = false,
) {
    val colors = AkhorTheme.colors
    val containerBg = when {
        onSageBackground -> Color.White.copy(alpha = 0.16f)
        colors.isDark -> colors.background
        else -> colors.background
    }
    val containerBorder = when {
        onSageBackground -> Color.White.copy(alpha = 0.28f)
        else -> colors.border
    }
    val markRes = if (onSageBackground || colors.isDark) {
        R.drawable.akhor_brand_mark_night
    } else {
        R.drawable.akhor_brand_mark
    }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = containerBg,
        border = BorderStroke(1.dp, containerBorder),
        modifier = modifier.size(size),
    ) {
        Box(
            modifier = Modifier.fillMaxSize().padding(4.dp),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(id = markRes),
                contentDescription = "AKHOR brand logo",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Composable
fun ThemeToggle(
    isDarkTheme: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = AkhorTheme.colors.textPrimary,
    containerColor: Color = AkhorTheme.colors.surface,
    borderColor: Color? = AkhorTheme.colors.border,
) {
    Surface(
        shape = CircleShape,
        color = containerColor,
        border = borderColor?.let { BorderStroke(1.dp, it) },
        modifier = modifier.size(44.dp),
    ) {
        IconButton(
            onClick = onToggle,
            modifier = Modifier.fillMaxSize().testTag("home_theme_toggle"),
        ) {
            Icon(
                imageVector = if (isDarkTheme) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                contentDescription = if (isDarkTheme) "Switch to Light Mode" else "Switch to Dark Mode",
                tint = tint,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
fun AkhorUserAvatar(
    authUser: AuthUser,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
) {
    val colors = AkhorTheme.colors
    Surface(
        shape = CircleShape,
        color = if (authUser.isSignedIn) colors.softSurface else colors.surfaceElevated,
        border = BorderStroke(1.dp, if (authUser.isSignedIn) colors.primary.copy(alpha = 0.45f) else colors.border),
        modifier = modifier.size(size),
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            if (authUser.isSignedIn && !authUser.photoUrl.isNullOrBlank()) {
                AsyncImage(
                    model = authUser.photoUrl,
                    contentDescription = authUser.effectiveName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize().clip(CircleShape),
                )
            } else if (authUser.isSignedIn) {
                Text(
                    text = authUser.effectiveName.firstOrNull()?.uppercaseChar()?.toString() ?: "A",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.primary,
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.Settings,
                    contentDescription = "Account & Settings",
                    tint = colors.textPrimary,
                    modifier = Modifier.size(size * 0.45f),
                )
            }
        }
    }
}

@Composable
fun AppHeader(
    isDarkTheme: Boolean,
    onOpenSearch: () -> Unit,
    onToggleTheme: () -> Unit,
    onOpenSettings: (() -> Unit)? = null,
    authUser: AuthUser = AuthUser(),
    modifier: Modifier = Modifier,
) {
    val colors = AkhorTheme.colors
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AkhorLogo(size = 42.dp)
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "AKHOR",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.4.sp,
                        color = colors.textPrimary,
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "অক্ষর",
                        style = MaterialTheme.typography.labelMedium,
                        fontFamily = resolveUiFontFamily(containsBengali = true),
                        fontWeight = FontWeight.SemiBold,
                        color = colors.primary,
                    )
                }
                Text(
                    text = "নিজের লেখা, নিজের পৃথিবী।",
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = resolveUiFontFamily(containsBengali = true),
                    color = colors.textSecondary,
                )
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = CircleShape,
                color = colors.surface,
                border = BorderStroke(1.dp, colors.border),
                modifier = Modifier.size(44.dp),
            ) {
                IconButton(
                    onClick = onOpenSearch,
                    modifier = Modifier.fillMaxSize().testTag("home_search_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "Search library and chapters",
                        tint = colors.textPrimary,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            ThemeToggle(
                isDarkTheme = isDarkTheme,
                onToggle = onToggleTheme,
            )
            if (onOpenSettings != null) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .clickable { onOpenSettings() }
                        .testTag("home_settings_button"),
                    contentAlignment = Alignment.Center,
                ) {
                    if (authUser.isSignedIn) {
                        AkhorUserAvatar(authUser = authUser, size = 44.dp)
                    } else {
                        Surface(
                            shape = CircleShape,
                            color = colors.surface,
                            border = BorderStroke(1.dp, colors.border),
                            modifier = Modifier.fillMaxSize(),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Settings,
                                    contentDescription = "Settings",
                                    tint = colors.textPrimary,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    onSearchAction: (() -> Unit)? = null,
    testTag: String = "search_bar_input",
) {
    val colors = AkhorTheme.colors
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = {
            Text(
                text = placeholder,
                color = colors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        singleLine = true,
        leadingIcon = {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = null,
                tint = colors.primary,
            )
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Clear search",
                        tint = colors.textSecondary,
                    )
                }
            }
        },
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { onSearchAction?.invoke() }),
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = colors.surface,
            unfocusedContainerColor = colors.surface,
            focusedBorderColor = colors.primary,
            unfocusedBorderColor = colors.border,
            focusedTextColor = colors.textPrimary,
            unfocusedTextColor = colors.textPrimary,
        ),
        modifier = modifier
            .fillMaxWidth()
            .testTag(testTag),
    )
}

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
) {
    val colors = AkhorTheme.colors
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = colors.primary,
            contentColor = colors.primaryForeground,
        ),
        contentPadding = contentPadding,
        modifier = modifier,
    ) {
        if (icon != null) {
            Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
        }
        Text(
            text = text,
            fontFamily = resolveUiFontFamily(text.containsBengaliScript()),
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
) {
    val colors = AkhorTheme.colors
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, colors.border),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = colors.softSurface.copy(alpha = 0.55f),
            contentColor = colors.primary,
        ),
        contentPadding = contentPadding,
        modifier = modifier,
    ) {
        if (icon != null) {
            Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
        }
        Text(
            text = text,
            fontFamily = resolveUiFontFamily(text.containsBengaliScript()),
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun EmptyState(
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    @DrawableRes illustrationResId: Int? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    actionTestTag: String? = null,
) {
    val colors = AkhorTheme.colors
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.border),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (illustrationResId != null) {
                Image(
                    painter = painterResource(id = illustrationResId),
                    contentDescription = title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(168.dp)
                        .clip(RoundedCornerShape(14.dp)),
                )
                Spacer(modifier = Modifier.height(18.dp))
            } else if (icon != null) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(colors.softSurface),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = colors.primary,
                        modifier = Modifier.size(28.dp),
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontFamily = resolveUiFontFamily(title.containsBengaliScript()),
                color = colors.textPrimary,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                fontFamily = resolveUiFontFamily(message.containsBengaliScript()),
                color = colors.textSecondary,
                textAlign = TextAlign.Center,
            )
            if (!actionLabel.isNullOrBlank() && onAction != null) {
                Spacer(modifier = Modifier.height(18.dp))
                PrimaryButton(
                    text = actionLabel,
                    icon = Icons.Rounded.Add,
                    onClick = onAction,
                    modifier = Modifier
                        .height(48.dp)
                        .then(if (actionTestTag != null) Modifier.testTag(actionTestTag) else Modifier),
                )
            }
        }
    }
}

@Composable
fun ContinueReadingCard(
    bookWithStats: BookWithStats,
    onContinue: () -> Unit,
    onOpenDetails: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AkhorTheme.colors
    val book = bookWithStats.book
    val lastChapter = bookWithStats.chapters.find { it.id == book.lastReadChapterId }
        ?: bookWithStats.chapters.firstOrNull()
    val progress = book.lastReadProgress.coerceIn(0f, 1f)
    val titleFont = resolveEditorialFontFamily(
        fontKey = if (book.title.containsBengaliScript()) "NOTO_SERIF_BENGALI" else "LORA_SERIF",
        containsBengali = book.title.containsBengaliScript(),
    )

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.border),
        shadowElevation = 2.dp,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable { onOpenDetails() }
            .testTag("continue_reading_card"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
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
                modifier = Modifier.width(84.dp),
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = colors.softSurface,
                ) {
                    Text(
                        text = "CONTINUE READING",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.primary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }

                Spacer(modifier = Modifier.height(7.dp))

                Text(
                    text = book.title,
                    fontFamily = titleFont,
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                if (lastChapter != null) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Ch. ${lastChapter.chapterNumber} · ${lastChapter.title}",
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = resolveUiFontFamily(lastChapter.title.containsBengaliScript()),
                        color = colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    LinearProgressIndicator(
                        progress = { if (progress > 0f) progress else 0.05f },
                        modifier = Modifier
                            .weight(1f)
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = colors.primary,
                        trackColor = colors.softSurface,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${(progress * 100).toInt()}%",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.textSecondary,
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = onContinue,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.primary,
                        contentColor = colors.primaryForeground,
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    modifier = Modifier
                        .height(38.dp)
                        .testTag("continue_reading_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Continue Reading", style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

enum class BookCloudSyncState {
    HIDDEN,
    SYNC_NEEDED,
    SYNCING,
    SYNCED,
}

fun resolveBookCloudSyncState(
    book: Book,
    isSignedIn: Boolean,
    signedInUid: String?,
    isBookSyncing: Boolean,
): BookCloudSyncState {
    if (!isSignedIn || signedInUid.isNullOrBlank() || signedInUid == "local_user") {
        return BookCloudSyncState.HIDDEN
    }
    if (isBookSyncing) return BookCloudSyncState.SYNCING
    val belongsToSignedInUser = book.userId == signedInUid
    return if (belongsToSignedInUser && book.syncStatus == SyncStatus.SYNCED) {
        BookCloudSyncState.SYNCED
    } else {
        BookCloudSyncState.SYNC_NEEDED
    }
}

@Composable
fun BookCloudSyncBadge(
    state: BookCloudSyncState,
    onSyncClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    size: Dp = 28.dp,
    cornerRadius: Dp = 14.dp,
    testTag: String? = null,
) {
    if (state == BookCloudSyncState.HIDDEN) return
    val colors = AkhorTheme.colors
    val shape = RoundedCornerShape(cornerRadius)
    val bgColor = when (state) {
        BookCloudSyncState.SYNCED -> colors.successSoft.copy(alpha = 0.96f)
        BookCloudSyncState.SYNC_NEEDED,
        BookCloudSyncState.SYNCING -> colors.surface.copy(alpha = 0.95f)
        BookCloudSyncState.HIDDEN -> Color.Transparent
    }
    val borderColor = when (state) {
        BookCloudSyncState.SYNCED -> colors.success.copy(alpha = 0.45f)
        BookCloudSyncState.SYNC_NEEDED -> colors.primary.copy(alpha = 0.35f)
        else -> colors.border
    }

    Surface(
        shape = shape,
        color = bgColor,
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = 2.dp,
        modifier = modifier
            .size(size)
            .clip(shape)
            .then(
                if (state == BookCloudSyncState.SYNC_NEEDED && onSyncClick != null) {
                    Modifier.clickable { onSyncClick() }
                } else {
                    Modifier
                }
            )
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
    ) {
        Box(contentAlignment = Alignment.Center) {
            when (state) {
                BookCloudSyncState.SYNCING -> {
                    CircularProgressIndicator(
                        modifier = Modifier.size(size * 0.52f),
                        strokeWidth = 2.dp,
                        color = colors.primary,
                    )
                }
                BookCloudSyncState.SYNCED -> {
                    Icon(
                        imageVector = Icons.Rounded.CloudDone,
                        contentDescription = "Synced to cloud",
                        tint = colors.success,
                        modifier = Modifier.size(size * 0.56f),
                    )
                }
                BookCloudSyncState.SYNC_NEEDED -> {
                    Icon(
                        imageVector = Icons.Rounded.Sync,
                        contentDescription = "Sync book to cloud",
                        tint = colors.primary,
                        modifier = Modifier.size(size * 0.56f),
                    )
                }
                BookCloudSyncState.HIDDEN -> Unit
            }
        }
    }
}

@Composable
fun BookCardGrid(
    bookWithStats: BookWithStats,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    badgeText: String? = bookWithStats.book.genre.label,
    cloudSyncState: BookCloudSyncState = BookCloudSyncState.HIDDEN,
    onSyncClick: (() -> Unit)? = null,
    testTag: String? = null,
) {
    val colors = AkhorTheme.colors
    val book = bookWithStats.book
    val titleFont = resolveEditorialFontFamily(
        fontKey = if (book.title.containsBengaliScript()) "NOTO_SERIF_BENGALI" else "LORA_SERIF",
        containsBengali = book.title.containsBengaliScript(),
    )

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.border),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
    ) {
        Column(modifier = Modifier.padding(11.dp)) {
            Box(modifier = Modifier.fillMaxWidth()) {
                BookCoverView(
                    title = book.title,
                    subtitle = book.subtitle,
                    authorName = book.authorName,
                    coverTemplate = book.coverTemplate,
                    coverColorHex = book.coverColorHex,
                    coverImageUri = book.coverImageUri,
                    compact = true,
                    badgeText = badgeText,
                    modifier = Modifier.fillMaxWidth(),
                )
                BookCloudSyncBadge(
                    state = cloudSyncState,
                    onSyncClick = onSyncClick,
                    size = 28.dp,
                    cornerRadius = 14.dp,
                    testTag = "library_book_sync_${book.id}",
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 7.dp, end = 7.dp),
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = book.title,
                fontFamily = titleFont,
                style = MaterialTheme.typography.titleSmall,
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "${bookWithStats.chapterCount} ch · ${bookWithStats.wordCount} words",
                style = MaterialTheme.typography.labelSmall,
                color = colors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (book.lastReadProgress > 0f) {
                Spacer(modifier = Modifier.height(7.dp))
                LinearProgressIndicator(
                    progress = { book.lastReadProgress.coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp)),
                    color = colors.primary,
                    trackColor = colors.softSurface,
                )
            }
        }
    }
}

@Composable
fun BookCardList(
    bookWithStats: BookWithStats,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    cloudSyncState: BookCloudSyncState = BookCloudSyncState.HIDDEN,
    onSyncClick: (() -> Unit)? = null,
    testTag: String? = null,
) {
    val colors = AkhorTheme.colors
    val book = bookWithStats.book
    val titleFont = resolveEditorialFontFamily(
        fontKey = if (book.title.containsBengaliScript()) "NOTO_SERIF_BENGALI" else "LORA_SERIF",
        containsBengali = book.title.containsBengaliScript(),
    )

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.border),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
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
                modifier = Modifier.width(64.dp),
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = book.genre.label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.secondary,
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        BookCloudSyncBadge(
                            state = cloudSyncState,
                            onSyncClick = onSyncClick,
                            size = 24.dp,
                            cornerRadius = 12.dp,
                            testTag = "library_book_sync_${book.id}",
                        )
                        Surface(
                            color = when (book.status) {
                                BookStatus.COMPLETED -> colors.successSoft
                                BookStatus.IN_PROGRESS -> colors.softSurface
                                else -> colors.creamNeutral
                            },
                            shape = RoundedCornerShape(20.dp),
                        ) {
                            Text(
                                text = book.status.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = when (book.status) {
                                    BookStatus.COMPLETED -> colors.success
                                    BookStatus.IN_PROGRESS -> colors.primary
                                    else -> colors.textSecondary
                                },
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = book.title,
                    fontFamily = titleFont,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (book.description.isNotBlank()) {
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = book.description,
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = resolveUiFontFamily(book.description.containsBengaliScript()),
                        color = colors.textSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "${bookWithStats.chapterCount} chapters · ${bookWithStats.wordCount} words · ${formatRelativeDate(book.updatedAt)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textSecondary,
                )
            }
        }
    }
}

@Composable
fun WritingEntryCard(
    entry: WritingEntry,
    isSelecting: Boolean,
    isSelected: Boolean,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onClick: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AkhorTheme.colors
    val previewText = RichContentUtils.toPlainText(entry.blocks)

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = colors.surface,
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) colors.primary else colors.border,
        ),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() },
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (isSelecting) {
                Icon(
                    imageVector = if (isSelected) Icons.Rounded.CheckBox else Icons.Rounded.CheckBoxOutlineBlank,
                    contentDescription = "Select entry",
                    tint = colors.primary,
                )
                Spacer(modifier = Modifier.width(10.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entry.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontFamily = resolveEditorialFontFamily(
                        if (entry.title.containsBengaliScript()) "NOTO_SERIF_BENGALI" else "LORA_SERIF",
                        entry.title.containsBengaliScript(),
                    ),
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (previewText.isNotBlank()) {
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = previewText,
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = resolveUiFontFamily(previewText.containsBengaliScript()),
                        color = colors.textSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(modifier = Modifier.height(5.dp))
                Text(
                    text = "${entry.entryType.label} · ${entry.wordCount} words · ${formatRelativeDate(entry.updatedAt)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.primary,
                )
            }

            if (!isSelecting) {
                IconButton(onClick = onMoveUp, enabled = canMoveUp) {
                    Icon(Icons.Rounded.ArrowUpward, contentDescription = "Move up", modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = onMoveDown, enabled = canMoveDown) {
                    Icon(Icons.Rounded.ArrowDownward, contentDescription = "Move down", modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        Icons.Rounded.DeleteOutline,
                        contentDescription = "Delete entry",
                        tint = colors.textSecondary,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}

@Composable
fun ChapterListItem(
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
    modifier: Modifier = Modifier,
) {
    val colors = AkhorTheme.colors
    var showMenu by remember { mutableStateOf(false) }
    val titleFont = resolveEditorialFontFamily(
        if (chapter.title.containsBengaliScript()) "NOTO_SERIF_BENGALI" else "LORA_SERIF",
        chapter.title.containsBengaliScript(),
    )

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.border),
        modifier = modifier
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
                color = if (chapter.isRead) colors.successSoft else colors.softSurface,
                modifier = Modifier.size(40.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = chapter.chapterNumber.toString().padStart(2, '0'),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (chapter.isRead) colors.success else colors.primary,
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
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    if (chapter.isRead) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Read",
                            tint = colors.success,
                            modifier = Modifier.size(15.dp),
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${chapter.wordCount} words · ${formatRelativeDate(chapter.updatedAt)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textSecondary,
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
                        tint = colors.primary,
                    )
                }
                Box {
                    IconButton(onClick = { showMenu = true }) {
                        Icon(
                            Icons.Rounded.MoreVert,
                            contentDescription = "Chapter actions",
                            tint = colors.textSecondary,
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
                            text = { Text("Delete", color = colors.error) },
                            onClick = { showMenu = false; onDelete() },
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AkhorDialog(
    title: String,
    onDismissRequest: () -> Unit,
    confirmText: String,
    onConfirm: () -> Unit,
    dismissText: String = "Cancel",
    isDestructive: Boolean = false,
    confirmEnabled: Boolean = true,
    confirmTag: String? = null,
    content: @Composable () -> Unit,
) {
    val colors = AkhorTheme.colors
    AlertDialog(
        onDismissRequest = onDismissRequest,
        containerColor = colors.surface,
        shape = RoundedCornerShape(20.dp),
        title = { Text(title, color = colors.textPrimary, fontWeight = FontWeight.SemiBold) },
        text = content,
        confirmButton = {
            Button(
                onClick = onConfirm,
                enabled = confirmEnabled,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isDestructive) colors.error else colors.primary,
                    contentColor = colors.primaryForeground,
                ),
                modifier = if (confirmTag != null) Modifier.testTag(confirmTag) else Modifier,
            ) {
                Text(confirmText)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismissRequest) {
                Text(dismissText, color = colors.textSecondary)
            }
        },
    )
}
