package com.djlibandro.ui.components

import androidx.compose.ui.graphics.Color
import com.djlibandro.data.db.entity.LinkEntity

/**
 * Filters out dead links, deduplicates by URL, and sorts links in order:
 * alive -> unchecked -> blocked/error.
 */
fun playerDownloadLinks(links: List<LinkEntity>): List<LinkEntity> {
    return links
        .filter { it.status != "dead" }
        .sortedWith(
            compareBy { link ->
                when (link.status) {
                    "alive" -> 0
                    "unchecked" -> 1
                    else -> 2
                }
            }
        )
        .distinctBy { it.url }
}

fun shouldMoveToQueueOnDownload(state: String?): Boolean = state == "inbox"


/**
 * Pure Float/pixel geometry functions for ExpandablePlayer transitions.
 * Pure Kotlin without Compose runtime dependencies so it can be verified in standard JVM tests.
 */

data class PlayerFrame(
    val left: Float,
    val top: Float,
    val width: Float,
    val height: Float,
    val cornerRadius: Float
)

fun playerFrame(
    progress: Float,
    parentW: Float,
    parentH: Float,
    miniHeight: Float,
    miniSideMargin: Float,
    miniCorner: Float,
    bottomMargin: Float
): PlayerFrame {
    val p = progress.coerceIn(0f, 1f)
    val h = lerpF(miniHeight, parentH, p)
    val w = lerpF(parentW - 2 * miniSideMargin, parentW, p)
    return PlayerFrame((parentW - w) / 2f, parentH - bottomMargin - h, w, h, lerpF(miniCorner, 0f, p))
}

/**
 * Adaptive collapsed MiniPlayer height that stays compact at fontScale <= 1.0 (48dp)
 * and grows gracefully at larger system font scales (1.3x -> ~56dp, 2.0x -> 76dp)
 * so title + artist lines never clip inside the capsule.
 */
fun adaptiveMiniPlayerHeightDp(fontScale: Float, baseHeightDp: Float = 48f): Float {
    val extra = (fontScale - 1f).coerceAtLeast(0f) * 28f
    return (baseHeightDp + extra).coerceIn(baseHeightDp, 80f)
}

fun lerpF(a: Float, b: Float, t: Float): Float = a + (b - a) * t

fun playerFullContentAlpha(p: Float): Float = smooth((p - 0.35f) / 0.65f)

fun playerMiniContentAlpha(p: Float): Float = 1f - smooth(p / 0.25f)

fun playerCardCorner(frameCorner: Float, dragY: Float, dragCornerPx: Float, rampPx: Float): Float =
    maxOf(frameCorner, dragCornerPx * (dragY / rampPx).coerceIn(0f, 1f))

const val PlayerMinClipRadiusPx = 8f      // ±2,7dp, estimasi
fun cardClipCorner(rPx: Float, minPx: Float = PlayerMinClipRadiusPx): Float = if (rPx < minPx) 0f else rPx

private fun smooth(x: Float): Float {
    val t = x.coerceIn(0f, 1f)
    return t * t * (3f - 2f * t)
}

const val PlayerDismissFraction = 0.10f      // 192 px di 1920 (sebelumnya 0,15 = 288 px)
const val PlayerFlingVelocityPx = 1200f
const val PlayerCancelVelocityPx = -300f     // jari bergerak naik cepat = batal
fun shouldDismissPlayer(dragY: Float, vPxPerSec: Float, hPx: Float): Boolean {
    if (vPxPerSec < PlayerCancelVelocityPx) return false
    return vPxPerSec > PlayerFlingVelocityPx ||
        (dragY > 0f && dragY + vPxPerSec / 5f > hPx * PlayerDismissFraction)
}

/** > 0 = gulir ke bawah sebesar ini (px) supaya dasar item tidak melewati batas terlihat */
fun scrollDeltaToReveal(itemOffset: Int, itemSize: Int, viewportEnd: Int, afterContentPadding: Int, marginPx: Int): Int {
    val visibleEnd = viewportEnd - afterContentPadding - marginPx
    return (itemOffset + itemSize - visibleEnd).coerceAtLeast(0)
}


// Artwork layout constants (shared between PlayerGeometry and RegularNowPlayingContent)
const val DragGripPaddingTopDp = 10f
const val DragGripHeightDp = 5f
const val DragGripPaddingBottomDp = 6f
const val ArtworkPaddingVerticalSmallDp = 10f
const val ArtworkPaddingVerticalNormalDp = 24f
const val PlayerContentHorizontalPaddingDp = 25f
const val PlayerTransportControlsTotalWidthDp = 272f // 48 (shuffle) + 56 (prev) + 64 (play) + 56 (next) + 48 (balance)

fun playerControlButtonSpacingDp(screenWidthDp: Float): Float {
    val availableWidth = (screenWidthDp - PlayerContentHorizontalPaddingDp * 2f).coerceAtLeast(PlayerTransportControlsTotalWidthDp)
    return ((availableWidth - PlayerTransportControlsTotalWidthDp) / 4f).coerceIn(4f, 28f)
}

data class PlayerArtworkRect(
    val x: Float,
    val y: Float,
    val width: Float,
    val height: Float
) {
    val left: Float get() = x
    val top: Float get() = y
    val right: Float get() = x + width
    val bottom: Float get() = y + height
}

fun playerArtworkRect(
    progress: Float,
    miniRect: PlayerArtworkRect,
    fullRect: PlayerArtworkRect
): PlayerArtworkRect {
    val p = progress.coerceIn(0f, 1f)
    return PlayerArtworkRect(
        x = lerpF(miniRect.x, fullRect.x, p),
        y = lerpF(miniRect.y, fullRect.y, p),
        width = lerpF(miniRect.width, fullRect.width, p),
        height = lerpF(miniRect.height, fullRect.height, p)
    )
}

fun fullArtworkRect(
    screenW: Float,
    statusTopPx: Float,
    density: Float,
    isSmallScreen: Boolean
): PlayerArtworkRect {
    val horizPadPx = PlayerContentHorizontalPaddingDp * density
    val gripTotalTopPx = (DragGripPaddingTopDp + DragGripHeightDp + DragGripPaddingBottomDp) * density
    val artVertPadPx = (if (isSmallScreen) ArtworkPaddingVerticalSmallDp else ArtworkPaddingVerticalNormalDp) * density
    val size = screenW - (horizPadPx * 2f)
    val x = horizPadPx
    val y = statusTopPx + gripTotalTopPx + artVertPadPx
    return PlayerArtworkRect(x = x, y = y, width = size, height = size)
}

/**
 * Adaptive full-player artwork size that keeps Shuffle, transport controls, and volume slider
 * visible on compact 360x640dp screens and up to 2.0x system font scale.
 */
fun adaptiveFullArtworkSizeDp(
    screenWidthDp: Float,
    screenHeightDp: Float,
    fontScale: Float
): Float {
    val maxByWidth = (screenWidthDp - PlayerContentHorizontalPaddingDp * 2f).coerceAtLeast(120f)
    val reservedControlsDp = 290f + ((fontScale - 1f).coerceAtLeast(0f) * 68f)
    val maxByHeight = (screenHeightDp - reservedControlsDp).coerceAtLeast(120f)
    return minOf(maxByWidth, maxByHeight)
}

// Background tone capping for player gradient (F6-A5)
const val PlayerBackgroundMaxLightness = 0.50f

fun playerBackgroundTone(c: Color): Color {
    val r = c.red
    val g = c.green
    val b = c.blue
    val max = maxOf(r, g, b)
    val min = minOf(r, g, b)
    val delta = max - min
    val l = (max + min) / 2f

    if (l <= PlayerBackgroundMaxLightness) {
        return c
    }

    val s = if (delta < 1e-5f) 0f else {
        if (l <= 0.5f) delta / (max + min) else delta / (2f - max - min)
    }

    var h = 0f
    if (delta >= 1e-5f) {
        h = when (max) {
            r -> ((g - b) / delta + (if (g < b) 6f else 0f)) * 60f
            g -> ((b - r) / delta + 2f) * 60f
            else -> ((r - g) / delta + 4f) * 60f
        }
    }

    // In 8-bit sRGB Color, 127/255 (~0.498039f) guarantees lightness <= 0.50f after quantization
    val cappedL = 127f / 255f
    return hslToColor(h, s, cappedL, c.alpha)
}

fun hslToColor(h: Float, s: Float, l: Float, a: Float = 1f): Color {
    val clampedL = l.coerceIn(0f, 1f)
    if (s <= 1e-5f) {
        return Color(clampedL, clampedL, clampedL, a)
    }
    val q = if (clampedL < 0.5f) clampedL * (1f + s) else clampedL + s - clampedL * s
    val p = 2f * clampedL - q
    val normalizedH = ((h % 360f) + 360f) % 360f
    val hk = normalizedH / 360f

    fun hueToRgb(t: Float): Float {
        var tc = t
        if (tc < 0f) tc += 1f
        if (tc > 1f) tc -= 1f
        return when {
            tc < 1f / 6f -> p + (q - p) * 6f * tc
            tc < 1f / 2f -> q
            tc < 2f / 3f -> p + (q - p) * (2f / 3f - tc) * 6f
            else -> p
        }
    }

    val r = hueToRgb(hk + 1f / 3f).coerceIn(0f, 1f)
    val g = hueToRgb(hk).coerceIn(0f, 1f)
    val b = hueToRgb(hk - 1f / 3f).coerceIn(0f, 1f)
    return Color(r, g, b, a)
}

fun colorToHsl(c: Color): Triple<Float, Float, Float> {
    val r = c.red
    val g = c.green
    val b = c.blue
    val max = maxOf(r, g, b)
    val min = minOf(r, g, b)
    val delta = max - min
    val l = (max + min) / 2f
    val s = if (delta < 1e-5f) 0f else {
        if (l <= 0.5f) delta / (max + min) else delta / (2f - max - min)
    }
    var h = 0f
    if (delta >= 1e-5f) {
        h = when (max) {
            r -> ((g - b) / delta + (if (g < b) 6f else 0f)) * 60f
            g -> ((b - r) / delta + 2f) * 60f
            else -> ((r - g) / delta + 4f) * 60f
        }
    }
    return Triple(h, s, l)
}

