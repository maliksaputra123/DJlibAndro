package com.djlibandro.ui.components

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** A1 (audit A5): the small nav title never runs under the back button or action icons. */
class NavTitleSlotTest {
    @Test fun centredWhenThereIsRoom() {
        val s = navTitleSlot(barWidth = 1000, navWidth = 100, actionsWidth = 100, titleWidth = 200, gap = 10)
        assertEquals(400, s.x)
        assertEquals(200, s.maxWidth)
    }

    @Test fun slidesLeftWhenActionsAreWide() {
        // Local Library: back (48) + 4 actions (192) on a 358 dp bar, title ~110 dp.
        val s = navTitleSlot(barWidth = 358, navWidth = 48, actionsWidth = 192, titleWidth = 110, gap = 8)
        assertTrue(s.x >= 56)
        assertTrue(s.x + s.maxWidth <= 358 - 192 - 8)
    }

    @Test fun ellipsizesWhenNoRoom() {
        val s = navTitleSlot(barWidth = 300, navWidth = 48, actionsWidth = 192, titleWidth = 200, gap = 8)
        assertEquals(56, s.x)
        assertEquals(300 - 192 - 8 - 56, s.maxWidth)
    }

    @Test fun noSlotsMeansFullWidth() {
        val s = navTitleSlot(barWidth = 400, navWidth = 0, actionsWidth = 0, titleWidth = 100, gap = 8)
        assertEquals(150, s.x)
        assertEquals(100, s.maxWidth)
    }
}
