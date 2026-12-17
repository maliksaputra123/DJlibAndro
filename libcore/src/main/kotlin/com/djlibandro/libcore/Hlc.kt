package com.djlibandro.libcore

import kotlin.math.abs

data class HlcTimestamp(
    val ms: Long,
    val counter: Int,
    val deviceId: String
) : Comparable<HlcTimestamp> {
    override fun compareTo(other: HlcTimestamp): Int {
        val c1 = ms.compareTo(other.ms)
        if (c1 != 0) return c1
        val c2 = counter.compareTo(other.counter)
        if (c2 != 0) return c2
        return deviceId.compareTo(other.deviceId)
    }

    fun format(): String = "%013d-%04x-%s".format(ms, counter, deviceId)
}

class Hlc(
    val deviceId: String,
    var lastMs: Long = 0L,
    var counter: Int = 0
) {
    fun tick(nowMs: Long = System.currentTimeMillis()): String {
        if (nowMs > lastMs) {
            lastMs = nowMs
            counter = 0
        } else {
            counter += 1
        }
        return formatHlc(lastMs, counter, deviceId)
    }

    fun receive(remoteTs: String, nowMs: Long = System.currentTimeMillis()): Pair<String, Boolean> {
        val remote = parseHlc(remoteTs)
        val driftWarn = abs(remote.ms - nowMs) > DRIFT_WARN_MS
        val maxMs = maxOf(nowMs, lastMs, remote.ms)
        val nextCounter = when {
            maxMs == lastMs && maxMs == remote.ms -> maxOf(counter, remote.counter) + 1
            maxMs == lastMs -> counter + 1
            maxMs == remote.ms -> remote.counter + 1
            else -> 0
        }
        lastMs = maxMs
        counter = nextCounter
        return formatHlc(lastMs, counter, deviceId) to driftWarn
    }

    companion object {
        const val DRIFT_WARN_MS = 60_000L

        fun parseHlc(ts: String): HlcTimestamp {
            val parts = ts.split("-", limit = 3)
            require(parts.size == 3) { "Invalid HLC format: $ts" }
            return HlcTimestamp(
                ms = parts[0].toLong(),
                counter = parts[1].toInt(16),
                deviceId = parts[2]
            )
        }

        fun formatHlc(ms: Long, counter: Int, deviceId: String): String =
            "%013d-%04x-%s".format(ms, counter, deviceId)
    }
}
