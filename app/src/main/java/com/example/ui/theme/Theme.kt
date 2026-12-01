package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val FolioLightColorScheme = lightColorScheme(
    primary = FolioIndigo,
    onPrimary = Color.White,
    primaryContainer = FolioSoftLavender,
    onPrimaryContainer = FolioIndigo,
    secondary = FolioRoyalPurple,
    onSecondary = Color.White,
    secondaryContainer = FolioPeach,
    onSecondaryContainer = Color(0xFF8A3A35),
    tertiary = FolioWarmCoral,
    onTertiary = Color.White,
    background = FolioLightBackground,
    onBackground = FolioLightText,
    surface = FolioLightSurface,
    onSurface = FolioLightText,
    surfaceVariant = FolioLightSurfaceVariant,
    onSurfaceVariant = FolioLightSecondaryText,
    outline = FolioLightBorder,
    outlineVariant = Color(0xFFE0DFEC),
    error = FolioLightError,
    onError = Color.White,
)

private val FolioDarkColorScheme = darkColorScheme(
    primary = FolioDarkPrimary,
    onPrimary = Color(0xFF1A1230),
    primaryContainer = FolioDarkPrimarySoft,
    onPrimaryContainer = FolioDarkPrimary,
    secondary = FolioDarkCoral,
    onSecondary = Color(0xFF2D1214),
    secondaryContainer = FolioDarkPeachSoft,
    onSecondaryContainer = FolioDarkCoral,
    tertiary = FolioDarkAmber,
    onTertiary = Color(0xFF2A200D),
    background = FolioDarkBackground,
    onBackground = FolioDarkText,
    surface = FolioDarkSurface,
    onSurface = FolioDarkText,
    surfaceVariant = FolioDarkElevatedSurface,
    onSurfaceVariant = FolioDarkSecondaryText,
    outline = FolioDarkBorder,
    outlineVariant = Color(0xFF29293D),
    error = FolioDarkError,
    onError = Color(0xFF2B1010),
)

val FolioShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

val LocalFolioColors = staticCompositionLocalOf { LightExtendedColors }

@Composable
fun FolioTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) FolioDarkColorScheme else FolioLightColorScheme
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = !darkTheme
                    isAppearanceLightNavigationBars = !darkTheme
                }
            }
        }
    }

    CompositionLocalProvider(LocalFolioColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = FolioTypography,
            shapes = FolioShapes,
            content = content
        )
    }
}
