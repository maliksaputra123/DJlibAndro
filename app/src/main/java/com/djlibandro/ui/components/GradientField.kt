// Adapted from Sim-Radio-SwiftUI & AppleMusicStylePlayer (MIT License, © 2025 Alexey Vorobyov)
package com.djlibandro.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.djlibandro.ui.theme.PlayerVeil
import com.djlibandro.ui.theme.SurfaceRaised
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import java.util.Random
import kotlin.math.sqrt

/**
 * CPU low-resolution multicolor gradient field ported from Sim-Radio MulticolorGradientShader.metal:
 * - Computes weights 1.0 / (bias + dist^power) with bias=0.05, power=2.5 per color point
 * - Renders to 32x56 bitmap on Dispatchers.Default and scales up via Canvas bilinear filtering
 * - Points animate linearly over 20 seconds, reshuffled every 18 seconds
 * - Animates only when isPlaying == true and isExpanded == true; otherwise stationary
 * - Throttled to ~25 fps to preserve battery and CPU on Samsung Galaxy J7 Prime
 * - Covered with PlayerVeil (#66666666) overlay
 */
@Composable
fun GradientField(
    colors: List<Color>,
    isPlaying: Boolean,
    isExpanded: Boolean,
    modifier: Modifier = Modifier
) {
    if (colors.isEmpty()) {
        Box(modifier = modifier.fillMaxSize().background(SurfaceRaised))
        return
    }

    val activeColors = remember(colors) {
        if (colors.size < 3) {
            // Ensure at least 3 points for gradient distribution
            val base = colors.first()
            listOf(
                base,
                Color(
                    (base.red * 0.8f).coerceIn(0f, 1f),
                    (base.green * 0.8f).coerceIn(0f, 1f),
                    (base.blue * 0.9f).coerceIn(0f, 1f)
                ),
                Color(
                    (base.red * 0.9f).coerceIn(0f, 1f),
                    (base.green * 0.7f).coerceIn(0f, 1f),
                    (base.blue * 0.8f).coerceIn(0f, 1f)
                )
            )
        } else {
            colors.take(8)
        }
    }

    val width = 32
    val height = 56
    val pixels = remember { IntArray(width * height) }
    val bitmap = remember { Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888) }
    var frameTrigger by remember { mutableStateOf(0) }

    class Point(var x: Float, var y: Float, var targetX: Float, var targetY: Float)
    val random = remember { Random(42) }
    val points = remember(activeColors) {
        activeColors.map {
            Point(
                x = random.nextFloat(),
                y = random.nextFloat(),
                targetX = random.nextFloat(),
                targetY = random.nextFloat()
            )
        }
    }

    // Render gradient pixels into bitmap on Dispatchers.Default
    suspend fun computePixels() = withContext(Dispatchers.Default) {
        val aspect = height.toFloat() / width.toFloat()
        val pointCount = activeColors.size
        val ptsX = FloatArray(pointCount)
        val ptsY = FloatArray(pointCount)
        val ptsR = FloatArray(pointCount)
        val ptsG = FloatArray(pointCount)
        val ptsB = FloatArray(pointCount)

        for (i in 0 until pointCount) {
            ptsX[i] = points[i].x
            ptsY[i] = points[i].y * aspect
            val c = activeColors[i]
            ptsR[i] = c.red * 255f
            ptsG[i] = c.green * 255f
            ptsB[i] = c.blue * 255f
        }

        var idx = 0
        for (y in 0 until height) {
            val py = (y.toFloat() / height.toFloat()) * aspect
            for (x in 0 until width) {
                val px = x.toFloat() / width.toFloat()
                var totalWeight = 0f
                var rAcc = 0f
                var gAcc = 0f
                var bAcc = 0f

                for (i in 0 until pointCount) {
                    val dx = px - ptsX[i]
                    val dy = py - ptsY[i]
                    val d2 = dx * dx + dy * dy
                    val dist = sqrt(d2)
                    // dist^2.5 = d2 * sqrt(dist)
                    val weight = 1.0f / (0.05f + (d2 * sqrt(dist)))
                    totalWeight += weight
                    rAcc += ptsR[i] * weight
                    gAcc += ptsG[i] * weight
                    bAcc += ptsB[i] * weight
                }

                val inv = 1.0f / totalWeight.coerceAtLeast(0.0001f)
                val finalR = (rAcc * inv).toInt().coerceIn(0, 255)
                val finalG = (gAcc * inv).toInt().coerceIn(0, 255)
                val finalB = (bAcc * inv).toInt().coerceIn(0, 255)

                pixels[idx++] = (0xFF shl 24) or (finalR shl 16) or (finalG shl 8) or finalB
            }
        }
        bitmap.setPixels(pixels, 0, width, 0, 0, width, height)
    }

    // Initial render
    LaunchedEffect(activeColors) {
        computePixels()
        frameTrigger++
    }

    // Animation loop: runs only when expanded and playing
    LaunchedEffect(isPlaying, isExpanded, activeColors) {
        if (!isPlaying || !isExpanded) return@LaunchedEffect

        var lastShuffleTime = System.currentTimeMillis()
        var lastFrameTime = System.currentTimeMillis()
        val frameDurationMs = 38L // ~26 fps

        while (isActive) {
            val now = System.currentTimeMillis()
            val dt = (now - lastFrameTime).coerceIn(1L, 100L) / 1000f
            lastFrameTime = now

            // Reshuffle target positions every 18 seconds
            if (now - lastShuffleTime > 18_000L) {
                points.forEach { pt ->
                    pt.targetX = random.nextFloat()
                    pt.targetY = random.nextFloat()
                }
                lastShuffleTime = now
            }

            // Move points towards target linearly over 20s (speed = 1.0 / 20 = 0.05/sec)
            val speed = 0.05f
            points.forEach { pt ->
                val dx = pt.targetX - pt.x
                val dy = pt.targetY - pt.y
                val dist = sqrt(dx * dx + dy * dy)
                if (dist > 0.001f) {
                    val step = (speed * dt).coerceAtMost(dist)
                    pt.x += (dx / dist) * step
                    pt.y += (dy / dist) * step
                }
            }

            computePixels()
            frameTrigger++
            kotlinx.coroutines.delay(frameDurationMs)
        }
    }

    val imageBitmap = remember { bitmap.asImageBitmap() }

    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val trigger = frameTrigger // Triggers draw phase without recomposing Box
            drawImage(
                image = imageBitmap,
                dstOffset = IntOffset.Zero,
                dstSize = IntSize(size.width.toInt(), size.height.toInt()),
                filterQuality = FilterQuality.Low // Bilinear interpolation
            )
        }

        // Sim-Radio gray veil overlay: white 0.4 @ 0.4
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(PlayerVeil)
        )
    }
}
