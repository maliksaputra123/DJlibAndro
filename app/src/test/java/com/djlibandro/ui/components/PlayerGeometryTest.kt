package com.djlibandro.ui.components

import androidx.compose.ui.graphics.Color
import com.djlibandro.data.db.entity.LinkEntity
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
    fun testCardClipCorner() {
        assertEquals(0f, cardClipCorner(0f), 0.001f)
        assertEquals(0f, cardClipCorner(1.5f), 0.001f)
        assertEquals(0f, cardClipCorner(7.9f), 0.001f)
        assertEquals(0f, cardClipCorner(7.99f), 0.001f)
        assertEquals(8f, cardClipCorner(8f), 0.001f)
        assertEquals(8.01f, cardClipCorner(8.01f), 0.001f)
        assertEquals(72f, cardClipCorner(72f), 0.001f)
        assertEquals(0f, cardClipCorner(-3f), 0.001f)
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
        // 11 snap-back cases from log
        assertEquals(false, shouldDismissPlayer(105f, 428.5f, h))
        assertEquals(false, shouldDismissPlayer(170f, 99.6f, h))
        assertEquals(true, shouldDismissPlayer(200f, 0f, h))
        assertEquals(true, shouldDismissPlayer(218f, -31.1f, h))
        assertEquals(true, shouldDismissPlayer(235f, -6.2f, h))
        assertEquals(true, shouldDismissPlayer(237f, -25.2f, h))
        assertEquals(true, shouldDismissPlayer(257f, -31.7f, h))
        assertEquals(true, shouldDismissPlayer(263f, -84.4f, h))
        assertEquals(true, shouldDismissPlayer(280f, 0f, h))
        assertEquals(true, shouldDismissPlayer(284f, -80.4f, h))
        assertEquals(false, shouldDismissPlayer(289f, -379.5f, h)) // batal (v < -300)

        // Boundary and fling tests
        assertEquals(true, shouldDismissPlayer(0f, 1300f, h)) // fling murni (v > 1200)
        assertEquals(false, shouldDismissPlayer(0f, 1100f, h)) // sub-fling tanpa drag (v <= 1200, dragY <= 0)
        assertEquals(false, shouldDismissPlayer(191f, 0f, h)) // tepat di bawah ambang 192 px
        assertEquals(false, shouldDismissPlayer(192f, 0f, h)) // tepat di ambang batas 192 px (strict inequality >)
        assertEquals(true, shouldDismissPlayer(193f, 0f, h)) // tepat di atas ambang 192 px
        assertEquals(true, shouldDismissPlayer(280f, -300f, h)) // tepat di ambang cancel -300 (bukan < -300)
        assertEquals(false, shouldDismissPlayer(280f, -300.1f, h)) // sedikit lebih cepat dari -300 (batal)
        // Catatan: Pada prompt FIX-9 tertulis (20, 1100) = false (terbawa dari FIX-8 ambang 288 px).
        // Dengan ambang 0.10 (192 px), 20 + 1100/5 = 240 > 192 menghasilkan true.
        assertEquals(true, shouldDismissPlayer(20f, 1100f, h))
    }

    @Test
    fun testScrollDeltaToReveal() {
        val viewportEnd = 1920
        val afterContentPadding = 330
        val marginPx = 180 // 60dp * 3

        // 1. item di tengah -> 0
        assertEquals(0, scrollDeltaToReveal(500, 200, viewportEnd, afterContentPadding, marginPx))

        // 2. dasar item 50 px melewati batas -> 50
        assertEquals(50, scrollDeltaToReveal(1260, 200, viewportEnd, afterContentPadding, marginPx))

        // 3. margin diperhitungkan
        assertEquals(90, scrollDeltaToReveal(1300, 200, viewportEnd, afterContentPadding, marginPx = 180))
        assertEquals(0, scrollDeltaToReveal(1300, 200, viewportEnd, afterContentPadding, marginPx = 0))

        // 4. nilai negatif -> 0 (coerceAtLeast 0)
        assertEquals(0, scrollDeltaToReveal(100, 100, viewportEnd, afterContentPadding, marginPx))

        // 5. batas presisi: tepat di batas visibleEnd (1410) -> 0, melewati 1px -> 1
        assertEquals(0, scrollDeltaToReveal(1210, 200, viewportEnd, afterContentPadding, marginPx))
        assertEquals(1, scrollDeltaToReveal(1211, 200, viewportEnd, afterContentPadding, marginPx))
    }

    @Test
    fun testPlayerDownloadLinks() {
        // 1. Empty list
        val emptyResult = playerDownloadLinks(emptyList())
        assertTrue(emptyResult.isEmpty())

        // 2. Dead links filtered out
        val deadOnly = listOf(
            LinkEntity(id = 1, trackId = 10, url = "https://dead.com", kind = "download_button", host = "dead.com", status = "dead")
        )
        assertTrue(playerDownloadLinks(deadOnly).isEmpty())

        // 3. Ordering: alive -> unchecked -> blocked / error
        val mixedLinks = listOf(
            LinkEntity(id = 1, trackId = 10, url = "https://error.com", kind = "download_button", host = "error.com", status = "error"),
            LinkEntity(id = 2, trackId = 10, url = "https://alive1.com", kind = "download_button", host = "alive1.com", status = "alive"),
            LinkEntity(id = 3, trackId = 10, url = "https://blocked.com", kind = "download_button", host = "blocked.com", status = "blocked"),
            LinkEntity(id = 4, trackId = 10, url = "https://unchecked.com", kind = "download_button", host = "unchecked.com", status = "unchecked"),
            LinkEntity(id = 5, trackId = 10, url = "https://dead.com", kind = "download_button", host = "dead.com", status = "dead"),
            LinkEntity(id = 6, trackId = 10, url = "https://alive2.com", kind = "download_button", host = "alive2.com", status = "alive")
        )
        val sortedResult = playerDownloadLinks(mixedLinks)
        assertEquals(5, sortedResult.size) // dead removed
        assertEquals("alive", sortedResult[0].status)
        assertEquals("alive", sortedResult[1].status)
        assertEquals("unchecked", sortedResult[2].status)
        assertEquals("error", sortedResult[3].status)
        assertEquals("blocked", sortedResult[4].status)

        // 4. Duplicate URLs deduplicated
        val duplicateLinks = listOf(
            LinkEntity(id = 1, trackId = 10, url = "https://dup.com", kind = "download_button", host = "dup.com", status = "unchecked"),
            LinkEntity(id = 2, trackId = 10, url = "https://dup.com", kind = "download_button", host = "dup.com", status = "alive"),
            LinkEntity(id = 3, trackId = 10, url = "https://unique.com", kind = "download_button", host = "unique.com", status = "alive")
        )
        val deduplicated = playerDownloadLinks(duplicateLinks)
        assertEquals(2, deduplicated.size)
        assertEquals("https://dup.com", deduplicated[0].url)
        assertEquals("alive", deduplicated[0].status) // alive priority preserved
        assertEquals("https://unique.com", deduplicated[1].url)
    }

    @Test
    fun testShouldMoveToQueueOnDownload() {
        assertEquals(true, shouldMoveToQueueOnDownload("inbox"))
        assertEquals(false, shouldMoveToQueueOnDownload("queue"))
        assertEquals(false, shouldMoveToQueueOnDownload("library"))
        assertEquals(false, shouldMoveToQueueOnDownload(null))
        assertEquals(false, shouldMoveToQueueOnDownload("random"))
    }

    @Test
    fun testPlayerControlButtonSpacingFitsPocoAndJ7WithoutClipping() {
        // J7 Prime (360dp wide): available = 310dp, controls = 272dp -> 4 gaps of 9.5dp = 310dp <= 310dp
        val j7Spacing = playerControlButtonSpacingDp(360f)
        assertEquals(9.5f, j7Spacing, 0.01f)
        assertTrue(PlayerTransportControlsTotalWidthDp + 4 * j7Spacing <= 360f - PlayerContentHorizontalPaddingDp * 2f + 0.01f)

        // Poco X8 Pro (390.2dp wide): available = 340.2dp, controls = 272dp -> 4 gaps of 17.05dp
        val pocoSpacing = playerControlButtonSpacingDp(390.2f)
        assertEquals(17.05f, pocoSpacing, 0.01f)
        assertTrue(PlayerTransportControlsTotalWidthDp + 4 * pocoSpacing <= 390.2f - PlayerContentHorizontalPaddingDp * 2f + 0.01f)
    }
}

