package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// Brand & Literary Editorial Palette
val FolioIndigo = Color(0xFF3448A5)
val FolioRoyalPurple = Color(0xFF7552C8)
val FolioVibrantViolet = Color(0xFF8B5CF6)
val FolioSoftLavender = Color(0xFFEDE7FF)
val FolioWarmCoral = Color(0xFFFF7B72)
val FolioPeach = Color(0xFFFFF0E8)
val FolioGoldenAmber = Color(0xFFF4B942)
val FolioAmberSoft = Color(0xFFFFF6DC)
val FolioSoftMint = Color(0xFFDDF5E8)
val FolioMintAccent = Color(0xFF2E8B63)
val FolioSkyBlue = Color(0xFFDDEEFF)
val FolioSkyAccent = Color(0xFF2B6CB0)
val FolioCream = Color(0xFFFFF9F0)

// Light Mode Neutral Tokens
val FolioLightBackground = Color(0xFFF7F7FC)
val FolioLightSurface = Color(0xFFFFFFFF)
val FolioLightSurfaceVariant = Color(0xFFF0EFF8)
val FolioLightText = Color(0xFF242338)
val FolioLightSecondaryText = Color(0xFF77778A)
val FolioLightBorder = Color(0xFFEAEAF1)
val FolioLightError = Color(0xFFD64545)

// Dark Mode Atmospheric Tokens (deep charcoal-indigo, never harsh pure black)
val FolioDarkBackground = Color(0xFF14141F)
val FolioDarkSurface = Color(0xFF1E1E2E)
val FolioDarkElevatedSurface = Color(0xFF27273C)
val FolioDarkPrimary = Color(0xFFA78BFA)
val FolioDarkPrimarySoft = Color(0xFF2E2649)
val FolioDarkText = Color(0xFFF2F1FA)
val FolioDarkSecondaryText = Color(0xFFA3A3BA)
val FolioDarkBorder = Color(0xFF2F2F45)
val FolioDarkCoral = Color(0xFFFF8E85)
val FolioDarkPeachSoft = Color(0xFF382428)
val FolioDarkAmber = Color(0xFFF7C965)
val FolioDarkAmberSoft = Color(0xFF362D1D)
val FolioDarkMintSoft = Color(0xFF1D332B)
val FolioDarkMintAccent = Color(0xFF6CD3A3)
val FolioDarkSkySoft = Color(0xFF1D2C3F)
val FolioDarkSkyAccent = Color(0xFF79B8FF)
val FolioDarkCream = Color(0xFF191926)
val FolioDarkError = Color(0xFFFF8A8A)

// Reading Mode Paper Themes
val FolioReaderLightBg = Color(0xFFFFF9F0)
val FolioReaderLightChrome = Color(0xFFFFFFFF)
val FolioReaderLightText = Color(0xFF252436)
val FolioReaderLightSecondary = Color(0xFF727185)
val FolioReaderLightBorder = Color(0xFFEAE5DC)

val FolioSepiaBackground = Color(0xFFF4EBD6)
val FolioSepiaSurface = Color(0xFFECE0C5)
val FolioSepiaText = Color(0xFF3B2E22)
val FolioSepiaSecondaryText = Color(0xFF7A6856)
val FolioSepiaBorder = Color(0xFFDFD2B5)
val FolioSepiaAccent = Color(0xFFB57636)

val FolioReaderDarkBg = Color(0xFF171721)
val FolioReaderDarkChrome = Color(0xFF212130)
val FolioReaderDarkText = Color(0xFFE9E8F2)
val FolioReaderDarkSecondary = Color(0xFF9C9CB2)
val FolioReaderDarkBorder = Color(0xFF2D2D40)

// Curated Literary Book Cover Palette (rich, expressive, bookstore-inspired)
val LiteraryCoverColors: List<Pair<String, Color>> = listOf(
    "#3448A5" to Color(0xFF3448A5), // Deep Indigo
    "#7552C8" to Color(0xFF7552C8), // Royal Purple
    "#D95D67" to Color(0xFFD95D67), // Coral Rose
    "#2B6B63" to Color(0xFF2B6B63), // Deep Botanical Emerald
    "#C8823B" to Color(0xFFC8823B), // Warm Amber Ochre
    "#355C7D" to Color(0xFF355C7D), // Midnight Cerulean
    "#7B3E61" to Color(0xFF7B3E61), // Mulberry Plum
    "#5E4339" to Color(0xFF5E4339), // Espresso Leather
    "#4B5D7A" to Color(0xFF4B5D7A), // Slate Twilight
    "#2D3148" to Color(0xFF2D3148), // Ink Navy
)

// Rich Text Ink & Highlight Options
val EditorTextColorSwatches: List<Pair<String?, String>> = listOf(
    null to "Default",
    "#3448A5" to "Indigo",
    "#7552C8" to "Purple",
    "#D95D67" to "Coral",
    "#2E8B63" to "Emerald",
    "#B57636" to "Amber",
)

val EditorHighlightSwatches: List<Pair<String?, String>> = listOf(
    null to "None",
    "#FFF3C4" to "Golden Sun",
    "#EDE7FF" to "Soft Lavender",
    "#DDF5E8" to "Soft Mint",
    "#FFF0E8" to "Warm Peach",
    "#DDEEFF" to "Sky Wash",
)

@Immutable
data class FolioExtendedColors(
    val elevatedSurface: Color,
    val primarySoft: Color,
    val secondaryText: Color,
    val border: Color,
    val accent: Color,
    val success: Color,
    val indigo: Color,
    val royalPurple: Color,
    val violet: Color,
    val coral: Color,
    val peachSoft: Color,
    val amber: Color,
    val amberSoft: Color,
    val mintSoft: Color,
    val mintAccent: Color,
    val skySoft: Color,
    val skyAccent: Color,
    val writingPaper: Color,
    val heroStart: Color,
    val heroEnd: Color,
)

val LightExtendedColors = FolioExtendedColors(
    elevatedSurface = Color(0xFFFFFFFF),
    primarySoft = FolioSoftLavender,
    secondaryText = FolioLightSecondaryText,
    border = FolioLightBorder,
    accent = FolioGoldenAmber,
    success = FolioMintAccent,
    indigo = FolioIndigo,
    royalPurple = FolioRoyalPurple,
    violet = FolioVibrantViolet,
    coral = FolioWarmCoral,
    peachSoft = FolioPeach,
    amber = FolioGoldenAmber,
    amberSoft = FolioAmberSoft,
    mintSoft = FolioSoftMint,
    mintAccent = FolioMintAccent,
    skySoft = FolioSkyBlue,
    skyAccent = FolioSkyAccent,
    writingPaper = FolioCream,
    heroStart = FolioIndigo,
    heroEnd = FolioRoyalPurple,
)

val DarkExtendedColors = FolioExtendedColors(
    elevatedSurface = FolioDarkElevatedSurface,
    primarySoft = FolioDarkPrimarySoft,
    secondaryText = FolioDarkSecondaryText,
    border = FolioDarkBorder,
    accent = FolioDarkAmber,
    success = FolioDarkMintAccent,
    indigo = Color(0xFF6B80E5),
    royalPurple = Color(0xFF9F7AEA),
    violet = FolioDarkPrimary,
    coral = FolioDarkCoral,
    peachSoft = FolioDarkPeachSoft,
    amber = FolioDarkAmber,
    amberSoft = FolioDarkAmberSoft,
    mintSoft = FolioDarkMintSoft,
    mintAccent = FolioDarkMintAccent,
    skySoft = FolioDarkSkySoft,
    skyAccent = FolioDarkSkyAccent,
    writingPaper = FolioDarkCream,
    heroStart = Color(0xFF28357A),
    heroEnd = Color(0xFF4F348C),
)

fun parseHexColorOrNull(hex: String?): Color? {
    if (hex.isNullOrBlank()) return null
    return try {
        Color(android.graphics.Color.parseColor(hex))
    } catch (_: Exception) {
        null
    }
}

/**
 * Computes a complementary deeper shade for subtle gradient book covers and backdrops.
 */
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
