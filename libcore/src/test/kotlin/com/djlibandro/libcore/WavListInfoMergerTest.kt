package com.djlibandro.libcore

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.ByteArrayOutputStream
import java.io.File

class WavListInfoMergerTest {
    @get:Rule
    val tempFolder = TemporaryFolder()

    private fun le32(v: Int): ByteArray = byteArrayOf(
        (v and 0xFF).toByte(),
        ((v ushr 8) and 0xFF).toByte(),
        ((v ushr 16) and 0xFF).toByte(),
        ((v ushr 24) and 0xFF).toByte()
    )

    private fun chunk(id: String, payload: ByteArray): ByteArray {
        val out = ByteArrayOutputStream()
        out.write(id.toByteArray(Charsets.ISO_8859_1))
        out.write(le32(payload.size))
        out.write(payload)
        if ((payload.size and 1) == 1) out.write(0)
        return out.toByteArray()
    }

    private fun buildWav(extraChunks: List<ByteArray>): File {
        val fmtPayload = ByteArray(16) { it.toByte() }
        val dataPayload = ByteArray(32) { (it + 10).toByte() }
        val body = ByteArrayOutputStream().apply {
            write("WAVE".toByteArray(Charsets.ISO_8859_1))
            write(chunk("fmt ", fmtPayload))
            write(chunk("data", dataPayload))
            for (c in extraChunks) write(c)
        }.toByteArray()
        val full = ByteArrayOutputStream().apply {
            write("RIFF".toByteArray(Charsets.ISO_8859_1))
            write(le32(body.size))
            write(body)
        }.toByteArray()
        return tempFolder.newFile("test_${System.nanoTime()}.wav").apply { writeBytes(full) }
    }

    private fun readListInfoMap(file: File): Map<String, String> {
        val lists = WavListInfoMerger.extractRiffListChunks(file)
        val map = linkedMapOf<String, String>()
        for (raw in lists) {
            if (raw.size >= 12 && String(raw, 8, 4, Charsets.ISO_8859_1) == "INFO") {
                val payloadSize = (raw[4].toInt() and 0xFF) or
                    ((raw[5].toInt() and 0xFF) shl 8) or
                    ((raw[6].toInt() and 0xFF) shl 16) or
                    ((raw[7].toInt() and 0xFF) shl 24)
                val end = minOf(8 + payloadSize, raw.size)
                var pos = 12
                while (pos + 8 <= end) {
                    val sid = String(raw, pos, 4, Charsets.ISO_8859_1)
                    val ssz = (raw[pos + 4].toInt() and 0xFF) or
                        ((raw[pos + 5].toInt() and 0xFF) shl 8) or
                        ((raw[pos + 6].toInt() and 0xFF) shl 16) or
                        ((raw[pos + 7].toInt() and 0xFF) shl 24)
                    val value = String(raw, pos + 8, ssz, Charsets.UTF_8).trimEnd('\u0000')
                    map[sid] = value
                    pos += 8 + ssz + (ssz and 1)
                }
            }
        }
        return map
    }

    @Test
    fun mergePreservesExistingSubchunksAndUpdatesIgnr() {
        val isft = chunk("ISFT", "FL Studio 20\u0000".toByteArray(Charsets.UTF_8))
        val oldIgnr = chunk("IGNR", "Old Genre\u0000".toByteArray(Charsets.UTF_8))
        val infoBody = ByteArrayOutputStream().apply {
            write("INFO".toByteArray(Charsets.ISO_8859_1))
            write(isft)
            write(oldIgnr)
        }.toByteArray()
        val wav = buildWav(listOf(chunk("LIST", infoBody)))

        val hashBefore = AudioPayloadHash.compute(wav)
        val origLists = WavListInfoMerger.extractRiffListChunks(wav)
        WavListInfoMerger.applyMergedListInfo(wav, origLists, "Tech House")

        val hashAfter = AudioPayloadHash.compute(wav)
        assertEquals(hashBefore, hashAfter)

        val info = readListInfoMap(wav)
        assertEquals("FL Studio 20", info["ISFT"])
        assertEquals("Tech House", info["IGNR"])
        assertEquals(2, info.size)
    }

    @Test
    fun mergeCreatesListInfoWhenAbsent() {
        val junk = chunk("JUNK", ByteArray(12) { 0x55 })
        val wav = buildWav(listOf(junk))

        val hashBefore = AudioPayloadHash.compute(wav)
        val origLists = WavListInfoMerger.extractRiffListChunks(wav)
        assertTrue(origLists.isEmpty())

        WavListInfoMerger.applyMergedListInfo(wav, origLists, "Afro House")

        val hashAfter = AudioPayloadHash.compute(wav)
        assertEquals(hashBefore, hashAfter)

        val info = readListInfoMap(wav)
        assertEquals("Afro House", info["IGNR"])
        assertTrue(String(wav.readBytes(), Charsets.ISO_8859_1).contains("JUNK"))
    }
}
