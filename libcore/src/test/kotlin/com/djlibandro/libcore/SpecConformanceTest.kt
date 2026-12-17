package com.djlibandro.libcore

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.boolean
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.long
import kotlinx.serialization.json.put
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class SpecConformanceTest {
    @get:Rule
    val tempFolder = TemporaryFolder()

    private val json = Json { ignoreUnknownKeys = true }

    private fun fixturesDir(): File {
        val candidates = listOf(
            File("../00_PUSAT_PANDUAN/spec/fixtures"),
            File("00_PUSAT_PANDUAN/spec/fixtures")
        )
        return candidates.firstOrNull { it.isDirectory }
            ?: error("Cannot find spec/fixtures directory from ${File(".").absolutePath}")
    }

    @Test
    fun payloadHashMatchesPythonExpectedJson() {
        val phDir = File(fixturesDir(), "payload-hash")
        val expected = json.parseToJsonElement(File(phDir, "expected.json").readText()).jsonObject

        val filesObj = expected["files"]!!.jsonObject
        assertTrue("expected.json must include sample_valid_aac.m4a", filesObj.containsKey("sample_valid_aac.m4a"))

        val computed = mutableMapOf<String, String>()
        for ((name, expElem) in filesObj) {
            val expHash = expElem.jsonPrimitive.content
            val got = AudioPayloadHash.compute(File(phDir, name))
            assertTrue("Hash must start with p1: for $name", got.startsWith("p1:"))
            assertEquals("Payload hash mismatch for $name", expHash, got)
            computed[name] = got
        }

        for (pair in expected["same_hash_pairs"]!!.jsonArray) {
            val a = pair.jsonArray[0].jsonPrimitive.content
            val b = pair.jsonArray[1].jsonPrimitive.content
            assertEquals("Same hash expected for $a and $b", computed[a], computed[b])
        }

        for (pair in expected["different_hash_pairs"]!!.jsonArray) {
            val a = pair.jsonArray[0].jsonPrimitive.content
            val b = pair.jsonArray[1].jsonPrimitive.content
            assertTrue("Different hash expected for $a and $b", computed[a] != computed[b])
        }

        for (uf in expected["unsupported_files"]!!.jsonArray) {
            val name = uf.jsonPrimitive.content
            try {
                AudioPayloadHash.compute(File(phDir, name))
                fail("Expected UnsupportedAudioFormatError for $name")
            } catch (_: UnsupportedAudioFormatError) {
                // expected
            }
        }
    }

    @Test
    fun namingS4FixturesMatchSpec() {
        val root = json.parseToJsonElement(File(fixturesDir(), "naming-cases.json").readText()).jsonObject
        for (c in root["cases"]!!.jsonArray) {
            val obj = c.jsonObject
            val name = obj["name"]!!.jsonPrimitive.content
            val inp = obj["input"]!!.jsonObject
            val existing = inp["existing"]!!.jsonArray.map { it.jsonPrimitive.content }
            val actual = FilenameFormatter.formatFilenameS4(
                artist = inp["artist"]!!.jsonPrimitive.content,
                title = inp["title"]!!.jsonPrimitive.content,
                mix = inp["mix"]!!.jsonPrimitive.content,
                ext = inp["ext"]!!.jsonPrimitive.content,
                audioHash = inp["audio_hash"]!!.jsonPrimitive.content,
                existingNames = existing
            )
            if (obj.containsKey("expected")) {
                assertEquals("Naming case $name", obj["expected"]!!.jsonPrimitive.content, actual)
            } else {
                val maxLen = obj["expected_max_len"]!!.jsonPrimitive.int
                val suffix = obj["expected_suffix"]!!.jsonPrimitive.content
                assertTrue("Naming case $name len=${actual.length} > $maxLen", actual.length <= maxLen)
                assertTrue("Naming case $name '$actual' missing suffix '$suffix'", actual.endsWith(suffix))
            }
        }
    }

    @Test
    fun hlcS9FixturesMatchSpec() {
        val root = json.parseToJsonElement(File(fixturesDir(), "hlc-cases.json").readText()).jsonObject
        for (c in root["cases"]!!.jsonArray) {
            val obj = c.jsonObject
            val name = obj["name"]!!.jsonPrimitive.content
            if (obj.containsKey("expected_next_ts")) {
                val localState = obj["local_state"]!!.jsonObject
                val hlc = Hlc(
                    deviceId = localState["dev"]!!.jsonPrimitive.content,
                    lastMs = localState["ms"]!!.jsonPrimitive.long,
                    counter = localState["counter"]!!.jsonPrimitive.int
                )
                val (nextTs, warn) = hlc.receive(
                    remoteTs = obj["remote_ts"]!!.jsonPrimitive.content,
                    nowMs = obj["local_ms"]!!.jsonPrimitive.long
                )
                assertEquals("HLC next_ts $name", obj["expected_next_ts"]!!.jsonPrimitive.content, nextTs)
                assertEquals("HLC drift_warn $name", obj["expected_drift_warning"]!!.jsonPrimitive.boolean, warn)
            } else {
                val a = obj["compare_a"]!!.jsonPrimitive.content
                val b = obj["compare_b"]!!.jsonPrimitive.content
                val winner = if (Hlc.parseHlc(a) > Hlc.parseHlc(b)) a else b
                assertEquals("HLC compare $name", obj["expected_winner"]!!.jsonPrimitive.content, winner)
            }
        }
    }

    @Test
    fun mergeS5FixturesMatchSpec() {
        val root = json.parseToJsonElement(File(fixturesDir(), "merge-cases.json").readText()).jsonObject
        for (c in root["cases"]!!.jsonArray) {
            val obj = c.jsonObject
            val name = obj["name"]!!.jsonPrimitive.content
            val events = obj["events"]!!.jsonArray.map {
                json.decodeFromString<EventEnvelope>(it.toString())
            }
            val merged = EventStore.reconcileMerge(events)
            if (obj.containsKey("expected_tags")) {
                val expTags = obj["expected_tags"]!!.jsonObject.mapValues { (_, v) ->
                    v.jsonObject.mapValues { (_, fv) -> fv.jsonPrimitive.content }
                }
                assertEquals("Merge tags $name", expTags, merged.tags)
            }
            if (obj.containsKey("expected_crates")) {
                val expCrates = obj["expected_crates"]!!.jsonObject.mapValues { (_, v) ->
                    v.jsonArray.map { it.jsonPrimitive.content }
                }
                assertEquals("Merge crates $name", expCrates, merged.crates)
            }
        }
    }

    @Test
    fun eventStoreAppendReadAndForwardCompat() {
        val libRoot = tempFolder.newFolder("lib")
        val store = EventStore(libRoot, "poco_x8_pro")
        val ev1 = store.append(
            "track.tagged",
            buildJsonObject {
                put("id", "track-1")
                put("field", "GENRE")
                put("value", "Tech House")
            }
        )
        val ev2 = store.append(
            "future.custom.event",
            buildJsonObject { put("note", "ignored by old reader") }
        )
        assertEquals(26, ev1.id.length)
        assertEquals(1, ev1.v)
        assertTrue(store.deviceLogFile.isFile)
        assertEquals(2, store.deviceLogFile.readLines().size)

        val all = store.readAllEvents()
        assertEquals(listOf(ev1.id, ev2.id), all.map { it.id })

        val merged = EventStore.reconcileMerge(all)
        assertEquals("Tech House", merged.tags["track-1"]?.get("GENRE"))

        // dryRun does not write to disk
        val linesBefore = store.deviceLogFile.readLines().size
        store.append("track.tagged", buildJsonObject { put("id", "track-2") }, dryRun = true)
        assertEquals(linesBefore, store.deviceLogFile.readLines().size)
        assertFalse(merged.tags.containsKey("track-2"))
    }
}
