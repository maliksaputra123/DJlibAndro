package com.djlibandro.debug

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.djlibandro.data.db.AppDatabase
import com.djlibandro.data.db.entity.LinkEntity
import com.djlibandro.data.db.entity.SourceEntity
import com.djlibandro.data.db.entity.TrackEntity
import com.djlibandro.data.db.entity.TrackSourceCrossRef
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

object DatabaseSeeder {
    private const val TAG = "DatabaseSeeder"

    suspend fun seed(context: Context, count: Int = 200, clearExisting: Boolean = false) = withContext(Dispatchers.IO) {
        val db = AppDatabase.getInstance(context)
        val trackDao = db.trackDao()
        val sourceDao = db.sourceDao()
        val linkDao = db.linkDao()

        if (clearExisting) {
            if (!EmulatorGuard.isEmulator()) {
                Log.w(TAG, "clearAllTables aborted: operation strictly prohibited on non-emulator devices")
                return@withContext
            }
            db.clearAllTables()
            Log.d(TAG, "Cleared all database tables before seeding")
        }

        // Ensure synthetic source exists for inbox drilldown
        val sourceId = sourceDao.insertSource(
            SourceEntity(
                scId = 888888L,
                kind = "likes",
                title = "Synthetic Lab Source",
                url = "https://soundcloud.com/synthetic_lab",
                active = true,
                lastScanAt = System.currentTimeMillis()
            )
        ).let { if (it == -1L) 1L else it }

        val artists = listOf("DJ Resident", "DJ Resident", "Artist Alpha", "Artist Beta", "", "DJ Resident", "Artist Gamma")
        val now = System.currentTimeMillis()

        for (i in 1..count) {
            val scTrackId = 2000000L + i
            val artist = artists[(i - 1) % artists.size]
            val title = when {
                i % 25 == 0 -> "Track #$i Super Extended Club VIP Remix With An Ultra Long Title Exceeding Bounds 🔥🎧"
                i % 10 == 0 -> "Repeated Duplicate Anthem Title"
                i % 5 == 0 -> "🌴 Sunset Grooves #$i [Summer Mix]"
                else -> "Synthetic Beat #$i"
            }

            val state = when {
                i <= count / 2 -> "queue"
                i <= count * 9 / 10 -> "inbox"
                else -> "library"
            }

            val track = TrackEntity(
                scTrackId = scTrackId,
                title = title,
                artist = artist,
                artworkUrl = null,
                permalinkUrl = "https://soundcloud.com/synthetic/track_$i",
                durationMs = 180000L + (i * 1000L % 60000L),
                state = state,
                addedAt = now - (count - i) * 60000L,
                stateChangedAt = now - (count - i) * 60000L,
                tagGenre = if (i % 3 == 0) "House" else if (i % 3 == 1) "Techno" else null,
                tagEnergy = if (i % 2 == 0) "Peak" else "Warmup",
                tagVocal = if (i % 4 == 0) "Vocal" else "Dub",
                tagStatus = if (i % 3 == 0) "Proven" else if (i % 3 == 1) "Flopped" else "Untested"
            )

            val trackId = trackDao.insertTrack(track)
            val effectiveTrackId = if (trackId == -1L) {
                trackDao.getTrackByScId(scTrackId)?.id ?: continue
            } else {
                trackId
            }

            if (state == "inbox") {
                try {
                    db.openHelper.writableDatabase.execSQL(
                        "INSERT OR IGNORE INTO track_sources (track_id, source_id, acted_at) VALUES (?, ?, ?)",
                        arrayOf(effectiveTrackId, sourceId, now - (count - i) * 60000L)
                    )
                } catch (e: Exception) {
                    Log.w(TAG, "Failed inserting track_source: ${e.message}")
                }
            }

            // 70% get a download link
            if (i % 10 != 0) {
                linkDao.insertLink(
                    LinkEntity(
                        trackId = effectiveTrackId,
                        url = "https://example.com/download/track_$i.mp3",
                        kind = "download_button",
                        category = "download",
                        host = "hypeddit.com",
                        status = "alive",
                        httpCode = 200,
                        checkedAt = now
                    )
                )
            }
        }
        Log.i(TAG, "Seeding complete: inserted $count tracks successfully")
    }
}

class SeedBroadcastReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val count = intent.getIntExtra("count", 200)
        val clear = intent.getBooleanExtra("clear", false)
        Log.i("SeedBroadcastReceiver", "Received seed request: count=$count, clear=$clear")

        if (clear && !EmulatorGuard.isEmulator()) {
            Log.w("SeedBroadcastReceiver", "Aborting seed: clear=true is only allowed on emulator")
            return
        }

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                DatabaseSeeder.seed(context, count, clear)
                Log.i("SeedBroadcastReceiver", "Finished background seed job")
            } catch (e: Exception) {
                Log.e("SeedBroadcastReceiver", "Seeding failed", e)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
