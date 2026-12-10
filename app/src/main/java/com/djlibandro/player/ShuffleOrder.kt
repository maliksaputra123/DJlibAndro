package com.djlibandro.player

import kotlin.random.Random

/**
 * Spotify-style Shuffle Order generator and state tracker (S1-S15).
 * Pure-Kotlin, Android-free, fully testable on JVM.
 *
 * Rules:
 * - S3: Tapping a specific track plays it first (pos 0), rest in shuffled bag.
 * - S4: No repeats within a pass (Fisher-Yates shuffle bag).
 * - S5: Artist spread (best effort): O(N) deferred-duplicate interleaver avoids adjacent same-artist tracks.
 * - S6: Previous pops from history stack; empty history restarts current track.
 * - S7: End of pass -> null (playback stops, locked decision).
 * - S8: Toggle mid-play -> current keeps playing, others reshuffled.
 * - S10: Live list changes (additions inserted randomly, removals pruned).
 * - S11: 3 consecutive failures stop playback.
 * - S13: O(N) time & memory, < 20ms for 10k items even with dominant artist skew.
 */
class ShuffleOrder(
    private val defaultRandom: Random = Random,
    initialEnabled: Boolean = true
) {
    data class PreparedBag(
        val allIds: List<Long>,
        val artistMap: Map<Long, String>,
        val currentId: Long?,
        val unplayed: ArrayDeque<Long>,
        val enabled: Boolean,
        val random: Random
    )

    private var random: Random = defaultRandom

    private var _isEnabled: Boolean = initialEnabled
    val isEnabled: Boolean get() = _isEnabled

    private var _currentId: Long? = null
    val currentId: Long? get() = _currentId

    private var unplayedBag = ArrayDeque<Long>()
    private var history = mutableListOf<Long>()
    private var allIds: List<Long> = emptyList()
    private var artistMap: Map<Long, String> = emptyMap()
    private var consecutiveFailures: Int = 0

    fun setEnabled(enabled: Boolean) {
        _isEnabled = enabled
    }

    fun snapshotAllIds(): List<Long> = allIds

    fun snapshotArtistMap(): Map<Long, String> = artistMap

    /**
     * Pure CPU computation (safe to run on background dispatcher without mutating state).
     */
    fun prepareStart(
        ids: List<Long>,
        currentId: Long?,
        random: Random = this.defaultRandom,
        artistMap: Map<Long, String>? = null,
        enabled: Boolean = _isEnabled
    ): PreparedBag {
        val idsCopy = ids.toList()
        val effectiveArtists = artistMap ?: this.artistMap
        if (idsCopy.isEmpty()) {
            return PreparedBag(idsCopy, effectiveArtists, null, ArrayDeque(), enabled, random)
        }
        if (!enabled) {
            return PreparedBag(idsCopy, effectiveArtists, currentId ?: idsCopy.first(), ArrayDeque(), false, random)
        }
        val remaining = ArrayList<Long>(idsCopy.size)
        var foundCurrent = false
        if (currentId != null) {
            for (id in idsCopy) {
                if (!foundCurrent && id == currentId) {
                    foundCurrent = true
                } else if (id != currentId) {
                    remaining.add(id)
                }
            }
        } else {
            remaining.addAll(idsCopy)
        }
        if (foundCurrent) {
            fisherYatesShuffle(remaining, random)
            val spread = spreadArtists(remaining, effectiveArtists, precedingId = currentId)
            val deque = ArrayDeque<Long>(spread.size).apply { addAll(spread) }
            return PreparedBag(idsCopy, effectiveArtists, currentId, deque, true, random)
        }
        fisherYatesShuffle(remaining, random)
        val spread = spreadArtists(remaining, effectiveArtists)
        val deque = ArrayDeque<Long>(spread.size).apply { addAll(spread) }
        val firstId = deque.removeFirst()
        return PreparedBag(idsCopy, effectiveArtists, firstId, deque, true, random)
    }

    /**
     * Pure CPU computation for mid-playback toggle (Rule S8) without mutating live state.
     */
    fun prepareToggle(
        enabled: Boolean,
        random: Random = this.random
    ): PreparedBag? {
        val curr = _currentId
        val idsCopy = allIds.toList()
        val artistsCopy = artistMap
        if (!enabled) {
            return PreparedBag(idsCopy, artistsCopy, curr, ArrayDeque(), false, random)
        }
        if (curr != null && idsCopy.contains(curr)) {
            val remaining = ArrayList<Long>(idsCopy.size)
            for (id in idsCopy) {
                if (id != curr) remaining.add(id)
            }
            fisherYatesShuffle(remaining, random)
            val spread = spreadArtists(remaining, artistsCopy, precedingId = curr)
            val deque = ArrayDeque<Long>(spread.size).apply { addAll(spread) }
            return PreparedBag(idsCopy, artistsCopy, curr, deque, true, random)
        }
        if (idsCopy.isNotEmpty()) {
            return prepareStart(idsCopy, curr, random, artistsCopy, enabled = true)
        }
        return PreparedBag(idsCopy, artistsCopy, null, ArrayDeque(), true, random)
    }

    fun applyPrepared(prepared: PreparedBag, resetFailureCount: Boolean = true) {
        this.random = prepared.random
        this.allIds = prepared.allIds
        this.artistMap = prepared.artistMap
        this._isEnabled = prepared.enabled
        this._currentId = prepared.currentId
        this.history = mutableListOf()
        this.unplayedBag = prepared.unplayed
        if (resetFailureCount) {
            consecutiveFailures = 0
        }
    }

    fun start(
        ids: List<Long>,
        currentId: Long?,
        random: Random = this.defaultRandom,
        artistMap: Map<Long, String>? = null
    ) {
        val prepared = prepareStart(ids, currentId, random, artistMap, enabled = _isEnabled)
        applyPrepared(prepared, resetFailureCount = true)
    }

    fun next(): Long? {
        if (!_isEnabled) {
            val nextIdx = nextPlayIndex(allIds, _currentId, -1)
            return if (nextIdx != null) {
                _currentId = allIds[nextIdx]
                _currentId
            } else {
                null
            }
        }

        if (unplayedBag.isEmpty()) {
            return null
        }

        val nextId = unplayedBag.removeFirst()
        if (_currentId != null) {
            history.add(_currentId!!)
        }
        _currentId = nextId
        return nextId
    }

    fun previous(): Long? {
        if (!_isEnabled) {
            val prevIdx = previousPlayIndex(allIds, _currentId, -1)
            return if (prevIdx != null) {
                _currentId = allIds[prevIdx]
                _currentId
            } else {
                _currentId
            }
        }

        if (history.isNotEmpty()) {
            val prevId = history.removeAt(history.size - 1)
            if (_currentId != null) {
                unplayedBag.addFirst(_currentId!!)
            }
            _currentId = prevId
            return prevId
        }

        return _currentId
    }

    fun toggle(enabled: Boolean, random: Random = this.random) {
        if (_isEnabled == enabled) return
        val prepared = prepareToggle(enabled, random)
        if (prepared != null) {
            val previousCurrent = _currentId
            applyPrepared(prepared, resetFailureCount = false)
            if (enabled && previousCurrent != null && !allIds.contains(previousCurrent) && allIds.isEmpty()) {
                _currentId = previousCurrent
            }
        } else {
            _isEnabled = enabled
        }
    }

    fun onListChanged(newIds: List<Long>, random: Random = this.random) {
        val oldSet = allIds.toHashSet()
        val newSet = newIds.toHashSet()
        val removed = oldSet - newSet
        val added = newSet - oldSet
        allIds = newIds.toList()

        if (removed.isNotEmpty()) {
            unplayedBag.removeAll(removed)
            history.removeAll(removed)
        }

        if (_currentId != null && removed.contains(_currentId)) {
            _currentId = if (unplayedBag.isNotEmpty()) unplayedBag.removeFirst() else null
        }

        for (newId in added) {
            val insertIdx = if (unplayedBag.isEmpty()) 0 else random.nextInt(unplayedBag.size + 1)
            unplayedBag.add(insertIdx, newId)
        }
    }

    fun recordFailure(): Boolean {
        consecutiveFailures++
        return consecutiveFailures < 3
    }

    fun resetFailures() {
        consecutiveFailures = 0
    }

    val unplayedCount: Int get() = unplayedBag.size

    val historyCount: Int get() = history.size

    private fun fisherYatesShuffle(list: MutableList<Long>, rng: Random) {
        for (i in list.size - 1 downTo 1) {
            val j = rng.nextInt(i + 1)
            val tmp = list[i]
            list[i] = list[j]
            list[j] = tmp
        }
    }

    /**
     * Strict O(N) best-effort artist spread using a deferred-duplicate queue.
     * Avoids quadratic scans when one artist dominates a large library.
     */
    private fun spreadArtists(
        list: MutableList<Long>,
        artists: Map<Long, String>,
        precedingId: Long? = null
    ): MutableList<Long> {
        val n = list.size
        if (n == 0 || artists.isEmpty()) return list

        var prevArtist = precedingId?.let { artists[it] }?.takeIf { it.isNotBlank() }
        val deferredIds = LongArray(n)
        val deferredArtists = arrayOfNulls<String>(n)
        var dHead = 0
        var dTail = 0
        val out = ArrayList<Long>(n)

        for (i in 0 until n) {
            val id = list[i]
            while (dHead < dTail) {
                val dArtist = deferredArtists[dHead]
                if (dArtist != null && dArtist == prevArtist) break
                out.add(deferredIds[dHead])
                dHead++
                prevArtist = dArtist
            }
            val curArtist = artists[id]?.takeIf { it.isNotBlank() }
            if (curArtist != null && curArtist == prevArtist) {
                deferredIds[dTail] = id
                deferredArtists[dTail] = curArtist
                dTail++
            } else {
                out.add(id)
                prevArtist = curArtist
            }
        }

        while (dHead < dTail) {
            val dArtist = deferredArtists[dHead]
            if (dArtist != null && dArtist == prevArtist) break
            out.add(deferredIds[dHead])
            dHead++
            prevArtist = dArtist
        }
        while (dHead < dTail) {
            out.add(deferredIds[dHead])
            dHead++
        }

        return out
    }
}
