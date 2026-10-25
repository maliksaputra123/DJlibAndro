package com.djlibandro.player

import android.os.Bundle
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.MediaSession
import androidx.test.core.app.ApplicationProvider
import com.djlibandro.DjLibAndroApplication
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLooper

@androidx.annotation.OptIn(UnstableApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28], application = DjLibAndroApplication::class)
class PlaybackServiceTest {

    @Test
    fun playbackService_onGetSession_nonNullBeforeFirstPlay() {
        val serviceController = Robolectric.buildService(PlaybackService::class.java).create()
        val service = serviceController.get()
        try {
            val controllerInfo = MediaSession.ControllerInfo.createTestOnlyControllerInfo(
                "com.djlibandro", 1, 1, 1, 1, true, Bundle.EMPTY
            )
            val session = service.onGetSession(controllerInfo)
            assertNotNull("PlaybackService.onGetSession must return a non-null session before first play", session)
        } finally {
            val app = ApplicationProvider.getApplicationContext<DjLibAndroApplication>()
            app.container.audioPreviewPlayer.release()
            ShadowLooper.idleMainLooper()
            serviceController.destroy()
        }
    }

    @Test
    fun playbackService_onStartCommand_mediaButtonIntent_idleStopsCleanly() {
        val intent = android.content.Intent(android.content.Intent.ACTION_MEDIA_BUTTON).apply {
            putExtra(android.content.Intent.EXTRA_KEY_EVENT, android.view.KeyEvent(android.view.KeyEvent.ACTION_DOWN, android.view.KeyEvent.KEYCODE_MEDIA_PLAY))
        }
        val serviceController = Robolectric.buildService(PlaybackService::class.java).create()
        try {
            val result = serviceController.get().onStartCommand(intent, 0, 1)
            org.junit.Assert.assertEquals(android.app.Service.START_STICKY, result)
            ShadowLooper.idleMainLooper()
        } finally {
            val app = ApplicationProvider.getApplicationContext<DjLibAndroApplication>()
            app.container.audioPreviewPlayer.release()
            ShadowLooper.idleMainLooper()
            serviceController.destroy()
        }
    }

    @Test
    fun playbackService_onStartCommand_regularIntent_startsNormally() {
        val intent = android.content.Intent()
        val serviceController = Robolectric.buildService(PlaybackService::class.java).create()
        try {
            val result = serviceController.get().onStartCommand(intent, 0, 1)
            org.junit.Assert.assertEquals(android.app.Service.START_STICKY, result)
        } finally {
            val app = ApplicationProvider.getApplicationContext<DjLibAndroApplication>()
            app.container.audioPreviewPlayer.release()
            ShadowLooper.idleMainLooper()
            serviceController.destroy()
        }
    }
}
