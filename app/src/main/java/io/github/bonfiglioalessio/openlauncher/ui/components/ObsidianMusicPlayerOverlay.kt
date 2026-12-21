package io.github.bonfiglioalessio.openlauncher.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.bonfiglioalessio.openlauncher.R
import io.github.bonfiglioalessio.openlauncher.data.media.MediaPlaybackState
import io.github.bonfiglioalessio.openlauncher.ui.theme.ObsidianColors
import io.github.bonfiglioalessio.openlauncher.ui.theme.obsidianLiquidGlass

private val PLAYER_WAVEFORM = floatArrayOf(
    0.20f, 0.35f, 0.55f, 0.30f, 0.72f, 0.90f, 0.62f, 0.40f, 0.78f, 0.95f,
    0.50f, 0.80f, 0.65f, 0.35f, 0.60f, 0.42f, 0.25f, 0.52f, 0.38f, 0.22f,
    0.45f, 0.30f, 0.18f, 0.26f,
)

/**
 * Expanded smoked-glass Now Playing overlay (Screen 07).
 * Displays large monochrome album art, real track/artist, waveform bar,
 * and real Previous / Play-Pause / Next controls.
 */
@Composable
fun ObsidianMusicPlayerOverlay(
    isVisible: Boolean,
    state: MediaPlaybackState?,
    onPrevious: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onNext: () -> Unit,
    onOpenApp: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (!isVisible) return
    BackHandler(onBack = onDismiss)

    val isPlaying = state?.isPlaying == true
    val monochromeFilter = remember {
        ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) })
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianColors.PitchBlack.copy(alpha = 0.96f))
            .clickable(onClick = onDismiss),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 28.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            // Large monochrome album art
            Box(
                modifier = Modifier
                    .size(240.dp)
                    .obsidianLiquidGlass(RoundedCornerShape(28.dp), strong = true)
                    .clickable(onClick = onOpenApp),
                contentAlignment = Alignment.Center,
            ) {
                val art = state?.artwork
                if (art != null) {
                    Image(
                        bitmap = art,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        colorFilter = monochromeFilter,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Icon(
                        painter = painterResource(R.drawable.ic_play),
                        contentDescription = null,
                        tint = ObsidianColors.SecondarySilver,
                        modifier = Modifier.size(48.dp),
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = state?.title?.ifBlank { "No Active Media" } ?: "No Active Media",
                    color = ObsidianColors.LuminousWhite,
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Light,
                    fontSize = 20.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = state?.artist?.ifBlank { "Tap to open player" } ?: "Tap to open player",
                    color = ObsidianColors.SecondarySilver,
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Normal,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            // Monochrome waveform
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(32.dp),
            ) {
                val count = PLAYER_WAVEFORM.size
                val step = size.width / count.toFloat()
                val cy = size.height / 2f
                val cutoff = if (isPlaying) (count * 0.55f).toInt() else (count * 0.35f).toInt()
                for (i in 0 until count) {
                    val x = i * step + step * 0.5f
                    val halfH = (size.height * 0.45f * PLAYER_WAVEFORM[i]).coerceAtLeast(2.dp.toPx())
                    drawLine(
                        color = if (i < cutoff) ObsidianColors.LuminousWhite else ObsidianColors.SecondarySilver.copy(alpha = 0.35f),
                        start = Offset(x, cy - halfH),
                        end = Offset(x, cy + halfH),
                        strokeWidth = 2.2.dp.toPx(),
                        cap = StrokeCap.Round,
                    )
                }
            }

            // Transport controls
            Row(
                horizontalArrangement = Arrangement.spacedBy(32.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_skip_previous),
                    contentDescription = "Previous",
                    tint = ObsidianColors.LuminousWhite,
                    modifier = Modifier
                        .size(32.dp)
                        .clickable(onClick = onPrevious),
                )
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .obsidianLiquidGlass(CircleShape, strong = true)
                        .clickable(onClick = onTogglePlayPause),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(if (isPlaying) R.drawable.ic_pause else R.drawable.ic_play),
                        contentDescription = if (isPlaying) "Pause" else "Play",
                        tint = ObsidianColors.LuminousWhite,
                        modifier = Modifier.size(24.dp),
                    )
                }
                Icon(
                    painter = painterResource(R.drawable.ic_skip_next),
                    contentDescription = "Next",
                    tint = ObsidianColors.LuminousWhite,
                    modifier = Modifier
                        .size(32.dp)
                        .clickable(onClick = onNext),
                )
            }

            // Home indicator bar
            Box(
                modifier = Modifier
                    .width(134.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(ObsidianColors.LuminousWhite.copy(alpha = 0.85f)),
            )
        }
    }
}
