package com.ashadujjaman.akhor.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// Official AKHOR Light Theme — Sage & Cream
val AkhorLightBackground = Color(0xFFF5F5EF)
val AkhorLightPrimary = Color(0xFF596B58)
val AkhorLightPrimaryForeground = Color(0xFFFFFFFF)
val AkhorLightSecondary = Color(0xFF8EAA91)
val AkhorLightSoftSurface = Color(0xFFDCE5D8)
val AkhorLightSurface = Color(0xFFFFFFFF)
val AkhorLightSurfaceElevated = Color(0xFFFAFAF6)
val AkhorLightTextPrimary = Color(0xFF252B26)
val AkhorLightTextSecondary = Color(0xFF72786F)
val AkhorLightBorder = Color(0xFFE4E6DE)
val AkhorLightSuccess = Color(0xFF628468)
val AkhorLightWarning = Color(0xFFC18B53)
val AkhorLightError = Color(0xFFB9605D)

// Official AKHOR Dark Theme — Deep Forest & Sage
val AkhorDarkBackground = Color(0xFF18201B)
val AkhorDarkSurface = Color(0xFF242E27)
val AkhorDarkSurfaceElevated = Color(0xFF313C33)
val AkhorDarkPrimary = Color(0xFFA3B9A2)
val AkhorDarkPrimaryForeground = Color(0xFF18201B)
val AkhorDarkSecondary = Color(0xFF829B84)
val AkhorDarkSoftSurface = Color(0xFF344337)
val AkhorDarkTextPrimary = Color(0xFFD7E0D4)
val AkhorDarkTextSecondary = Color(0xFFA5B1A2)
val AkhorDarkBorder = Color(0xFF3B483D)
val AkhorDarkSuccess = Color(0xFF8EAA91)
val AkhorDarkWarning = Color(0xFFD3AA76)
val AkhorDarkError = Color(0xFFD17B75)

// Reading Mode Paper Themes (Independent of App Theme)
val AkhorReaderLightBg = Color(0xFFF5F5EF)
val AkhorReaderLightChrome = Color(0xFFFFFFFF)
val AkhorReaderLightText = Color(0xFF252B26)
val AkhorReaderLightSecondary = Color(0xFF72786F)
val AkhorReaderLightBorder = Color(0xFFE4E6DE)
val AkhorReaderLightAccent = Color(0xFF596B58)

val AkhorSepiaBackground = Color(0xFFF4EBD6)
val AkhorSepiaSurface = Color(0xFFECE0C5)
val AkhorSepiaText = Color(0xFF3B2E22)
val AkhorSepiaSecondaryText = Color(0xFF7A6856)
val AkhorSepiaBorder = Color(0xFFDFD2B5)
val AkhorSepiaAccent = Color(0xFF9E6E3B)

val AkhorReaderDarkBg = Color(0xFF18201B)
val AkhorReaderDarkChrome = Color(0xFF242E27)
val AkhorReaderDarkText = Color(0xFFD7E0D4)
val AkhorReaderDarkSecondary = Color(0xFFA5B1A2)
val AkhorReaderDarkBorder = Color(0xFF3B483D)
val AkhorReaderDarkAccent = Color(0xFFA3B9A2)

// Curated Literary Book Cover Palette — Botanical, Earthy, Sage & Linen Tones
val LiteraryCoverColors: List<Pair<String, Color>> = listOf(
    "#596B58" to Color(0xFF596B58), // Signature Sage
    "#3F5443" to Color(0xFF3F5443), // Deep Forest Moss
    "#6D8470" to Color(0xFF6D8470), // Eucalyptus Leaf
    "#4B645A" to Color(0xFF4B645A), // Pine Slate
    "#8B6F52" to Color(0xFF8B6F52), // Warm Cedar Bark
    "#A67C52" to Color(0xFFA67C52), // Sandalwood Ochre
    "#9E5A58" to Color(0xFF9E5A58), // Terracotta Rose
    "#5E574E" to Color(0xFF5E574E), // Linen Umber
    "#4E6163" to Color(0xFF4E6163), // River Pebble
    "#2E3C33" to Color(0xFF2E3C33), // Midnight Forest
)

// Curated Cover Title Ink Palette (for Cover Photo & Stylized Book Covers)
val CoverTitleTextColors: List<Pair<String, Color>> = listOf(
    "#FFFDF9" to Color(0xFFFFFDF9), // Warm Ivory (Default)
    "#FFFFFF" to Color(0xFFFFFFFF), // Pure White
    "#E5E7EB" to Color(0xFFE5E7EB), // Silver Pewter
    "#F4D58D" to Color(0xFFF4D58D), // Antiqued Gold Foil
    "#FFE066" to Color(0xFFFFE066), // Sunlit Gold
    "#FF9F68" to Color(0xFFFF9F68), // Sunset Apricot
    "#F2C6C2" to Color(0xFFF2C6C2), // Soft Rose
    "#E86A58" to Color(0xFFE86A58), // Vermilion Coral
    "#C0392B" to Color(0xFFC0392B), // Crimson Ink
    "#D7A1F9" to Color(0xFFD7A1F9), // Soft Lavender
    "#DCE5D8" to Color(0xFFDCE5D8), // Mist Sage
    "#64DFDF" to Color(0xFF64DFDF), // Teal Mist
    "#BCE0FD" to Color(0xFFBCE0FD), // Moonlight Blue
    "#4EA8DE" to Color(0xFF4EA8DE), // Cerulean Blue
    "#596B58" to Color(0xFF596B58), // Signature Sage Ink
    "#8B5E3C" to Color(0xFF8B5E3C), // Chestnut Bark
    "#252B26" to Color(0xFF252B26), // Deep Charcoal Ink
    "#141915" to Color(0xFF141915), // Midnight Ink
)

fun extractCoverBgHex(storedColorHex: String?): String {
    val part = storedColorHex?.trim().orEmpty().substringBefore("|").trim()
    return part.ifBlank { "#596B58" }
}

fun extractCoverTitleHex(storedColorHex: String?): String? {
    val raw = storedColorHex?.trim().orEmpty()
    if (!raw.contains("|")) return null
    return raw.substringAfter("|").trim().takeIf { it.isNotBlank() }
}

fun encodeCoverColorHex(bgHex: String, titleHex: String?): String {
    val cleanBg = extractCoverBgHex(bgHex)
    val cleanTitle = titleHex?.trim()?.takeIf { it.isNotBlank() }
    return if (cleanTitle == null || cleanTitle.equals("#FFFDF9", ignoreCase = true)) {
        cleanBg
    } else {
        "$cleanBg|$cleanTitle"
    }
}

// Rich Text Ink & Highlight Options (harmonized with Sage & Cream paper)
val EditorTextColorSwatches: List<Pair<String?, String>> = listOf(
    null to "Default",
    "#596B58" to "Sage",
    "#3F5443" to "Forest",
    "#8B6F52" to "Cedar",
    "#B9605D" to "Terracotta",
    "#4E6163" to "Slate",
)

val EditorHighlightSwatches: List<Pair<String?, String>> = listOf(
    null to "None",
    "#DCE5D8" to "Sage Mist",
    "#F2ECD8" to "Warm Parchment",
    "#EFE3D2" to "Sandstone",
    "#EEDDDA" to "Soft Clay",
    "#E1EAE6" to "Dew Tint",
)

@Immutable
data class AkhorColors(
    val isDark: Boolean,
    val background: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val primary: Color,
    val primaryForeground: Color,
    val secondary: Color,
    val accent: Color,
    val softSurface: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val border: Color,
    val success: Color,
    val warning: Color,
    val error: Color,
    // Derived semantic surface tones
    val writingPaper: Color,
    val heroStart: Color,
    val heroEnd: Color,
    val successSoft: Color,
    val warningSoft: Color,
    val errorSoft: Color,
    val creamNeutral: Color,
)

val LightAkhorColors = AkhorColors(
    isDark = false,
    background = AkhorLightBackground,
    surface = AkhorLightSurface,
    surfaceElevated = AkhorLightSurfaceElevated,
    primary = AkhorLightPrimary,
    primaryForeground = AkhorLightPrimaryForeground,
    secondary = AkhorLightSecondary,
    accent = AkhorLightSecondary,
    softSurface = AkhorLightSoftSurface,
    textPrimary = AkhorLightTextPrimary,
    textSecondary = AkhorLightTextSecondary,
    border = AkhorLightBorder,
    success = AkhorLightSuccess,
    warning = AkhorLightWarning,
    error = AkhorLightError,
    writingPaper = Color(0xFFFAF9F4),
    heroStart = Color(0xFF596B58),
    heroEnd = Color(0xFF475846),
    successSoft = Color(0xFFE1ECE2),
    warningSoft = Color(0xFFF3E8DA),
    errorSoft = Color(0xFFF4E2E1),
    creamNeutral = Color(0xFFEDEFE7),
)

val DarkAkhorColors = AkhorColors(
    isDark = true,
    background = AkhorDarkBackground,
    surface = AkhorDarkSurface,
    surfaceElevated = AkhorDarkSurfaceElevated,
    primary = AkhorDarkPrimary,
    primaryForeground = AkhorDarkPrimaryForeground,
    secondary = AkhorDarkSecondary,
    accent = AkhorDarkPrimary,
    softSurface = AkhorDarkSoftSurface,
    textPrimary = AkhorDarkTextPrimary,
    textSecondary = AkhorDarkTextSecondary,
    border = AkhorDarkBorder,
    success = AkhorDarkSuccess,
    warning = AkhorDarkWarning,
    error = AkhorDarkError,
    writingPaper = Color(0xFF1D2620),
    heroStart = Color(0xFF28372C),
    heroEnd = Color(0xFF1E2922),
    successSoft = Color(0xFF2B3D30),
    warningSoft = Color(0xFF3A3124),
    errorSoft = Color(0xFF3D2928),
    creamNeutral = Color(0xFF28332B),
)

fun parseHexColorOrNull(hex: String?): Color? {
    if (hex.isNullOrBlank()) return null
    return try {
        Color(android.graphics.Color.parseColor(hex))
    } catch (_: Exception) {
        null
    }
}

fun Color.darkenBy(factor: Float = 0.24f): Color {
    val mult = (1f - factor).coerceIn(0f, 1f)
    return Color(
        red = red * mult,
        green = green * mult,
        blue = blue * mult,
        alpha = alpha,
    )
}

fun Color.lightenBy(factor: Float = 0.20f): Color {
    val amt = factor.coerceIn(0f, 1f)
    return Color(
        red = red + (1f - red) * amt,
        green = green + (1f - green) * amt,
        blue = blue + (1f - blue) * amt,
        alpha = alpha,
    )
}
