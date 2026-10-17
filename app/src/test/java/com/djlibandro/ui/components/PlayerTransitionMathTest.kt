package com.djlibandro.ui.components

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Test

class PlayerTransitionMathTest {

    @Test
    fun testMiniPlayerBottomMargin() {
        // Without nav bar (J7): bottomBarHeight = 86.dp (30 fade + 56 row)
        // bottomMargin = lerp(86 - 30 + 6, 0, progress) = lerp(62.dp, 0.dp, progress)
        assertEquals(62.dp, miniPlayerBottomMargin(86.dp, 0f))
        assertEquals(0.dp, miniPlayerBottomMargin(86.dp, 1f))
        assertEquals(31.dp, miniPlayerBottomMargin(86.dp, 0.5f))

        // With 16dp system nav bar: bottomBarHeight = 102.dp
        // bottomMargin = lerp(102 - 30 + 6, 0, progress) = lerp(78.dp, 0.dp, progress)
        assertEquals(78.dp, miniPlayerBottomMargin(102.dp, 0f))
        assertEquals(0.dp, miniPlayerBottomMargin(102.dp, 1f))
    }

    @Test
    fun testListBottomPadding() {
        // Without track: exactly bottomBarHeight
        assertEquals(86.dp, com.djlibandro.listBottomPadding(86.dp, hasTrack = false))

        // With track: bottomBarHeight + 24.dp (MiniPlayerHeight(48) + MiniPlayerGap(6) - TabBarFadeHeight(30)) = 110.dp
        assertEquals(110.dp, com.djlibandro.listBottomPadding(86.dp, hasTrack = true))
    }

    @Test
    fun testCrateLayoutMath() {
        // Tepi kanan Date Added di Library: 16dp dari tepi layar (360dp - 16dp = 344dp = 1032px di J7)
        val screenWidth = 360.dp
        val dateAddedRight = screenWidth - 16.dp
        assertEquals(344.dp, dateAddedRight)

        // 0 crates: BoxWithConstraints weight(1f) = 360dp, rightPadding = 16dp -> New Crate right edge = 344dp
        fun crateRowRightEdge(cratesCount: Int): androidx.compose.ui.unit.Dp {
            val rightPadding = if (cratesCount == 0) 16.dp else 4.dp
            val gearWidth = if (cratesCount == 0) 0.dp else (48.dp + 4.dp) // IconButton 48dp + end padding 4dp
            val containerWidth = screenWidth - gearWidth
            return containerWidth - rightPadding
        }

        // 0 crates: New Crate right edge lurus persis dengan Date Added di 344dp (1032px)
        assertEquals(dateAddedRight, crateRowRightEdge(0))
    }

    @Test
    fun testDragToProgress() {
        val screenHeightPx = 1000f

        // FIX-5 P9c: Dari posisi penuh (startProgress = 1f)
        assertEquals(1f, dragToProgress(1f, 0f, screenHeightPx), 0.001f)
        assertEquals(0.5f, dragToProgress(1f, 500f, screenHeightPx), 0.001f)
        assertEquals(0f, dragToProgress(1f, 1000f, screenHeightPx), 0.001f)
        assertEquals(0f, dragToProgress(1f, 1500f, screenHeightPx), 0.001f)
        assertEquals(1f, dragToProgress(1f, -100f, screenHeightPx), 0.001f)

        // Ditangkap di tengah transisi (startProgress = 0.6f) - tidak ada lompat
        assertEquals(0.6f, dragToProgress(0.6f, 0f, screenHeightPx), 0.001f)
        assertEquals(0.4f, dragToProgress(0.6f, 200f, screenHeightPx), 0.001f)
        assertEquals(0.8f, dragToProgress(0.6f, -200f, screenHeightPx), 0.001f)
        assertEquals(1f, dragToProgress(0.6f, -500f, screenHeightPx), 0.001f)
        assertEquals(0f, dragToProgress(0.6f, 800f, screenHeightPx), 0.001f)

        // Overload 2 parameter (fallback startProgress = 1f)
        assertEquals(1f, dragToProgress(0f, screenHeightPx), 0.001f)
        assertEquals(0.5f, dragToProgress(500f, screenHeightPx), 0.001f)
    }

    @Test
    fun testShouldDismiss() {
        val screenHeightPx = 1000f // 30% threshold = 300px
        // Small drag, 0 velocity -> false
        assertEquals(false, shouldDismiss(100f, 0f, screenHeightPx))
        // Large drag exceeding 300px -> true
        assertEquals(true, shouldDismiss(350f, 0f, screenHeightPx))
        // Small drag with fast downward fling (velocity = 2000px/s -> velocity/5 = 400px -> total 500px > 300px) -> true
        assertEquals(true, shouldDismiss(100f, 2000f, screenHeightPx))
        // Drag 350px with upward fling (velocity = -1000px/s -> velocity/5 = -200px -> total 150px < 300px) -> false
        assertEquals(false, shouldDismiss(350f, -1000f, screenHeightPx))
    }

    @Test
    fun testMiniAlphaCurve() {
        // Kurva kapsul: 1 -> 0 selesai di p = 0.35
        assertEquals(1f, miniAlpha(0f), 0.001f)
        assertEquals(0.5f, miniAlpha(0.175f), 0.001f)
        assertEquals(0f, miniAlpha(0.35f), 0.001f)
        assertEquals(0f, miniAlpha(0.5f), 0.001f)
        assertEquals(0f, miniAlpha(1f), 0.001f)
    }

    @Test
    fun testFullAlphaCurve() {
        // Kurva penuh: 0 -> 1 mulai di p = 0.15
        assertEquals(0f, fullAlpha(0f), 0.001f)
        assertEquals(0f, fullAlpha(0.15f), 0.001f)
        assertEquals(0.5f, fullAlpha(0.575f), 0.001f)
        assertEquals(1f, fullAlpha(1f), 0.001f)
    }

    @Test
    fun testGradientFieldMath() {
        // Test empty colors returns empty
        assertEquals(emptyList<androidx.compose.ui.graphics.Color>(), ensureGradientColors(emptyList()))

        // Test 1 color expanded to 3
        val single = listOf(androidx.compose.ui.graphics.Color.Red)
        val expanded = ensureGradientColors(single)
        assertEquals(3, expanded.size)

        // Test 10 colors capped to 8
        val ten = List(10) { androidx.compose.ui.graphics.Color.Blue }
        assertEquals(8, ensureGradientColors(ten).size)

        // Test synchronous pixel compute output
        val pts = listOf(
            GradientPoint(0.2f, 0.2f, 0.5f, 0.5f),
            GradientPoint(0.8f, 0.2f, 0.1f, 0.9f),
            GradientPoint(0.5f, 0.8f, 0.9f, 0.1f)
        )
        val pixels = IntArray(32 * 56)
        computeGradientPixels(32, 56, expanded, pts, pixels)
        // Ensure first and last pixels have full alpha (0xFF000000)
        assertEquals(0xFF000000.toInt(), pixels[0] and 0xFF000000.toInt())
        assertEquals(0xFF000000.toInt(), pixels[32 * 56 - 1] and 0xFF000000.toInt())
    }

    @Test
    fun testQueueRowHeightReduction() {
        // FIX-5 P6 / P9b: Tombol Queue lama 68dp (10+48+10 dp via padding + sizeIn) menjadi 40dp (HeaderPillHeight langsung).
        // Satu baris tombol lama 80dp (68dp tombol + 4dp top + 8dp bottom) menjadi 52dp (40dp tombol + 4dp top + 8dp bottom).
        // Selisih penghematan tinggi baris adalah 28dp (bukan 16dp dari salah perbandingan 68dp vs 52dp).
        val oldButtonHeight = 10.dp + 48.dp + 10.dp // 68.dp
        val oldRowPadding = 4.dp + 8.dp // 12.dp
        val oldTotalRow = oldButtonHeight + oldRowPadding // 80.dp

        val newButtonHeight = com.djlibandro.ui.theme.HeaderPillHeight // 40.dp
        val newRowPadding = 4.dp + 8.dp // 12.dp
        val newTotalRow = newButtonHeight + newRowPadding // 52.dp

        val buttonHeightReduction = oldButtonHeight - newButtonHeight // 28.dp
        val rowHeightReduction = oldTotalRow - newTotalRow // 28.dp

        assertEquals(68.dp, oldButtonHeight)
        assertEquals(40.dp, newButtonHeight)
        assertEquals(80.dp, oldTotalRow)
        assertEquals(52.dp, newTotalRow)
        assertEquals(28.dp, buttonHeightReduction)
        assertEquals(28.dp, rowHeightReduction)
        assertEquals(108.dp, com.djlibandro.ui.theme.ActionPillWidth)
    }
}

