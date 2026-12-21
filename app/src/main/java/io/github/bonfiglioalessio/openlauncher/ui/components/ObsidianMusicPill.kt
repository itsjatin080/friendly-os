package io.github.bonfiglioalessio.openlauncher.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.bonfiglioalessio.openlauncher.R
import io.github.bonfiglioalessio.openlauncher.data.media.MediaPlaybackState
import io.github.bonfiglioalessio.openlauncher.ui.theme.ObsidianColors
import io.github.bonfiglioalessio.openlauncher.ui.theme.obsidianLiquidGlass

private val WAVEFORM_HEIGHTS = floatArrayOf(
    0.18f, 0.28f, 0.42f, 0.22f, 0.56f, 0.85f, 0.62f, 0.35f, 0.72f, 0.94f,
    0.48f, 0.78f, 0.90f, 0.52f, 0.30f, 0.64f, 0.45f, 0.24f, 0.58f, 0.38f,
    0.20f, 0.46f, 0.32f, 0.16f, 0.28f, 0.22f, 0.18f, 0.14f,
)

/**
 * Single wide frosted-glass music pill for Obsidian Home (Phone 2 reference).
 * Displays monochrome waveform bars and a crisp white play/pause button on the right,
 * wired to the real [MediaPlaybackState].
 */
@Composable
fun ObsidianMusicPill(
    state: MediaPlaybackState?,
    onTogglePlayPause: () -> Unit,
    onOpenApp: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val pillShape = RoundedCornerShape(999.dp)
    val isPlaying = state?.isPlaying == true
    val wavePhase = if (isPlaying) {
        rememberInfiniteTransition(label = "musicWave").animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 900),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "wavePhase",
        ).value
    } else {
        0.5f
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .height(54.dp)
            .obsidianLiquidGlass(pillShape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = true, color = ObsidianColors.LuminousWhite.copy(alpha = 0.14f)),
                onClick = onOpenApp,
            )
            .padding(start = 22.dp, end = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        // Monochrome waveform visualizer bars
        Canvas(
            modifier = Modifier
                .weight(1f)
                .height(26.dp),
        ) {
            val count = WAVEFORM_HEIGHTS.size
            val step = size.width / count.toFloat()
            val cy = size.height / 2f
            val activeCutoff = if (isPlaying) (count * 0.58f).toInt() else (count * 0.42f).toInt()

            for (i in 0 until count) {
                val x = i * step + step * 0.5f
                val pulse = if (isPlaying) (0.75f + 0.35f * kotlin.math.sin((i + wavePhase * 6f).toDouble()).toFloat()) else 1f
                val halfH = (size.height * 0.46f * WAVEFORM_HEIGHTS[i] * pulse).coerceAtLeast(2.dp.toPx())
                val color = if (i < activeCutoff) {
                    ObsidianColors.LuminousWhite.copy(alpha = if (isPlaying) 0.92f else 0.72f)
                } else {
                    ObsidianColors.SecondarySilver.copy(alpha = 0.35f)
                }
                drawLine(
                    color = color,
                    start = Offset(x, cy - halfH),
                    end = Offset(x, cy + halfH),
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round,
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(999.dp))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(bounded = true, color = ObsidianColors.LuminousWhite.copy(alpha = 0.2f)),
                    onClick = onTogglePlayPause,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(if (isPlaying) R.drawable.ic_pause else R.drawable.ic_play),
                contentDescription = stringResource(if (isPlaying) R.string.media_pause else R.string.media_play),
                tint = ObsidianColors.LuminousWhite,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}
