package com.djlibandro.ui.mytag

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TagSummaryRowTest {

    @Test
    fun testFormatTagSummaryWhenUntaggedReturnsNull() {
        // When all tags are null, formatTagSummary returns null (rendered as "Add tags")
        assertNull(formatTagSummary(null, null, null, null))
        assertNull(formatTagSummary(null, null, null, "Untested"))
    }

    @Test
    fun testFormatTagSummaryWithGenreOnly() {
        val summary = formatTagSummary("House", null, null, "Untested")
        assertEquals("House · Untested", summary)
    }

    @Test
    fun testFormatTagSummaryWithGenreAndEnergy() {
        val summary = formatTagSummary("Jersey Club", "High", null, "Untested")
        assertEquals("Jersey Club · High · Untested", summary)
    }

    @Test
    fun testFormatTagSummaryWithAllFields() {
        val summary = formatTagSummary("UK Garage", "Peak", "Rap", "Proven")
        assertEquals("UK Garage · Peak · Rap · Proven", summary)
    }

    @Test
    fun testFormatTagSummaryNullVocalSkipped() {
        val summary = formatTagSummary("Baile/Miami", "Low", null, "Flopped")
        assertEquals("Baile/Miami · Low · Flopped", summary)
    }

    @Test
    fun testFormatTagSummaryBlankStringsSkipped() {
        val summary = formatTagSummary("Afro", "  ", "Indo", "Untested")
        assertEquals("Afro · Indo · Untested", summary)
    }

    @Test
    fun testFormatTagSummaryStatusProvenOnly_notNull() {
        val summary = formatTagSummary(null, null, null, "Proven")
        assertEquals("Proven", summary)
    }

    @Test
    fun testFormatTagSummaryStatusFloppedOnly_notNull() {
        val summary = formatTagSummary(null, null, null, "Flopped")
        assertEquals("Flopped", summary)
    }

    @Test
    fun testFormatTagSummaryEnergyOnly() {
        val summary = formatTagSummary(null, "High", null, "Untested")
        assertEquals("High · Untested", summary)
    }

    @Test
    fun testFormatTagSummaryVocalOnly() {
        val summary = formatTagSummary(null, null, "Rap", "Untested")
        assertEquals("Rap · Untested", summary)
    }
}
