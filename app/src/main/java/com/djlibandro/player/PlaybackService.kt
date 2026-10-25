package com.djlibandro.player

import android.content.Context
import android.content.Intent
import androidx.annotation.OptIn
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import com.djlibandro.DjLibAndroApplication

/**
 * Media3 MediaSessionService for background audio playback and system integration
 * (lockscreen media controls, persistent playback notification, audio focus).
 */
@OptIn(UnstableApi::class)
class PlaybackService : MediaSessionService() {

    companion object {
        fun start(context: Context) {
            val intent = Intent(context, PlaybackService::class.java)
            try {
                context.startService(intent)
            } catch (_: Exception) {
            }
        }

        fun stop(context: Context) {
            val intent = Intent(context, PlaybackService::class.java)
            try {
                context.stopService(intent)
            } catch (_: Exception) {
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        val app = applicationContext as? DjLibAndroApplication
        val session = app?.container?.audioPreviewPlayer?.ensureSession()
        if (session != null) {
            addSession(session)
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val app = applicationContext as? DjLibAndroApplication
        val session = app?.container?.audioPreviewPlayer?.ensureSession()
        if (session != null && !sessions.contains(session)) {
            addSession(session)
        }
        return super.onStartCommand(intent, flags, startId)
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? {
        val app = applicationContext as? DjLibAndroApplication
        return app?.container?.audioPreviewPlayer?.ensureSession()
    }

    override fun onDestroy() {
        val app = applicationContext as? DjLibAndroApplication
        val session = app?.container?.audioPreviewPlayer?.mediaSession
        if (session != null) {
            try {
                removeSession(session)
            } catch (_: Exception) {
            }
        }
        super.onDestroy()
    }
}
