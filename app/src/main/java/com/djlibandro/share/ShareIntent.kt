package com.djlibandro.share

import android.content.ContentResolver
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import com.djlibandro.data.local.AddLocalTrackResult
import com.djlibandro.data.local.LocalLibraryRepository
import com.djlibandro.data.soundcloud.SoundCloudUrlHelper

/** What another app shared to djlibandro (R1 saran H1: share from SoundCloud or the browser). */
sealed interface SharedItem {
    data class SoundCloudLink(val url: String) : SharedItem
    data class AudioFile(val uri: Uri) : SharedItem
    data object Unsupported : SharedItem
}

object ShareIntentParser {
    private val URL_RE = Regex("""https?://[^\s<>"']+""", RegexOption.IGNORE_CASE)
    private val SC_HOSTS = setOf("soundcloud.com", "m.soundcloud.com", "www.soundcloud.com", "on.soundcloud.com", "snd.sc")

    /** First SoundCloud link in shared text ("Listen to X on #SoundCloud https://on.soundcloud.com/abc"). */
    fun soundCloudUrl(text: String?): String? {
        if (text.isNullOrBlank()) return null
        for (m in URL_RE.findAll(text)) {
            val raw = m.value.trimEnd('.', ',', ')', ']', '!', '?')
            val host = runCatching { Uri.parse(raw).host }.getOrNull()
                ?: raw.substringAfter("://").substringBefore('/').substringBefore('?')
            if (host.lowercase() in SC_HOSTS) return SoundCloudUrlHelper.sanitizeUrl(raw)
        }
        return null
    }

    @Suppress("DEPRECATION")
    fun parse(intent: Intent?): SharedItem? {
        if (intent?.action != Intent.ACTION_SEND) return null
        val type = intent.type.orEmpty()
        if (type.startsWith("audio/")) {
            val uri = intent.getParcelableExtra<Uri>(Intent.EXTRA_STREAM) ?: return SharedItem.Unsupported
            return SharedItem.AudioFile(uri)
        }
        val url = soundCloudUrl(intent.getStringExtra(Intent.EXTRA_TEXT))
        return if (url != null) SharedItem.SoundCloudLink(url) else SharedItem.Unsupported
    }
}

/** Saves a shared item into the library. Returns a short English message for a toast. */
class ShareImporter(private val repository: LocalLibraryRepository) {
    suspend fun import(item: SharedItem, contentResolver: ContentResolver): String = when (item) {
        is SharedItem.SoundCloudLink -> repository.addSoundCloudLink(item.url).fold(
            onSuccess = { "SoundCloud link saved. The PC matches it to the song." },
            onFailure = { it.message ?: "Could not save the link" }
        )
        is SharedItem.AudioFile -> {
            val name = displayName(contentResolver, item.uri)
            when (val r = repository.addTrackFromUri(contentResolver, item.uri, name, "", "", "", sourceType = "browser")) {
                is AddLocalTrackResult.Added -> "Added ${r.track.artist} - ${r.track.title} to new songs"
                is AddLocalTrackResult.Duplicate -> "Already in your library"
                is AddLocalTrackResult.Error -> r.message
            }
        }
        SharedItem.Unsupported -> "Share a SoundCloud link or an audio file"
    }

    private fun displayName(cr: ContentResolver, uri: Uri): String =
        runCatching {
            cr.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
                if (c.moveToFirst()) c.getString(0) else null
            }
        }.getOrNull() ?: uri.lastPathSegment.orEmpty().substringAfterLast('/')
}
