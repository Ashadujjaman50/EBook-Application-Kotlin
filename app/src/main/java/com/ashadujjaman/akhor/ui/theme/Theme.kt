package com.ashadujjaman.akhor.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val AkhorLightColorScheme = lightColorScheme(
    primary = AkhorLightPrimary,
    onPrimary = AkhorLightPrimaryForeground,
    primaryContainer = AkhorLightSoftSurface,
    onPrimaryContainer = AkhorLightTextPrimary,
    secondary = AkhorLightSecondary,
    onSecondary = AkhorLightTextPrimary,
    secondaryContainer = AkhorLightSoftSurface,
    onSecondaryContainer = AkhorLightPrimary,
    tertiary = AkhorLightWarning,
    onTertiary = AkhorLightPrimaryForeground,
    background = AkhorLightBackground,
    onBackground = AkhorLightTextPrimary,
    surface = AkhorLightSurface,
    onSurface = AkhorLightTextPrimary,
    surfaceVariant = AkhorLightSurfaceElevated,
    onSurfaceVariant = AkhorLightTextSecondary,
    surfaceContainerLowest = AkhorLightSurface,
    surfaceContainerLow = AkhorLightBackground,
    surfaceContainer = AkhorLightSurface,
    surfaceContainerHigh = AkhorLightSurfaceElevated,
    surfaceContainerHighest = AkhorLightSoftSurface,
    outline = AkhorLightBorder,
    outlineVariant = AkhorLightBorder,
    error = AkhorLightError,
    onError = AkhorLightPrimaryForeground,
)

private val AkhorDarkColorScheme = darkColorScheme(
    primary = AkhorDarkPrimary,
    onPrimary = AkhorDarkPrimaryForeground,
    primaryContainer = AkhorDarkSoftSurface,
    onPrimaryContainer = AkhorDarkTextPrimary,
    secondary = AkhorDarkSecondary,
    onSecondary = AkhorDarkBackground,
    secondaryContainer = AkhorDarkSoftSurface,
    onSecondaryContainer = AkhorDarkPrimary,
    tertiary = AkhorDarkWarning,
    onTertiary = AkhorDarkBackground,
    background = AkhorDarkBackground,
    onBackground = AkhorDarkTextPrimary,
    surface = AkhorDarkSurface,
    onSurface = AkhorDarkTextPrimary,
    surfaceVariant = AkhorDarkSurfaceElevated,
    onSurfaceVariant = AkhorDarkTextSecondary,
    surfaceContainerLowest = AkhorDarkBackground,
    surfaceContainerLow = AkhorDarkSurface,
    surfaceContainer = AkhorDarkSurface,
    surfaceContainerHigh = AkhorDarkSurfaceElevated,
    surfaceContainerHighest = AkhorDarkSoftSurface,
    outline = AkhorDarkBorder,
    outlineVariant = AkhorDarkBorder,
    error = AkhorDarkError,
    onError = AkhorDarkBackground,
)

val AkhorShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

val LocalAkhorColors = staticCompositionLocalOf { LightAkhorColors }

object AkhorTheme {
    val colors: AkhorColors
        @Composable
        @ReadOnlyComposable
        get() = LocalAkhorColors.current
}

@Composable
fun AkhorTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) AkhorDarkColorScheme else AkhorLightColorScheme
    val akhorColors = if (darkTheme) DarkAkhorColors else LightAkhorColors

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

    CompositionLocalProvider(LocalAkhorColors provides akhorColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AkhorTypography,
            shapes = AkhorShapes,
            content = content,
        )
    }
}
