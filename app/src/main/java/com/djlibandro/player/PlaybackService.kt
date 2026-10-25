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

    private val mainHandler = android.os.Handler(android.os.Looper.getMainLooper())

    private fun ensureForegroundNotification() {
        val channelId = "djlibandro_playback_channel"
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as? android.app.NotificationManager
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O && notificationManager != null) {
            val channel = android.app.NotificationChannel(
                channelId,
                "Playback",
                android.app.NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Audio playback controls"
            }
            notificationManager.createNotificationChannel(channel)
        }

        val notification = androidx.core.app.NotificationCompat.Builder(this, channelId)
            .setSmallIcon(com.djlibandro.R.mipmap.ic_launcher)
            .setContentTitle("djlibandro")
            .setPriority(androidx.core.app.NotificationCompat.PRIORITY_LOW)
            .build()

        try {
            startForeground(1001, notification)
        } catch (_: Exception) {
        }
    }

    override fun onCreate() {
        super.onCreate()
        val app = applicationContext as? DjLibAndroApplication
        val player = app?.container?.audioPreviewPlayer
        val session = player?.ensureSession()
        if (session != null) {
            addSession(session)
        }
        if (player?.playerState?.value?.isPlaying != true) {
            ensureForegroundNotification()
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val app = applicationContext as? DjLibAndroApplication
        val player = app?.container?.audioPreviewPlayer
        val session = player?.ensureSession()
        if (session != null && !sessions.contains(session)) {
            addSession(session)
        }
        if (player?.playerState?.value?.isPlaying != true) {
            ensureForegroundNotification()
            mainHandler.postDelayed({
                if (player?.playerState?.value?.isPlaying != true) {
                    try {
                        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.N) {
                            stopForeground(STOP_FOREGROUND_REMOVE)
                        } else {
                            @Suppress("DEPRECATION")
                            stopForeground(true)
                        }
                        stopSelf(startId)
                    } catch (_: Exception) {
                    }
                }
            }, 1000L)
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
