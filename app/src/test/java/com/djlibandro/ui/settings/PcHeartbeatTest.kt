package com.djlibandro.ui.settings

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/** R2: "Last synced with PC" reads the heartbeat the Hub writes into _HUB/log (synced by Syncthing). */
class PcHeartbeatTest {
    @get:Rule val tmp = TemporaryFolder()

    @Test fun readsNewestPcHeartbeatAndIgnoresJunk() {
        val root = tmp.newFolder("DJLIB")
        val log = File(root, "_HUB/log").apply { mkdirs() }
        File(log, "pc-pc_utama.json").writeText("""{"device_id":"pc_utama","unix_ms":1000}""")
        File(log, "pc-laptop.json").writeText("""{"device_id":"laptop","unix_ms":5000}""")
        File(log, "pc-broken.json").writeText("not json")
        File(log, "other.json").writeText("""{"unix_ms":9999}""")
        assertEquals(5000L, PcHeartbeat.read(root))
        assertEquals(5000L, PcConnectionViewModel.readLibraryStatus(root).pcLastSeenMs)
    }

    @Test fun noHeartbeatYet() {
        assertNull(PcHeartbeat.read(tmp.newFolder("DJLIB")))
        assertEquals(SyncFreshness.NEVER, PcHeartbeat.freshness(null, 0))
    }

    @Test fun freshnessAndAge() {
        val min = 60_000L
        val now = 100_000 * min
        assertEquals(SyncFreshness.FRESH, PcHeartbeat.freshness(now - 30 * min, now))
        assertEquals(SyncFreshness.STALE, PcHeartbeat.freshness(now - 31 * min, now))
        assertEquals(SyncFreshness.OLD, PcHeartbeat.freshness(now - 25 * 60 * min, now))
        assertEquals("just now", PcHeartbeat.age(now - 10_000, now))
        assertEquals("12 min ago", PcHeartbeat.age(now - 12 * min, now))
        assertEquals("3 h ago", PcHeartbeat.age(now - 3 * 60 * min, now))
        assertEquals("2 days ago", PcHeartbeat.age(now - 49 * 60 * min, now))
        assertEquals("just now", PcHeartbeat.age(now + 5 * min, now)) // phone clock behind PC
    }
}
