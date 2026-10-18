package com.djlibandro.ui.components

import com.djlibandro.ui.theme.PlayerSpringStiffness
import org.junit.Assert.assertEquals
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
}
