package io.github.bonfiglioalessio.openlauncher.ui.components

import android.app.Activity
import android.bluetooth.BluetoothAdapter
import android.content.Context
import android.content.Intent
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.bonfiglioalessio.openlauncher.R
import io.github.bonfiglioalessio.openlauncher.data.media.MediaPlaybackState
import io.github.bonfiglioalessio.openlauncher.ui.theme.ObsidianColors
import io.github.bonfiglioalessio.openlauncher.ui.theme.ObsidianTokens
import io.github.bonfiglioalessio.openlauncher.ui.theme.obsidianLiquidGlass
import io.github.bonfiglioalessio.openlauncher.util.ObsidianShizukuBridge
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

private val CC_WAVEFORM = floatArrayOf(
    0.20f, 0.36f, 0.58f, 0.28f, 0.72f, 0.90f, 0.52f, 0.34f, 0.68f, 0.84f,
    0.44f, 0.62f, 0.30f, 0.50f, 0.26f, 0.42f, 0.22f, 0.35f, 0.18f, 0.28f,
    0.16f, 0.24f, 0.14f, 0.20f,
)

/**
 * Full-screen frosted dark Control Center overlay (Phone 3 reference).
 * Triggered by swiping down from the top on Home; swipe up, tap outside, or press Back to dismiss.
 * 100% crash-safe: all system Settings, CameraManager, and AudioManager calls are wrapped in try/catch.
 */
@Composable
fun ObsidianControlCenter(
    isVisible: Boolean,
    mediaState: MediaPlaybackState?,
    onPrevious: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onNext: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (!isVisible) return

    BackHandler(onBack = onDismiss)

    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    val enterProgress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        enterProgress.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = 0.88f,
                stiffness = Spring.StiffnessMedium,
            ),
        )
    }

    fun dismissSmoothly() {
        scope.launch {
            enterProgress.animateTo(
                targetValue = 0f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow,
                ),
            )
            onDismiss()
        }
    }

    // Live time & battery
    val timeText = remember {
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
    }
    val batteryPercent = remember(context) {
        runCatching {
            val bm = context.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager
            bm?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)?.coerceIn(0, 100) ?: 100
        }.getOrDefault(100)
    }

    // Connectivity state (safe read-only)
    val isWifiActive = remember(context) {
        runCatching {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            val caps = cm?.getNetworkCapabilities(cm.activeNetwork)
            caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
        }.getOrDefault(false)
    }
    val isCellularActive = remember(context) {
        runCatching {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            val caps = cm?.getNetworkCapabilities(cm.activeNetwork)
            caps?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true
        }.getOrDefault(false)
    }
    val isBluetoothActive = remember {
        runCatching {
            @Suppress("DEPRECATION")
            BluetoothAdapter.getDefaultAdapter()?.isEnabled == true
        }.getOrDefault(false)
    }

    // Flashlight (real CameraManager.setTorchMode)
    var torchOn by remember { mutableStateOf(false) }
    val cameraManager = remember(context) {
        runCatching { context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager }.getOrNull()
    }
    val torchCameraId = remember(cameraManager) {
        runCatching {
            cameraManager?.cameraIdList?.firstOrNull { id ->
                cameraManager.getCameraCharacteristics(id)
                    .get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            }
        }.getOrNull()
    }

    fun toggleTorch() {
        val id = torchCameraId ?: return
        val next = !torchOn
        runCatching {
            cameraManager?.setTorchMode(id, next)
            torchOn = next
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }

    // AudioManager volume
    val audioManager = remember(context) {
        runCatching { context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager }.getOrNull()
    }
    val maxVolume = remember(audioManager) {
        runCatching { audioManager?.getStreamMaxVolume(AudioManager.STREAM_MUSIC)?.coerceAtLeast(1) ?: 15 }
            .getOrDefault(15)
    }
    var volumeFraction by remember {
        val current = runCatching { audioManager?.getStreamVolume(AudioManager.STREAM_MUSIC) ?: 8 }.getOrDefault(8)
        mutableFloatStateOf((current.toFloat() / maxVolume).coerceIn(0f, 1f))
    }
    var lastVolumeStep by remember {
        mutableIntStateOf((volumeFraction * maxVolume).roundToInt())
    }

    // Window brightness (safe, no WRITE_SETTINGS required)
    val activity = context as? Activity
    var brightnessFraction by remember {
        val current = activity?.window?.attributes?.screenBrightness ?: -1f
        mutableFloatStateOf(if (current in 0f..1f) current else 0.62f)
    }

    fun openIntentSafely(vararg intents: Intent) {
        for (intent in intents) {
            val ok = runCatching {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(intent)
                true
            }.getOrDefault(false)
            if (ok) return
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer {
                val p = enterProgress.value
                alpha = p
                translationY = (1f - p) * -48f
                val s = 0.97f + 0.03f * p
                scaleX = s
                scaleY = s
            }
            .background(ObsidianColors.PitchBlack.copy(alpha = 0.94f))
            .pointerInput(Unit) {
                detectVerticalDragGestures { _, dragAmount ->
                    if (dragAmount < -24f) dismissSmoothly()
                }
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { dismissSmoothly() },
            ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 14.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                ),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                // Header: left time, right battery % + icon
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = timeText,
                        color = ObsidianColors.LuminousWhite,
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Normal,
                        fontSize = 15.sp,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = "$batteryPercent%",
                            color = ObsidianColors.LuminousWhite,
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.Normal,
                            fontSize = 13.sp,
                        )
                        MinimalBatteryIcon(percent = batteryPercent)
                    }
                }

                // Row 1: 2 wide rounded smoked-glass capsule toggles (Wi-Fi, 5G)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    ConnectivityCapsule(
                        title = "Wi-Fi",
                        isActive = isWifiActive,
                        onClick = {
                            if (ObsidianShizukuBridge.isShizukuReady(context)) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                                openIntentSafely(
                                    Intent(Settings.Panel.ACTION_WIFI),
                                    Intent(Settings.ACTION_WIFI_SETTINGS),
                                )
                            } else {
                                openIntentSafely(Intent(Settings.ACTION_WIFI_SETTINGS))
                            }
                        },
                        modifier = Modifier.weight(1f),
                    )
                    ConnectivityCapsule(
                        title = "5G",
                        isActive = isCellularActive,
                        onClick = {
                            if (ObsidianShizukuBridge.isShizukuReady(context)) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                                openIntentSafely(
                                    Intent(Settings.Panel.ACTION_INTERNET_CONNECTIVITY),
                                    Intent(Settings.ACTION_WIRELESS_SETTINGS),
                                )
                            } else {
                                openIntentSafely(Intent(Settings.ACTION_WIRELESS_SETTINGS))
                            }
                        },
                        modifier = Modifier.weight(1f),
                    )
                }

                // Row 2: 4 circular smoked-glass icon toggles
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    CircularToggle(
                        label = "BT",
                        isActive = isBluetoothActive,
                        onClick = { openIntentSafely(Intent(Settings.ACTION_BLUETOOTH_SETTINGS)) },
                    )
                    CircularToggle(
                        label = "HS",
                        isActive = false,
                        onClick = { openIntentSafely(Intent(Settings.ACTION_WIRELESS_SETTINGS)) },
                    )
                    CircularToggle(
                        label = "FL",
                        isActive = torchOn,
                        onClick = { toggleTorch() },
                    )
                    CircularToggle(
                        label = "DND",
                        isActive = false,
                        onClick = {
                            openIntentSafely(
                                Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS),
                                Intent(Settings.ACTION_SOUND_SETTINGS),
                            )
                        },
                    )
                }

                // Middle: Wide frosted-glass Media Card
                ControlCenterMediaCard(
                    state = mediaState,
                    onPrevious = onPrevious,
                    onTogglePlayPause = onTogglePlayPause,
                    onNext = onNext,
                )

                // Sliders: Full-height Liquid Glass capsule fill bars
                LiquidGlassSliderCapsule(
                    value = brightnessFraction,
                    isBrightness = true,
                    onValueChange = { next ->
                        brightnessFraction = next
                        activity?.window?.let { win ->
                            runCatching {
                                val lp = win.attributes
                                lp.screenBrightness = next.coerceIn(0.05f, 1f)
                                win.attributes = lp
                            }
                        }
                    },
                )

                LiquidGlassSliderCapsule(
                    value = volumeFraction,
                    isBrightness = false,
                    onValueChange = { next ->
                        volumeFraction = next
                        val step = (next * maxVolume).roundToInt().coerceIn(0, maxVolume)
                        if (step != lastVolumeStep) {
                            lastVolumeStep = step
                            runCatching { audioManager?.setStreamVolume(AudioManager.STREAM_MUSIC, step, 0) }
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                    },
                )
            }

            // Footer: centered live battery % + thin white home indicator bar
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "$batteryPercent%",
                    color = ObsidianColors.SecondarySilver,
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Normal,
                    fontSize = 13.sp,
                )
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
}

@Composable
private fun ConnectivityCapsule(
    title: String,
    isActive: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(999.dp)
    Row(
        modifier = modifier
            .height(64.dp)
            .clip(shape)
            .background(if (isActive) ObsidianColors.SmokedGlassStrong else ObsidianColors.SmokedGlass)
            .border(
                ObsidianTokens.HairlineWidth,
                if (isActive) ObsidianColors.HairlineBorderStrong else ObsidianColors.HairlineBorder,
                shape,
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = true, color = ObsidianColors.LuminousWhite.copy(alpha = 0.14f)),
                onClick = onClick,
            )
            .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = if (title == "Wi-Fi") "◉" else "▌",
            color = if (isActive) ObsidianColors.LuminousWhite else ObsidianColors.SecondarySilver,
            fontSize = 18.sp,
        )
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = title,
                color = if (isActive) ObsidianColors.LuminousWhite else ObsidianColors.LuminousWhite.copy(alpha = 0.78f),
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Normal,
                fontSize = 14.sp,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                repeat(4) { idx ->
                    val lit = isActive && idx < 4
                    Box(
                        modifier = Modifier
                            .size(4.dp)
                            .clip(CircleShape)
                            .background(
                                if (lit) ObsidianColors.LuminousWhite
                                else ObsidianColors.SecondarySilver.copy(alpha = 0.35f),
                            ),
                    )
                }
            }
        }
    }
}

@Composable
private fun CircularToggle(
    label: String,
    isActive: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(64.dp)
            .clip(CircleShape)
            .background(
                if (isActive) ObsidianColors.LuminousWhite.copy(alpha = 0.18f)
                else ObsidianColors.SmokedGlass,
            )
            .border(
                ObsidianTokens.HairlineWidth,
                if (isActive) ObsidianColors.LuminousWhite.copy(alpha = 0.75f)
                else ObsidianColors.HairlineBorder,
                CircleShape,
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = true, color = ObsidianColors.LuminousWhite.copy(alpha = 0.16f)),
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = if (isActive) ObsidianColors.LuminousWhite else ObsidianColors.SecondarySilver,
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Normal,
            fontSize = 13.sp,
            letterSpacing = 0.5.sp,
        )
    }
}

@Composable
private fun ControlCenterMediaCard(
    state: MediaPlaybackState?,
    onPrevious: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onNext: () -> Unit,
) {
    val cardShape = RoundedCornerShape(24.dp)
    val isPlaying = state?.isPlaying == true

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .obsidianLiquidGlass(cardShape)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(ObsidianColors.SmokedGlassStrong)
                    .border(ObsidianTokens.HairlineThin, ObsidianColors.HairlineBorderSubtle, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center,
            ) {
                if (state?.artwork != null) {
                    Image(
                        bitmap = state.artwork,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Icon(
                        painter = painterResource(R.drawable.ic_play),
                        contentDescription = null,
                        tint = ObsidianColors.SecondarySilver,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = state?.title?.ifBlank { "Not Playing" } ?: "Not Playing",
                    color = ObsidianColors.LuminousWhite,
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Normal,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = state?.artist?.ifBlank { "Media" } ?: "Media",
                    color = ObsidianColors.SecondarySilver,
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Normal,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        // Monochrome waveform progress bar
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(22.dp),
        ) {
            val count = CC_WAVEFORM.size
            val step = size.width / count.toFloat()
            val cy = size.height / 2f
            val activeCutoff = if (isPlaying) (count * 0.5f).toInt() else (count * 0.3f).toInt()
            for (i in 0 until count) {
                val x = i * step + step * 0.5f
                val halfH = (size.height * 0.44f * CC_WAVEFORM[i]).coerceAtLeast(2.dp.toPx())
                drawLine(
                    color = if (i < activeCutoff) ObsidianColors.LuminousWhite.copy(alpha = 0.85f)
                    else ObsidianColors.SecondarySilver.copy(alpha = 0.32f),
                    start = Offset(x, cy - halfH),
                    end = Offset(x, cy + halfH),
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round,
                )
            }
        }

        // Previous / Play-Pause / Next
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_skip_previous),
                contentDescription = "Previous",
                tint = ObsidianColors.LuminousWhite,
                modifier = Modifier
                    .size(28.dp)
                    .clickable(onClick = onPrevious)
                    .padding(4.dp),
            )
            Spacer(modifier = Modifier.width(28.dp))
            Icon(
                painter = painterResource(if (isPlaying) R.drawable.ic_pause else R.drawable.ic_play),
                contentDescription = if (isPlaying) "Pause" else "Play",
                tint = ObsidianColors.LuminousWhite,
                modifier = Modifier
                    .size(30.dp)
                    .clickable(onClick = onTogglePlayPause)
                    .padding(4.dp),
            )
            Spacer(modifier = Modifier.width(28.dp))
            Icon(
                painter = painterResource(R.drawable.ic_skip_next),
                contentDescription = "Next",
                tint = ObsidianColors.LuminousWhite,
                modifier = Modifier
                    .size(28.dp)
                    .clickable(onClick = onNext)
                    .padding(4.dp),
            )
        }
    }
}

@Composable
private fun LiquidGlassSliderCapsule(
    value: Float,
    isBrightness: Boolean,
    onValueChange: (Float) -> Unit,
) {
    val shape = RoundedCornerShape(999.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .clip(shape)
            .background(ObsidianColors.SmokedGlass)
            .border(ObsidianTokens.HairlineWidth, ObsidianColors.HairlineBorder, shape)
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val next = (offset.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                    onValueChange(next)
                }
            }
            .pointerInput(Unit) {
                detectHorizontalDragGestures { change, _ ->
                    change.consume()
                    val next = (change.position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                    onValueChange(next)
                }
            },
        contentAlignment = Alignment.CenterStart,
    ) {
        // Liquid glass silver-white fill
        Canvas(modifier = Modifier.fillMaxSize()) {
            val fillWidth = (size.width * value.coerceIn(0.08f, 1f))
            val radius = size.height / 2f
            drawRoundRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        ObsidianColors.SecondarySilver.copy(alpha = 0.72f),
                        ObsidianColors.LuminousWhite.copy(alpha = 0.94f),
                    ),
                ),
                topLeft = Offset.Zero,
                size = Size(fillWidth, size.height),
                cornerRadius = CornerRadius(radius, radius),
            )
        }

        // Embedded icon on left side
        Text(
            text = if (isBrightness) "☀" else "♪",
            color = ObsidianColors.PitchBlack.copy(alpha = 0.75f),
            fontSize = 18.sp,
            modifier = Modifier.padding(start = 18.dp),
        )
    }
}

@Composable
private fun MinimalBatteryIcon(percent: Int) {
    Canvas(modifier = Modifier.size(width = 24.dp, height = 12.dp)) {
        val bodyW = size.width - 3.dp.toPx()
        val bodyH = size.height
        val corner = 2.5.dp.toPx()
        drawRoundRect(
            color = ObsidianColors.LuminousWhite.copy(alpha = 0.65f),
            topLeft = Offset.Zero,
            size = Size(bodyW, bodyH),
            cornerRadius = CornerRadius(corner, corner),
            style = Stroke(width = 1.dp.toPx()),
        )
        val fillW = (bodyW - 3.dp.toPx()) * (percent.coerceIn(0, 100) / 100f)
        drawRoundRect(
            color = ObsidianColors.LuminousWhite,
            topLeft = Offset(1.5.dp.toPx(), 1.5.dp.toPx()),
            size = Size(fillW.coerceAtLeast(1.dp.toPx()), bodyH - 3.dp.toPx()),
            cornerRadius = CornerRadius(1.dp.toPx(), 1.dp.toPx()),
        )
        drawRect(
            color = ObsidianColors.LuminousWhite.copy(alpha = 0.65f),
            topLeft = Offset(bodyW + 1.dp.toPx(), bodyH * 0.3f),
            size = Size(2.dp.toPx(), bodyH * 0.4f),
        )
    }
}
