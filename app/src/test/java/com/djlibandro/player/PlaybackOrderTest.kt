package com.djlibandro.player

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PlaybackOrderTest {

    private val ids = listOf(10L, 20L, 30L, 40L, 50L)

    @Test
    fun nextPlayIndex_emptyList_returnsNull() {
        assertNull(nextPlayIndex(emptyList(), currentId = 10L, lastIndex = -1))
    }

    @Test
    fun nextPlayIndex_nullCurrentId_returnsZero() {
        assertEquals(0, nextPlayIndex(ids, currentId = null, lastIndex = -1))
    }

    @Test
    fun nextPlayIndex_middleTrack_returnsNextIndex() {
        assertEquals(2, nextPlayIndex(ids, currentId = 20L, lastIndex = 1))
    }

    @Test
    fun nextPlayIndex_endOfList_returnsNull() {
        assertNull(nextPlayIndex(ids, currentId = 50L, lastIndex = 4))
    }

    @Test
    fun nextPlayIndex_missingTrackWithLastIndex2Of5_returns2() {
        // Track 999 is missing, lastIndex was 2, element shifts into index 2
        assertEquals(2, nextPlayIndex(ids, currentId = 999L, lastIndex = 2))
    }

    @Test
    fun nextPlayIndex_missingTrackWithLastIndexOutOfBounds_returnsNull() {
        assertNull(nextPlayIndex(ids, currentId = 999L, lastIndex = 5))
    }

    @Test
    fun nextPlayIndex_foreignTrackNeverSeen_returns0() {
        assertEquals(0, nextPlayIndex(ids, currentId = 999L, lastIndex = -1))
    }

    @Test
    fun previousPlayIndex_emptyList_returnsNull() {
        assertNull(previousPlayIndex(emptyList(), currentId = 10L, lastIndex = -1))
    }

    @Test
    fun previousPlayIndex_nullCurrentId_returnsZero() {
        assertEquals(0, previousPlayIndex(ids, currentId = null, lastIndex = -1))
    }

    @Test
    fun previousPlayIndex_middleTrack_returnsPreviousIndex() {
        assertEquals(1, previousPlayIndex(ids, currentId = 30L, lastIndex = 2))
    }

    @Test
    fun previousPlayIndex_fromIndex0_returnsNull() {
        assertNull(previousPlayIndex(ids, currentId = 10L, lastIndex = 0))
    }

    @Test
    fun previousPlayIndex_missingTrackWithLastIndex0_returnsNull() {
        assertNull(previousPlayIndex(ids, currentId = 999L, lastIndex = 0))
    }

    @Test
    fun previousPlayIndex_missingTrackWithLastIndex2Of5_returns1() {
        assertEquals(1, previousPlayIndex(ids, currentId = 999L, lastIndex = 2))
    }

    @Test
    fun previousPlayIndex_foreignTrackNeverSeen_returns0() {
        assertEquals(0, previousPlayIndex(ids, currentId = 999L, lastIndex = -1))
    }
}
