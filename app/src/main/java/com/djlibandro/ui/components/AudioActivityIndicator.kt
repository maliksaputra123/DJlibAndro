// Adapted from Sim-Radio-SwiftUI (MIT License, © 2025 Alexey Vorobyov)
package com.djlibandro.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.djlibandro.ui.theme.PureWhite
import kotlin.math.sin

/**
 * Animated audio spectrum activity indicator ported from Sim-Radio AudioSpectrumView.swift:
 * - 5 vertical white bars in a 16x22 container
 * - Bar width: ~2.56dp, spacing: ~0.8dp
 * - Minimum height = bar width (rounded dot)
 * - When isPlaying == true: bars oscillate smoothly
 * - When isPlaying == false: bars remain stationary at minimum height
 */
@Composable
fun AudioActivityIndicator(
    isPlaying: Boolean,
    modifier: Modifier = Modifier
) {
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    val lifecycleState by lifecycleOwner.lifecycle.currentStateFlow.collectAsState()
    val isResumed = lifecycleState.isAtLeast(androidx.lifecycle.Lifecycle.State.RESUMED)
    val reducedMotion = LocalReducedMotion.current
    val shouldAnimate = isPlaying && isResumed && !reducedMotion

    val phaseState = if (shouldAnimate) {
        val infiniteTransition = rememberInfiniteTransition(label = "spectrum")
        infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 6.2831855f, // 2 * PI
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1200, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "phase"
        )
    } else {
        androidx.compose.runtime.remember { androidx.compose.runtime.mutableFloatStateOf(0f) }
    }

    Box(
        modifier = modifier.size(width = 16.dp, height = 22.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(width = 16.dp, height = 22.dp)) {
            val phase = phaseState.value
            val totalWidth = size.width
            val totalHeight = size.height
            val barCount = 5
            val barWidth = totalWidth / barCount.toFloat() * 0.8f
            val spacing = (totalWidth - (barWidth * barCount)) / (barCount - 1).coerceAtLeast(1)
            val cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)

            // Bar heights multiplier offsets
            val phaseOffsets = floatArrayOf(0.0f, 1.4f, 2.8f, 4.2f, 0.7f)
            val baseAmplitudes = floatArrayOf(0.6f, 0.95f, 0.75f, 0.85f, 0.5f)

            for (i in 0 until barCount) {
                val fraction = if (isPlaying) {
                    val sine = (sin(phase + phaseOffsets[i]) + 1f) / 2f // 0..1
                    (0.2f + sine * (baseAmplitudes[i] - 0.2f)).coerceIn(0f, 1f)
                } else {
                    0f // minimum dot
                }

                val targetHeight = (barWidth + fraction * (totalHeight - barWidth)).coerceIn(barWidth, totalHeight)
                val left = i * (barWidth + spacing)
                val top = (totalHeight - targetHeight) / 2f

                drawRoundRect(
                    color = PureWhite,
                    topLeft = Offset(left, top),
                    size = Size(barWidth, targetHeight),
                    cornerRadius = cornerRadius
                )
            }
        }
    }
}
