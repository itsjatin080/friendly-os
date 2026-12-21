package io.github.bonfiglioalessio.openlauncher.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Obsidian Launcher Design System tokens.
 * Monochrome OLED Pitch Black + Liquid Glass aesthetic.
 */
@Immutable
object ObsidianColors {
    /** OLED Pitch Black background. */
    val PitchBlack = Color(0xFF050505)

    /** Smoked Glass surface base color (use alpha 0.65f–0.80f). */
    val SmokedGlassBase = Color(0xFF1A1A1D)
    val SmokedGlass = SmokedGlassBase.copy(alpha = 0.72f)
    val SmokedGlassSubtle = SmokedGlassBase.copy(alpha = 0.65f)
    val SmokedGlassStrong = SmokedGlassBase.copy(alpha = 0.80f)

    /** Hairline Silver border base color (use 0.5.dp–1.dp at 0.25f–0.35f alpha). */
    val SilverBorderBase = Color(0xFF8E8E93)
    val HairlineBorder = SilverBorderBase.copy(alpha = 0.28f)
    val HairlineBorderStrong = SilverBorderBase.copy(alpha = 0.35f)
    val HairlineBorderSubtle = SilverBorderBase.copy(alpha = 0.25f)

    /** Primary text and active icons. */
    val LuminousWhite = Color(0xFFF5F5F7)

    /** Secondary silver text and inactive icons. */
    val SecondarySilver = Color(0xFF8E8E93)
}

@Immutable
object ObsidianTokens {
    val HairlineWidth = 0.7.dp
    val HairlineThin = 0.5.dp
    val HairlineBold = 1.dp
}

/**
 * Clean geometric sans-serif typography scale.
 * Uses system sans-serif fallback until Inter .ttf weights are bundled.
 */
val ObsidianTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Light,
        fontSize = 60.sp,
        lineHeight = 64.sp,
        letterSpacing = (-1.5).sp,
        color = ObsidianColors.LuminousWhite,
    ),
    displayMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Light,
        fontSize = 44.sp,
        lineHeight = 48.sp,
        letterSpacing = (-0.5).sp,
        color = ObsidianColors.LuminousWhite,
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Light,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        color = ObsidianColors.LuminousWhite,
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Light,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        color = ObsidianColors.LuminousWhite,
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Light,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        color = ObsidianColors.LuminousWhite,
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        color = ObsidianColors.LuminousWhite,
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 17.sp,
        lineHeight = 24.sp,
        color = ObsidianColors.LuminousWhite,
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        color = ObsidianColors.SecondarySilver,
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.4.sp,
        color = ObsidianColors.SecondarySilver,
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        color = ObsidianColors.LuminousWhite,
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.6.sp,
        color = ObsidianColors.SecondarySilver,
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 10.sp,
        lineHeight = 14.sp,
        letterSpacing = 1.2.sp,
        color = ObsidianColors.SecondarySilver,
    ),
)

private val ObsidianColorScheme = darkColorScheme(
    primary = ObsidianColors.LuminousWhite,
    onPrimary = ObsidianColors.PitchBlack,
    secondary = ObsidianColors.SecondarySilver,
    onSecondary = ObsidianColors.PitchBlack,
    background = ObsidianColors.PitchBlack,
    onBackground = ObsidianColors.LuminousWhite,
    surface = ObsidianColors.SmokedGlassBase,
    onSurface = ObsidianColors.LuminousWhite,
    surfaceVariant = ObsidianColors.SmokedGlass,
    onSurfaceVariant = ObsidianColors.SecondarySilver,
    outline = ObsidianColors.HairlineBorder,
    outlineVariant = ObsidianColors.HairlineBorderSubtle,
)

@Composable
fun ObsidianTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = ObsidianColorScheme,
        typography = ObsidianTypography,
        content = content,
    )
}
