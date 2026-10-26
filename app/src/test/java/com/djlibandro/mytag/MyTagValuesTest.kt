package com.djlibandro.mytag

import org.junit.Assert.assertEquals
import org.junit.Test

class MyTagValuesTest {

    @Test
    fun testGenresMatchPdfLiteral() {
        val expected = listOf(
            "House", "Afro", "UK Garage", "Jersey Club", "Baile/Miami",
            "Hip-Hop", "R&B", "Pop/Dance", "Bass", "Breaks", "Sample"
        )
        assertEquals(expected, MyTagValues.GENRES)
    }

    @Test
    fun testEnergiesMatchPdfLiteral() {
        val expected = listOf("Low", "Mid", "High", "Peak")
        assertEquals(expected, MyTagValues.ENERGIES)
    }

    @Test
    fun testVocalsMatchPdfLiteral() {
        val expected = listOf("Pop", "R&B", "Rap", "Indo", "Instrumental")
        assertEquals(expected, MyTagValues.VOCALS)
    }

    @Test
    fun testStatusesMatchPdfLiteral() {
        val expected = listOf("Untested", "Proven", "Flopped")
        assertEquals(expected, MyTagValues.STATUSES)
    }

    @Test
    fun testGenreFallbackIsPopDance() {
        assertEquals("Pop/Dance", MyTagValues.GENRE_FALLBACK)
    }
}
