package com.djlibandro.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.djlibandro.ui.theme.LargeTitle
import com.djlibandro.ui.theme.LargeTitleRowHeight

/**
 * Large Title row for top-level screens (FIX-6 B1).
 * Height: 52dp, style: LargeTitle, padding: start 16dp, bottom 6dp.
 */
@Composable
fun LargeTitle(
    title: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(LargeTitleRowHeight)
            .padding(start = 16.dp, bottom = 6.dp),
        contentAlignment = Alignment.BottomStart
    ) {
        Text(
            text = title,
            style = LargeTitle,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Pure function computing title collapse progress 0f..1f (FIX-6 B1).
 * - 0f when at top (offsetPx <= startOffsetPx)
 * - Starts rising after scroll of 20dp (startOffsetPx)
 * - 1f when the large title has fully scrolled out (offsetPx >= titleHeightPx)
 */
fun largeTitleCollapse(
    offsetPx: Float,
    titleHeightPx: Float,
    startOffsetPx: Float = titleHeightPx * (20f / 52f)
): Float {
    if (titleHeightPx <= 0f) return if (offsetPx > 0f) 1f else 0f
    val range = titleHeightPx - startOffsetPx
    if (range <= 0f) return if (offsetPx >= titleHeightPx) 1f else 0f
    return ((offsetPx - startOffsetPx) / range).coerceIn(0f, 1f)
}
