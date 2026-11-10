package com.djlibandro.player

import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.annotation.OptIn
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.DefaultMediaNotificationProvider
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
        val channelId = DefaultMediaNotificationProvider.DEFAULT_CHANNEL_ID
        val notificationId = DefaultMediaNotificationProvider.DEFAULT_NOTIFICATION_ID
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as? android.app.NotificationManager
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O && notificationManager != null) {
            if (notificationManager.getNotificationChannel(channelId) == null) {
                val channelName = try {
                    getString(DefaultMediaNotificationProvider.DEFAULT_CHANNEL_NAME_RESOURCE_ID)
                } catch (_: Exception) {
                    getString(com.djlibandro.R.string.notification_channel_playback)
                }
                val channel = android.app.NotificationChannel(
                    channelId,
                    channelName,
                    android.app.NotificationManager.IMPORTANCE_LOW
                ).apply {
                    description = getString(com.djlibandro.R.string.notification_channel_playback_desc)
                }
                notificationManager.createNotificationChannel(channel)
            }
        }

        val notification = androidx.core.app.NotificationCompat.Builder(this, channelId)
            .setSmallIcon(com.djlibandro.R.mipmap.ic_launcher)
            .setContentTitle(getString(com.djlibandro.R.string.app_name))
            .setPriority(androidx.core.app.NotificationCompat.PRIORITY_LOW)
            .build()

        try {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                startForeground(
                    notificationId,
                    notification,
                    android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
                )
            } else {
                startForeground(notificationId, notification)
            }
        } catch (e: Exception) {
            Log.w("PlaybackService", "startForeground gagal", e)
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
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val app = applicationContext as? DjLibAndroApplication
        val player = app?.container?.audioPreviewPlayer
        val session = player?.ensureSession()
        if (session != null && !sessions.contains(session)) {
            addSession(session)
        }
        val isMediaButton = intent?.action == Intent.ACTION_MEDIA_BUTTON
        if (isMediaButton && player?.playerState?.value?.isPlaying != true) {
            ensureForegroundNotification()
        }
        val result = super.onStartCommand(intent, flags, startId)
        if (isMediaButton) {
            val mediaItemCount = session?.player?.mediaItemCount ?: 0
            val hasQueueTracks = app?.container?.playbackController?.currentIds?.isNotEmpty() == true
            if (mediaItemCount == 0 && !hasQueueTracks) {
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.N) {
                    stopForeground(STOP_FOREGROUND_REMOVE)
                } else {
                    @Suppress("DEPRECATION")
                    stopForeground(true)
                }
                stopSelf(startId)
            } else {
                mainHandler.post {
                    if (player?.playerState?.value?.isPlaying != true && session?.player?.playWhenReady != true) {
                        try {
                            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.N) {
                                stopForeground(STOP_FOREGROUND_REMOVE)
                            } else {
                                @Suppress("DEPRECATION")
                                stopForeground(true)
                            }
                        } catch (_: Exception) {
                        }
                    }
                }
            }
        }
        return result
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
