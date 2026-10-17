package com.djlibandro.data.soundcloud

import android.util.Log
import com.djlibandro.data.db.entity.TrackEntity
import kotlinx.coroutines.CancellationException
import java.io.IOException

sealed interface StreamResolutionResult {
    data class Success(
        val streamUrl: String,
        val isProgressive: Boolean,
        val isHls: Boolean,
        val mimeType: String? = null,
        val isSnippet: Boolean = false,
        val snippetNotice: String? = null
    ) : StreamResolutionResult

    data class NotStreamable(val reason: String = "Streaming format not supported yet") : StreamResolutionResult
    data class NetworkError(val message: String, val cause: Throwable? = null) : StreamResolutionResult
}

class StreamResolver(
    private val soundCloudClient: SoundCloudClient
) {
    companion object {
        private const val TAG = "djlibandro.stream"
    }

    suspend fun resolveStream(track: TrackEntity): StreamResolutionResult {
        // Step 1: Fetch track details with transcodings and track_authorization
        val trackDto = try {
            soundCloudClient.getTrack(track.scTrackId)
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            Log.w(TAG, "getTrack(${track.scTrackId}) failed, trying resolve: ${e.message}")
            try {
                val resolved = soundCloudClient.resolve(track.permalinkUrl)
                resolved.tracks?.firstOrNull() ?: SoundCloudTrackDto(
                    id = resolved.id,
                    title = resolved.title ?: track.title,
                    media = resolved.media,
                    duration = resolved.duration ?: track.durationMs,
                    track_authorization = resolved.track_authorization,
                    policy = resolved.policy,
                    full_duration = resolved.full_duration
                )
            } catch (ce: CancellationException) {
                throw ce
            } catch (e2: Exception) {
                Log.e(TAG, "Failed to resolve track ${track.scTrackId} from SoundCloud: ${e2.message}", e2)
                return StreamResolutionResult.NetworkError("SoundCloud request failed: ${e2.message}", e2)
            }
        }

        val transcodings = trackDto.media?.transcodings ?: emptyList()
        if (transcodings.isEmpty()) {
            Log.w(TAG, "Track ${track.id} has no transcodings available")
            return StreamResolutionResult.NotStreamable("No audio transcodings available")
        }

        // Step 2: Select best transcoding format (progressive preferred for analysis and low latency)
        val targetTranscoding = transcodings.firstOrNull {
            it.format?.protocol == "progressive" && it.format.mime_type?.contains("mpeg") == true
        } ?: transcodings.firstOrNull {
            it.format?.protocol == "progressive"
        } ?: transcodings.firstOrNull {
            it.format?.protocol == "hls" && it.format.mime_type?.contains("mp4") == true
        } ?: transcodings.firstOrNull {
            it.format?.protocol == "hls"
        } ?: transcodings.firstOrNull()

        if (targetTranscoding == null) {
            return StreamResolutionResult.NotStreamable("No compatible stream format")
        }

        // Step 3: Check snippet status strictly from data, NOT guessed from duration
        val isSnippet = targetTranscoding.snipped == true ||
            targetTranscoding.preset?.contains("snippet", ignoreCase = true) == true ||
            trackDto.policy.equals("SNIP", ignoreCase = true) ||
            (trackDto.full_duration != null && trackDto.duration > 0 && trackDto.duration < trackDto.full_duration)

        val isProgressive = targetTranscoding.format?.protocol == "progressive"
        val isHls = targetTranscoding.format?.protocol == "hls"
        val mimeType = targetTranscoding.format?.mime_type

        // Step 4: Resolve direct signed audio streaming URL (never return raw transcoding JSON URL)
        return try {
            val streamUrl = soundCloudClient.getStreamUrl(
                targetTranscoding.url,
                trackDto.track_authorization
            )
            if (!streamUrl.isNullOrBlank()) {
                Log.d(TAG, "Successfully resolved stream for track ${track.id} (progressive=$isProgressive, hls=$isHls, snippet=$isSnippet)")
                StreamResolutionResult.Success(
                    streamUrl = streamUrl,
                    isProgressive = isProgressive,
                    isHls = isHls,
                    mimeType = mimeType,
                    isSnippet = false,
                    snippetNotice = null
                )
            } else {
                Log.w(TAG, "Could not acquire signed stream URL for track ${track.id}")
                StreamResolutionResult.NotStreamable("Could not obtain stream URL")
            }
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            Log.e(TAG, "Network error fetching stream URL for track ${track.id}: ${e.message}", e)
            StreamResolutionResult.NetworkError("Failed to fetch stream URL: ${e.message}", e)
        }
    }
}
