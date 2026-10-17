package com.djlibandro.ui.components

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DominantColorsTest {

    @Test
    fun testRgbToLabConversion() {
        // Pure black (0, 0, 0) -> L should be near 0
        val blackLab = DominantColors.Lab.fromRgb(0, 0, 0)
        assertEquals(0.0, blackLab.l, 0.1)

        // Pure white (255, 255, 255) -> L should be near 100
        val whiteLab = DominantColors.Lab.fromRgb(255, 255, 255)
        assertEquals(100.0, whiteLab.l, 0.5)
        assertEquals(0.0, whiteLab.a, 0.5)
        assertEquals(0.0, whiteLab.b, 0.5)
    }

    @Test
    fun testDeltaECIE94IdenticalColors() {
        val lab1 = DominantColors.Lab.fromRgb(250, 36, 60)
        val lab2 = DominantColors.Lab.fromRgb(250, 36, 60)
        assertEquals(0.0, lab1.deltaECIE94(lab2), 0.0001)
    }

    @Test
    fun testDeltaECIE94SlightlyDifferentColorsWithinThreshold6() {
        // Two very close shades of red
        val red1 = DominantColors.Lab.fromRgb(250, 36, 60)
        val red2 = DominantColors.Lab.fromRgb(248, 38, 58)
        val diff = red1.deltaECIE94(red2)
        assertTrue("Distance between close shades should be < 6.0, was $diff", diff < 6.0)
    }

    @Test
    fun testDeltaECIE94DifferentColorsAboveThreshold18() {
        // Red vs Blue
        val red = DominantColors.Lab.fromRgb(250, 36, 60)
        val blue = DominantColors.Lab.fromRgb(10, 132, 255)
        val diff = red.deltaECIE94(blue)
        assertTrue("Distance between red and blue should be > 18.0, was $diff", diff > 18.0)
    }
}
