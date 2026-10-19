// Adapted from Sim-Radio-SwiftUI & AppleMusicStylePlayer (MIT License, © 2025 Alexey Vorobyov)
package com.djlibandro.ui.components

import android.graphics.Bitmap
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.djlibandro.ui.theme.PlayerAnimMillis
import com.djlibandro.ui.theme.PlayerVeil
import com.djlibandro.ui.theme.SurfaceRaised
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import java.util.Random
import kotlin.math.sqrt

class GradientPoint(var x: Float, var y: Float, var targetX: Float, var targetY: Float)

/**
 * Ensures at least 3 color points for smooth gradient distribution, capped at 8 (B6).
 */
fun ensureGradientColors(colors: List<Color>): List<Color> {
    if (colors.isEmpty()) return emptyList()
    if (colors.size < 3) {
        val base = colors.first()
        return listOf(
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
    }
    return colors.take(8)
}

/**
 * Synchronous / pure pixel computation for 32x56 multicolor gradient field (B6).
 * Computes weights 1.0 / (0.05 + dist^2.5) for each color point.
 * Execution time: ~1ms for 1,792 pixels.
 */
fun computeGradientPixels(
    width: Int,
    height: Int,
    colors: List<Color>,
    points: List<GradientPoint>,
    outputPixels: IntArray
) {
    if (colors.isEmpty() || points.isEmpty()) return
    val aspect = height.toFloat() / width.toFloat()
    val pointCount = colors.size.coerceAtMost(points.size)
    val ptsX = FloatArray(pointCount)
    val ptsY = FloatArray(pointCount)
    val ptsR = FloatArray(pointCount)
    val ptsG = FloatArray(pointCount)
    val ptsB = FloatArray(pointCount)

    for (i in 0 until pointCount) {
        ptsX[i] = points[i].x
        ptsY[i] = points[i].y * aspect
        val c = colors[i]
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

            outputPixels[idx++] = (0xFF shl 24) or (finalR shl 16) or (finalG shl 8) or finalB
        }
    }
}

fun gradientCrossfadeAlphas(fade: Float): Pair<Float, Float> =
    Pair(1f, fade.coerceIn(0f, 1f))

/**
 * CPU low-resolution multicolor gradient field ported from Sim-Radio MulticolorGradientShader.metal:
 * - Computes weights 1.0 / (bias + dist^power) with bias=0.05, power=2.5 per color point
 * - Synchronous initial computation eliminates black/empty frame pop on appearance (B6)
 * - Double buffering + 300ms crossfade between track color changes (B6)
 * - Animates only when settled at full expansion (isExpanded == true) and playing (B7)
 * - Stops immediately during drag/transition to preserve 60fps frame rate (B7)
 * - Throttled to ~26 fps to preserve battery and CPU on Samsung Galaxy J7 Prime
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

    val activeColors = remember(colors) { ensureGradientColors(colors) }
    val width = 32
    val height = 56

    val random = remember { Random(42) }
    val points = remember(activeColors) {
        activeColors.map {
            GradientPoint(
                x = random.nextFloat(),
                y = random.nextFloat(),
                targetX = random.nextFloat(),
                targetY = random.nextFloat()
            )
        }
    }

    // Double buffering: front and back bitmaps for seamless crossfade (B6)
    val frontBitmap = remember { Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888) }
    val backBitmap = remember { Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888) }
    val scratchPixels = remember { IntArray(width * height) }

    var isFrontActive by remember { mutableStateOf(true) }
    val crossfadeAnim = remember { Animatable(1f) }
    var frameTrigger by remember { mutableIntStateOf(0) }
    var hasInitialized by remember { mutableStateOf(false) }

    // Synchronous initial render: both buffers get initial pixels on first composition (F7-P1),
    // eliminating blank buffer pop. Subsequent track changes update only the inactive buffer
    // so the active buffer is preserved for crossfade.
    remember(activeColors) {
        computeGradientPixels(width, height, activeColors, points, scratchPixels)
        if (!hasInitialized) {
            frontBitmap.setPixels(scratchPixels, 0, width, 0, 0, width, height)
            backBitmap.setPixels(scratchPixels, 0, width, 0, 0, width, height)
        } else {
            val target = if (isFrontActive) backBitmap else frontBitmap
            target.setPixels(scratchPixels, 0, width, 0, 0, width, height)
        }
    }

    LaunchedEffect(isExpanded) {
        com.djlibandro.ui.diag.PlayerDiag.log("GF", "isExpanded=$isExpanded")
    }

    // Crossfade between track colors on change: skip first execution (F7-P1)
    LaunchedEffect(activeColors) {
        if (!hasInitialized) {
            hasInitialized = true
            return@LaunchedEffect
        }
        com.djlibandro.ui.diag.PlayerDiag.log("GF", "crossfade start")
        // Swap active buffer
        isFrontActive = !isFrontActive
        crossfadeAnim.snapTo(0f)
        crossfadeAnim.animateTo(1f, tween(PlayerAnimMillis))
        com.djlibandro.ui.diag.PlayerDiag.log("GF", "crossfade end fade=1.00")
    }

    // Animation loop: runs ONLY when fully expanded and playing (B7)
    LaunchedEffect(isPlaying, isExpanded, activeColors) {
        if (!isPlaying || !isExpanded) {
            com.djlibandro.ui.diag.PlayerDiag.log("GF", "loop stop")
            return@LaunchedEffect
        }
        com.djlibandro.ui.diag.PlayerDiag.log("GF", "loop start")
        var isFirstIter = true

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

            // Move points towards target linearly over 20s (speed = 0.05/sec)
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

            // Compute off-screen buffer to avoid tearing (B6)
            val tStart = System.currentTimeMillis()
            withContext(Dispatchers.Default) {
                computeGradientPixels(width, height, activeColors, points, scratchPixels)
            }
            if (isFirstIter) {
                val iter1Ms = System.currentTimeMillis() - tStart
                com.djlibandro.ui.diag.PlayerDiag.log("GF", "iter1 ms=$iter1Ms")
                isFirstIter = false
            }
            val activeBmp = if (isFrontActive) frontBitmap else backBitmap
            activeBmp.setPixels(scratchPixels, 0, width, 0, 0, width, height)
            frameTrigger++
            kotlinx.coroutines.delay(frameDurationMs)
        }
    }

    val frontImageBitmap = remember(frontBitmap) { frontBitmap.asImageBitmap() }
    val backImageBitmap = remember(backBitmap) { backBitmap.asImageBitmap() }

    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val trigger = frameTrigger // Triggers draw phase without recomposing Box
            val fade = crossfadeAnim.value
            val dstSize = IntSize(size.width.toInt(), size.height.toInt())

            if (fade < 1f) {
                // Crossfading: old bitmap remains 100% opaque, new bitmap rises on top (F7-P1)
                val oldBmp = if (isFrontActive) backImageBitmap else frontImageBitmap
                val newBmp = if (isFrontActive) frontImageBitmap else backImageBitmap
                val (oldAlpha, newAlpha) = gradientCrossfadeAlphas(fade)

                drawImage(
                    image = oldBmp,
                    dstOffset = IntOffset.Zero,
                    dstSize = dstSize,
                    alpha = oldAlpha,
                    filterQuality = FilterQuality.Low
                )
                drawImage(
                    image = newBmp,
                    dstOffset = IntOffset.Zero,
                    dstSize = dstSize,
                    alpha = newAlpha,
                    filterQuality = FilterQuality.Low
                )
            } else {
                val currentBmp = if (isFrontActive) frontImageBitmap else backImageBitmap
                drawImage(
                    image = currentBmp,
                    dstOffset = IntOffset.Zero,
                    dstSize = dstSize,
                    filterQuality = FilterQuality.Low
                )
            }
        }

        // Sim-Radio gray veil overlay: white 0.4 @ 0.4
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(PlayerVeil)
        )
    }
}
