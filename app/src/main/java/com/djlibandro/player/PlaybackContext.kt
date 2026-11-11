package com.djlibandro.player

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlin.random.Random

/**
 * Playback context types supported by djlibandro (Rule S2).
 * Scope is always the list playback started from. Never global.
 */
enum class PlaybackContextType {
    INBOX,
    QUEUE,
    LIBRARY,
    CRATE
}

/**
 * Single source of truth for "what plays next" across UI buttons,
 * notification, lockscreen, headset keys and auto-advance (Rule S2, S6, S8, S10, S11, S12).
 * Pure-Kotlin, Android-free, 100% JVM-testable.
 *
 * Shuffle bag construction can run off the main thread via [computeDispatcher].
 */
class PlaybackController(
    val shuffleOrder: ShuffleOrder = ShuffleOrder(initialEnabled = false),
    private val computeDispatcher: CoroutineDispatcher = Dispatchers.Default
) {
    private val stateLock = Any()
    private val buildMutex = Mutex()
    private var stateEpoch: Long = 0L
    private var contextEpoch: Long = 0L
    private var shuffleEpoch: Long = 0L

    @Volatile
    var activeContextType: PlaybackContextType = PlaybackContextType.QUEUE
        private set

    @Volatile
    var currentIds: List<Long> = emptyList()
        private set

    @Volatile
    var lastIndex: Int = -1
        private set

    @Volatile
    var lastTrackId: Long? = null
        private set

    @Volatile
    var lastBuildThreadName: String? = null
        private set

    @Volatile
    var lastBuildDurationMs: Double = 0.0
        private set

    val isShuffleEnabled: Boolean
        get() = synchronized(stateLock) { shuffleOrder.isEnabled }

    /**
     * Synchronous context switch (used by pure JVM unit tests or small synchronous paths).
     */
    fun setContext(
        contextType: PlaybackContextType,
        ids: List<Long>,
        currentTrackId: Long?,
        artistMap: Map<Long, String>? = null,
        startShuffle: Boolean = false,
        random: Random = Random
    ) {
        synchronized(stateLock) {
            stateEpoch++
            contextEpoch++
            val sameContextType = activeContextType == contextType
            val idsChanged = currentIds != ids
            val isSameTrack = currentTrackId == lastTrackId || (shuffleOrder.isEnabled && currentTrackId == shuffleOrder.currentId)
            val isAlreadyPlayingThisTrack = sameContextType && !idsChanged && isSameTrack

            activeContextType = contextType
            currentIds = ids.toList()
            lastTrackId = currentTrackId
            lastIndex = if (currentTrackId != null) ids.indexOf(currentTrackId) else -1

            if (isAlreadyPlayingThisTrack && !startShuffle) {
                return
            }

            lastBuildThreadName = Thread.currentThread().name
            val t0 = System.nanoTime()
            if (startShuffle) {
                shuffleEpoch++
                shuffleOrder.setEnabled(true)
                shuffleOrder.start(ids, currentTrackId, random, artistMap)
            } else if (shuffleOrder.isEnabled) {
                val isSameOrNullTrack = currentTrackId == null || isSameTrack
                val isShuffleActive = shuffleOrder.currentId != null || shuffleOrder.unplayedCount > 0 || shuffleOrder.historyCount > 0
                if (sameContextType && idsChanged && isSameOrNullTrack && isShuffleActive) {
                    // Rule S10: Live list changes within active shuffle context preserve history and unplayed bag
                    shuffleOrder.onListChanged(ids, random)
                } else {
                    // Rule S3: Explicit user tap on a new track restarts shuffle bag with track at pos 0
                    shuffleOrder.start(ids, currentTrackId, random, artistMap)
                }
            } else {
                shuffleOrder.start(ids, currentTrackId, random, artistMap)
            }
            lastBuildDurationMs = (System.nanoTime() - t0) / 1_000_000.0
        }
    }

    /**
     * Offloads shuffle + artist-spread construction to [computeDispatcher] so the main/UI thread stays free.
     */
    suspend fun setContextAsync(
        contextType: PlaybackContextType,
        ids: List<Long>,
        currentTrackId: Long?,
        artistMap: Map<Long, String>? = null,
        startShuffle: Boolean = false,
        random: Random = Random
    ) {
        buildMutex.withLock {
            val idsCopy = ids.toList()
            var prepStateEpoch = 0L
            var prepContextEpoch = 0L
            var prepShuffleEpoch = 0L
            val action = synchronized(stateLock) {
                stateEpoch++
                contextEpoch++
                if (startShuffle) {
                    shuffleEpoch++
                }
                prepStateEpoch = stateEpoch
                prepContextEpoch = contextEpoch
                prepShuffleEpoch = shuffleEpoch

                val sameContextType = activeContextType == contextType
                val idsChanged = currentIds != idsCopy
                val isSameTrack = currentTrackId == lastTrackId || (shuffleOrder.isEnabled && currentTrackId == shuffleOrder.currentId)
                val isAlreadyPlayingThisTrack = sameContextType && !idsChanged && isSameTrack

                activeContextType = contextType
                currentIds = idsCopy
                lastTrackId = currentTrackId
                lastIndex = if (currentTrackId != null) idsCopy.indexOf(currentTrackId) else -1

                when {
                    isAlreadyPlayingThisTrack && !startShuffle -> ContextAction.NONE
                    startShuffle -> ContextAction.PREPARE_ENABLED
                    shuffleOrder.isEnabled -> {
                        val isSameOrNullTrack = currentTrackId == null || isSameTrack
                        val isShuffleActive = shuffleOrder.currentId != null || shuffleOrder.unplayedCount > 0 || shuffleOrder.historyCount > 0
                        if (sameContextType && idsChanged && isSameOrNullTrack && isShuffleActive) {
                            ContextAction.LIVE_LIST_CHANGE
                        } else {
                            ContextAction.PREPARE_ENABLED
                        }
                    }
                    else -> ContextAction.PREPARE_DISABLED
                }
            }

            when (action) {
                ContextAction.NONE -> return
                ContextAction.LIVE_LIST_CHANGE -> {
                    withContext(computeDispatcher) {
                        val t0 = System.nanoTime()
                        lastBuildThreadName = Thread.currentThread().name
                        synchronized(stateLock) {
                            if (contextEpoch == prepContextEpoch) {
                                stateEpoch++
                                shuffleOrder.onListChanged(currentIds, random)
                            }
                        }
                        lastBuildDurationMs = (System.nanoTime() - t0) / 1_000_000.0
                    }
                }
                ContextAction.PREPARE_ENABLED, ContextAction.PREPARE_DISABLED -> {
                    val enableShuffle = action == ContextAction.PREPARE_ENABLED
                    val prepared = withContext(computeDispatcher) {
                        val t0 = System.nanoTime()
                        lastBuildThreadName = Thread.currentThread().name
                        val res = shuffleOrder.prepareStart(
                            ids = idsCopy,
                            currentId = currentTrackId,
                            random = random,
                            artistMap = artistMap,
                            enabled = enableShuffle
                        )
                        lastBuildDurationMs = (System.nanoTime() - t0) / 1_000_000.0
                        res
                    }
                    synchronized(stateLock) {
                        if (contextEpoch != prepContextEpoch) {
                            return@synchronized
                        }
                        if (stateEpoch == prepStateEpoch) {
                            shuffleOrder.applyPrepared(prepared, resetFailureCount = false)
                        } else {
                            // Reconcile concurrent updateIds / nextId / toggleShuffle that ran off-lock
                            val effectiveEnabled = if (shuffleEpoch == prepShuffleEpoch) enableShuffle else shuffleOrder.isEnabled
                            val fresh = shuffleOrder.prepareStart(
                                ids = currentIds,
                                currentId = lastTrackId,
                                random = random,
                                artistMap = artistMap,
                                enabled = effectiveEnabled
                            )
                            shuffleOrder.applyPrepared(fresh, resetFailureCount = false)
                        }
                    }
                }
            }
        }
    }

    private enum class ContextAction {
        NONE,
        LIVE_LIST_CHANGE,
        PREPARE_ENABLED,
        PREPARE_DISABLED
    }

    fun updateIds(contextType: PlaybackContextType, ids: List<Long>) {
        synchronized(stateLock) {
            if (activeContextType == contextType) {
                stateEpoch++
                currentIds = ids.toList()
                if (shuffleOrder.isEnabled) {
                    shuffleOrder.onListChanged(ids)
                }
            }
        }
    }

    fun nextId(currentPlayingId: Long?): Long? {
        synchronized(stateLock) {
            if (currentIds.isEmpty()) return null
            val next = if (shuffleOrder.isEnabled) {
                shuffleOrder.next()
            } else {
                val effectiveLastIndex = if (currentPlayingId != null && currentPlayingId == lastTrackId) lastIndex else -1
                val nextIdx = nextPlayIndex(currentIds, currentPlayingId, effectiveLastIndex) ?: return null
                lastIndex = nextIdx
                currentIds[nextIdx]
            }
            if (next != null) {
                stateEpoch++
                lastTrackId = next
            }
            return next
        }
    }

    fun previousId(currentPlayingId: Long?): Long? {
        synchronized(stateLock) {
            if (currentIds.isEmpty()) return null
            val prev = if (shuffleOrder.isEnabled) {
                shuffleOrder.previous()
            } else {
                val effectiveLastIndex = if (currentPlayingId != null && currentPlayingId == lastTrackId) lastIndex else -1
                val prevIdx = previousPlayIndex(currentIds, currentPlayingId, effectiveLastIndex) ?: return null
                lastIndex = prevIdx
                currentIds[prevIdx]
            }
            if (prev != null) {
                stateEpoch++
                lastTrackId = prev
            }
            return prev
        }
    }

    fun toggleShuffle(enabled: Boolean, random: Random = Random) {
        synchronized(stateLock) {
            stateEpoch++
            shuffleEpoch++
            lastBuildThreadName = Thread.currentThread().name
            shuffleOrder.toggle(enabled, random)
        }
    }

    suspend fun toggleShuffleAsync(enabled: Boolean, random: Random = Random) {
        buildMutex.withLock {
            var prepStateEpoch = 0L
            var prepShuffleEpoch = 0L
            val prepared = withContext(computeDispatcher) {
                lastBuildThreadName = Thread.currentThread().name
                synchronized(stateLock) {
                    if (shuffleOrder.isEnabled == enabled) {
                        null
                    } else {
                        prepStateEpoch = stateEpoch
                        prepShuffleEpoch = shuffleEpoch
                        shuffleOrder.prepareToggle(enabled, random)
                    }
                }
            } ?: return
            synchronized(stateLock) {
                if (shuffleEpoch != prepShuffleEpoch) {
                    return@synchronized
                }
                stateEpoch++
                shuffleEpoch++
                if (stateEpoch - 1 == prepStateEpoch) {
                    shuffleOrder.applyPrepared(prepared, resetFailureCount = false)
                } else if (shuffleOrder.isEnabled != enabled) {
                    val fresh = shuffleOrder.prepareToggle(enabled, random)
                    if (fresh != null) {
                        shuffleOrder.applyPrepared(fresh, resetFailureCount = false)
                    }
                }
            }
        }
    }

    fun recordFailure(): Boolean {
        return synchronized(stateLock) { shuffleOrder.recordFailure() }
    }

    fun resetFailures() {
        synchronized(stateLock) { shuffleOrder.resetFailures() }
    }
}
