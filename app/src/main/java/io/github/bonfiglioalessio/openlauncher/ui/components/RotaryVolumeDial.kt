package io.github.bonfiglioalessio.openlauncher.ui.components

import android.content.Context
import android.media.AudioManager
import android.os.Build
import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.bonfiglioalessio.openlauncher.ui.theme.ObsidianColors
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Curved semicircular rotary volume dial attached to the right edge of the Home screen.
 *
 * - Idle: whisper-thin curved silver edge handle.
 * - Active: slides inward via GPU `graphicsLayer` with spring() physics.
 * - Visuals: smoked-glass semicircular arc, radial tick marks, curved scrolling numbers,
 *   central pointer tick, XX% / VOL readout, and a minimal speaker glyph.
 * - Hardware: linked directly to Android AudioManager.STREAM_MUSIC.
 */
@Composable
fun RotaryVolumeDial(
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val view = LocalView.current
    val scope = rememberCoroutineScope()

    val audioManager = remember(context) {
        context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    }
    val maxVolume = remember(audioManager) {
        audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
    }

    var currentPercent by remember {
        val current = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
        mutableIntStateOf(((current.toFloat() / maxVolume) * 100f).roundToInt().coerceIn(0, 100))
    }
    var isActive by remember { mutableStateOf(false) }
    var autoHideJob by remember { mutableStateOf<Job?>(null) }

    // 0f = idle edge handle, 1f = expanded dial
    val expandProgress = remember { Animatable(0f) }

    fun scheduleAutoHide() {
        autoHideJob?.cancel()
        autoHideJob = scope.launch {
            delay(2_000L)
            isActive = false
            expandProgress.animateTo(
                targetValue = 0f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow,
                ),
            )
        }
    }

    fun activateDial() {
        val current = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
        currentPercent = ((current.toFloat() / maxVolume) * 100f).roundToInt().coerceIn(0, 100)
        isActive = true
        autoHideJob?.cancel()
        scope.launch {
            expandProgress.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = 0.82f,
                    stiffness = Spring.StiffnessMedium,
                ),
            )
        }
    }

    val dialWidthDp = 124.dp
    val hiddenOffsetPx = with(density) { 88.dp.toPx() }

    val numberPaintActive = remember {
        android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            color = ObsidianColors.LuminousWhite.toArgb()
            textAlign = android.graphics.Paint.Align.CENTER
            typeface = android.graphics.Typeface.create("sans-serif-light", android.graphics.Typeface.NORMAL)
        }
    }
    val numberPaintDim = remember {
        android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            color = ObsidianColors.SecondarySilver.toArgb()
            textAlign = android.graphics.Paint.Align.CENTER
            typeface = android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.NORMAL)
        }
    }
    val labelPaint = remember {
        android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            color = ObsidianColors.SecondarySilver.toArgb()
            textAlign = android.graphics.Paint.Align.CENTER
            letterSpacing = 0.14f
            typeface = android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.NORMAL)
        }
    }

    Box(
        modifier = modifier
            .fillMaxHeight(0.54f)
            .width(dialWidthDp)
            .graphicsLayer {
                translationX = hiddenOffsetPx * (1f - expandProgress.value)
            }
            .pointerInput(maxVolume) {
                var dragAccumulator = 0f
                val pxPerPercent = with(density) { 3.2.dp.toPx() }
                detectVerticalDragGestures(
                    onDragStart = {
                        activateDial()
                        dragAccumulator = 0f
                    },
                    onDragEnd = { scheduleAutoHide() },
                    onDragCancel = { scheduleAutoHide() },
                    onVerticalDrag = { change, dragAmount ->
                        change.consume()
                        dragAccumulator -= dragAmount
                        val stepDelta = (dragAccumulator / pxPerPercent).toInt()
                        if (stepDelta != 0) {
                            dragAccumulator -= stepDelta * pxPerPercent
                            val nextPercent = (currentPercent + stepDelta).coerceIn(0, 100)
                            if (nextPercent != currentPercent) {
                                currentPercent = nextPercent
                                val targetStreamVol = ((nextPercent / 100f) * maxVolume).roundToInt()
                                    .coerceIn(0, maxVolume)
                                audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, targetStreamVol, 0)
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
                                    view.performHapticFeedback(HapticFeedbackConstants.TEXT_HANDLE_MOVE)
                                }
                            }
                        }
                    },
                )
            },
        contentAlignment = Alignment.CenterEnd,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val p = expandProgress.value
            val cy = size.height / 2f
            val arcCenterX = size.width + 42.dp.toPx()
            val arcRadius = size.height * 0.44f

            // Idle whisper-thin curved silver handle on right edge
            if (p < 0.99f) {
                val handleAlpha = (1f - p) * 0.42f
                val handleHeight = 56.dp.toPx()
                drawLine(
                    color = ObsidianColors.SecondarySilver.copy(alpha = handleAlpha),
                    start = Offset(size.width - 3.dp.toPx(), cy - handleHeight / 2f),
                    end = Offset(size.width - 3.dp.toPx(), cy + handleHeight / 2f),
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round,
                )
            }

            if (p <= 0.02f) return@Canvas

            // Smoked-glass semicircular arc body
            val topLeft = Offset(arcCenterX - arcRadius, cy - arcRadius)
            val arcSize = Size(arcRadius * 2f, arcRadius * 2f)

            drawArc(
                color = ObsidianColors.SmokedGlassStrong.copy(alpha = 0.78f * p),
                startAngle = 122f,
                sweepAngle = 116f,
                useCenter = true,
                topLeft = topLeft,
                size = arcSize,
            )

            // Hairline silver border along the curved edge
            drawArc(
                color = ObsidianColors.HairlineBorderStrong.copy(alpha = 0.35f * p),
                startAngle = 122f,
                sweepAngle = 116f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = 0.8.dp.toPx(), cap = StrokeCap.Round),
            )

            // Radial tick marks & curved scrolling numbers around 180° (left-pointing center)
            val tickRadiusOuter = arcRadius - 6.dp.toPx()
            val tickRadiusInner = arcRadius - 12.dp.toPx()
            val numberRadius = arcRadius - 28.dp.toPx()

            numberPaintActive.textSize = 15.sp.toPx()
            numberPaintDim.textSize = 11.sp.toPx()
            labelPaint.textSize = 9.sp.toPx()

            // Draw ticks every 5% within +-25% of currentPercent
            val baseStep = (currentPercent / 5) * 5
            for (offsetStep in -5..5) {
                val value = baseStep + offsetStep * 5
                if (value !in 0..100) continue

                val delta = value - currentPercent
                val angleDeg = 180f + delta * 1.45f
                if (angleDeg < 126f || angleDeg > 234f) continue

                val rad = angleDeg * PI / 180.0
                val cosA = cos(rad).toFloat()
                val sinA = sin(rad).toFloat()

                val isCenter = kotlin.math.abs(delta) <= 2
                val tickAlpha = (1f - (kotlin.math.abs(delta) / 28f)).coerceIn(0.15f, 1f) * p

                drawLine(
                    color = if (isCenter) {
                        ObsidianColors.LuminousWhite.copy(alpha = 0.9f * p)
                    } else {
                        ObsidianColors.SecondarySilver.copy(alpha = 0.45f * tickAlpha)
                    },
                    start = Offset(arcCenterX + cosA * tickRadiusInner, cy + sinA * tickRadiusInner),
                    end = Offset(arcCenterX + cosA * tickRadiusOuter, cy + sinA * tickRadiusOuter),
                    strokeWidth = if (isCenter) 1.4.dp.toPx() else 0.8.dp.toPx(),
                    cap = StrokeCap.Round,
                )

                // Draw curved scrolling numbers every 5%
                val nx = arcCenterX + cosA * numberRadius
                val ny = cy + sinA * numberRadius + 4.dp.toPx()
                val paint = if (isCenter) numberPaintActive else numberPaintDim
                paint.alpha = (255 * tickAlpha).toInt().coerceIn(0, 255)
                drawContext.canvas.nativeCanvas.drawText(
                    value.toString(),
                    nx,
                    ny,
                    paint,
                )
            }

            // Tiny horizontal silver pointer tick at 180°
            val pointerX = arcCenterX - arcRadius
            drawLine(
                color = ObsidianColors.LuminousWhite.copy(alpha = 0.95f * p),
                start = Offset(pointerX - 5.dp.toPx(), cy),
                end = Offset(pointerX + 4.dp.toPx(), cy),
                strokeWidth = 1.5.dp.toPx(),
                cap = StrokeCap.Round,
            )

            // Clean XX% / VOL readout just inside the arc
            val readoutX = size.width - 28.dp.toPx()
            numberPaintActive.alpha = (255 * p).toInt().coerceIn(0, 255)
            labelPaint.alpha = (200 * p).toInt().coerceIn(0, 255)
            drawContext.canvas.nativeCanvas.drawText(
                "$currentPercent%",
                readoutX,
                cy - 2.dp.toPx(),
                numberPaintActive,
            )
            drawContext.canvas.nativeCanvas.drawText(
                "VOL",
                readoutX,
                cy + 12.dp.toPx(),
                labelPaint,
            )

            // Minimal speaker glyph at bottom of arc
            val speakerX = size.width - 28.dp.toPx()
            val speakerY = cy + arcRadius * 0.62f
            val speakerPath = Path().apply {
                moveTo(speakerX - 5.dp.toPx(), speakerY - 2.dp.toPx())
                lineTo(speakerX - 2.dp.toPx(), speakerY - 2.dp.toPx())
                lineTo(speakerX + 2.dp.toPx(), speakerY - 5.dp.toPx())
                lineTo(speakerX + 2.dp.toPx(), speakerY + 5.dp.toPx())
                lineTo(speakerX - 2.dp.toPx(), speakerY + 2.dp.toPx())
                lineTo(speakerX - 5.dp.toPx(), speakerY + 2.dp.toPx())
                close()
            }
            drawPath(
                path = speakerPath,
                color = ObsidianColors.SecondarySilver.copy(alpha = 0.85f * p),
                style = Stroke(width = 1.1.dp.toPx(), cap = StrokeCap.Round),
            )
        }
    }
}
