package com.djlibandro.ui.components

import org.junit.Assert.assertEquals
import org.junit.Test

class ElasticSlidersTest {

    @Test
    fun testFormatDuration() {
        assertEquals("00:00", formatDuration(0L))
        assertEquals("00:05", formatDuration(5_000L))
        assertEquals("01:05", formatDuration(65_000L))
        assertEquals("03:45", formatDuration(225_000L))
        assertEquals("61:01", formatDuration(3_661_000L))
    }

    @Test
    fun testNegativeDurationClampedToZero() {
        assertEquals("00:00", formatDuration(-5000L))
    }
}
