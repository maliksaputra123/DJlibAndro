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
}
