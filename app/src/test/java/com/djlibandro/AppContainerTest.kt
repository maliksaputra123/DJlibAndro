package com.djlibandro

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertSame
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class AppContainerTest {

    @Test
    fun testDefaultAppContainerSingletonInstances() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val container = DefaultAppContainer(context)

        val db1 = container.database
        val db2 = container.database
        assertNotNull(db1)
        assertSame("Database must be a singleton in AppContainer", db1, db2)

        val repo1 = container.repository
        val repo2 = container.repository
        assertNotNull(repo1)
        assertSame("Repository must be a singleton in AppContainer", repo1, repo2)

        assertNotNull(container.soundCloudClient)
        assertSame(container.soundCloudClient, container.soundCloudClient)

        assertNotNull(container.linkExtractor)
        assertSame(container.linkExtractor, container.linkExtractor)

        assertNotNull(container.linkValidator)
        assertSame(container.linkValidator, container.linkValidator)

        assertNotNull(container.soundCloudScanner)
        assertSame(container.soundCloudScanner, container.soundCloudScanner)

        assertNotNull(container.streamResolver)
        assertSame(container.streamResolver, container.streamResolver)

        assertNotNull(container.audioPreviewPlayer)
        assertSame(container.audioPreviewPlayer, container.audioPreviewPlayer)

        assertNotNull(container.playbackController)
        assertSame(container.playbackController, container.playbackController)
    }
}
