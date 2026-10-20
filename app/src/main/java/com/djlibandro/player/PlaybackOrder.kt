package com.djlibandro.player

/**
 * Indeks lagu yang diputar setelah ini; null = tidak ada.
 * lastIndex = posisi terakhir lagu yang sedang diputar saat masih ada di daftar (-1 bila belum pernah).
 */
fun nextPlayIndex(ids: List<Long>, currentId: Long?, lastIndex: Int): Int? {
    if (ids.isEmpty()) return null
    if (currentId == null) return 0
    val i = ids.indexOf(currentId)
    return when {
        i >= 0 -> if (i + 1 < ids.size) i + 1 else null
        lastIndex >= 0 -> if (lastIndex < ids.size) lastIndex else null // lagu hilang: yang menggeser ke posisi itu
        else -> 0 // lagu asing (dari tab lain): perilaku lama
    }
}

fun previousPlayIndex(ids: List<Long>, currentId: Long?, lastIndex: Int): Int? {
    if (ids.isEmpty()) return null
    if (currentId == null) return 0
    val i = ids.indexOf(currentId)
    return when {
        i >= 0 -> if (i > 0) i - 1 else null
        lastIndex >= 1 -> (lastIndex - 1).coerceAtMost(ids.size - 1)
        lastIndex == 0 -> null
        else -> 0
    }
}
