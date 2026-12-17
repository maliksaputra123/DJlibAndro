package com.djlibandro.data.local

import android.content.Context

/** SharedPreferences-backed memory of Download files already offered/imported (P7). */
class PrefsDownloadSeenStore(context: Context) : DownloadSeenStore {
    private val prefs = context.getSharedPreferences("downloads_import", Context.MODE_PRIVATE)

    override fun isSeen(key: String): Boolean =
        prefs.getStringSet(KEY, emptySet())?.contains(key) == true

    override fun markSeen(key: String) {
        val next = (prefs.getStringSet(KEY, emptySet()) ?: emptySet()).toMutableSet()
        next += key
        prefs.edit().putStringSet(KEY, next).apply()
    }

    private companion object {
        const val KEY = "seen_keys"
    }
}
