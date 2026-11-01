package com.djlibandro.player

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class PlaybackControllerTest {

    @Test
    fun initialDefaults() {
        val controller = PlaybackController()
        assertEquals(PlaybackContextType.QUEUE, controller.activeContextType)
        assertTrue(controller.currentIds.isEmpty())
        assertNull(controller.lastTrackId)
        assertEquals(-1, controller.lastIndex)
        assertFalse(controller.isShuffleEnabled)
    }

    @Test
    fun setContext_inboxSequential() {
        val controller = PlaybackController()
        controller.toggleShuffle(false)

        val ids = listOf(101L, 102L, 103L)
        controller.setContext(
            contextType = PlaybackContextType.INBOX,
            ids = ids,
            currentTrackId = 101L,
            startShuffle = false
        )

        assertEquals(PlaybackContextType.INBOX, controller.activeContextType)
        assertEquals(ids, controller.currentIds)
        assertEquals(101L, controller.lastTrackId)
        assertEquals(0, controller.lastIndex)
        assertFalse(controller.isShuffleEnabled)

        // Next item
        val next = controller.nextId(101L)
        assertEquals(102L, next)
        assertEquals(102L, controller.lastTrackId)
        assertEquals(1, controller.lastIndex)

        // Next item
        val next2 = controller.nextId(102L)
        assertEquals(103L, next2)

        // End of list
        val next3 = controller.nextId(103L)
        assertNull(next3)

        // Previous item
        val prev = controller.previousId(103L)
        assertEquals(102L, prev)
    }

    @Test
    fun setContext_crateShuffleMode() {
        val controller = PlaybackController()
        val ids = listOf(1L, 2L, 3L, 4L, 5L)

        controller.setContext(
            contextType = PlaybackContextType.CRATE,
            ids = ids,
            currentTrackId = 3L,
            startShuffle = true,
            random = Random(42)
        )

        assertEquals(PlaybackContextType.CRATE, controller.activeContextType)
        assertTrue(controller.isShuffleEnabled)
        assertEquals(3L, controller.lastTrackId)

        val played = mutableListOf(3L)
        var n = controller.nextId(3L)
        while (n != null) {
            played.add(n)
            n = controller.nextId(n)
        }

        // Must play all 5 items with no repeats
        assertEquals(5, played.size)
        assertEquals(ids.toSet(), played.toSet())
        assertEquals(3L, played.first()) // Started with 3L
    }

    @Test
    fun updateIds_onlyAffectsActiveContext() {
        val controller = PlaybackController()
        controller.toggleShuffle(false)
        val initialIds = listOf(1L, 2L, 3L)

        controller.setContext(
            contextType = PlaybackContextType.LIBRARY,
            ids = initialIds,
            currentTrackId = 1L
        )

        // Updating a different context (QUEUE) should NOT change currentIds
        controller.updateIds(PlaybackContextType.QUEUE, listOf(99L, 100L))
        assertEquals(initialIds, controller.currentIds)

        // Updating the active context (LIBRARY) should update currentIds
        val updatedIds = listOf(1L, 3L, 4L)
        controller.updateIds(PlaybackContextType.LIBRARY, updatedIds)
        assertEquals(updatedIds, controller.currentIds)
    }

    @Test
    fun toggleShuffle_midPlayback() {
        val controller = PlaybackController()
        controller.toggleShuffle(false)

        val ids = listOf(10L, 20L, 30L, 40L, 50L)
        controller.setContext(
            contextType = PlaybackContextType.QUEUE,
            ids = ids,
            currentTrackId = 20L
        )

        assertEquals(20L, controller.lastTrackId)
        assertFalse(controller.isShuffleEnabled)

        // Toggle shuffle ON
        controller.toggleShuffle(true, random = Random(99))
        assertTrue(controller.isShuffleEnabled)

        // Current track remains 20L, next should draw from shuffled remainder
        val next = controller.nextId(20L)
        assertNotNull(next)
        assertNotEquals(20L, next)
        assertTrue(next in ids)
    }

    @Test
    fun failureTracking_stopsAfterThree() {
        val controller = PlaybackController()
        assertTrue(controller.recordFailure())
        assertTrue(controller.recordFailure())
        assertFalse(controller.recordFailure()) // 3rd failure stops

        controller.resetFailures()
        assertTrue(controller.recordFailure())
    }

    @Test
    fun emptyContext_returnsNullOnNavigation() {
        val controller = PlaybackController()
        controller.setContext(
            contextType = PlaybackContextType.QUEUE,
            ids = emptyList(),
            currentTrackId = null
        )

        assertNull(controller.nextId(null))
        assertNull(controller.previousId(null))
    }

    @Test
    fun setContext_queueChanges_preservesShuffleBagAndHistory_S10() {
        val controller = PlaybackController()
        val initialIds = listOf(1L, 2L, 3L, 4L, 5L)

        // Start shuffle on initial list
        controller.setContext(
            contextType = PlaybackContextType.QUEUE,
            ids = initialIds,
            currentTrackId = 1L,
            startShuffle = true,
            random = Random(42)
        )
        assertTrue(controller.isShuffleEnabled)
        assertEquals(1L, controller.shuffleOrder.currentId)

        // Advance to next track (pops from unplayed bag to history)
        val next1 = controller.nextId(1L)
        assertNotNull(next1)
        assertEquals(1, controller.shuffleOrder.historyCount)

        // Simulate queue modification: track 5L deleted, track 6L added
        val updatedIds = listOf(1L, 2L, 3L, 4L, 6L)
        controller.setContext(
            contextType = PlaybackContextType.QUEUE,
            ids = updatedIds,
            currentTrackId = next1
        )

        // History count preserved (1L is still in history, not reset)
        assertEquals(1, controller.shuffleOrder.historyCount)
        assertEquals(next1, controller.shuffleOrder.currentId)

        // Drain the remaining bag
        val played = mutableListOf(1L, next1!!)
        var n = controller.nextId(next1)
        while (n != null) {
            played.add(n)
            n = controller.nextId(n)
        }

        // 5L was removed, 6L was added, no track repeated
        assertFalse("Removed track 5L should not be played", played.contains(5L))
        assertTrue("Added track 6L should be played", played.contains(6L))
        assertEquals(updatedIds.toSet(), played.toSet())
        assertEquals(updatedIds.size, played.size)
    }
}
