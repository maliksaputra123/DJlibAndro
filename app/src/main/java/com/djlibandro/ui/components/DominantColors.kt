// Adapted from Sim-Radio-SwiftUI (MIT License, © 2025 Alexey Vorobyov)
package com.djlibandro.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import android.util.LruCache
import androidx.compose.ui.graphics.Color
import coil.ImageLoader
import coil.request.ImageRequest
import com.djlibandro.ui.theme.SurfaceRaised
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sqrt

/**
 * Port of DominantColors.swift from Sim-Radio-SwiftUI:
 * - Downsamples image to 64x64
 * - Builds color frequency map (filtering alpha < 150)
 * - Sorts top 500 colors
 * - Converts RGB to CIE Lab via XYZ (D65)
 * - Merges similar colors using CIE94 (threshold 6, max 20, then threshold 18, max 6)
 * - Filters out frequencies < 0.5% (0.005)
 */
object DominantColors {
    private val cache = LruCache<String, List<Color>>(30)

    data class Lab(val l: Double, val a: Double, val b: Double) {
        fun deltaECIE94(other: Lab): Double {
            val kL = 1.0
            val kC = 1.0
            val kH = 1.0
            val k1 = 0.045
            val k2 = 0.015
            val sL = 1.0

            val c1 = sqrt(a.pow(2) + b.pow(2))
            val sC = 1.0 + k1 * c1
            val sH = 1.0 + k2 * c1

            val deltaL = l - other.l
            val deltaA = a - other.a
            val deltaB = b - other.b

            val c2 = sqrt(other.a.pow(2) + other.b.pow(2))
            val deltaCab = c1 - c2

            val deltaHabSq = (deltaA.pow(2) + deltaB.pow(2) - deltaCab.pow(2)).coerceAtLeast(0.0)
            val deltaHab = sqrt(deltaHabSq)

            val p1 = (deltaL / (kL * sL)).pow(2)
            val p2 = (deltaCab / (kC * sC)).pow(2)
            val p3 = (deltaHab / (kH * sH)).pow(2)

            return sqrt(p1 + p2 + p3)
        }

        companion object {
            fun fromRgb(r: Int, g: Int, b: Int): Lab {
                fun transformRgb(c: Double): Double {
                    return if (c > 0.04045) ((c + 0.055) / 1.055).pow(2.4) else c / 12.92
                }

                val red = transformRgb(r / 255.0) * 100.0
                val green = transformRgb(g / 255.0) * 100.0
                val blue = transformRgb(b / 255.0) * 100.0

                val x = red * 0.4124 + green * 0.3576 + blue * 0.1805
                val y = red * 0.2126 + green * 0.7152 + blue * 0.0722
                val z = red * 0.0193 + green * 0.1192 + blue * 0.9505

                val refX = 95.047
                val refY = 100.0
                val refZ = 108.883

                fun transformXyz(v: Double): Double {
                    return if (v > 0.008856) v.pow(1.0 / 3.0) else (7.787 * v) + (16.0 / 116.0)
                }

                val xTrans = transformXyz(x / refX)
                val yTrans = transformXyz(y / refY)
                val zTrans = transformXyz(z / refZ)

                val lVal = (116.0 * yTrans) - 16.0
                val aVal = 500.0 * (xTrans - yTrans)
                val bVal = 200.0 * (yTrans - zTrans)

                return Lab(lVal, aVal, bVal)
            }
        }
    }

    private data class ColorCount(
        val r: Int,
        val g: Int,
        val b: Int,
        val lab: Lab,
        var count: Int
    )

    private fun mergeSimilar(colors: List<ColorCount>, diffThreshold: Double, maxCount: Int): List<ColorCount> {
        val result = mutableListOf<ColorCount>()
        for (colorCount in colors) {
            var bestMatchScore: Double? = null
            var bestMatchIndex: Int? = null

            for ((index, dominant) in result.withIndex()) {
                val diff = colorCount.lab.deltaECIE94(dominant.lab)
                if (bestMatchScore == null || diff < bestMatchScore) {
                    bestMatchScore = diff
                    bestMatchIndex = index
                }
            }

            if (bestMatchScore != null && bestMatchIndex != null && bestMatchScore < diffThreshold) {
                result[bestMatchIndex].count += colorCount.count
            } else if (result.size < maxCount) {
                result.add(colorCount.copy())
            }
        }
        return result.take(maxCount).sortedByDescending { it.count }
    }

    suspend fun extractDominantColors(
        context: Context,
        imageUrl: String?,
        fallbackColor: Color = SurfaceRaised
    ): List<Color> = withContext(Dispatchers.Default) {
        if (imageUrl.isNullOrBlank()) {
            return@withContext listOf(fallbackColor)
        }

        cache.get(imageUrl)?.let { return@withContext it }

        try {
            val imageLoader = coil.Coil.imageLoader(context)
            val request = ImageRequest.Builder(context)
                .data(imageUrl)
                .size(64, 64)
                .allowHardware(false)
                .build()

            val result = imageLoader.execute(request)
            val bitmap = (result.drawable as? BitmapDrawable)?.bitmap
                ?: return@withContext listOf(fallbackColor)

            val scaled = if (bitmap.width != 64 || bitmap.height != 64) {
                Bitmap.createScaledBitmap(bitmap, 64, 64, true)
            } else {
                bitmap
            }

            val width = scaled.width
            val height = scaled.height
            val pixels = IntArray(width * height)
            scaled.getPixels(pixels, 0, width, 0, 0, width, height)

            val colorCountsMap = HashMap<Int, Int>(500)
            for (pixel in pixels) {
                val alpha = (pixel ushr 24) and 0xFF
                if (alpha < 150) continue
                // Quantize to 5 bits per channel (32 levels) to group identical shades
                val r = (pixel ushr 16) and 0xF8
                val g = (pixel ushr 8) and 0xF8
                val b = pixel and 0xF8
                val quantized = (0xFF shl 24) or (r shl 16) or (g shl 8) or b
                colorCountsMap[quantized] = (colorCountsMap[quantized] ?: 0) + 1
            }

            val sortedList = colorCountsMap.entries
                .sortedByDescending { it.value }
                .take(500)
                .map { entry ->
                    val colorInt = entry.key
                    val r = (colorInt ushr 16) and 0xFF
                    val g = (colorInt ushr 8) and 0xFF
                    val b = colorInt and 0xFF
                    ColorCount(r, g, b, Lab.fromRgb(r, g, b), entry.value)
                }

            val similar1 = mergeSimilar(sortedList, diffThreshold = 6.0, maxCount = 20)
            val dominant = mergeSimilar(similar1, diffThreshold = 18.0, maxCount = 6)
            val totalCount = dominant.sumOf { it.count }.coerceAtLeast(1)

            val filtered = dominant.filter {
                (it.count.toDouble() / totalCount.toDouble()) > 0.005
            }

            val resultColors = if (filtered.isEmpty()) {
                listOf(fallbackColor)
            } else {
                filtered.map { Color(it.r, it.g, it.b) }
            }

            cache.put(imageUrl, resultColors)
            resultColors
        } catch (_: Exception) {
            listOf(fallbackColor)
        }
    }
}
