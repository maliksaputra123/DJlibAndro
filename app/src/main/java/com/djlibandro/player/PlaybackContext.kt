package com.djlibandro.player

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
 */
class PlaybackController(
    val shuffleOrder: ShuffleOrder = ShuffleOrder(initialEnabled = false)
) {
    var activeContextType: PlaybackContextType = PlaybackContextType.QUEUE
        private set

    var currentIds: List<Long> = emptyList()
        private set

    var lastIndex: Int = -1
        private set

    var lastTrackId: Long? = null
        private set

    val isShuffleEnabled: Boolean get() = shuffleOrder.isEnabled

    fun setContext(
        contextType: PlaybackContextType,
        ids: List<Long>,
        currentTrackId: Long?,
        artistMap: Map<Long, String>? = null,
        startShuffle: Boolean = false,
        random: Random = Random
    ) {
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

        if (startShuffle) {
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
    }

    fun updateIds(contextType: PlaybackContextType, ids: List<Long>) {
        if (activeContextType == contextType) {
            currentIds = ids.toList()
            if (shuffleOrder.isEnabled) {
                shuffleOrder.onListChanged(ids)
            }
        }
    }

    fun nextId(currentPlayingId: Long?): Long? {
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
            lastTrackId = next
        }
        return next
    }

    fun previousId(currentPlayingId: Long?): Long? {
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
            lastTrackId = prev
        }
        return prev
    }

    fun toggleShuffle(enabled: Boolean, random: Random = Random) {
        shuffleOrder.toggle(enabled, random)
    }

    fun recordFailure(): Boolean {
        return shuffleOrder.recordFailure()
    }

    fun resetFailures() {
        shuffleOrder.resetFailures()
    }
}
