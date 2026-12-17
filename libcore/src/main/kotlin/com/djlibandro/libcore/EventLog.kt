package com.djlibandro.libcore

import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.io.File
import java.io.FileOutputStream

@Serializable
data class EventEnvelope(
    val v: Int = 1,
    val id: String = "",
    val ts: String,
    val dev: String,
    val type: String,
    val payload: JsonObject
)

data class MergeResult(
    val tags: Map<String, Map<String, String>>,
    val crates: Map<String, List<String>>
)

class EventStore(
    val libraryRoot: File,
    val deviceId: String
) {
    private val json = Json {
        encodeDefaults = true
        ignoreUnknownKeys = true
    }

    val eventsDir: File = File(File(libraryRoot, "_HUB"), "events")
    val deviceLogFile: File = File(eventsDir, "$deviceId.jsonl")
    val hlc: Hlc = Hlc(deviceId = deviceId)

    init {
        syncHlcFromDisk()
    }

    private fun syncHlcFromDisk() {
        if (!eventsDir.isDirectory) return
        for (ev in readAllEvents()) {
            try {
                hlc.receive(ev.ts)
            } catch (_: Exception) {
                // Ignore malformed historical timestamps
            }
        }
    }

    @Synchronized
    fun append(type: String, payload: JsonObject, dryRun: Boolean = false): EventEnvelope {
        val ev = EventEnvelope(
            v = 1,
            id = Ulid.generate(),
            ts = hlc.tick(),
            dev = deviceId,
            type = type,
            payload = payload
        )
        if (!dryRun) {
            eventsDir.mkdirs()
            val line = json.encodeToString(ev) + "\n"
            FileOutputStream(deviceLogFile, true).use { fos ->
                fos.write(line.toByteArray(Charsets.UTF_8))
                fos.flush()
                fos.fd.sync()
            }
        }
        return ev
    }

    fun readAllEvents(): List<EventEnvelope> {
        if (!eventsDir.isDirectory) return emptyList()
        val out = mutableListOf<EventEnvelope>()
        val files = eventsDir.listFiles { f -> f.isFile && f.name.endsWith(".jsonl") }
            ?.sortedBy { it.name }
            ?: return emptyList()
        for (jf in files) {
            jf.readLines(Charsets.UTF_8).forEach { raw ->
                val s = raw.trim()
                if (s.isEmpty()) return@forEach
                try {
                    val ev = json.decodeFromString<EventEnvelope>(s)
                    if (ev.v == 1 && ev.ts.isNotBlank()) {
                        out.add(ev)
                    }
                } catch (_: Exception) {
                    // Forward-compat: ignore unparseable lines
                }
            }
        }
        out.sortWith(compareBy<EventEnvelope> { Hlc.parseHlc(it.ts) }.thenBy { it.id })
        return out
    }

    companion object {
        fun reconcileMerge(events: List<EventEnvelope>): MergeResult {
            val tags = mutableMapOf<String, MutableMap<String, Pair<HlcTimestamp, String>>>()
            val crateOps = mutableMapOf<String, MutableMap<String, Pair<Triple<Long, Int, Int>, String>>>()

            for (ev in events) {
                val keyOrd = Hlc.parseHlc(ev.ts)
                when (ev.type) {
                    "track.tagged" -> {
                        val tid = ev.payload["id"]?.jsonPrimitive?.content ?: continue
                        val fld = ev.payload["field"]?.jsonPrimitive?.content ?: continue
                        val value = ev.payload["value"]?.jsonPrimitive?.content ?: continue
                        val cur = tags.getOrPut(tid) { mutableMapOf() }
                        val prev = cur[fld]
                        if (prev == null || keyOrd > prev.first) {
                            cur[fld] = keyOrd to value
                        }
                    }
                    "crate.add", "crate.remove" -> {
                        val cid = ev.payload["crate_id"]?.jsonPrimitive?.content ?: continue
                        val tid = ev.payload["track_id"]?.jsonPrimitive?.content ?: continue
                        val opRank = if (ev.type == "crate.add") 1 else 0
                        val eff = Triple(keyOrd.ms, keyOrd.counter, opRank)
                        val cur = crateOps.getOrPut(cid) { mutableMapOf() }
                        val prev = cur[tid]
                        if (prev == null || compareTriple(eff, prev.first) > 0) {
                            cur[tid] = eff to ev.type
                        }
                    }
                    else -> {
                        // Forward compatibility (PRD §10): ignore unknown event types
                    }
                }
            }

            val outTags = tags.mapValues { (_, flds) -> flds.mapValues { (_, pair) -> pair.second } }
            val outCrates = crateOps.mapValues { (_, items) ->
                items.filterValues { it.second == "crate.add" }.keys.sorted()
            }
            return MergeResult(tags = outTags, crates = outCrates)
        }

        private fun compareTriple(a: Triple<Long, Int, Int>, b: Triple<Long, Int, Int>): Int {
            val c1 = a.first.compareTo(b.first)
            if (c1 != 0) return c1
            val c2 = a.second.compareTo(b.second)
            if (c2 != 0) return c2
            return a.third.compareTo(b.third)
        }
    }
}
