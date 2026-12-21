package io.github.bonfiglioalessio.openlauncher.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.bonfiglioalessio.openlauncher.ui.theme.ObsidianColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Cold-launch state holder so the splash animation plays only once per app process.
 */
object ObsidianSplashState {
    var hasPlayedThisProcess: Boolean = false
}

/**
 * Minimal ~850ms OLED boot splash for Obsidian Launcher.
 * Draws two interlocking silver-white crescent arcs with radial inner tick marks
 * and a single glowing white dot node, then fades in widely-spaced "OBSIDIAN" text
 * and smoothly fades out to the Home screen.
 */
@Composable
fun ObsidianSplash(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val arcProgress = remember { Animatable(0f) }
    val wordmarkAlpha = remember { Animatable(0f) }
    val containerAlpha = remember { Animatable(1f) }

    LaunchedEffect(Unit) {
        // Phase 1: Interlocking crescent arcs rotate and lock together (~600ms)
        launch {
            arcProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
            )
        }
        // Phase 2: Fade in widely-spaced OBSIDIAN wordmark
        delay(280)
        launch {
            wordmarkAlpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
            )
        }
        // Brief hold so the locked mark reads cleanly (~850ms total before exit)
        delay(570)
        // Phase 3: Smooth fade out to Home
        containerAlpha.animateTo(
            targetValue = 0f,
            animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
        )
        ObsidianSplashState.hasPlayedThisProcess = true
        onFinished()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer { alpha = containerAlpha.value }
            .background(ObsidianColors.PitchBlack),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Canvas(modifier = Modifier.size(112.dp)) {
                val p = arcProgress.value
                val cx = size.width / 2f
                val cy = size.height / 2f
                val outerRadius = size.minDimension * 0.42f
                val innerRadius = size.minDimension * 0.31f
                val tickOuter = outerRadius - 6.dp.toPx()
                val tickInner = outerRadius - 12.dp.toPx()

                // Two interlocking crescent arcs rotating smoothly into lock
                val outerStart = -135f + (1f - p) * -90f
                val innerStart = 45f + (1f - p) * 90f

                drawArc(
                    color = ObsidianColors.LuminousWhite.copy(alpha = 0.92f * p.coerceAtLeast(0.15f)),
                    startAngle = outerStart,
                    sweepAngle = 210f * p.coerceAtLeast(0.1f),
                    useCenter = false,
                    topLeft = Offset(cx - outerRadius, cy - outerRadius),
                    size = Size(outerRadius * 2f, outerRadius * 2f),
                    style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round),
                )

                drawArc(
                    color = ObsidianColors.SecondarySilver.copy(alpha = 0.85f * p.coerceAtLeast(0.15f)),
                    startAngle = innerStart,
                    sweepAngle = 210f * p.coerceAtLeast(0.1f),
                    useCenter = false,
                    topLeft = Offset(cx - innerRadius, cy - innerRadius),
                    size = Size(innerRadius * 2f, innerRadius * 2f),
                    style = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round),
                )

                // Tiny radial inner tick marks along the outer ring
                val tickCount = 12
                for (i in 0 until tickCount) {
                    val angleDeg = i * (360f / tickCount) - 90f
                    val angleRad = angleDeg * PI / 180.0
                    val start = Offset(
                        x = cx + (cos(angleRad) * tickInner).toFloat(),
                        y = cy + (sin(angleRad) * tickInner).toFloat(),
                    )
                    val end = Offset(
                        x = cx + (cos(angleRad) * tickOuter).toFloat(),
                        y = cy + (sin(angleRad) * tickOuter).toFloat(),
                    )
                    drawLine(
                        color = ObsidianColors.SecondarySilver.copy(alpha = 0.35f * p),
                        start = start,
                        end = end,
                        strokeWidth = 0.8.dp.toPx(),
                        cap = StrokeCap.Round,
                    )
                }

                // Single glowing white dot node at the leading tip of the outer crescent
                val dotAngleRad = (outerStart + 210f * p.coerceAtLeast(0.1f)) * PI / 180.0
                val dotCenter = Offset(
                    x = cx + (cos(dotAngleRad) * outerRadius).toFloat(),
                    y = cy + (sin(dotAngleRad) * outerRadius).toFloat(),
                )
                drawCircle(
                    color = ObsidianColors.LuminousWhite.copy(alpha = 0.28f * p),
                    radius = 7.dp.toPx(),
                    center = dotCenter,
                )
                drawCircle(
                    color = ObsidianColors.LuminousWhite.copy(alpha = p),
                    radius = 2.6.dp.toPx(),
                    center = dotCenter,
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = "OBSIDIAN",
                color = ObsidianColors.LuminousWhite,
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Light,
                fontSize = 15.sp,
                letterSpacing = 8.sp,
                modifier = Modifier.graphicsLayer {
                    alpha = wordmarkAlpha.value
                    translationY = (1f - wordmarkAlpha.value) * 6.dp.toPx()
                },
            )
        }
    }
}
