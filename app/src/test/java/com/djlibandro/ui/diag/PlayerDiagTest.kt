package com.djlibandro.ui.diag

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class PlayerDiagTest {

    @Before
    fun setUp() {
        PlayerDiag.clearForTest()
        PlayerDiag.timeProvider = { 12345L }
    }

    @After
    fun tearDown() {
        PlayerDiag.isEnabledForTest = null
        PlayerDiag.clearForTest()
        PlayerDiag.noGradientLoop = false
        PlayerDiag.noMarquee = false
        PlayerDiag.noClip = false
    }

    @Test
    fun testLogFormatLine() {
        val lineWithMsg = PlayerDiag.formatLine(12345L, "OPEN", "p=0.00")
        assertEquals("00012345 OPEN  p=0.00", lineWithMsg)

        val lineNoMsg = PlayerDiag.formatLine(12345L, "OPEN")
        assertEquals("00012345 OPEN ", lineNoMsg)

        val lineWrap = PlayerDiag.formatLine(100_000_042L, "JANK", "ms=45")
        assertEquals("00000042 JANK  ms=45", lineWrap)
    }

    @Test
    fun testRingBufferMax40Lines() {
        PlayerDiag.isEnabledForTest = true
        for (i in 1..45) {
            PlayerDiag.timeProvider = { i.toLong() }
            PlayerDiag.log("DRAG", "line=$i")
        }

        assertEquals(40, PlayerDiag.getRingBufferSize())
        val lines = PlayerDiag.getLastLines(40)
        assertEquals(40, lines.size)

        // Line 1 to 5 dropped, first surviving line should be line=6
        assertTrue(lines.first().contains("line=6"))
        // Last line should be line=45
        assertTrue(lines.last().contains("line=45"))
    }

    @Test
    fun testLogDisabledDoesNotWrite() {
        PlayerDiag.isEnabledForTest = false
        PlayerDiag.log("OPEN", "p=0.00")
        PlayerDiag.log("DRAG", "dy=10.0")

        assertEquals(0, PlayerDiag.getRingBufferSize())
        assertTrue(PlayerDiag.getLastLines().isEmpty())
    }
}
