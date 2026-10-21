package com.djlibandro.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.djlibandro.ui.theme.HeaderPillHeight
import com.djlibandro.ui.theme.HeaderPillWidth
import com.djlibandro.ui.theme.RadiusPill
import com.djlibandro.ui.theme.SurfaceRaised

/**
 * Standard pill button for screen headers and action rows (FIX-5 P2, P5, P6).
 * Fixed height and width directly on modifier (avoiding padding + sizeIn bug).
 */
@Composable
fun HeaderPill(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    width: Dp = HeaderPillWidth,
    height: Dp = HeaderPillHeight,
    backgroundColor: Color = SurfaceRaised,
    content: @Composable RowScope.() -> Unit
) {
    Box(
        modifier = modifier
            .width(width)
            .height(height)
            .clip(RadiusPill)
            .background(backgroundColor)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            content = content
        )
    }
}
