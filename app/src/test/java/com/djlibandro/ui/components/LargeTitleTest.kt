package com.djlibandro.ui.components

import org.junit.Assert.assertEquals
import org.junit.Test

class LargeTitleTest {

    @Test
    fun testLargeTitleCollapse_topState() {
        val titleHeightPx = 156f // 52dp * 3 on J7
        val startOffsetPx = 60f  // 20dp * 3 on J7
        // When offset is 0, collapse progress must be 0
        assertEquals(0f, largeTitleCollapse(0f, titleHeightPx, startOffsetPx), 0.0001f)
        // When offset is negative (overscroll/pull), collapse progress must be 0
        assertEquals(0f, largeTitleCollapse(-20f, titleHeightPx, startOffsetPx), 0.0001f)
        // When offset is exactly startOffsetPx (20dp), collapse progress must still be 0
        assertEquals(0f, largeTitleCollapse(startOffsetPx, titleHeightPx, startOffsetPx), 0.0001f)
    }

    @Test
    fun testLargeTitleCollapse_inProgress() {
        val titleHeightPx = 156f
        val startOffsetPx = 60f
        val midPoint = (startOffsetPx + titleHeightPx) / 2f
        // Halfway between 60 and 156 (108) must be 0.5
        assertEquals(0.5f, largeTitleCollapse(midPoint, titleHeightPx, startOffsetPx), 0.0001f)
    }

    @Test
    fun testLargeTitleCollapse_fullyCollapsed() {
        val titleHeightPx = 156f
        val startOffsetPx = 60f
        // When offset reaches titleHeightPx, collapse progress must be 1.0
        assertEquals(1f, largeTitleCollapse(titleHeightPx, titleHeightPx, startOffsetPx), 0.0001f)
        // When offset exceeds titleHeightPx, collapse progress must stay capped at 1.0
        assertEquals(1f, largeTitleCollapse(200f, titleHeightPx, startOffsetPx), 0.0001f)
    }

    @Test
    fun testLargeTitleCollapse_defaultStartOffsetCalculation() {
        // With titleHeightPx = 156f, default startOffset is 156 * 20/52 = 60f
        assertEquals(0f, largeTitleCollapse(0f, 156f), 0.0001f)
        assertEquals(0f, largeTitleCollapse(60f, 156f), 0.0001f)
        assertEquals(1f, largeTitleCollapse(156f, 156f), 0.0001f)
    }

    @Test
    fun testLargeTitleCollapse_edgeCases() {
        // Zero or negative titleHeight
        assertEquals(0f, largeTitleCollapse(0f, 0f), 0.0001f)
        assertEquals(1f, largeTitleCollapse(10f, 0f), 0.0001f)
        assertEquals(0f, largeTitleCollapse(0f, -50f), 0.0001f)
        // StartOffset >= titleHeight
        assertEquals(0f, largeTitleCollapse(50f, 100f, 100f), 0.0001f)
        assertEquals(1f, largeTitleCollapse(100f, 100f, 100f), 0.0001f)
    }
}
