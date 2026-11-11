package com.djlibandro.player

import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioManager
import android.os.Build
import android.os.SystemClock
import android.view.KeyEvent
import androidx.media3.session.DefaultMediaNotificationProvider
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.djlibandro.DjLibAndroApplication
import com.djlibandro.MainActivity
import com.djlibandro.data.db.entity.TrackEntity
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.io.FileOutputStream

@RunWith(AndroidJUnit4::class)
class PlaybackServiceControlsTest {

    private var wavFile: File? = null

    @After
    fun tearDown() {
        val instr = InstrumentationRegistry.getInstrumentation()
        val app = instr.targetContext.applicationContext as? DjLibAndroApplication
        instr.runOnMainSync {
            app?.container?.audioPreviewPlayer?.setNavigationCallbacks(null, null)
            app?.container?.audioPreviewPlayer?.stop()
        }
        instr.uiAutomation.executeShellCommand("input keyevent KEYCODE_WAKEUP").close()
        instr.uiAutomation.executeShellCommand("wm dismiss-keyguard").close()
        wavFile?.delete()
    }

    @Test
    fun realPlayback_postsNotification_handlesMediaKeys_andLogsSessionState() {
        val instr = InstrumentationRegistry.getInstrumentation()
        val context = instr.targetContext
        val app = context.applicationContext as DjLibAndroApplication
        val audioPlayer = app.container.audioPreviewPlayer

        val file = createSilentWav(context, durationSeconds = 12)
        wavFile = file
        val uriString = file.toURI().toString()

        val tracks = listOf(
            TrackEntity(id = 9001L, scTrackId = 9001L, title = "W5 Probe One", artist = "Tester", permalinkUrl = "https://soundcloud.com/test/1", durationMs = 12000L, addedAt = 1L, stateChangedAt = 1L),
            TrackEntity(id = 9002L, scTrackId = 9002L, title = "W5 Probe Two", artist = "Tester", permalinkUrl = "https://soundcloud.com/test/2", durationMs = 12000L, addedAt = 2L, stateChangedAt = 2L),
            TrackEntity(id = 9003L, scTrackId = 9003L, title = "W5 Probe Three", artist = "Tester", permalinkUrl = "https://soundcloud.com/test/3", durationMs = 12000L, addedAt = 3L, stateChangedAt = 3L)
        )
        var currentIndex = 0

        if (Build.VERSION.SDK_INT >= 33) {
            instr.uiAutomation.executeShellCommand(
                "pm grant ${context.packageName} android.permission.POST_NOTIFICATIONS"
            ).close()
        }

        ActivityScenario.launch(MainActivity::class.java).use {
            instr.runOnMainSync {
                audioPlayer.setNavigationCallbacks(
                    onNext = {
                        currentIndex = (currentIndex + 1) % tracks.size
                        audioPlayer.playPreview(tracks[currentIndex], uriString)
                    },
                    onPrevious = {
                        currentIndex = (currentIndex - 1 + tracks.size) % tracks.size
                        audioPlayer.playPreview(tracks[currentIndex], uriString)
                    }
                )
                audioPlayer.playPreview(tracks[currentIndex], uriString)
            }

            // Wait up to 8s for active playback & ongoing foreground notification
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            var notifCount = 0
            val deadline = SystemClock.uptimeMillis() + 8000L
            while (SystemClock.uptimeMillis() < deadline) {
                val active = nm.activeNotifications.filter { it.packageName == context.packageName }
                if (audioPlayer.playerState.value.isPlaying && active.isNotEmpty()) {
                    notifCount = active.size
                    break
                }
                Thread.sleep(150)
            }
            assertTrue("Expected real WAV playback to enter isPlaying=true", audioPlayer.playerState.value.isPlaying)
            assertTrue("Expected PlaybackService foreground notification to be active", notifCount > 0)

            val activeNotif = nm.activeNotifications.first {
                it.packageName == context.packageName &&
                    it.id == DefaultMediaNotificationProvider.DEFAULT_NOTIFICATION_ID
            }
            assertNotNull("Expected MediaStyle notification", activeNotif.notification)

            // Verify notification action button (Pause/Next or notification trigger) works even with exported=false
            val actions = activeNotif.notification.actions
            assertNotNull("Expected playback notification actions", actions)
            assertTrue("Expected >= 2 actions on media notification", (actions?.size ?: 0) >= 2)
            android.util.Log.i("W5Probe", "notif_actions=" + actions!!.map { it.title?.toString() })

            // Inspect PackageManager visibility & OS MediaSession dump while actively playing
            val pmMatches = context.packageManager.queryIntentServices(
                Intent("android.intent.action.MEDIA_BUTTON").setPackage(context.packageName),
                PackageManager.MATCH_ALL
            )
            android.util.Log.i("W5Probe", "pm_media_button_matches=${pmMatches.map { it.serviceInfo.name + ":exported=" + it.serviceInfo.exported }}")
            val pfd = instr.uiAutomation.executeShellCommand("dumpsys media_session")
            val dumpText = pfd.fileDescriptor.let { fd -> java.io.FileInputStream(fd).bufferedReader().readText() }
            pfd.close()
            android.util.Log.i("W5Probe", "media_session_summary=" + dumpText.lines().filter {
                it.contains("djlibandro") || it.contains("mediaButtonReceiver") || it.contains("Restored") || it.contains("Media button session") || it.contains("PlaybackState")
            }.joinToString(" | "))

            // Trigger notification action button (e.g., Next or Pause) via its PendingIntent
            val nextNotifAction = actions.firstOrNull {
                val t = it.title?.toString()?.lowercase() ?: ""
                t.contains("next") || t.contains("skip")
            } ?: actions.last()
            android.util.Log.i("W5Probe", "sending_notif_action=${nextNotifAction.title}")
            nextNotifAction.actionIntent.send()
            val notifNextDeadline = SystemClock.uptimeMillis() + 5000L
            while (SystemClock.uptimeMillis() < notifNextDeadline && audioPlayer.playerState.value.currentTrack?.id == 9001L) {
                Thread.sleep(100)
            }
            android.util.Log.i("W5Probe", "after_notif_action_track=${audioPlayer.playerState.value.currentTrack?.id}, playing=${audioPlayer.playerState.value.isPlaying}")

            // Ensure playback of track 9001 before key events
            instr.runOnMainSync {
                currentIndex = 0
                audioPlayer.playPreview(tracks[0], uriString)
            }
            val resetDeadline = SystemClock.uptimeMillis() + 4000L
            while (SystemClock.uptimeMillis() < resetDeadline && (!audioPlayer.playerState.value.isPlaying || audioPlayer.playerState.value.currentTrack?.id != 9001L)) {
                Thread.sleep(100)
            }

            // Dispatch KEYCODE_MEDIA_NEXT via AudioManager (also check with proper event timestamps)
            val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
            fun sendMediaKey(code: Int) {
                val now = SystemClock.uptimeMillis()
                audioManager.dispatchMediaKeyEvent(KeyEvent(now, now, KeyEvent.ACTION_DOWN, code, 0))
                audioManager.dispatchMediaKeyEvent(KeyEvent(now, now, KeyEvent.ACTION_UP, code, 0))
            }

            sendMediaKey(KeyEvent.KEYCODE_MEDIA_NEXT)
            val nextDeadline = SystemClock.uptimeMillis() + 5000L
            while (SystemClock.uptimeMillis() < nextDeadline &&
                (audioPlayer.playerState.value.currentTrack?.id != 9002L ||
                    !audioPlayer.playerState.value.isPlaying ||
                    audioPlayer.playerState.value.isBuffering)
            ) {
                Thread.sleep(100)
            }
            assertEquals("KEYCODE_MEDIA_NEXT should advance to track 9002", 9002L, audioPlayer.playerState.value.currentTrack?.id)

            // Dispatch KEYCODE_MEDIA_PLAY_PAUSE -> pause -> wait past Media3 multi-tap window (>600ms) -> resume
            sendMediaKey(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
            val pauseDeadline = SystemClock.uptimeMillis() + 4000L
            while (SystemClock.uptimeMillis() < pauseDeadline && audioPlayer.playerState.value.isPlaying) {
                Thread.sleep(100)
            }
            assertFalse("KEYCODE_MEDIA_PLAY_PAUSE should pause active track", audioPlayer.playerState.value.isPlaying)
            Thread.sleep(750)

            sendMediaKey(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
            val resumeDeadline = SystemClock.uptimeMillis() + 4000L
            while (SystemClock.uptimeMillis() < resumeDeadline && !audioPlayer.playerState.value.isPlaying) {
                Thread.sleep(100)
            }
            assertTrue("Second KEYCODE_MEDIA_PLAY_PAUSE should resume playback", audioPlayer.playerState.value.isPlaying)
            Thread.sleep(250)

            // Dispatch KEYCODE_MEDIA_PREVIOUS -> wait for callback/track change
            sendMediaKey(KeyEvent.KEYCODE_MEDIA_PREVIOUS)
            val prevDeadline = SystemClock.uptimeMillis() + 5000L
            while (SystemClock.uptimeMillis() < prevDeadline && audioPlayer.playerState.value.currentTrack?.id != 9001L) {
                Thread.sleep(100)
            }
            android.util.Log.i("W5Probe", "after_media_prev_track=${audioPlayer.playerState.value.currentTrack?.id}")
            assertEquals("KEYCODE_MEDIA_PREVIOUS should return to track 9001", 9001L, audioPlayer.playerState.value.currentTrack?.id)

            // Test lock screen (KEYCODE_SLEEP) + notification/media key while locked + KEYCODE_WAKEUP
            instr.uiAutomation.executeShellCommand("input keyevent KEYCODE_SLEEP").close()
            Thread.sleep(1000)
            sendMediaKey(KeyEvent.KEYCODE_MEDIA_NEXT)
            val lockDeadline = SystemClock.uptimeMillis() + 4000L
            while (SystemClock.uptimeMillis() < lockDeadline && audioPlayer.playerState.value.currentTrack?.id != 9002L) {
                Thread.sleep(100)
            }
            android.util.Log.i("W5Probe", "after_lockscreen_media_next=${audioPlayer.playerState.value.currentTrack?.id}")
            instr.uiAutomation.executeShellCommand("input keyevent KEYCODE_WAKEUP").close()
            instr.uiAutomation.executeShellCommand("wm dismiss-keyguard").close()
            assertEquals("Lockscreen KEYCODE_MEDIA_NEXT should advance to track 9002", 9002L, audioPlayer.playerState.value.currentTrack?.id)
        }
    }

    private fun createSilentWav(context: Context, durationSeconds: Int): File {
        val sampleRate = 8000
        val numSamples = sampleRate * durationSeconds
        val dataSize = numSamples * 2
        val file = File(context.cacheDir, "w5_probe_silent.wav")
        FileOutputStream(file).use { out ->
            fun writeIntLE(v: Int) {
                out.write(byteArrayOf((v and 0xff).toByte(), ((v shr 8) and 0xff).toByte(), ((v shr 16) and 0xff).toByte(), ((v shr 24) and 0xff).toByte()))
            }
            fun writeShortLE(v: Int) {
                out.write(byteArrayOf((v and 0xff).toByte(), ((v shr 8) and 0xff).toByte()))
            }
            out.write("RIFF".toByteArray(Charsets.US_ASCII))
            writeIntLE(36 + dataSize)
            out.write("WAVE".toByteArray(Charsets.US_ASCII))
            out.write("fmt ".toByteArray(Charsets.US_ASCII))
            writeIntLE(16)
            writeShortLE(1) // PCM
            writeShortLE(1) // mono
            writeIntLE(sampleRate)
            writeIntLE(sampleRate * 2)
            writeShortLE(2)
            writeShortLE(16)
            out.write("data".toByteArray(Charsets.US_ASCII))
            writeIntLE(dataSize)
            out.write(ByteArray(dataSize))
        }
        return file
    }
}
