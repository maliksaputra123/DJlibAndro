package com.djlibandro.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.test.core.app.ApplicationProvider
import com.djlibandro.DefaultAppContainer
import com.djlibandro.ui.inbox.InboxViewModel
import com.djlibandro.ui.library.LibraryViewModel
import com.djlibandro.ui.queue.QueueViewModel
import com.djlibandro.ui.sources.SourcesViewModel
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private class UnknownTestViewModel : ViewModel()

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class DjViewModelFactoryTest {

    @Test
    fun testFactoryCreatesExpectedViewModels() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val container = DefaultAppContainer(context)
        val factory = DjViewModelFactory(container)

        val inboxVm = factory.create(InboxViewModel::class.java)
        assertNotNull(inboxVm)
        assertTrue(inboxVm is InboxViewModel)

        val queueVm = factory.create(QueueViewModel::class.java)
        assertNotNull(queueVm)
        assertTrue(queueVm is QueueViewModel)

        val libraryVm = factory.create(LibraryViewModel::class.java)
        assertNotNull(libraryVm)
        assertTrue(libraryVm is LibraryViewModel)

        val sourcesVm = factory.create(SourcesViewModel::class.java)
        assertNotNull(sourcesVm)
        assertTrue(sourcesVm is SourcesViewModel)
    }

    @Test
    fun testFactoryThrowsOnUnknownViewModel() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val container = DefaultAppContainer(context)
        val factory = DjViewModelFactory(container)

        assertThrows(IllegalArgumentException::class.java) {
            factory.create(UnknownTestViewModel::class.java)
        }
    }
}
