package io.github.bonfiglioalessio.openlauncher.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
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
import kotlinx.coroutines.delay

/**
 * iPhone-style monochrome Dynamic Island pill centered near the top punch-hole camera.
 * Shows compact live media/status indicator, expands smoothly on tap with spring physics,
 * and auto-collapses after 4 seconds if untouched.
 */
@Composable
fun ObsidianDynamicIsland(
    mediaState: MediaPlaybackState?,
    onTogglePlayPause: () -> Unit,
    onOpenMediaApp: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    val expandAnim = remember { Animatable(0f) }

    LaunchedEffect(expanded) {
        expandAnim.animateTo(
            targetValue = if (expanded) 1f else 0f,
            animationSpec = spring(
                dampingRatio = 0.72f,
                stiffness = Spring.StiffnessMediumLow,
            ),
        )
        if (expanded) {
            delay(4_000L)
            expanded = false
        }
    }

    val p = expandAnim.value
    val isPlaying = mediaState?.isPlaying == true
    val pillShape = RoundedCornerShape(24.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(top = 6.dp),
        contentAlignment = Alignment.TopCenter,
    ) {
        Box(
            modifier = Modifier
                .graphicsLayer {
                    val s = 0.96f + 0.04f * p
                    scaleX = s
                    scaleY = s
                }
                .width(if (expanded) 280.dp else 128.dp)
                .height(if (expanded) 64.dp else 30.dp)
                .obsidianLiquidGlass(pillShape, strong = true)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = { expanded = !expanded },
                )
                .padding(horizontal = 14.dp),
            contentAlignment = Alignment.Center,
        ) {
            if (!expanded) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(
                                if (isPlaying) ObsidianColors.LuminousWhite
                                else ObsidianColors.SecondarySilver.copy(alpha = 0.55f),
                            ),
                    )
                    Text(
                        text = if (isPlaying && !mediaState?.title.isNullOrBlank()) {
                            mediaState?.title.orEmpty()
                        } else {
                            "OBSIDIAN"
                        },
                        color = ObsidianColors.LuminousWhite.copy(alpha = 0.88f),
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Normal,
                        fontSize = 10.sp,
                        letterSpacing = if (isPlaying) 0.2.sp else 2.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable(onClick = onOpenMediaApp),
                    ) {
                        Text(
                            text = mediaState?.title?.ifBlank { "Obsidian Live" } ?: "Obsidian Live",
                            color = ObsidianColors.LuminousWhite,
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.Normal,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = mediaState?.artist?.ifBlank { "No active media" } ?: "No active media",
                            color = ObsidianColors.SecondarySilver,
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.Normal,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        painter = painterResource(if (isPlaying) R.drawable.ic_pause else R.drawable.ic_play),
                        contentDescription = if (isPlaying) "Pause" else "Play",
                        tint = ObsidianColors.LuminousWhite,
                        modifier = Modifier
                            .size(22.dp)
                            .clickable(onClick = onTogglePlayPause),
                    )
                }
            }
        }
    }
}
