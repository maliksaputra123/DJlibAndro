package com.djlibandro.ui.components

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.test.core.app.ApplicationProvider
import com.djlibandro.data.db.entity.LinkEntity
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class LinkStatusInlineTest {

    @Test
    fun testResolveLinkStatusColor() {
        assertEquals(Color(0xFF30D158), resolveLinkStatusColor("alive"))
        assertEquals(Color(0xFF636366), resolveLinkStatusColor("dead"))
        assertEquals(Color(0xFF8E8E93), resolveLinkStatusColor("unverified"))
        assertEquals(Color(0xFF8E8E93), resolveLinkStatusColor("blocked"))
        assertEquals(Color(0xFF8E8E93), resolveLinkStatusColor("error"))
        assertEquals(Color(0xFF0A84FF), resolveLinkStatusColor("checking"))
        assertEquals(Color(0xFF0A84FF), resolveLinkStatusColor("unchecked"))
        assertEquals(Color(0xFF636366), resolveLinkStatusColor("none"))
    }

    @Test
    fun testResolveLinkStatusText() {
        val resources = ApplicationProvider.getApplicationContext<Context>().resources
        assertEquals("Checking…", resolveLinkStatusText(resources, "checking", 2))
        assertEquals("Checking…", resolveLinkStatusText(resources, "unchecked", 1))
        assertEquals("Can't verify", resolveLinkStatusText(resources, "unverified", 3))
        assertEquals("Can't verify", resolveLinkStatusText(resources, "blocked", 1))
        assertEquals("Can't verify", resolveLinkStatusText(resources, "error", 2))
        assertEquals("1 link", resolveLinkStatusText(resources, "alive", 1))
        assertEquals("3 links", resolveLinkStatusText(resources, "alive", 3))
        assertEquals("1 link", resolveLinkStatusText(resources, "dead", 1))
        assertEquals("2 links", resolveLinkStatusText(resources, "dead", 2))
        assertEquals("No link", resolveLinkStatusText(resources, "none", 0))
    }

    @Test
    fun testResolveLinkStateAndCount() {
        // Empty links
        assertEquals(Pair("none", 0), resolveLinkStateAndCount(emptyList()))

        // Has unchecked/checking
        val checkingLinks = listOf(
            LinkEntity(id = 1, trackId = 1, host = "hypeddit.com", url = "https://hypeddit.com/1", kind = "download_button", category = "download", status = "unchecked", checkedAt = null)
        )
        assertEquals(Pair("checking", 1), resolveLinkStateAndCount(checkingLinks))

        // Has alive link
        val mixedWithAlive = listOf(
            LinkEntity(id = 1, trackId = 1, host = "hypeddit.com", url = "https://hypeddit.com/1", kind = "download_button", category = "download", status = "dead", checkedAt = null),
            LinkEntity(id = 2, trackId = 1, host = "toneden.io", url = "https://toneden.io/2", kind = "download_button", category = "download", status = "alive", checkedAt = null)
        )
        assertEquals(Pair("alive", 2), resolveLinkStateAndCount(mixedWithAlive))

        // All can't verify (blocked / error)
        val cantVerifyLinks = listOf(
            LinkEntity(id = 1, trackId = 1, host = "hypeddit.com", url = "https://hypeddit.com/1", kind = "download_button", category = "download", status = "blocked", checkedAt = null),
            LinkEntity(id = 2, trackId = 1, host = "toneden.io", url = "https://toneden.io/2", kind = "download_button", category = "download", status = "error", checkedAt = null)
        )
        assertEquals(Pair("unverified", 2), resolveLinkStateAndCount(cantVerifyLinks))

        // All dead
        val allDeadLinks = listOf(
            LinkEntity(id = 1, trackId = 1, host = "hypeddit.com", url = "https://hypeddit.com/1", kind = "download_button", category = "download", status = "dead", checkedAt = null)
        )
        assertEquals(Pair("dead", 1), resolveLinkStateAndCount(allDeadLinks))
    }
}
