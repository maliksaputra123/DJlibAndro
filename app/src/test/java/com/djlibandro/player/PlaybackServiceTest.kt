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
}
