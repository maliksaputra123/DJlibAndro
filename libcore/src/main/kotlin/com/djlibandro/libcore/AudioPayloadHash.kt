package com.djlibandro.libcore

import java.io.File
import java.io.RandomAccessFile
import java.security.MessageDigest

class UnsupportedAudioFormatError(message: String) : IllegalArgumentException(message)

object AudioPayloadHash {
    const val VERSION = "p1"
    val SUPPORTED_EXTENSIONS = setOf("mp3", "wav", "flac", "aiff", "aif", "m4a")

    fun compute(file: File): String {
        val ext = file.extension.lowercase()
        if (ext !in SUPPORTED_EXTENSIONS) {
            throw UnsupportedAudioFormatError(
                "Unsupported audio format '.$ext' (supported: ${SUPPORTED_EXTENSIONS.sorted()})"
            )
        }
        val size = file.length()
        RandomAccessFile(file, "r").use { raf ->
            val (start, end) = when (ext) {
                "mp3" -> mp3Bounds(raf, size)
                "flac" -> flacBounds(raf, size)
                "wav" -> wavBounds(raf, size)
                "aiff", "aif" -> aiffBounds(raf, size)
                "m4a" -> m4aBounds(raf, size)
                else -> throw UnsupportedAudioFormatError("Unsupported audio format: .$ext")
            }
            return hashRange(raf, start, end)
        }
    }

    private fun hashRange(raf: RandomAccessFile, start: Long, end: Long): String {
        val md = MessageDigest.getInstance("SHA-256")
        raf.seek(start)
        var remaining = (end - start).coerceAtLeast(0L)
        val buf = ByteArray(1024 * 64)
        while (remaining > 0L) {
            val toRead = minOf(buf.size.toLong(), remaining).toInt()
            val n = raf.read(buf, 0, toRead)
            if (n <= 0) break
            md.update(buf, 0, n)
            remaining -= n
        }
        val hex = md.digest().joinToString("") { "%02x".format(it.toInt() and 0xFF) }
        return "$VERSION:$hex"
    }

    private fun readExact(raf: RandomAccessFile, pos: Long, len: Int): ByteArray {
        raf.seek(pos)
        val buf = ByteArray(len)
        var off = 0
        while (off < len) {
            val n = raf.read(buf, off, len - off)
            if (n <= 0) return buf.copyOf(off)
            off += n
        }
        return buf
    }

    private fun readU32Le(b: ByteArray, off: Int): Long =
        (b[off].toLong() and 0xFFL) or
            ((b[off + 1].toLong() and 0xFFL) shl 8) or
            ((b[off + 2].toLong() and 0xFFL) shl 16) or
            ((b[off + 3].toLong() and 0xFFL) shl 24)

    private fun readU32Be(b: ByteArray, off: Int): Long =
        ((b[off].toLong() and 0xFFL) shl 24) or
            ((b[off + 1].toLong() and 0xFFL) shl 16) or
            ((b[off + 2].toLong() and 0xFFL) shl 8) or
            (b[off + 3].toLong() and 0xFFL)

    private fun readU64Be(b: ByteArray, off: Int): Long {
        var v = 0L
        for (i in 0 until 8) {
            v = (v shl 8) or (b[off + i].toLong() and 0xFFL)
        }
        return v
    }

    private fun mp3Bounds(raf: RandomAccessFile, size: Long): Pair<Long, Long> {
        var start = 0L
        var end = size
        while (start + 10L <= end) {
            val hdr = readExact(raf, start, 10)
            if (hdr.size < 10 || hdr[0] != 'I'.code.toByte() || hdr[1] != 'D'.code.toByte() || hdr[2] != '3'.code.toByte()) {
                break
            }
            val tagSize =
                ((hdr[6].toLong() and 0x7FL) shl 21) or
                    ((hdr[7].toLong() and 0x7FL) shl 14) or
                    ((hdr[8].toLong() and 0x7FL) shl 7) or
                    (hdr[9].toLong() and 0x7FL)
            val footer = if ((hdr[5].toInt() and 0x10) != 0) 10L else 0L
            val nxt = start + 10L + tagSize + footer
            if (nxt > end) {
                throw UnsupportedAudioFormatError("MP3 ID3v2 header exceeds file size")
            }
            start = nxt
        }

        var changed = true
        while (changed) {
            changed = false
            if (end - start >= 128L) {
                val tag = readExact(raf, end - 128L, 3)
                if (tag.size == 3 && tag[0] == 'T'.code.toByte() && tag[1] == 'A'.code.toByte() && tag[2] == 'G'.code.toByte()) {
                    end -= 128L
                    changed = true
                }
            }
            if (end - start >= 32L) {
                val ape = readExact(raf, end - 32L, 32)
                if (ape.size == 32 && String(ape, 0, 8, Charsets.ISO_8859_1) == "APETAGEX") {
                    val apeSize = readU32Le(ape, 12)
                    val apeFlags = readU32Le(ape, 20)
                    val hasHeader = if ((apeFlags and (1L shl 31)) != 0L) 32L else 0L
                    val totalApe = apeSize + hasHeader
                    if (totalApe > 0L && end - totalApe >= start) {
                        end -= totalApe
                        changed = true
                    }
                }
            }
        }

        if (end <= start) {
            throw UnsupportedAudioFormatError("Empty MP3 audio payload")
        }
        return start to end
    }

    private fun flacBounds(raf: RandomAccessFile, size: Long): Pair<Long, Long> {
        val magic = readExact(raf, 0L, 4)
        if (magic.size < 4 || String(magic, Charsets.ISO_8859_1) != "fLaC") {
            throw UnsupportedAudioFormatError("Invalid fLaC header magic")
        }
        var pos = 4L
        while (pos + 4L <= size) {
            val bh = readExact(raf, pos, 4)
            if (bh.size < 4) break
            val isLast = (bh[0].toInt() and 0x80) != 0
            val blen =
                ((bh[1].toLong() and 0xFFL) shl 16) or
                    ((bh[2].toLong() and 0xFFL) shl 8) or
                    (bh[3].toLong() and 0xFFL)
            pos += 4L + blen
            if (isLast) {
                if (pos >= size) {
                    throw UnsupportedAudioFormatError("Empty FLAC audio payload")
                }
                return pos to size
            }
        }
        throw UnsupportedAudioFormatError("FLAC last metadata block not found")
    }

    private fun wavBounds(raf: RandomAccessFile, size: Long): Pair<Long, Long> {
        val riff = readExact(raf, 0L, 12)
        if (riff.size < 12 ||
            String(riff, 0, 4, Charsets.ISO_8859_1) != "RIFF" ||
            String(riff, 8, 4, Charsets.ISO_8859_1) != "WAVE"
        ) {
            throw UnsupportedAudioFormatError("Invalid RIFF/WAVE header")
        }
        var pos = 12L
        while (pos + 8L <= size) {
            val ch = readExact(raf, pos, 8)
            if (ch.size < 8) break
            val cid = String(ch, 0, 4, Charsets.ISO_8859_1)
            val clen = readU32Le(ch, 4)
            val dataStart = pos + 8L
            if (cid == "data") {
                val dataEnd = minOf(dataStart + clen, size)
                if (dataEnd <= dataStart) {
                    throw UnsupportedAudioFormatError("Empty WAV data chunk")
                }
                return dataStart to dataEnd
            }
            pos = dataStart + clen + (clen and 1L)
        }
        throw UnsupportedAudioFormatError("WAV 'data' chunk not found")
    }

    private fun aiffBounds(raf: RandomAccessFile, size: Long): Pair<Long, Long> {
        val hdr = readExact(raf, 0L, 12)
        val formType = if (hdr.size >= 12) String(hdr, 8, 4, Charsets.ISO_8859_1) else ""
        if (hdr.size < 12 || String(hdr, 0, 4, Charsets.ISO_8859_1) != "FORM" || (formType != "AIFF" && formType != "AIFC")) {
            throw UnsupportedAudioFormatError("Invalid FORM/AIFF header")
        }
        var pos = 12L
        while (pos + 8L <= size) {
            val ch = readExact(raf, pos, 8)
            if (ch.size < 8) break
            val cid = String(ch, 0, 4, Charsets.ISO_8859_1)
            val clen = readU32Be(ch, 4)
            val chunkStart = pos + 8L
            if (cid == "SSND") {
                if (clen <= 8L) {
                    throw UnsupportedAudioFormatError("AIFF SSND chunk too short")
                }
                val dataStart = chunkStart + 8L
                val dataEnd = minOf(chunkStart + clen, size)
                if (dataEnd <= dataStart) {
                    throw UnsupportedAudioFormatError("Empty AIFF SSND payload")
                }
                return dataStart to dataEnd
            }
            pos = chunkStart + clen + (clen and 1L)
        }
        throw UnsupportedAudioFormatError("AIFF 'SSND' chunk not found")
    }

    private fun m4aBounds(raf: RandomAccessFile, size: Long): Pair<Long, Long> {
        var pos = 0L
        while (pos + 8L <= size) {
            val ah = readExact(raf, pos, 8)
            if (ah.size < 8) break
            var alen = readU32Be(ah, 0)
            val atype = String(ah, 4, 4, Charsets.ISO_8859_1)
            var hdrLen = 8L
            if (alen == 1L && pos + 16L <= size) {
                val ext = readExact(raf, pos + 8L, 8)
                alen = readU64Be(ext, 0)
                hdrLen = 16L
            } else if (alen == 0L) {
                alen = size - pos
            }
            if (alen < hdrLen) {
                throw UnsupportedAudioFormatError("Invalid M4A atom size")
            }
            if (atype == "mdat") {
                val dataStart = pos + hdrLen
                val dataEnd = minOf(pos + alen, size)
                if (dataEnd <= dataStart) {
                    throw UnsupportedAudioFormatError("Empty M4A mdat atom")
                }
                return dataStart to dataEnd
            }
            pos += alen
        }
        throw UnsupportedAudioFormatError("M4A 'mdat' atom not found")
    }
}
