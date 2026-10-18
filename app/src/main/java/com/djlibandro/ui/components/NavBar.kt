package com.djlibandro.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.djlibandro.ui.theme.Hairline
import com.djlibandro.ui.theme.HairlineThickness
import com.djlibandro.ui.theme.NavBarHeight
import com.djlibandro.ui.theme.NavTitle

/**
 * Standard top navigation bar (FIX-6 B1).
 * Height: 44dp, padding: 16dp horizontal.
 * Left slot for back / navigation icon, center for small title, right for actions.
 * Small title and bottom hairline alpha driven purely via lambda (graphicsLayer / drawBehind)
 * to avoid recompositions during list scrolling.
 */
@Composable
fun NavBar(
    modifier: Modifier = Modifier,
    title: String? = null,
    titleAlpha: () -> Float = { 1f },
    navigationIcon: (@Composable () -> Unit)? = null,
    actions: (@Composable RowScope.() -> Unit)? = null,
    titleContent: (@Composable () -> Unit)? = null
) {
    val density = LocalDensity.current
    val hairlinePx = with(density) { HairlineThickness.toPx() }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(NavBarHeight)
            .drawBehind {
                val a = titleAlpha().coerceIn(0f, 1f)
                if (a > 0f) {
                    val y = size.height - hairlinePx / 2f
                    drawLine(
                        color = Hairline.copy(alpha = a),
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = hairlinePx
                    )
                }
            }
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        // Center small title
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 72.dp),
            contentAlignment = Alignment.Center
        ) {
            if (title != null) {
                Text(
                    text = title,
                    style = NavTitle,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.graphicsLayer {
                        alpha = titleAlpha().coerceIn(0f, 1f)
                        compositingStrategy = CompositingStrategy.ModulateAlpha
                    }
                )
            } else if (titleContent != null) {
                Box(
                    modifier = Modifier.graphicsLayer {
                        alpha = titleAlpha().coerceIn(0f, 1f)
                        compositingStrategy = CompositingStrategy.ModulateAlpha
                    }
                ) {
                    titleContent()
                }
            }
        }

        // Left slot
        if (navigationIcon != null) {
            Box(
                modifier = Modifier.align(Alignment.CenterStart),
                contentAlignment = Alignment.CenterStart
            ) {
                navigationIcon()
            }
        }

        // Right slot
        if (actions != null) {
            Row(
                modifier = Modifier.align(Alignment.CenterEnd),
                verticalAlignment = Alignment.CenterVertically,
                content = actions
            )
        }
    }
}
