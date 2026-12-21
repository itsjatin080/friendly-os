package io.github.bonfiglioalessio.openlauncher.ui.components

import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.provider.Settings
import android.view.KeyEvent
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationManagerCompat
import io.github.bonfiglioalessio.openlauncher.R
import io.github.bonfiglioalessio.openlauncher.data.media.MediaPlaybackState
import io.github.bonfiglioalessio.openlauncher.ui.theme.ObsidianColors
import io.github.bonfiglioalessio.openlauncher.ui.theme.obsidianLiquidGlass
import kotlin.math.sin

private val WAVEFORM_HEIGHTS = floatArrayOf(
    0.18f, 0.28f, 0.42f, 0.22f, 0.56f, 0.85f, 0.62f, 0.35f, 0.72f, 0.94f,
    0.48f, 0.78f, 0.90f, 0.52f, 0.30f, 0.64f, 0.45f, 0.24f, 0.58f, 0.38f,
    0.20f, 0.46f, 0.32f, 0.16f,
)

/**
 * Single wide frosted-glass music pill for Obsidian Home.
 * Bound to real [MediaPlaybackState] with monochrome-filtered album art,
 * live waveform animation when playing, and 1-tap Notification Listener prompt if not yet enabled.
 */
@Composable
fun ObsidianMusicPill(
    state: MediaPlaybackState?,
    onTogglePlayPause: () -> Unit,
    onOpenApp: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val hasListenerAccess = remember(context, state) {
        runCatching {
            NotificationManagerCompat.getEnabledListenerPackages(context).contains(context.packageName)
        }.getOrDefault(false)
    }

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

    val monochromeFilter = remember {
        ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) })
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
                onClick = {
                    if (!hasListenerAccess) {
                        runCatching {
                            context.startActivity(
                                Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
                                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                            )
                        }
                    } else {
                        onOpenApp()
                    }
                },
            )
            .padding(start = 12.dp, end = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        if (!hasListenerAccess) {
            Text(
                text = "Tap to enable media",
                color = ObsidianColors.SecondarySilver,
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Normal,
                fontSize = 13.sp,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 10.dp),
            )
        } else {
            val art = state?.artwork
            if (art != null) {
                Image(
                    bitmap = art,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    colorFilter = monochromeFilter,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(ObsidianColors.SmokedGlassStrong),
                )
                Spacer(modifier = Modifier.width(10.dp))
            }

            if (state != null && state.title.isNotBlank()) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = state.title,
                        color = ObsidianColors.LuminousWhite,
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Normal,
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (state.artist.isNotBlank()) {
                        Text(
                            text = state.artist,
                            color = ObsidianColors.SecondarySilver,
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.Normal,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
            }

            // Monochrome waveform visualizer bars
            Canvas(
                modifier = Modifier
                    .then(if (state == null || state.title.isBlank()) Modifier.weight(1f) else Modifier.width(68.dp))
                    .height(24.dp),
            ) {
                val count = WAVEFORM_HEIGHTS.size
                val step = size.width / count.toFloat()
                val cy = size.height / 2f
                val activeCutoff = if (isPlaying) (count * 0.58f).toInt() else (count * 0.42f).toInt()

                for (i in 0 until count) {
                    val x = i * step + step * 0.5f
                    val pulse = if (isPlaying) (0.75f + 0.35f * sin((i + wavePhase * 6f).toDouble()).toFloat()) else 1f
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
                        strokeWidth = 1.8.dp.toPx(),
                        cap = StrokeCap.Round,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(999.dp))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(bounded = true, color = ObsidianColors.LuminousWhite.copy(alpha = 0.2f)),
                    onClick = {
                        if (state == null) {
                            runCatching {
                                val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
                                am?.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE))
                                am?.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE))
                            }
                        }
                        onTogglePlayPause()
                    },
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
