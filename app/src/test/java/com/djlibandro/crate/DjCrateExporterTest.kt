package com.djlibandro.crate

import com.djlibandro.data.db.entity.DownloadCrateEntity
import com.djlibandro.data.db.entity.LinkEntity
import com.djlibandro.data.db.entity.TrackEntity
import com.djlibandro.data.db.entity.TrackWithLinks
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.InputStreamReader
import java.time.Instant
import kotlin.system.measureTimeMillis

@OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
class DjCrateExporterTest {

    private val json = Json {
        prettyPrint = true
        prettyPrintIndent = "  "
        encodeDefaults = true
    }

    @Test
    fun testExportMatchesGoldenFile() {
        val crate = DownloadCrateEntity(
            id = 1,
            uuid = "c7a6e13b-2856-42a1-8d2a-7bc9910e52b2",
            name = "Friday batch",
            createdAt = Instant.parse("2026-10-27T10:15:00Z").toEpochMilli()
        )
        val exportTime = Instant.parse("2026-10-27T10:40:00Z").toEpochMilli()

        val track1 = TrackWithLinks(
            track = TrackEntity(
                id = 1,
                scTrackId = 2391621642L,
                title = "Subway Line",
                artist = "Sammy Virji",
                artworkUrl = "https://i1.sndcdn.com/artworks-sample-large.jpg",
                permalinkUrl = "https://soundcloud.com/sammyvirji/subway-line",
                durationMs = 180000,
                state = "queue",
                addedAt = 1000,
                stateChangedAt = 1000,
                tagGenre = "UK Garage",
                tagEnergy = "High",
                tagVocal = "Rap",
                tagStatus = "Untested"
            ),
            links = listOf(
                LinkEntity(
                    id = 1,
                    trackId = 1,
                    url = "https://instagram.com/sammyvirji",
                    kind = "description",
                    category = "social",
                    host = "instagram.com",
                    status = "unchecked"
                ),
                LinkEntity(
                    id = 2,
                    trackId = 1,
                    url = "https://hypeddit.com/track/subway-line",
                    kind = "download_button",
                    category = "download",
                    host = "hypeddit.com",
                    status = "alive"
                ),
                LinkEntity(
                    id = 3,
                    trackId = 1,
                    url = "https://toneden.io/backup",
                    kind = "buy_link",
                    category = "download",
                    host = "toneden.io",
                    status = "alive"
                )
            )
        )

        val track2 = TrackWithLinks(
            track = TrackEntity(
                id = 2,
                scTrackId = 1827364521L,
                title = "No Link & \"Special\" 'Chars' <Test>",
                artist = "Artist & Producer",
                artworkUrl = null,
                permalinkUrl = "https://soundcloud.com/artist/special-test",
                durationMs = 200000,
                state = "queue",
                addedAt = 2000,
                stateChangedAt = 2000,
                tagGenre = null,
                tagEnergy = "Peak",
                tagVocal = null,
                tagStatus = "Proven"
            ),
            links = emptyList()
        )

        val exportedJson = DjCrateExporter.exportToJson(
            crate = crate,
            tracks = listOf(track1, track2),
            appVersionName = "1.5.0",
            exportedAtEpochMilli = exportTime
        )

        val goldenStream = javaClass.classLoader?.getResourceAsStream("golden/sample.djcrate")
            ?: error("Golden file sample.djcrate not found")
        val expectedJson = InputStreamReader(goldenStream, Charsets.UTF_8).readText().trim().replace("\r\n", "\n")
        val actualJson = exportedJson.trim().replace("\r\n", "\n")

        assertEquals(expectedJson, actualJson)
    }

    @Test
    fun testTrackOrderIsPreserved() {
        val crate = DownloadCrateEntity(
            id = 1,
            uuid = "test-uuid",
            name = "Test Crate",
            createdAt = 1000L
        )

        val tracks = (1..10).map { i ->
            TrackWithLinks(
                track = TrackEntity(
                    id = i.toLong(),
                    scTrackId = 1000L + i,
                    title = "Track $i",
                    artist = "Artist $i",
                    artworkUrl = null,
                    permalinkUrl = "https://sc/$i",
                    durationMs = 100000,
                    state = "queue",
                    addedAt = i * 100L,
                    stateChangedAt = i * 100L
                )
            )
        }

        val jsonStr = DjCrateExporter.exportToJson(
            crate = crate,
            tracks = tracks,
            appVersionName = "1.5.0"
        )

        val parsed = json.decodeFromString<DjCrateFile>(jsonStr)
        assertEquals(10, parsed.tracks.size)
        for (i in 0 until 10) {
            assertEquals("Track ${i + 1}", parsed.tracks[i].title)
            assertEquals(1000L + (i + 1), parsed.tracks[i].scTrackId)
        }
    }

    @Test
    fun testDownloadLinkSelectionTakesFirstDownloadCategory() {
        val crate = DownloadCrateEntity(id = 1, uuid = "uuid", name = "Test", createdAt = 0L)
        val track = TrackWithLinks(
            track = TrackEntity(
                id = 1,
                scTrackId = 12345L,
                title = "Test Track",
                artist = "Artist",
                artworkUrl = null,
                permalinkUrl = "https://sc/123",
                durationMs = 120000,
                state = "queue",
                addedAt = 100,
                stateChangedAt = 100
            ),
            links = listOf(
                LinkEntity(id = 1, trackId = 1, url = "https://ig.com", kind = "description", category = "social", host = "ig.com", status = "unchecked"),
                LinkEntity(id = 2, trackId = 1, url = "https://first-dl.com/file", kind = "download_button", category = "download", host = "first-dl.com", status = "alive"),
                LinkEntity(id = 3, trackId = 1, url = "https://second-dl.com/file", kind = "buy_link", category = "download", host = "second-dl.com", status = "dead")
            )
        )

        val jsonStr = DjCrateExporter.exportToJson(crate, listOf(track), "1.5.0")
        val parsed = json.decodeFromString<DjCrateFile>(jsonStr)
        val link = parsed.tracks[0].link
        assertNotNull(link)
        assertEquals("https://first-dl.com/file", link?.url)
        assertEquals("download_button", link?.kind)
        assertEquals("first-dl.com", link?.host)
        assertEquals("alive", link?.status)
    }

    @Test
    fun testNullTagsAndDefaultStatus() {
        val crate = DownloadCrateEntity(id = 1, uuid = "uuid", name = "Test", createdAt = 0L)
        val track = TrackWithLinks(
            track = TrackEntity(
                id = 1,
                scTrackId = 12345L,
                title = "Test Track",
                artist = "Artist",
                artworkUrl = null,
                permalinkUrl = "https://sc/123",
                durationMs = 120000,
                state = "queue",
                addedAt = 100,
                stateChangedAt = 100,
                tagGenre = null,
                tagEnergy = null,
                tagVocal = null,
                tagStatus = "Untested"
            )
        )

        val jsonStr = DjCrateExporter.exportToJson(crate, listOf(track), "1.5.0")
        val parsed = json.decodeFromString<DjCrateFile>(jsonStr)
        val tags = parsed.tracks[0].tags
        assertNull(tags.genre)
        assertNull(tags.energy)
        assertNull(tags.vocal)
        assertEquals("Untested", tags.status)
    }

    @Test
    fun testGenerateFileNameSanitizationAndLengthLimit() {
        val time = Instant.parse("2026-10-27T10:40:00Z").toEpochMilli()

        // Simple name
        assertEquals("Friday batch_20261027-1040.djcrate", DjCrateExporter.generateFileName("Friday batch", time))

        // Reserved characters: \ / : * ? " < > | -> replaced with _
        val dirtyName = "Set 1/2: Bass*Drop? \"VIP\" <Live> | Cool\\Mix"
        val sanitized = DjCrateExporter.generateFileName(dirtyName, time)
        assertTrue(!sanitized.contains('/'))
        assertTrue(!sanitized.contains(':'))
        assertTrue(!sanitized.contains('*'))
        assertTrue(!sanitized.contains('?'))
        assertTrue(!sanitized.contains('"'))
        assertTrue(!sanitized.contains('<'))
        assertTrue(!sanitized.contains('>'))
        assertTrue(!sanitized.contains('|'))
        assertTrue(!sanitized.contains('\\'))
        assertEquals("Set 1_2_ Bass_Drop_ _VIP_ _Live_ _ Cool_Mix_20261027-1040.djcrate", sanitized)

        // Extremely long name (> 80 characters)
        val veryLongName = "A".repeat(100)
        val longFilename = DjCrateExporter.generateFileName(veryLongName, time)
        assertTrue(longFilename.length <= 80)
        assertTrue(longFilename.endsWith("_20261027-1040.djcrate"))

        // Unicode emoji on truncation boundary does not split surrogate pair
        val nameWithEmoji = "A".repeat(57) + "🔥" // suffix is 22 chars: 80 - 22 = 58 chars max
        val emojiFilename = DjCrateExporter.generateFileName(nameWithEmoji, time)
        assertTrue(emojiFilename.length <= 80)
        assertTrue(emojiFilename.endsWith("_20261027-1040.djcrate"))
        // Base name before suffix
        val baseName = emojiFilename.removeSuffix("_20261027-1040.djcrate")
        assertTrue(!baseName.last().isHighSurrogate())
    }

    @Test
    fun testUnicodeAndSpecialCharactersSerialization() {
        val crate = DownloadCrateEntity(
            id = 1,
            uuid = "uuid-unicode",
            name = "日本語 & Español Crate 🎵",
            createdAt = 1000L
        )
        val track = TrackWithLinks(
            track = TrackEntity(
                id = 1,
                scTrackId = 99999L,
                title = "夜に駆ける (Racing into the night) \"YOASOBI\" \uD83C\uDFB5 & 'Remix'",
                artist = "Ayase / 幾田りら",
                artworkUrl = "https://example.com/art?size=500&format=jpg",
                permalinkUrl = "https://soundcloud.com/yoasobi/yoru-ni-kakeru",
                durationMs = 260000,
                state = "queue",
                addedAt = 100,
                stateChangedAt = 100
            )
        )

        val jsonStr = DjCrateExporter.exportToJson(crate, listOf(track), "1.5.0")
        val parsed = json.decodeFromString<DjCrateFile>(jsonStr)
        assertEquals("夜に駆ける (Racing into the night) \"YOASOBI\" 🎵 & 'Remix'", parsed.tracks[0].title)
        assertEquals("Ayase / 幾田りら", parsed.tracks[0].artist)
        assertEquals("日本語 & Español Crate 🎵", parsed.crate.name)
    }

    @Test
    fun testPerformance1000TracksUnder1Second() {
        val crate = DownloadCrateEntity(
            id = 1,
            uuid = "perf-uuid",
            name = "Load Test Crate",
            createdAt = System.currentTimeMillis()
        )

        val tracks = (1..1000).map { i ->
            TrackWithLinks(
                track = TrackEntity(
                    id = i.toLong(),
                    scTrackId = 100000L + i,
                    title = "Title #$i with some realistic length text",
                    artist = "Artist Name #$i feat. Collaborator",
                    artworkUrl = "https://i1.sndcdn.com/artworks-$i-t500x500.jpg",
                    permalinkUrl = "https://soundcloud.com/artist/track-$i",
                    durationMs = 180000L + (i * 10),
                    state = "queue",
                    addedAt = 1000L + i,
                    stateChangedAt = 1000L + i,
                    tagGenre = if (i % 2 == 0) "House" else "UK Garage",
                    tagEnergy = "High",
                    tagVocal = "Rap",
                    tagStatus = "Untested"
                ),
                links = listOf(
                    LinkEntity(
                        id = i.toLong(),
                        trackId = i.toLong(),
                        url = "https://hypeddit.com/track/$i",
                        kind = "download_button",
                        category = "download",
                        host = "hypeddit.com",
                        status = "alive"
                    )
                )
            )
        }

        // Warm up JVM JIT
        DjCrateExporter.exportToJson(crate, tracks.take(10), "1.5.0")

        val elapsed = measureTimeMillis {
            val jsonStr = DjCrateExporter.exportToJson(crate, tracks, "1.5.0")
            assertTrue(jsonStr.isNotEmpty())
        }

        println("Export 1000 tracks took: ${elapsed}ms")
        assertTrue("Export 1000 tracks took $elapsed ms (must be < 1000ms)", elapsed < 1000L)
    }

    @Test
    fun testBlankTagsSerializedAsNull() {
        val crate = DownloadCrateEntity(id = 1, uuid = "uuid", name = "Test", createdAt = 0L)
        val track = TrackWithLinks(
            track = TrackEntity(
                id = 1,
                scTrackId = 12345L,
                title = "Test Track",
                artist = "Artist",
                artworkUrl = null,
                permalinkUrl = "https://sc/123",
                durationMs = 120000,
                state = "queue",
                addedAt = 100,
                stateChangedAt = 100,
                tagGenre = "   ",
                tagEnergy = "",
                tagVocal = "\t",
                tagStatus = ""
            )
        )

        val jsonStr = DjCrateExporter.exportToJson(crate, listOf(track), "1.5.0")
        val parsed = json.decodeFromString<DjCrateFile>(jsonStr)
        val tags = parsed.tracks[0].tags
        assertNull(tags.genre)
        assertNull(tags.energy)
        assertNull(tags.vocal)
        assertEquals("Untested", tags.status)
    }

    @Test
    fun testGenerateFileName_sanitizesControlCharactersAndFallsBackWhenBlank() {
        val time = Instant.parse("2026-10-27T10:40:00Z").toEpochMilli()

        // Control characters: newline, carriage return, tab
        val nameWithControlChars = "My\nCrate\r\tName"
        val sanitized = DjCrateExporter.generateFileName(nameWithControlChars, time)
        assertEquals("My_Crate__Name_20261027-1040.djcrate", sanitized)

        // Completely blank or empty name falls back to "Crate"
        val emptyResult = DjCrateExporter.generateFileName("", time)
        assertEquals("Crate_20261027-1040.djcrate", emptyResult)

        val spacesResult = DjCrateExporter.generateFileName("   ", time)
        assertEquals("Crate_20261027-1040.djcrate", spacesResult)
    }
}

