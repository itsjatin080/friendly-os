package io.github.bonfiglioalessio.openlauncher.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.bonfiglioalessio.openlauncher.R
import io.github.bonfiglioalessio.openlauncher.ui.theme.ObsidianColors
import io.github.bonfiglioalessio.openlauncher.ui.theme.ObsidianTokens

/**
 * Slim bottom frosted-glass Search capsule for Obsidian Launcher.
 * Uses #1A1A1D translucent smoked glass and a 0.7.dp hairline silver border.
 */
@Composable
fun ObsidianSearchCapsule(
    placeholder: String = "Search",
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    showGestureIndicator: Boolean = true,
) {
    val capsuleShape = RoundedCornerShape(999.dp)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp)
                .clip(capsuleShape)
                .background(ObsidianColors.SmokedGlass)
                .border(ObsidianTokens.HairlineWidth, ObsidianColors.HairlineBorder, capsuleShape)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(bounded = true, color = ObsidianColors.LuminousWhite.copy(alpha = 0.14f)),
                    onClick = onClick,
                )
                .padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_search),
                contentDescription = placeholder,
                tint = ObsidianColors.SecondarySilver,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = placeholder,
                color = ObsidianColors.SecondarySilver,
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Normal,
                fontSize = 14.sp,
                letterSpacing = 0.2.sp,
            )
        }

        if (showGestureIndicator) {
            Spacer(modifier = Modifier.height(14.dp))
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
