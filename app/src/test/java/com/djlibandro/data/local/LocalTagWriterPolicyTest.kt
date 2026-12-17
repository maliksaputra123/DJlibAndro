package com.djlibandro.data.local

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class LocalTagWriterPolicyTest {

    @Test
    fun mergeOnlyGenrePreservesAllOtherTagsAndNeverWritesEnergyVocalStatus() {
        val existing = mapOf(
            "TITLE" to arrayOf("Turn Down For What"),
            "ARTIST" to arrayOf("DJ Snake"),
            "COMMENT" to arrayOf("Original Serato Comment"),
            "GENRE" to arrayOf("Trap"),
            "BPM" to arrayOf("100")
        )

        val merged = mergeOnlyGenrePropertyMap(existing, "Tech House")

        assertArrayEquals(arrayOf("Tech House"), merged["GENRE"])
        assertArrayEquals(arrayOf("Turn Down For What"), merged["TITLE"])
        assertArrayEquals(arrayOf("DJ Snake"), merged["ARTIST"])
        assertArrayEquals(arrayOf("Original Serato Comment"), merged["COMMENT"])
        assertArrayEquals(arrayOf("100"), merged["BPM"])
        assertFalse(merged.containsKey("ENERGY"))
        assertFalse(merged.containsKey("VOCAL"))
        assertFalse(merged.containsKey("STATUS"))
        assertEquals(existing.size, merged.size)
    }

    @Test
    fun parseFilenameFallbackSplitsArtistAndTitle() {
        val parsed = TagLibAudioTagWriter.parseFilenameFallback("Fisher - Losing It (Extended)")
        assertEquals("Fisher", parsed.artist)
        assertEquals("Losing It (Extended)", parsed.title)
    }
}
