package io.github.bonfiglioalessio.openlauncher.ui.components

import android.os.Build
import android.view.HapticFeedbackConstants
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.bonfiglioalessio.openlauncher.ui.theme.ObsidianColors
import io.github.bonfiglioalessio.openlauncher.ui.theme.ObsidianTokens
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Curved semicircular translucent smoked-glass A–Z Slide Bar for the Apps screen.
 * Highlights the active letter in #F5F5F7 beside a tiny horizontal silver pointer tick
 * and triggers crisp haptic ticks when scrubbing letters.
 */
@Composable
fun ObsidianSlideBar(
    letters: List<Char>,
    activeIndex: Int,
    onLetterSelected: (Int, Char) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (letters.isEmpty()) return

    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val view = LocalView.current

    var lastReportedIndex by remember { mutableIntStateOf(activeIndex.coerceIn(0, letters.lastIndex)) }

    val activePaint = remember {
        android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            color = ObsidianColors.LuminousWhite.toArgb()
            textAlign = android.graphics.Paint.Align.CENTER
            typeface = android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.NORMAL)
        }
    }
    val inactivePaint = remember {
        android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            color = ObsidianColors.SecondarySilver.toArgb()
            textAlign = android.graphics.Paint.Align.CENTER
            typeface = android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.NORMAL)
        }
    }

    Box(
        modifier = modifier
            .fillMaxHeight(0.62f)
            .width(68.dp)
            .pointerInput(letters) {
                detectVerticalDragGestures(
                    onDragStart = { offset ->
                        val fraction = (offset.y / size.height.coerceAtLeast(1)).coerceIn(0f, 1f)
                        val idx = (fraction * letters.lastIndex).roundToInt().coerceIn(0, letters.lastIndex)
                        lastReportedIndex = idx
                        onLetterSelected(idx, letters[idx])
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    },
                    onVerticalDrag = { change, _ ->
                        change.consume()
                        val fraction = (change.position.y / size.height.coerceAtLeast(1)).coerceIn(0f, 1f)
                        val idx = (fraction * letters.lastIndex).roundToInt().coerceIn(0, letters.lastIndex)
                        if (idx != lastReportedIndex) {
                            lastReportedIndex = idx
                            onLetterSelected(idx, letters[idx])
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
                                view.performHapticFeedback(HapticFeedbackConstants.TEXT_HANDLE_MOVE)
                            }
                        }
                    },
                )
            },
        contentAlignment = Alignment.CenterEnd,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cy = size.height / 2f
            val arcCenterX = size.width + 58.dp.toPx()
            val arcRadius = size.height * 0.48f

            val topLeft = Offset(arcCenterX - arcRadius, cy - arcRadius)
            val arcSize = Size(arcRadius * 2f, arcRadius * 2f)

            // Smoked-glass semicircular rail
            drawArc(
                color = ObsidianColors.SmokedGlass,
                startAngle = 128f,
                sweepAngle = 104f,
                useCenter = true,
                topLeft = topLeft,
                size = arcSize,
            )

            // Hairline silver border
            drawArc(
                color = ObsidianColors.HairlineBorder,
                startAngle = 128f,
                sweepAngle = 104f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = ObsidianTokens.HairlineWidth.toPx(), cap = StrokeCap.Round),
            )

            activePaint.textSize = 13.sp.toPx()
            inactivePaint.textSize = 10.sp.toPx()

            val clampedActive = activeIndex.coerceIn(0, letters.lastIndex)
            val letterRadius = arcRadius - 20.dp.toPx()

            // Draw letters curved along the arc
            val count = letters.size
            for (i in 0 until count) {
                val t = if (count == 1) 0.5f else i.toFloat() / (count - 1).toFloat()
                val angleDeg = 134f + t * 92f
                val rad = angleDeg * PI / 180.0
                val cosA = cos(rad).toFloat()
                val sinA = sin(rad).toFloat()

                val isSelected = i == clampedActive
                val lx = arcCenterX + cosA * letterRadius
                val ly = cy + sinA * letterRadius + 4.dp.toPx()

                val distFromActive = abs(i - clampedActive)
                val alpha = if (isSelected) 255 else (210 - distFromActive * 18).coerceIn(85, 210)
                val paint = if (isSelected) activePaint else inactivePaint
                paint.alpha = alpha

                drawContext.canvas.nativeCanvas.drawText(
                    letters[i].toString(),
                    lx,
                    ly,
                    paint,
                )

                // Tiny horizontal silver pointer tick beside active letter
                if (isSelected) {
                    val tickOuterX = arcCenterX + cosA * (arcRadius - 3.dp.toPx())
                    val tickInnerX = arcCenterX + cosA * (arcRadius - 9.dp.toPx())
                    val tickY = cy + sinA * arcRadius
                    drawLine(
                        color = ObsidianColors.LuminousWhite,
                        start = Offset(tickInnerX, tickY),
                        end = Offset(tickOuterX, tickY),
                        strokeWidth = 1.4.dp.toPx(),
                        cap = StrokeCap.Round,
                    )
                }
            }
        }
    }
}

/**
 * Subtle smoked-glass focus pill modifier for the currently selected/focused app row.
 */
fun Modifier.obsidianFocusedAppPill(): Modifier {
    val shape = RoundedCornerShape(16.dp)
    return this
        .background(ObsidianColors.SmokedGlass, shape)
        .border(ObsidianTokens.HairlineWidth, ObsidianColors.HairlineBorder, shape)
        .padding(horizontal = 12.dp, vertical = 6.dp)
}
