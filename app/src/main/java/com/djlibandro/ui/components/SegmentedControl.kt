package com.djlibandro.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.runtime.getValue
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.djlibandro.ui.theme.DjMotion
import com.djlibandro.ui.theme.OnAccent
import com.djlibandro.ui.theme.RadiusSm
import com.djlibandro.ui.theme.RadiusXs
import com.djlibandro.ui.theme.SegmentedHeight
import com.djlibandro.ui.theme.SegmentedThumb
import com.djlibandro.ui.theme.SegmentedTrack
import com.djlibandro.ui.theme.TextSecondary

private val SegmentedTrackColor = SegmentedTrack
private val SegmentedThumbColor = SegmentedThumb

/**
 * Apple Music style segmented control (FIX-6 B4):
 * - Height: SegmentedHeight (32dp) visual, >= 48dp touch target via outer wrapper when needed
 * - Track: #1C1C1E, radius: RadiusSm, padding: 2dp
 * - Thumb: SegmentedThumb (#636366), radius: RadiusXs
 * - Text: 13sp, selected OnAccent SemiBold, unselected TextSecondary Medium
 */
@Composable
fun SegmentedControl(
    items: List<String>,
    selectedIndex: Int,
    onItemSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 36.dp)
                .clip(RadiusSm)
                .background(SegmentedTrackColor)
                .padding(2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val reducedMotion = LocalReducedMotion.current
            items.forEachIndexed { index, title ->
                val isSelected = index == selectedIndex
                val backgroundColor by animateColorAsState(
                    targetValue = if (isSelected) SegmentedThumbColor else Color.Transparent,
                    animationSpec = DjMotion.quickTween(DjMotion.ControlColorMs, reducedMotion),
                    label = "seg_bg_$index"
                )
                val textColor by animateColorAsState(
                    targetValue = if (isSelected) OnAccent else TextSecondary,
                    animationSpec = DjMotion.quickTween(DjMotion.ControlColorMs, reducedMotion),
                    label = "seg_txt_$index"
                )
                val fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 44.dp)
                        .clip(RadiusXs)
                        .background(backgroundColor)
                        .clickable(
                            role = Role.Tab,
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            onItemSelected(index)
                        }
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = title,
                        color = textColor,
                        fontSize = 13.sp,
                        fontWeight = fontWeight,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

