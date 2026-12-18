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
import androidx.compose.ui.layout.Layout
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
        val titleSlot: (@Composable () -> Unit)? = when {
            title != null -> {
                {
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
                }
            }
            titleContent != null -> {
                {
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
            else -> null
        }
        val gapPx = with(density) { NavTitleGap.roundToPx() }

        // A1 (audit A5): the small title stays centred when there is room, but never runs
        // under the back button or the action icons (it slides left, then ellipsizes).
        Layout(
            content = {
                Box { navigationIcon?.invoke() }
                Row(verticalAlignment = Alignment.CenterVertically) { actions?.invoke(this) }
                Box { titleSlot?.invoke() }
            },
            modifier = Modifier.fillMaxWidth()
        ) { measurables, constraints ->
            val loose = constraints.copy(minWidth = 0, minHeight = 0)
            val nav = measurables[0].measure(loose)
            val act = measurables[1].measure(loose)
            val width = constraints.maxWidth
            val natural = measurables[2].maxIntrinsicWidth(constraints.maxHeight)
            val slot = navTitleSlot(width, nav.width, act.width, natural, gapPx)
            val ttl = measurables[2].measure(loose.copy(maxWidth = slot.maxWidth.coerceAtLeast(0)))
            val height = maxOf(nav.height, act.height, ttl.height, constraints.minHeight)
            layout(width, height) {
                nav.placeRelative(0, (height - nav.height) / 2)
                act.placeRelative(width - act.width, (height - act.height) / 2)
                ttl.placeRelative(slot.x, (height - ttl.height) / 2)
            }
        }
    }
}

private val NavTitleGap = 8.dp

/** Where the small title goes: x offset and the width it may use. Pure, unit-tested. */
data class NavTitleSlot(val x: Int, val maxWidth: Int)

fun navTitleSlot(barWidth: Int, navWidth: Int, actionsWidth: Int, titleWidth: Int, gap: Int): NavTitleSlot {
    val left = if (navWidth > 0) navWidth + gap else 0
    val right = barWidth - (if (actionsWidth > 0) actionsWidth + gap else 0)
    val free = (right - left).coerceAtLeast(0)
    val w = titleWidth.coerceAtMost(free)
    val centred = (barWidth - w) / 2
    val x = centred.coerceIn(left, (right - w).coerceAtLeast(left))
    return NavTitleSlot(x, w)
}
