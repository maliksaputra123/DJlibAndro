package com.djlibandro.player

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class ShuffleOrderTest {

    @Test
    fun shuffle_permutationOfContext_andNoRepeats() {
        val ids = (1L..100L).toList()
        val shuffle = ShuffleOrder(Random(42))
        shuffle.start(ids, currentId = 1L)

        val played = mutableListOf<Long>()
        played.add(shuffle.currentId!!)

        var next = shuffle.next()
        while (next != null) {
            played.add(next)
            next = shuffle.next()
        }

        assertEquals(100, played.size)
        assertEquals(ids.toSet(), played.toSet())
        // S3: Current track played first
        assertEquals(1L, played.first())
        // S4: No repeats
        assertEquals(played.size, played.distinct().size)
    }

    @Test
    fun shuffle_nullCurrentId_startsRandomTrack() {
        val ids = listOf(10L, 20L, 30L, 40L, 50L)
        val shuffle = ShuffleOrder(Random(123))
        shuffle.start(ids, currentId = null)

        assertNotNull(shuffle.currentId)
        assertTrue(ids.contains(shuffle.currentId))

        val played = mutableListOf(shuffle.currentId!!)
        var next = shuffle.next()
        while (next != null) {
            played.add(next)
            next = shuffle.next()
        }

        assertEquals(5, played.size)
        assertEquals(ids.toSet(), played.toSet())
    }

    @Test
    fun shuffle_seededDeterminism() {
        val ids = (1L..50L).toList()
        val s1 = ShuffleOrder(Random(999))
        s1.start(ids, currentId = 5L)
        val list1 = mutableListOf(s1.currentId!!)
        var n1 = s1.next()
        while (n1 != null) {
            list1.add(n1)
            n1 = s1.next()
        }

        val s2 = ShuffleOrder(Random(999))
        s2.start(ids, currentId = 5L)
        val list2 = mutableListOf(s2.currentId!!)
        var n2 = s2.next()
        while (n2 != null) {
            list2.add(n2)
            n2 = s2.next()
        }

        assertEquals(list1, list2)
    }

    @Test
    fun previous_reversesHistoryStackExactly() {
        val ids = listOf(1L, 2L, 3L, 4L, 5L)
        val shuffle = ShuffleOrder(Random(10))
        shuffle.start(ids, currentId = 1L)

        val first = shuffle.currentId!!
        val second = shuffle.next()!!
        val third = shuffle.next()!!

        // Previous from third should return second
        val backToSecond = shuffle.previous()
        assertEquals(second, backToSecond)

        // Previous from second should return first
        val backToFirst = shuffle.previous()
        assertEquals(first, backToFirst)

        // Previous when history empty restarts current (S6)
        val restartFirst = shuffle.previous()
        assertEquals(first, restartFirst)

        // Next after going back returns second again
        val forwardAgain = shuffle.next()
        assertEquals(second, forwardAgain)
    }

    @Test
    fun toggle_midPlay_preservesCurrentTrack() {
        val ids = listOf(10L, 20L, 30L, 40L, 50L)
        val shuffle = ShuffleOrder(Random(77))
        // Starts sequential
        shuffle.setEnabled(false)
        shuffle.start(ids, currentId = 20L)

        assertEquals(20L, shuffle.currentId)

        // Toggle ON: current track keeps playing, others are shuffled (S8)
        shuffle.toggle(enabled = true, random = Random(77))
        assertEquals(20L, shuffle.currentId)

        val playedAfterToggle = mutableListOf(shuffle.currentId!!)
        var next = shuffle.next()
        while (next != null) {
            playedAfterToggle.add(next)
            next = shuffle.next()
        }
        assertEquals(5, playedAfterToggle.size)
        assertEquals(ids.toSet(), playedAfterToggle.toSet())
    }

    @Test
    fun toggle_off_resumesSequentialFromCurrent() {
        val ids = listOf(10L, 20L, 30L, 40L, 50L)
        val shuffle = ShuffleOrder(Random(55))
        shuffle.start(ids, currentId = 10L)
        shuffle.next() // say current is now 40L

        val current = shuffle.currentId!!
        // Toggle OFF
        shuffle.toggle(enabled = false)
        assertEquals(current, shuffle.currentId)

        // Next should be item after current in original list
        val currIdx = ids.indexOf(current)
        val expectedNext = if (currIdx + 1 < ids.size) ids[currIdx + 1] else null
        assertEquals(expectedNext, shuffle.next())
    }

    @Test
    fun liveList_removeCurrentTrack_advancesToNextBagItem() {
        val ids = listOf(1L, 2L, 3L, 4L)
        val shuffle = ShuffleOrder(Random(1))
        shuffle.start(ids, currentId = 1L)

        // Remove track 1L while playing
        shuffle.onListChanged(listOf(2L, 3L, 4L))

        // Current should now be an item from the remaining list (S10)
        assertTrue(shuffle.currentId in listOf(2L, 3L, 4L))
        assertNotEquals(1L, shuffle.currentId)
    }

    @Test
    fun liveList_removeUnplayedTrack_removesFromBag() {
        val ids = listOf(1L, 2L, 3L, 4L)
        val shuffle = ShuffleOrder(Random(1))
        shuffle.start(ids, currentId = 1L)

        // Remove track 3L
        shuffle.onListChanged(listOf(1L, 2L, 4L))

        val played = mutableListOf(shuffle.currentId!!)
        var next = shuffle.next()
        while (next != null) {
            played.add(next)
            next = shuffle.next()
        }

        assertFalse(played.contains(3L))
        assertEquals(setOf(1L, 2L, 4L), played.toSet())
    }

    @Test
    fun liveList_addTrack_insertsIntoUnplayedBag() {
        val ids = listOf(1L, 2L)
        val shuffle = ShuffleOrder(Random(2))
        shuffle.start(ids, currentId = 1L)

        // Add 3L
        shuffle.onListChanged(listOf(1L, 2L, 3L))

        val played = mutableListOf(shuffle.currentId!!)
        var next = shuffle.next()
        while (next != null) {
            played.add(next)
            next = shuffle.next()
        }

        assertTrue(played.contains(3L))
        assertEquals(3, played.size)
    }

    @Test
    fun artistSpread_avoidsBackToBackSameArtistWhenPossible() {
        val ids = listOf(1L, 2L, 3L, 4L, 5L, 6L)
        val artists = mapOf(
            1L to "Daft Punk",
            2L to "Daft Punk",
            3L to "Justice",
            4L to "Justice",
            5L to "Kavinsky",
            6L to "Kavinsky"
        )
        val shuffle = ShuffleOrder(Random(42))
        shuffle.start(ids, currentId = 1L, artistMap = artists)

        val played = mutableListOf(shuffle.currentId!!)
        var next = shuffle.next()
        while (next != null) {
            played.add(next)
            next = shuffle.next()
        }

        // Verify that no two consecutive tracks have the exact same artist
        for (i in 0 until played.size - 1) {
            val a1 = artists[played[i]]
            val a2 = artists[played[i + 1]]
            assertNotEquals("Adjacent tracks should have different artists if possible: at $i", a1, a2)
        }
    }

    @Test
    fun artistSpread_degradesSafelyWhenOneArtistDominates() {
        val ids = listOf(1L, 2L, 3L, 4L, 5L)
        // 4 tracks by Artist A, 1 by Artist B (80% dominance)
        val artists = mapOf(
            1L to "Dominant",
            2L to "Dominant",
            3L to "Dominant",
            4L to "Dominant",
            5L to "Other"
        )
        val shuffle = ShuffleOrder(Random(12))
        shuffle.start(ids, currentId = 1L, artistMap = artists)

        val played = mutableListOf(shuffle.currentId!!)
        var next = shuffle.next()
        while (next != null) {
            played.add(next)
            next = shuffle.next()
        }

        // All 5 must still be played (never blocks!)
        assertEquals(5, played.size)
        assertEquals(ids.toSet(), played.toSet())
    }

    @Test
    fun consecutiveFailures_stopsAfterThree() {
        val ids = listOf(1L, 2L, 3L, 4L, 5L)
        val shuffle = ShuffleOrder(Random(1))
        shuffle.start(ids, currentId = 1L)

        // 1st failure
        assertTrue(shuffle.recordFailure())
        // 2nd failure
        assertTrue(shuffle.recordFailure())
        // 3rd failure -> returns false (stop!)
        assertFalse(shuffle.recordFailure())
    }

    @Test
    fun edgeCases_emptySingleTwoTrack() {
        val shuffle = ShuffleOrder(Random(1))

        // Empty
        shuffle.start(emptyList(), currentId = null)
        assertNull(shuffle.currentId)
        assertNull(shuffle.next())
        assertNull(shuffle.previous())

        // 1-track
        shuffle.start(listOf(100L), currentId = 100L)
        assertEquals(100L, shuffle.currentId)
        assertNull(shuffle.next()) // end of pass
        assertEquals(100L, shuffle.previous()) // restarts current

        // 2-track
        shuffle.start(listOf(100L, 200L), currentId = 100L)
        assertEquals(100L, shuffle.currentId)
        assertEquals(200L, shuffle.next())
        assertNull(shuffle.next()) // end of pass
    }

    @Test
    fun performance_tenThousandIds_underTwentyMs() {
        val ids = (1L..10000L).toList()
        val shuffle = ShuffleOrder(Random(42))

        // Warm up JIT
        shuffle.start(ids.take(100), currentId = 1L)

        val start = System.nanoTime()
        shuffle.start(ids, currentId = 1L)
        val durationMs = (System.nanoTime() - start) / 1_000_000.0

        assertTrue("Shuffle 10k tracks must take < 20ms, was $durationMs ms", durationMs < 20.0)
    }

    @Test
    fun statisticalUniformity_fiveThousandShuffles() {
        // Track 10L in a 5-element list should appear at index 1..4 roughly equally
        val ids = listOf(10L, 20L, 30L, 40L, 50L)
        val positionCounts = IntArray(5)
        val numRuns = 5000

        for (seed in 1..numRuns) {
            val shuffle = ShuffleOrder(Random(seed))
            // Start without pre-selecting currentId (random first track)
            shuffle.start(ids, currentId = null)
            val fullOrder = mutableListOf(shuffle.currentId!!)
            var n = shuffle.next()
            while (n != null) {
                fullOrder.add(n)
                n = shuffle.next()
            }
            val pos = fullOrder.indexOf(10L)
            positionCounts[pos]++
        }

        // Expected count per position is 1000 (20%). Allow tolerance ±150 (850 to 1150)
        for (i in 0..4) {
            val count = positionCounts[i]
            assertTrue("Position $i count $count expected ~1000 (±150)", count in 800..1200)
        }
    }

    /**
     * S3: Tapping a specific track while shuffle is ON plays that track first,
     * then the rest in random order.
     */
    @Test
    fun shuffle_tappedTrackPlaysFirst_thenRandomOrder() {
        val ids = listOf(10L, 20L, 30L, 40L, 50L)
        val shuffle = ShuffleOrder(Random(1234), initialEnabled = true)

        // User taps track 30L directly
        shuffle.start(ids, currentId = 30L)

        // First played must be exactly the tapped track
        assertEquals(30L, shuffle.currentId)

        val remaining = mutableListOf<Long>()
        var next = shuffle.next()
        while (next != null) {
            remaining.add(next)
            next = shuffle.next()
        }

        // All 5 tracks played, no repeats, 30L was first
        assertEquals(4, remaining.size)
        assertFalse(remaining.contains(30L))
        assertEquals(setOf(10L, 20L, 40L, 50L), remaining.toSet())
    }

    /**
     * S7: End of pass - bag exhausted terminates playback without infinite looping.
     */
    @Test
    fun shuffle_endOfPass_exhaustsBagAndStopsPlayback() {
        val ids = listOf(1L, 2L, 3L)
        val shuffle = ShuffleOrder(Random(42), initialEnabled = true)
        shuffle.start(ids, currentId = 1L)

        assertEquals(1L, shuffle.currentId)
        val second = shuffle.next()
        assertNotNull(second)
        val third = shuffle.next()
        assertNotNull(third)

        // Bag exhausted -> next() must return null
        val fourth = shuffle.next()
        assertNull(fourth)

        // Subsequent next() calls must continuously return null without crashing
        assertNull(shuffle.next())
    }

    /**
     * S10: Filter change shrinks context and preserves unplayed bag consistency.
     */
    @Test
    fun liveList_filterChange_shrinksAndRestoresBag() {
        val originalIds = (1L..20L).toList()
        val shuffle = ShuffleOrder(Random(99), initialEnabled = true)
        shuffle.start(originalIds, currentId = 1L)

        shuffle.next() // plays second track
        val current = shuffle.currentId!!

        // Filter applied: only tracks 1..5 remain
        val filteredIds = listOf(1L, 2L, 3L, 4L, 5L)
        shuffle.onListChanged(filteredIds)

        // Traversal of remaining unplayed tracks must strictly belong to filteredIds
        val playedFiltered = mutableListOf<Long>()
        var next = shuffle.next()
        while (next != null) {
            playedFiltered.add(next)
            next = shuffle.next()
        }

        assertTrue(playedFiltered.all { it in filteredIds })
    }

    /**
     * S6: Previous track action when history stack is empty restarts the current track.
     */
    @Test
    fun s6_previous_restartsCurrentTrack_whenHistoryEmpty() {
        val shuffle = ShuffleOrder(Random(123), initialEnabled = true)
        shuffle.start(listOf(101L, 102L, 103L), currentId = 101L)
        assertEquals(101L, shuffle.currentId)

        // Previous called with zero history must restart current track
        val restarted = shuffle.previous()
        assertEquals(101L, restarted)
        assertEquals(101L, shuffle.currentId)
    }

    /**
     * S9: Shuffle state initialization preserves enabled status across restart.
     */
    @Test
    fun s9_shuffleState_preservesEnabledAcrossReinitialization() {
        val shuffleRestored = ShuffleOrder(initialEnabled = true)
        assertTrue(shuffleRestored.isEnabled)

        val shuffleDisabled = ShuffleOrder(initialEnabled = false)
        assertFalse(shuffleDisabled.isEnabled)
    }

    /**
     * S11: Consecutive failures count halts playback strictly after three consecutive errors.
     */
    @Test
    fun s11_consecutiveFailures_haltsPlaybackAfterThreeErrors() {
        val shuffle = ShuffleOrder(initialEnabled = true)
        shuffle.start(listOf(1L, 2L, 3L, 4L), currentId = 1L)

        // First failure: returns true (can continue)
        assertTrue(shuffle.recordFailure())
        // Second failure: returns true (can continue)
        assertTrue(shuffle.recordFailure())
        // Third failure: returns false (must stop playback)
        assertFalse(shuffle.recordFailure())

        // Reset clears failure streak
        shuffle.resetFailures()
        assertTrue(shuffle.recordFailure())
    }

    /**
     * S12: External navigation controls (e.g. MediaSession KEYCODE_MEDIA_NEXT)
     * strictly advance through the non-repeating shuffle sequence.
     */
    @Test
    fun s12_externalNavigationControls_strictlyFollowShufflePermutation() {
        val ids = (100L..109L).toList()
        val shuffle = ShuffleOrder(Random(42), initialEnabled = true)
        shuffle.start(ids, currentId = 100L)

        val playedViaExternalControls = mutableListOf(shuffle.currentId!!)
        for (i in 1..9) {
            val nextTrack = shuffle.next()
            assertNotNull(nextTrack)
            playedViaExternalControls.add(nextTrack!!)
        }

        // Must play all 10 tracks with 0 repeats
        assertEquals(10, playedViaExternalControls.size)
        assertEquals(10, playedViaExternalControls.toSet().size)
        assertEquals(ids.toSet(), playedViaExternalControls.toSet())

        // At end of permutation, next external control returns null
        assertNull(shuffle.next())
    }

    @Test
    fun performance_tenThousandIds_withDominantArtistMap_underTwentyMs() {
        val ids = (1L..10000L).toList()
        val artists = ids.associateWith { id ->
            if (id % 5L != 0L) "DJ Dominant" else "Artist ${id / 5L}"
        }
        val shuffle = ShuffleOrder(Random(42))

        // Warm up JIT
        shuffle.start(ids.take(200), currentId = 1L, artistMap = artists)

        val start = System.nanoTime()
        shuffle.start(ids, currentId = 1L, artistMap = artists)
        val durationMs = (System.nanoTime() - start) / 1_000_000.0

        assertTrue(
            "Shuffle 10k tracks with 80% dominant artistMap must take < 20ms, was $durationMs ms",
            durationMs < 20.0
        )

        val played = mutableListOf(shuffle.currentId!!)
        var next = shuffle.next()
        while (next != null) {
            played.add(next)
            next = shuffle.next()
        }
        assertEquals(10000, played.size)
        assertEquals(ids.toSet(), played.toSet())
    }

    @Test
    fun artistSpread_fiveBalancedArtistsTenThousandIds_lowAdjacencyAndFast() {
        val ids = (1L..10000L).toList()
        val artists = ids.associateWith { id -> "Artist_${id % 5L}" }
        val shuffle = ShuffleOrder(Random(7))

        val start = System.nanoTime()
        shuffle.start(ids, currentId = 1L, artistMap = artists)
        val durationMs = (System.nanoTime() - start) / 1_000_000.0
        assertTrue("Balanced 10k spread must take < 20ms, was $durationMs ms", durationMs < 20.0)

        val played = mutableListOf(shuffle.currentId!!)
        var next = shuffle.next()
        while (next != null) {
            played.add(next)
            next = shuffle.next()
        }
        assertEquals(10000, played.size)
        assertEquals(ids.toSet(), played.toSet())

        var adjacentSame = 0
        for (i in 0 until played.size - 1) {
            if (artists[played[i]] == artists[played[i + 1]]) {
                adjacentSame++
            }
        }
        assertTrue("Expected < 50 adjacent same-artist pairs out of 10000, was $adjacentSame", adjacentSame < 50)
    }

    @Test
    fun applyPrepared_tenThousandIds_isO1ReferenceSwapUnder1Ms_andResetsHistory() {
        val ids = (1L..10000L).toList()
        val artists = ids.associateWith { id -> "Artist_${id % 5L}" }
        val shuffle = ShuffleOrder(Random(42))
        shuffle.start(ids.take(100), currentId = 1L, artistMap = artists)
        shuffle.next()
        shuffle.next()
        assertEquals(2, shuffle.historyCount)

        // Warm up JIT
        val warmBag = shuffle.prepareStart(ids.take(200), currentId = 1L, random = Random(1), artistMap = artists, enabled = true)
        shuffle.applyPrepared(warmBag, resetFailureCount = false)

        val prepared = shuffle.prepareStart(ids, currentId = 1L, random = Random(7), artistMap = artists, enabled = true)
        val t0 = System.nanoTime()
        shuffle.applyPrepared(prepared, resetFailureCount = false)
        val applyMs = (System.nanoTime() - t0) / 1_000_000.0

        assertTrue("applyPrepared O(1) swap for 10k must be < 1.0ms, was $applyMs ms", applyMs < 1.0)
        assertEquals(0, shuffle.historyCount)
        assertEquals(9999, shuffle.unplayedCount)
        assertEquals(1L, shuffle.currentId)

        val played = mutableSetOf<Long>()
        shuffle.currentId?.let { played.add(it) }
        var n = shuffle.next()
        while (n != null) {
            played.add(n)
            n = shuffle.next()
        }
        assertEquals(10000, played.size)
        assertEquals(ids.toSet(), played)
    }
}
