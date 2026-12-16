package com.djlibandro.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.djlibandro.ui.theme.DjMotion
import com.djlibandro.ui.theme.Hairline
import com.djlibandro.ui.theme.HairlineThickness
import com.djlibandro.ui.theme.RadiusArtworkRow
import com.djlibandro.ui.theme.RadiusXs
import com.djlibandro.ui.theme.RowArtworkGap
import com.djlibandro.ui.theme.RowArtworkSize
import com.djlibandro.ui.theme.RowHorizontalPadding
import com.djlibandro.ui.theme.RowVerticalPadding
import com.djlibandro.ui.theme.SurfaceRaised

/**
 * Initial loading skeleton (5 rows, simple alpha pulse 0.25..0.55 read inside
 * graphicsLayer draw/layer phase for zero per-frame recomposition).
 * Stops pulsing automatically when [LocalReducedMotion] is active.
 */
@Composable
fun TrackListSkeleton(
    rowCount: Int = 5,
    modifier: Modifier = Modifier
) {
    val reducedMotion = LocalReducedMotion.current
    val pulseAlphaState: State<Float>? = if (reducedMotion) {
        null
    } else {
        val infiniteTransition = rememberInfiniteTransition(label = "skeleton_pulse")
        infiniteTransition.animateFloat(
            initialValue = 0.25f,
            targetValue = 0.55f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = DjMotion.SkeletonPulseMs, easing = DjMotion.StandardEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "skeleton_alpha"
        )
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer { alpha = pulseAlphaState?.value ?: 0.38f }
    ) {
        repeat(rowCount) { index ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = RowHorizontalPadding, vertical = RowVerticalPadding),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(RowArtworkSize)
                        .clip(RadiusArtworkRow)
                        .background(SurfaceRaised)
                )
                Spacer(modifier = Modifier.width(RowArtworkGap))
                Column(modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(if (index % 2 == 0) 0.68f else 0.56f)
                            .height(14.dp)
                            .clip(RadiusXs)
                            .background(SurfaceRaised)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(if (index % 2 == 0) 0.42f else 0.48f)
                            .height(11.dp)
                            .clip(RadiusXs)
                            .background(SurfaceRaised)
                    )
                }
            }
            HorizontalDivider(
                color = Hairline,
                thickness = HairlineThickness,
                modifier = Modifier.padding(start = 76.dp)
            )
        }
    }
}
