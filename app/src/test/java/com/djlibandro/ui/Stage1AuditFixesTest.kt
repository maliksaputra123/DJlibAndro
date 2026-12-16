package com.djlibandro.ui

import androidx.compose.ui.unit.dp
import com.djlibandro.listBottomPadding
import com.djlibandro.mytag.GENRE_RULES
import com.djlibandro.mytag.MyTagDescriptions
import com.djlibandro.mytag.MyTagValues
import com.djlibandro.mytag.VOCAL_RULES
import com.djlibandro.ui.components.adaptiveMiniPlayerHeightDp
import com.djlibandro.ui.crates.formatDefaultCrateName
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.Locale

class Stage1AuditFixesTest {

    @Test
    fun adaptiveMiniPlayerHeight_stays48AtDefaultScaleAndGrowsForLargeFonts() {
        assertEquals(48f, adaptiveMiniPlayerHeightDp(1.0f), 0.01f)
        assertEquals(48f, adaptiveMiniPlayerHeightDp(0.85f), 0.01f)
        val at13 = adaptiveMiniPlayerHeightDp(1.3f)
        assertTrue("Expected > 55dp at 1.3x font scale, got $at13", at13 > 55f)
        val at20 = adaptiveMiniPlayerHeightDp(2.0f)
        assertTrue("Expected >= 72dp at 2.0x font scale, got $at20", at20 >= 72f)
        assertTrue("Expected <= 80dp cap, got ${adaptiveMiniPlayerHeightDp(3.0f)}", adaptiveMiniPlayerHeightDp(3.0f) <= 80f)
    }

    @Test
    fun listBottomPadding_usesAdaptiveMiniPlayerHeight() {
        assertEquals(110.dp, listBottomPadding(86.dp, hasTrack = true, miniPlayerHeight = 48.dp))
        assertEquals(118.dp, listBottomPadding(86.dp, hasTrack = true, miniPlayerHeight = 56.dp))
        assertEquals(86.dp, listBottomPadding(86.dp, hasTrack = false, miniPlayerHeight = 56.dp))
    }

    @Test
    fun formatDefaultCrateName_alwaysSeparatesPrefixAndDateWithSingleSpace() {
        val cal = Calendar.getInstance(Locale.US).apply {
            set(2026, Calendar.DECEMBER, 16, 20, 10, 0)
        }
        assertEquals("Crate 2026-12-16 20:10", formatDefaultCrateName("Crate", cal.time, Locale.US))
        assertEquals("Crate 2026-12-16 20:10", formatDefaultCrateName("Crate ", cal.time, Locale.US))
        assertEquals("2026-12-16 20:10", formatDefaultCrateName("   ", cal.time, Locale.US))
    }

    @Test
    fun myTagWizardCopy_isUniformEnglishAndPreservesAllRulesAndValues() {
        assertEquals(10, GENRE_RULES.size)
        assertEquals(5, VOCAL_RULES.size)
        assertEquals(4, MyTagDescriptions.ENERGIES.size)
        assertEquals("Pop/Dance", MyTagValues.GENRE_FALLBACK)

        val allCopy = buildList {
            add(MyTagValues.GENRE_NOTE)
            GENRE_RULES.forEach { addAll(it.questions) }
            VOCAL_RULES.forEach { add(it.question) }
            MyTagDescriptions.ENERGIES.forEach {
                add(it.feel)
                add(it.fit)
            }
        }
        val indonesianMarkers = listOf("Jangan", "Durasinya", "Tidak ada", "Liriknya", "Bisa ngobrol", "Goyang", "Orang sudah", "Semua teriak")
        for (line in allCopy) {
            for (marker in indonesianMarkers) {
                assertFalse("Unexpected Indonesian phrase '$marker' in: $line", line.contains(marker))
            }
        }
    }
}
