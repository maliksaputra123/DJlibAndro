package com.djlibandro.ui.components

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

fun lerpF(a: Float, b: Float, t: Float): Float = a + (b - a) * t

fun playerFullContentAlpha(p: Float): Float = smooth((p - 0.35f) / 0.65f)

fun playerMiniContentAlpha(p: Float): Float = 1f - smooth(p / 0.25f)

fun playerCardCorner(frameCorner: Float, dragY: Float, dragCornerPx: Float, rampPx: Float): Float =
    maxOf(frameCorner, dragCornerPx * (dragY / rampPx).coerceIn(0f, 1f))

private fun smooth(x: Float): Float {
    val t = x.coerceIn(0f, 1f)
    return t * t * (3f - 2f * t)
}

// Artwork layout constants (shared between PlayerGeometry and RegularNowPlayingContent)
const val DragGripPaddingTopDp = 10f
const val DragGripHeightDp = 5f
const val DragGripPaddingBottomDp = 6f
const val ArtworkPaddingVerticalSmallDp = 10f
const val ArtworkPaddingVerticalNormalDp = 24f
const val PlayerContentHorizontalPaddingDp = 25f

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
