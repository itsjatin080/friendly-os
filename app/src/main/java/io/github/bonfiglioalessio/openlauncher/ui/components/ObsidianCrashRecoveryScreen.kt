package io.github.bonfiglioalessio.openlauncher.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.bonfiglioalessio.openlauncher.ui.theme.ObsidianColors
import io.github.bonfiglioalessio.openlauncher.ui.theme.ObsidianTokens

/**
 * Minimal OLED crash recovery screen (inspired by Snitcher).
 * Prevents crash dialog loops by giving a 1-tap Restore Launcher button,
 * Copy Error button, and a direct escape hatch to System Default Home settings.
 */
@Composable
fun ObsidianCrashRecoveryScreen(
    errorSummary: String,
    onRestoreLauncher: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var copied by remember { mutableStateOf(false) }

    val cardShape = RoundedCornerShape(18.dp)
    val buttonShape = RoundedCornerShape(999.dp)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianColors.PitchBlack)
            .padding(horizontal = 24.dp, vertical = 48.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "OBSIDIAN",
                color = ObsidianColors.SecondarySilver,
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Normal,
                fontSize = 11.sp,
                letterSpacing = 4.sp,
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Something went wrong",
                color = ObsidianColors.LuminousWhite,
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Light,
                fontSize = 26.sp,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Obsidian caught an unexpected error so your phone stays usable.",
                color = ObsidianColors.SecondarySilver,
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Normal,
                fontSize = 14.sp,
                lineHeight = 20.sp,
            )

            Spacer(modifier = Modifier.height(24.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(cardShape)
                    .background(ObsidianColors.SmokedGlass)
                    .border(ObsidianTokens.HairlineWidth, ObsidianColors.HairlineBorder, cardShape)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                Text(
                    text = errorSummary.ifBlank { "No stack trace available." },
                    color = ObsidianColors.LuminousWhite.copy(alpha = 0.85f),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            // Primary: 1-tap Restore Launcher
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(buttonShape)
                    .background(ObsidianColors.LuminousWhite)
                    .clickable(onClick = onRestoreLauncher),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Restore Launcher",
                    color = ObsidianColors.PitchBlack,
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Copy Error
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .clip(buttonShape)
                        .background(ObsidianColors.SmokedGlass)
                        .border(ObsidianTokens.HairlineWidth, ObsidianColors.HairlineBorder, buttonShape)
                        .clickable {
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            cm?.setPrimaryClip(ClipData.newPlainText("Obsidian Crash Log", errorSummary))
                            copied = true
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = if (copied) "Copied" else "Copy Error",
                        color = ObsidianColors.LuminousWhite,
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Normal,
                        fontSize = 13.sp,
                    )
                }

                // Emergency Exit: System Default Launcher
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .clip(buttonShape)
                        .background(ObsidianColors.SmokedGlass)
                        .border(ObsidianTokens.HairlineWidth, ObsidianColors.HairlineBorder, buttonShape)
                        .clickable {
                            val intent = Intent(Settings.ACTION_HOME_SETTINGS).apply {
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                            runCatching { context.startActivity(intent) }
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "System Home",
                        color = ObsidianColors.SecondarySilver,
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Normal,
                        fontSize = 13.sp,
                    )
                }
            }
        }
    }
}
