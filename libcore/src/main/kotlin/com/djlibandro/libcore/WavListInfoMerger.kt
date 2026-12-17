package com.djlibandro.libcore

import java.io.ByteArrayOutputStream
import java.io.File

/**
 * AMD-014: Preserve original WAV RIFF LIST chunks and merge MyTag GENRE into LIST/INFO (IGNR)
 * while keeping all other subchunks (ISFT, INAM, IART, etc.) and non-INFO LIST chunks intact.
 */
object WavListInfoMerger {
    private fun readLeInt(b: ByteArray, off: Int): Int =
        (b[off].toInt() and 0xFF) or
            ((b[off + 1].toInt() and 0xFF) shl 8) or
            ((b[off + 2].toInt() and 0xFF) shl 16) or
            ((b[off + 3].toInt() and 0xFF) shl 24)

    private fun writeLeInt(b: ByteArray, off: Int, v: Int) {
        b[off] = (v and 0xFF).toByte()
        b[off + 1] = ((v ushr 8) and 0xFF).toByte()
        b[off + 2] = ((v ushr 16) and 0xFF).toByte()
        b[off + 3] = ((v ushr 24) and 0xFF).toByte()
    }

    private fun leIntBytes(v: Int): ByteArray = ByteArray(4).also { writeLeInt(it, 0, v) }

    fun extractRiffListChunks(file: File): List<ByteArray> {
        val data = file.readBytes()
        if (data.size < 12 ||
            String(data, 0, 4, Charsets.ISO_8859_1) != "RIFF" ||
            String(data, 8, 4, Charsets.ISO_8859_1) != "WAVE"
        ) {
            return emptyList()
        }
        val out = mutableListOf<ByteArray>()
        var pos = 12
        while (pos + 8 <= data.size) {
            val cid = String(data, pos, 4, Charsets.ISO_8859_1)
            val sz = readLeInt(data, pos + 4)
            val total = 8 + sz + (sz and 1)
            if (sz < 0 || pos + total > data.size) break
            if (cid == "LIST") {
                out.add(data.copyOfRange(pos, pos + total))
            }
            pos += total
        }
        return out
    }

    fun mergeGenreIntoRiffListChunks(origLists: List<ByteArray>, genre: String): List<ByteArray> {
        val genreBytes = genre.toByteArray(Charsets.UTF_8) + byteArrayOf(0)
        val ignrOut = ByteArrayOutputStream().apply {
            write("IGNR".toByteArray(Charsets.ISO_8859_1))
            write(leIntBytes(genreBytes.size))
            write(genreBytes)
            if ((genreBytes.size and 1) == 1) write(0)
        }.toByteArray()

        val result = mutableListOf<ByteArray>()
        var mergedInfo = false

        for (rawChunk in origLists) {
            if (rawChunk.size >= 12 &&
                String(rawChunk, 0, 4, Charsets.ISO_8859_1) == "LIST" &&
                String(rawChunk, 8, 4, Charsets.ISO_8859_1) == "INFO"
            ) {
                val payloadSize = readLeInt(rawChunk, 4)
                val payloadEnd = minOf(8 + payloadSize, rawChunk.size)
                val infoPayload = ByteArrayOutputStream()
                infoPayload.write("INFO".toByteArray(Charsets.ISO_8859_1))

                var sp = 12
                var replaced = false
                while (sp + 8 <= payloadEnd) {
                    val sid = String(rawChunk, sp, 4, Charsets.ISO_8859_1)
                    val ssz = readLeInt(rawChunk, sp + 4)
                    val stotal = 8 + ssz + (ssz and 1)
                    if (ssz < 0 || sp + stotal > rawChunk.size) break
                    if (sid == "IGNR") {
                        if (!replaced) {
                            infoPayload.write(ignrOut)
                            replaced = true
                        }
                    } else {
                        infoPayload.write(rawChunk, sp, stotal)
                    }
                    sp += stotal
                }
                if (!replaced) {
                    infoPayload.write(ignrOut)
                }
                result.add(wrapListChunk(infoPayload.toByteArray()))
                mergedInfo = true
            } else {
                result.add(rawChunk)
            }
        }

        if (!mergedInfo) {
            val infoPayload = ByteArrayOutputStream().apply {
                write("INFO".toByteArray(Charsets.ISO_8859_1))
                write(ignrOut)
            }.toByteArray()
            result.add(wrapListChunk(infoPayload))
        }

        return result
    }

    private fun wrapListChunk(payload: ByteArray): ByteArray {
        val out = ByteArrayOutputStream()
        out.write("LIST".toByteArray(Charsets.ISO_8859_1))
        out.write(leIntBytes(payload.size))
        out.write(payload)
        if ((payload.size and 1) == 1) out.write(0)
        return out.toByteArray()
    }

    /**
     * Replaces any LIST chunks written by TagLib with [origLists] merged with [genre] in LIST/INFO (IGNR).
     * Atomic write via .tmp -> rename.
     */
    fun applyMergedListInfo(file: File, origLists: List<ByteArray>, genre: String) {
        val data = file.readBytes()
        if (data.size < 12 ||
            String(data, 0, 4, Charsets.ISO_8859_1) != "RIFF" ||
            String(data, 8, 4, Charsets.ISO_8859_1) != "WAVE"
        ) {
            return
        }
        val kept = mutableListOf<ByteArray>()
        var pos = 12
        while (pos + 8 <= data.size) {
            val cid = String(data, pos, 4, Charsets.ISO_8859_1)
            val sz = readLeInt(data, pos + 4)
            val total = 8 + sz + (sz and 1)
            if (sz < 0 || pos + total > data.size) break
            if (cid != "LIST") {
                kept.add(data.copyOfRange(pos, pos + total))
            }
            pos += total
        }

        val mergedLists = mergeGenreIntoRiffListChunks(origLists, genre)
        val bodySize = 4 + kept.sumOf { it.size } + mergedLists.sumOf { it.size }
        val out = ByteArray(8 + bodySize)
        System.arraycopy(data, 0, out, 0, 12)
        writeLeInt(out, 4, bodySize)
        var w = 12
        for (c in kept) {
            System.arraycopy(c, 0, out, w, c.size)
            w += c.size
        }
        for (c in mergedLists) {
            System.arraycopy(c, 0, out, w, c.size)
            w += c.size
        }

        val tmp = File(file.parentFile, file.name + ".tmp")
        tmp.writeBytes(out)
        if (!tmp.renameTo(file)) {
            tmp.copyTo(file, overwrite = true)
            tmp.delete()
        }
    }
}
