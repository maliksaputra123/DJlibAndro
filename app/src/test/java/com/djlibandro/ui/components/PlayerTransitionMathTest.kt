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
}
