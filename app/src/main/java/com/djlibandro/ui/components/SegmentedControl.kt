package com.djlibandro.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.djlibandro.ui.theme.LinkDead
import com.djlibandro.ui.theme.SegmentedHeight
import com.djlibandro.ui.theme.SegmentedRadius
import com.djlibandro.ui.theme.SegmentedTrack
import com.djlibandro.ui.theme.TextSecondary

private val SegmentedTrackColor = SegmentedTrack
private val SegmentedThumbColor = LinkDead

/**
 * Apple Music style segmented control (FIX-6 B4):
 * - Height: SegmentedHeight (32dp)
 * - Track: #1C1C1E, radius: SegmentedRadius (9dp), padding: 2dp
 * - Thumb: #636366, radius: 7dp
 * - Text: 13sp, selected white SemiBold, unselected TextSecondary Medium
 */
@Composable
fun SegmentedControl(
    items: List<String>,
    selectedIndex: Int,
    onItemSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(SegmentedHeight)
            .clip(RoundedCornerShape(SegmentedRadius))
            .background(SegmentedTrackColor)
            .padding(2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        items.forEachIndexed { index, title ->
            val isSelected = index == selectedIndex
            val backgroundColor = if (isSelected) SegmentedThumbColor else Color.Transparent
            val textColor = if (isSelected) Color.White else TextSecondary
            val fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(7.dp))
                    .background(backgroundColor)
                    .clickable(
                        role = Role.Tab,
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        onItemSelected(index)
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = title,
                    color = textColor,
                    fontSize = 13.sp,
                    fontWeight = fontWeight
                )
            }
        }
    }
}

