package com.djlibandro.ui.components

import androidx.compose.ui.graphics.Color
import com.djlibandro.ui.theme.PlayerSpringStiffness
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI
import kotlin.math.pow

class PlayerGeometryTest {

    @Test
    fun testPlayerFrameAtProgress0() {
        val parentW = 1080f
        val parentH = 1920f
        val miniHeight = 48f * 3f // 144
        val miniSideMargin = 12f * 3f // 36
        val miniCorner = 24f * 3f // 72
        val bottomMargin = 186f // (86 - 30 + 6) * 3 = 62 * 3 = 186

        val frame = playerFrame(
            progress = 0f,
            parentW = parentW,
            parentH = parentH,
            miniHeight = miniHeight,
            miniSideMargin = miniSideMargin,
            miniCorner = miniCorner,
            bottomMargin = bottomMargin
        )

        assertEquals(36f, frame.left, 0.01f)
        assertEquals(1590f, frame.top, 0.01f)
        assertEquals(1008f, frame.width, 0.01f)
        assertEquals(144f, frame.height, 0.01f)
        assertEquals(72f, frame.cornerRadius, 0.01f)
    }

    @Test
    fun testPlayerFrameAtProgressHalf() {
        val parentW = 1080f
        val parentH = 1920f
        val miniHeight = 48f * 3f // 144
        val miniSideMargin = 12f * 3f // 36
        val miniCorner = 24f * 3f // 72
        val bottomMargin = 93f // 186 * 0.5 = 93

        val frame = playerFrame(
            progress = 0.5f,
            parentW = parentW,
            parentH = parentH,
            miniHeight = miniHeight,
            miniSideMargin = miniSideMargin,
            miniCorner = miniCorner,
            bottomMargin = bottomMargin
        )

        assertEquals(18f, frame.left, 0.01f)
        assertEquals(795f, frame.top, 0.01f)
        assertEquals(1044f, frame.width, 0.01f)
        assertEquals(1032f, frame.height, 0.01f)
        assertEquals(36f, frame.cornerRadius, 0.01f)
    }

    @Test
    fun testPlayerFrameAtProgress1() {
        val parentW = 1080f
        val parentH = 1920f
        val miniHeight = 48f * 3f // 144
        val miniSideMargin = 12f * 3f // 36
        val miniCorner = 24f * 3f // 72
        val bottomMargin = 0f

        val frame = playerFrame(
            progress = 1f,
            parentW = parentW,
            parentH = parentH,
            miniHeight = miniHeight,
            miniSideMargin = miniSideMargin,
            miniCorner = miniCorner,
            bottomMargin = bottomMargin
        )

        assertEquals(0f, frame.left, 0.01f)
        assertEquals(0f, frame.top, 0.01f)
        assertEquals(1080f, frame.width, 0.01f)
        assertEquals(1920f, frame.height, 0.01f)
        assertEquals(0f, frame.cornerRadius, 0.01f)
    }

    @Test
    fun testContentAlphaCurves() {
        assertEquals(0f, playerFullContentAlpha(0.35f), 0.001f)
        assertEquals(1f, playerFullContentAlpha(1f), 0.001f)
        assertEquals(0f, playerFullContentAlpha(0.2f), 0.001f) // below threshold

        assertEquals(0f, playerMiniContentAlpha(0.25f), 0.001f)
        assertEquals(1f, playerMiniContentAlpha(0f), 0.001f)
        assertEquals(0f, playerMiniContentAlpha(0.5f), 0.001f) // above threshold
    }

    @Test
    fun testPlayerSpringStiffnessMatchesFormula() {
        val expected = (2 * PI / 0.3).pow(2.0).toFloat()
        assertEquals(expected, PlayerSpringStiffness, 0.01f)
    }

    @Test
    fun testArtworkRectInterpolation() {
        val mini = PlayerArtworkRect(36f, 1590f, 108f, 108f)
        val full = PlayerArtworkRect(75f, 165f, 930f, 930f)
        val atZero = playerArtworkRect(0f, mini, full)
        assertEquals(36f, atZero.x, 0.01f)
        assertEquals(1590f, atZero.y, 0.01f)
        assertEquals(108f, atZero.width, 0.01f)

        val atOne = playerArtworkRect(1f, mini, full)
        assertEquals(75f, atOne.x, 0.01f)
        assertEquals(165f, atOne.y, 0.01f)
        assertEquals(930f, atOne.width, 0.01f)
    }

    @Test
    fun testCardCornerRamp() {
        val dragCornerPx = 72f
        val rampPx = 144f
        assertEquals(0f, playerCardCorner(0f, 0f, dragCornerPx, rampPx), 0.01f)
        assertEquals(36f, playerCardCorner(0f, 72f, dragCornerPx, rampPx), 0.01f)
        assertEquals(72f, playerCardCorner(0f, 144f, dragCornerPx, rampPx), 0.01f)
        assertEquals(72f, playerCardCorner(0f, 300f, dragCornerPx, rampPx), 0.01f) // capped at dragCornerPx
        assertEquals(50f, playerCardCorner(50f, 20f, dragCornerPx, rampPx), 0.01f) // maxOf preserves frameCorner
    }

    @Test
    fun testPlayerBackgroundToneWhiteCappedTo50PercentLightness() {
        val white = Color.White
        val toned = playerBackgroundTone(white)
        val (_, _, l) = colorToHsl(toned)
        assertTrue("Lightness must be <= 0.50f, was $l", l <= 0.5001f)
        assertEquals(0.50f, l, 0.01f)
    }

    @Test
    fun testPlayerBackgroundToneDarkColorUnchanged() {
        val dark = Color(0.15f, 0.20f, 0.25f, 1f)
        val toned = playerBackgroundTone(dark)
        assertEquals(dark.red, toned.red, 0.001f)
        assertEquals(dark.green, toned.green, 0.001f)
        assertEquals(dark.blue, toned.blue, 0.001f)
        assertEquals(dark.alpha, toned.alpha, 0.001f)
    }

    @Test
    fun testPlayerBackgroundTonePreservesHueWithinOneDegree() {
        val brightColors = listOf(
            Color(1.0f, 0.8f, 0.2f),  // bright yellow-orange
            Color(0.3f, 0.9f, 0.95f), // bright cyan
            Color(0.95f, 0.4f, 0.8f), // bright magenta-pink
            Color(0.6f, 0.95f, 0.5f)  // bright lime
        )

        for (c in brightColors) {
            val (hOrig, _, lOrig) = colorToHsl(c)
            assertTrue("Test input must have lightness > 0.50f", lOrig > 0.50f)

            val toned = playerBackgroundTone(c)
            val (hToned, _, lToned) = colorToHsl(toned)

            assertEquals(0.50f, lToned, 0.01f)
            val diff = kotlin.math.abs(hOrig - hToned)
            val hueDiff = if (diff > 180f) 360f - diff else diff
            assertEquals("Hue must be preserved within 1 degree for $c", 0f, hueDiff, 1.0f)
        }
    }

    @Test
    fun testFullArtworkRectCalculation() {
        val screenW = 1080f
        val statusTopPx = 72f // 24dp * 3
        val density = 3f

        // Normal screen (isSmallScreen = false -> 24dp vertical padding)
        val normalRect = fullArtworkRect(
            screenW = screenW,
            statusTopPx = statusTopPx,
            density = density,
            isSmallScreen = false
        )
        // horizPadPx = 25 * 3 = 75f
        assertEquals(75f, normalRect.x, 0.01f)
        // grip = (10 + 5 + 6) * 3 = 63f; artVert = 24 * 3 = 72f; total y = 72 + 63 + 72 = 207f
        assertEquals(207f, normalRect.y, 0.01f)
        // size = 1080 - 150 = 930f
        assertEquals(930f, normalRect.width, 0.01f)
        assertEquals(930f, normalRect.height, 0.01f)

        // Small screen (isSmallScreen = true -> 10dp vertical padding)
        val smallRect = fullArtworkRect(
            screenW = screenW,
            statusTopPx = statusTopPx,
            density = density,
            isSmallScreen = true
        )
        assertEquals(75f, smallRect.x, 0.01f)
        // grip = 63f; artVert = 10 * 3 = 30f; total y = 72 + 63 + 30 = 165f
        assertEquals(165f, smallRect.y, 0.01f)
        assertEquals(930f, smallRect.width, 0.01f)
        assertEquals(930f, smallRect.height, 0.01f)
    }

    @Test
    fun testShouldDismissPlayerThresholds() {
        val h = 1920f
        // Threshold: 1920 * 0.15 = 288f
        // (287, 0) -> false (287 <= 288)
        assertEquals(false, shouldDismissPlayer(287f, 0f, h))

        // (289, 0) -> true (289 > 288)
        assertEquals(true, shouldDismissPlayer(289f, 0f, h))

        // (480, 0) -> true (1/4 screen)
        assertEquals(true, shouldDismissPlayer(480f, 0f, h))

        // (100, 2000) -> true (100 + 400 = 500 > 288)
        assertEquals(true, shouldDismissPlayer(100f, 2000f, h))

        // (200, -1000) -> false (200 - 200 = 0 <= 288)
        assertEquals(false, shouldDismissPlayer(200f, -1000f, h))

        // (0, 5000) -> false (dragY must be > 0f)
        assertEquals(false, shouldDismissPlayer(0f, 5000f, h))
    }
}

