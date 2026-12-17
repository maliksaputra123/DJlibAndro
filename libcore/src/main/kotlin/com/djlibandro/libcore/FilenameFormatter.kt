package com.djlibandro.libcore

import java.text.Normalizer

object FilenameFormatter {
    private val FORBIDDEN_RE = Regex("""[<>:"/\\|?*\x00-\x1F]""")
    private val MULTI_SPACE_RE = Regex("""\s+""")

    private fun cleanSegment(text: String): String {
        val nfc = Normalizer.normalize(text, Normalizer.Form.NFC)
        val replaced = FORBIDDEN_RE.replace(nfc, " ")
        return MULTI_SPACE_RE.replace(replaced, " ").trim(' ', '.')
    }

    fun formatFilenameS4(
        artist: String,
        title: String,
        mix: String,
        ext: String,
        audioHash: String,
        existingNames: Collection<String> = emptyList()
    ): String {
        val existingLower = existingNames.map { it.lowercase() }.toSet()
        val a = cleanSegment(artist).ifEmpty { "Unknown Artist" }
        val t = cleanSegment(title).ifEmpty { "Untitled" }
        val m = cleanSegment(mix)
        val extNorm = when {
            ext.isEmpty() -> ""
            ext.startsWith(".") -> ext
            else -> ".$ext"
        }

        val base = if (m.isNotEmpty()) "$a - $t ($m)" else "$a - $t"
        var candidate = "$base$extNorm"
        if (candidate.length > 150) {
            candidate = base.take(150 - extNorm.length).trimEnd(' ', '.') + extNorm
        }

        if (candidate.lowercase() in existingLower) {
            val hashHex = audioHash.substringAfter(':', audioHash)
            val prefix6 = hashHex.take(6)
            val suffix = " [$prefix6]"
            val maxBase = 150 - extNorm.length - suffix.length
            candidate = base.take(maxBase).trimEnd(' ', '.') + suffix + extNorm
            var counter = 2
            while (candidate.lowercase() in existingLower) {
                val suffixN = " [$prefix6-$counter]"
                val maxBase2 = 150 - extNorm.length - suffixN.length
                candidate = base.take(maxBase2).trimEnd(' ', '.') + suffixN + extNorm
                counter++
            }
        }
        return candidate
    }
}
