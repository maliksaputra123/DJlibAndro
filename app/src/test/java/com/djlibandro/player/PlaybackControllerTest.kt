package com.djlibandro.player

import kotlinx.coroutines.launch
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

    @Test
    fun setContextAsync_andToggleShuffleAsync_buildOrderOffCallerThread() {
        val executor = java.util.concurrent.Executors.newSingleThreadExecutor { runnable ->
            Thread(runnable, "w2-shuffle-worker")
        }
        val bgDispatcher = object : kotlinx.coroutines.CoroutineDispatcher() {
            override fun dispatch(context: kotlin.coroutines.CoroutineContext, block: Runnable) {
                executor.execute(block)
            }
        }
        try {
            val controller = PlaybackController(computeDispatcher = bgDispatcher)
            val callerThreadName = Thread.currentThread().name
            val ids = (1L..10000L).toList()
            val artists = ids.associateWith { id -> "Artist_${id % 5L}" }

            kotlinx.coroutines.runBlocking {
                controller.setContextAsync(
                    contextType = PlaybackContextType.QUEUE,
                    ids = ids,
                    currentTrackId = null,
                    artistMap = artists,
                    startShuffle = true,
                    random = Random(42)
                )
            }

            assertTrue(
                "Expected build thread prefix 'w2-shuffle-worker', got '${controller.lastBuildThreadName}'",
                controller.lastBuildThreadName?.startsWith("w2-shuffle-worker") == true
            )
            assertTrue(
                "Build thread must not equal caller thread ($callerThreadName)",
                controller.lastBuildThreadName != callerThreadName
            )
            assertTrue(controller.isShuffleEnabled)
            assertNotNull(controller.shuffleOrder.currentId)

            kotlinx.coroutines.runBlocking {
                controller.toggleShuffleAsync(enabled = false)
                controller.toggleShuffleAsync(enabled = true, random = Random(99))
            }
            assertTrue(
                "Expected toggle build thread prefix 'w2-shuffle-worker', got '${controller.lastBuildThreadName}'",
                controller.lastBuildThreadName?.startsWith("w2-shuffle-worker") == true
            )
            assertTrue(controller.isShuffleEnabled)
        } finally {
            executor.shutdownNow()
        }
    }

    @Test
    fun setContextAsync_realLibrary1717And10k_callerThreadUnder8ms_andTotalUnder20ms() {
        val controller = PlaybackController() // default Dispatchers.Default
        kotlinx.coroutines.runBlocking {
            controller.setContextAsync(
                contextType = PlaybackContextType.LIBRARY,
                ids = (1L..50L).toList(),
                currentTrackId = 1L,
                artistMap = mapOf(1L to "Warm"),
                startShuffle = true,
                random = Random(1)
            )
        }
        val sizes = listOf(1717, 10000)
        for (size in sizes) {
            val ids = (1L..size.toLong()).toList()
            val artists = ids.associateWith { id ->
                if (id % 5L != 0L) "DJ Dominant" else "Artist_${id / 5L}"
            }
            val mainThreadName = Thread.currentThread().name
            var callerHandoffMs = 0.0
            val totalStart = System.nanoTime()
            kotlinx.coroutines.runBlocking {
                val handoffStart = System.nanoTime()
                val job = launch(kotlinx.coroutines.Dispatchers.Unconfined) {
                    controller.setContextAsync(
                        contextType = PlaybackContextType.LIBRARY,
                        ids = ids,
                        currentTrackId = 1L,
                        artistMap = artists,
                        startShuffle = true,
                        random = Random(42)
                    )
                }
                callerHandoffMs = (System.nanoTime() - handoffStart) / 1_000_000.0
                job.join()
            }
            val roundTripMs = (System.nanoTime() - totalStart) / 1_000_000.0
            val buildMs = controller.lastBuildDurationMs
            println("W2_BENCH size=$size callerHandoffMs=$callerHandoffMs buildMs=$buildMs roundTripMs=$roundTripMs buildThread=${controller.lastBuildThreadName}")
            assertTrue(
                "Expected Dispatchers.Default build off caller thread '$mainThreadName', got '${controller.lastBuildThreadName}'",
                controller.lastBuildThreadName != mainThreadName
            )
            assertTrue("Caller handoff for size=$size must be < 8ms, was $callerHandoffMs ms", callerHandoffMs < 8.0)
            assertTrue("Background build for size=$size must be < 20ms, was $buildMs ms", buildMs < 20.0)
        }
    }

    @Test
    fun nextId_preservesConsecutiveFailureCount_untilResetFailuresCalled() {
        val controller = PlaybackController()
        controller.setContext(
            contextType = PlaybackContextType.QUEUE,
            ids = listOf(1L, 2L, 3L, 4L),
            currentTrackId = 1L,
            startShuffle = true,
            random = Random(7)
        )

        assertTrue("1st failure allows skip", controller.recordFailure())
        assertNotNull(controller.nextId(1L))
        assertTrue("2nd failure after auto-skip allows skip", controller.recordFailure())
        assertNotNull(controller.nextId(controller.shuffleOrder.currentId))
        assertFalse("3rd consecutive failure after two auto-skips must stop", controller.recordFailure())

        controller.resetFailures()
        assertTrue("After explicit resetFailures, failure count starts fresh", controller.recordFailure())
    }

    @Test
    fun concurrentUpdateIds_duringSetContextAsync_preservesUpdatedIds() {
        val releaseWorker = java.util.concurrent.CountDownLatch(1)
        val workerStarted = java.util.concurrent.CountDownLatch(1)
        val executor = java.util.concurrent.Executors.newSingleThreadExecutor { r ->
            Thread(r, "race-test-worker")
        }
        val gatedDispatcher = object : kotlinx.coroutines.CoroutineDispatcher() {
            override fun dispatch(context: kotlin.coroutines.CoroutineContext, block: Runnable) {
                executor.execute {
                    workerStarted.countDown()
                    releaseWorker.await(5, java.util.concurrent.TimeUnit.SECONDS)
                    block.run()
                }
            }
        }
        try {
            val controller = PlaybackController(computeDispatcher = gatedDispatcher)
            kotlinx.coroutines.runBlocking {
                val buildJob = launch(kotlinx.coroutines.Dispatchers.Default) {
                    controller.setContextAsync(
                        contextType = PlaybackContextType.QUEUE,
                        ids = listOf(1L, 2L, 3L),
                        currentTrackId = 1L,
                        startShuffle = true,
                        random = Random(42)
                    )
                }
                assertTrue(workerStarted.await(5, java.util.concurrent.TimeUnit.SECONDS))
                // Room emits a newly added track while off-thread prepareStart is running
                controller.updateIds(PlaybackContextType.QUEUE, listOf(1L, 2L, 3L, 4L))
                releaseWorker.countDown()
                buildJob.join()

                assertEquals(listOf(1L, 2L, 3L, 4L), controller.currentIds)
                val played = mutableSetOf<Long>()
                controller.shuffleOrder.currentId?.let { played.add(it) }
                var next = controller.nextId(controller.shuffleOrder.currentId)
                while (next != null) {
                    played.add(next)
                    next = controller.nextId(next)
                }
                assertTrue("Newly added track 4L must not be lost by stale applyPrepared", played.contains(4L))
                assertEquals(setOf(1L, 2L, 3L, 4L), played)
            }
        } finally {
            releaseWorker.countDown()
            executor.shutdownNow()
        }
    }
}
