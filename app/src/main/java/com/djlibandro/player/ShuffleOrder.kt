package com.djlibandro.player

import kotlin.random.Random

/**
 * Spotify-style Shuffle Order generator and state tracker (S1–S15).
 * Pure-Kotlin, Android-free, fully testable on JVM.
 *
 * Rules:
 * - S3: Tapping a specific track plays it first (pos 0), rest in shuffled bag.
 * - S4: No repeats within a pass (Fisher-Yates shuffle bag).
 * - S5: Artist spread (best effort): avoids adjacent same-artist tracks.
 * - S6: Previous pops from history stack; empty history restarts current track.
 * - S7: End of pass -> null (playback stops, locked decision).
 * - S8: Toggle mid-play -> current keeps playing, others reshuffled.
 * - S10: Live list changes (additions inserted randomly, removals pruned).
 * - S11: 3 consecutive failures stop playback.
 * - S13: O(N) memory, < 20ms for 10k items.
 */
class ShuffleOrder(
    private val defaultRandom: Random = Random,
    initialEnabled: Boolean = true
) {
    private var random: Random = defaultRandom

    private var _isEnabled: Boolean = initialEnabled
    val isEnabled: Boolean get() = _isEnabled

    private var _currentId: Long? = null
    val currentId: Long? get() = _currentId

    private val unplayedBag = mutableListOf<Long>()
    private val history = mutableListOf<Long>()
    private var allIds: List<Long> = emptyList()
    private var artistMap: Map<Long, String> = emptyMap()
    private var consecutiveFailures: Int = 0

    fun setEnabled(enabled: Boolean) {
        _isEnabled = enabled
    }

    fun start(
        ids: List<Long>,
        currentId: Long?,
        random: Random = this.defaultRandom,
        artistMap: Map<Long, String>? = null
    ) {
        this.random = random
        this.allIds = ids.toList()
        if (artistMap != null) {
            this.artistMap = artistMap
        }
        history.clear()
        unplayedBag.clear()
        consecutiveFailures = 0

        if (ids.isEmpty()) {
            _currentId = null
            return
        }

        if (!_isEnabled) {
            _currentId = currentId ?: ids.first()
            return
        }

        if (currentId != null && ids.contains(currentId)) {
            _currentId = currentId
            val remaining = ids.filter { it != currentId }.toMutableList()
            fisherYatesShuffle(remaining, random)
            applyArtistSpread(remaining, this.artistMap, precedingId = currentId)
            unplayedBag.addAll(remaining)
        } else {
            val shuffled = ids.toMutableList()
            fisherYatesShuffle(shuffled, random)
            applyArtistSpread(shuffled, this.artistMap)
            _currentId = shuffled.removeAt(0)
            unplayedBag.addAll(shuffled)
        }
    }

    fun next(): Long? {
        if (!_isEnabled) {
            val nextIdx = nextPlayIndex(allIds, _currentId, -1)
            return if (nextIdx != null) {
                _currentId = allIds[nextIdx]
                consecutiveFailures = 0
                _currentId
            } else {
                null
            }
        }

        if (unplayedBag.isEmpty()) {
            return null
        }

        val nextId = unplayedBag.removeAt(0)
        if (_currentId != null) {
            history.add(_currentId!!)
        }
        _currentId = nextId
        consecutiveFailures = 0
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
                unplayedBag.add(0, _currentId!!)
            }
            _currentId = prevId
            return prevId
        }

        return _currentId
    }

    fun toggle(enabled: Boolean, random: Random = this.random) {
        if (_isEnabled == enabled) return
        _isEnabled = enabled

        if (enabled) {
            val curr = _currentId
            history.clear()
            unplayedBag.clear()
            if (curr != null && allIds.contains(curr)) {
                val remaining = allIds.filter { it != curr }.toMutableList()
                fisherYatesShuffle(remaining, random)
                applyArtistSpread(remaining, this.artistMap, precedingId = curr)
                unplayedBag.addAll(remaining)
            } else if (allIds.isNotEmpty()) {
                start(allIds, curr, random, this.artistMap)
            }
        }
    }

    fun onListChanged(newIds: List<Long>, random: Random = this.random) {
        val removed = allIds.toSet() - newIds.toSet()
        val added = newIds.toSet() - allIds.toSet()
        allIds = newIds.toList()

        unplayedBag.removeAll(removed)
        history.removeAll(removed)

        if (_currentId != null && removed.contains(_currentId)) {
            _currentId = if (unplayedBag.isNotEmpty()) unplayedBag.removeAt(0) else null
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

    private fun applyArtistSpread(
        list: MutableList<Long>,
        artists: Map<Long, String>,
        precedingId: Long? = null
    ) {
        if (list.isEmpty() || artists.isEmpty()) return

        if (precedingId != null) {
            val precArtist = artists[precedingId]
            if (!precArtist.isNullOrBlank() && artists[list[0]] == precArtist) {
                var swapIdx = -1
                for (j in 1 until list.size) {
                    val aj = artists[list[j]]
                    if (aj != precArtist) {
                        swapIdx = j
                        break
                    }
                }
                if (swapIdx != -1) {
                    val tmp = list[0]
                    list[0] = list[swapIdx]
                    list[swapIdx] = tmp
                }
            }
        }

        if (list.size <= 2) return
        for (i in 0 until list.size - 1) {
            val a1 = artists[list[i]]
            val a2 = artists[list[i + 1]]
            if (!a1.isNullOrBlank() && a1 == a2) {
                var swapIdx = -1
                for (j in i + 2 until list.size) {
                    val aj = artists[list[j]]
                    if (aj != a1) {
                        swapIdx = j
                        break
                    }
                }
                if (swapIdx != -1) {
                    val tmp = list[i + 1]
                    list[i + 1] = list[swapIdx]
                    list[swapIdx] = tmp
                }
            }
        }
    }
}
