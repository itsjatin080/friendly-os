package io.github.bonfiglioalessio.openlauncher.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

/**
 * Real Liquid Glass modifier for Obsidian Launcher surfaces.
 * Uses a layered translucent vertical glass fill (top specular highlight -> smoked body -> subtle bottom reflection)
 * and a directional 0.8.dp hairline gradient border (bright silver-white at top fading to #8E8E93 at 25% alpha).
 * GPU-friendly with zero heavy CPU recomposition.
 */
fun Modifier.obsidianLiquidGlass(
    shape: Shape,
    strong: Boolean = false,
): Modifier {
    val bodyAlpha = if (strong) 0.72f else 0.58f
    val fillBrush = Brush.verticalGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.12f),
            ObsidianColors.SmokedGlassBase.copy(alpha = bodyAlpha),
            Color.White.copy(alpha = 0.04f),
        ),
    )
    val borderBrush = Brush.verticalGradient(
        colors = listOf(
            ObsidianColors.LuminousWhite.copy(alpha = 0.42f),
            ObsidianColors.SilverBorderBase.copy(alpha = 0.25f),
        ),
    )
    return this
        .clip(shape)
        .background(fillBrush)
        .border(0.8.dp, borderBrush, shape)
}

enum class ObsidianIconStyle(val label: String) {
    ORIGINAL("Original"),
    MONOCHROME_GRAYSCALE("Monochrome Grayscale"),
    OBSIDIAN_LINE("Obsidian Line"),
}

fun obsidianMonochromeColorFilter(): androidx.compose.ui.graphics.ColorFilter =
    androidx.compose.ui.graphics.ColorFilter.colorMatrix(
        androidx.compose.ui.graphics.ColorMatrix().apply { setToSaturation(0f) },
    )
