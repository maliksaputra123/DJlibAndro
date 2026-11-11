package com.djlibandro.seams

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.djlibandro.crash.CrashLogger
import com.djlibandro.crate.DjCrateExporter
import com.djlibandro.data.db.AppDatabase
import com.djlibandro.data.db.entity.LinkEntity
import com.djlibandro.data.db.entity.SourceEntity
import com.djlibandro.data.db.entity.TrackEntity
import com.djlibandro.data.links.LinkExtractor
import com.djlibandro.data.links.LinkValidator
import com.djlibandro.data.repo.DjRepository
import com.djlibandro.data.soundcloud.SoundCloudClient
import com.djlibandro.data.soundcloud.SoundCloudScanner
import com.djlibandro.data.soundcloud.StreamResolutionResult
import com.djlibandro.data.soundcloud.StreamResolver
import com.djlibandro.mytag.GenreWizard
import com.djlibandro.mytag.MyTagValues
import com.djlibandro.mytag.TrackTags
import com.djlibandro.mytag.VocalWizard
import com.djlibandro.player.FakeAudioPlayer
import com.djlibandro.player.PlaybackContextType
import com.djlibandro.player.PlaybackController
import com.djlibandro.ui.components.resolveLinkStateAndCount
import com.djlibandro.ui.crates.CratesViewModel
import com.djlibandro.ui.inbox.InboxAccountItem
import com.djlibandro.ui.inbox.InboxViewModel
import com.djlibandro.ui.library.LibraryViewModel
import com.djlibandro.ui.mytag.formatTagSummary
import com.djlibandro.ui.queue.QueueViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withTimeout
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.Timeout
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.net.InetAddress
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class VerticalSeamI1ToI8Test {

    @get:Rule
    val globalTimeout: Timeout = Timeout.seconds(30)

    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var context: Context
    private lateinit var db: AppDatabase
    private lateinit var repository: DjRepository
    private lateinit var fakePlayer: FakeAudioPlayer
    private var server: MockWebServer? = null

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = DjRepository(db)
        fakePlayer = FakeAudioPlayer()
    }

    @After
    fun tearDown() {
        server?.shutdown()
        db.close()
        CrashLogger.purgeAllLogs(context)
        Dispatchers.resetMain()
    }

    private fun startProxyServer(localDnsAllowPublic: Boolean = true): MockWebServer {
        val srv = MockWebServer()
        srv.start()
        server = srv
        return srv
    }

    private fun clientRoutingTo(srv: MockWebServer): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor { chain ->
                val orig = chain.request()
                val target = srv.url(orig.url.encodedPath + if (orig.url.encodedQuery != null) "?${orig.url.encodedQuery}" else "")
                val redirected = orig.newBuilder().url(target).build()
                chain.proceed(redirected)
            }
            .build()
    }

    private fun assertZeroForeignKeyViolations(database: AppDatabase = db) {
        database.openHelper.readableDatabase.query("PRAGMA foreign_key_check").use { cursor ->
            assertEquals("Expected zero SQLite foreign key violations", 0, cursor.count)
        }
    }

    // I1: MockWebServer paginated JSON -> SoundCloudScanner -> cross-account dedupe -> Room -> InboxViewModel + 3 failure injections
    @Test
    fun seamI1_scan_mockWebServerToInbox_dedupeAndFailureInjections() = runBlocking {
        val srv = startProxyServer()
        val src1Id = repository.insertSource(
            SourceEntity(scId = 101L, kind = "likes", title = "Account One", url = "https://soundcloud.com/acc1", active = true)
        )
        val src2Id = repository.insertSource(
            SourceEntity(scId = 202L, kind = "likes", title = "Account Two", url = "https://soundcloud.com/acc2", active = true)
        )

        val page1 = """
            {
              "collection": [
                {
                  "created_at": "2026-10-01T10:00:00Z",
                  "track": {
                    "id": 1001,
                    "title": "Shared Banger",
                    "description": "Free DL: https://hypeddit.com/shared",
                    "user": {"id": 10, "username": "DJ Shared"},
                    "permalink_url": "https://soundcloud.com/dj/shared",
                    "duration": 180000
                  }
                }
              ],
              "next_href": "https://api-v2.soundcloud.com/users/101/likes?offset=page2"
            }
        """.trimIndent()
        val page2 = """
            {
              "collection": [
                {
                  "created_at": "2026-10-01T09:00:00Z",
                  "track": {
                    "id": 1002,
                    "title": "Page Two Dub",
                    "user": {"id": 11, "username": "DJ Two"},
                    "permalink_url": "https://soundcloud.com/dj/two",
                    "duration": 190000
                  }
                }
              ],
              "next_href": null
            }
        """.trimIndent()
        val acc2Page = """
            {
              "collection": [
                {
                  "created_at": "2026-10-02T10:00:00Z",
                  "track": {
                    "id": 1001,
                    "title": "Shared Banger",
                    "user": {"id": 10, "username": "DJ Shared"},
                    "permalink_url": "https://soundcloud.com/dj/shared",
                    "duration": 180000
                  }
                },
                {
                  "created_at": "2026-10-02T09:00:00Z",
                  "track": {
                    "id": 1003,
                    "title": "Account Two Exclusive",
                    "user": {"id": 12, "username": "DJ Exclusive"},
                    "permalink_url": "https://soundcloud.com/dj/exclusive",
                    "duration": 210000
                  }
                }
              ],
              "next_href": null
            }
        """.trimIndent()

        // Run happy paginated scan across both accounts -> 3 unique tracks despite duplicate 1001
        srv.enqueue(MockResponse().setResponseCode(200).setBody(page1))
        srv.enqueue(MockResponse().setResponseCode(200).setBody(page2))
        srv.enqueue(MockResponse().setResponseCode(200).setBody(acc2Page))

        val scClient = SoundCloudClient(client = clientRoutingTo(srv), initialClientId = "test_cid")
        val linkValidator = LinkValidator()
        val scanner = SoundCloudScanner(repository, scClient, LinkExtractor(), linkValidator)
        val inboxVm = InboxViewModel(repository, scanner, fakePlayer, scClient, linkValidator, testDispatcher)

        val source1 = db.sourceDao().getSourceById(src1Id)!!
        val source2 = db.sourceDao().getSourceById(src2Id)!!
        scanner.scanSource(source1)
        scanner.scanSource(source2)

        withTimeout(5000) { inboxVm.orderedIds.first { it.size == 3 } }
        val accounts = withTimeout(5000) { inboxVm.accounts.first { it.size == 2 } }
        assertEquals(3, inboxVm.orderedIds.value.size)
        assertEquals(2, accounts.first { it.scId == 101L }.inboxCount)
        assertEquals(2, accounts.first { it.scId == 202L }.inboxCount)

        // Failure injection 1: 429 rate-limit mid-scan keeps old DB rows intact
        srv.enqueue(MockResponse().setResponseCode(429).setBody("rate limited"))
        try {
            scanner.scanSource(db.sourceDao().getSourceById(src1Id)!!)
        } catch (_: Exception) {}
        assertEquals(3, db.trackDao().getTracksByState("inbox").first().size)

        // Failure injection 2: malformed JSON keeps old DB rows intact
        srv.enqueue(MockResponse().setResponseCode(200).setBody("{not valid json"))
        try {
            scanner.scanSource(db.sourceDao().getSourceById(src1Id)!!)
        } catch (_: Exception) {}
        assertEquals(3, db.trackDao().getTracksByState("inbox").first().size)

        // Failure injection 3: cancelAllScansAndJoin resets progress cleanly & preserves DB
        srv.enqueue(MockResponse().setResponseCode(200).setBody(page1))
        srv.enqueue(MockResponse().setResponseCode(200).setBody(page2).setBodyDelay(500, TimeUnit.MILLISECONDS))
        scanner.scanOneSource(db.sourceDao().getSourceById(src1Id)!!)
        scanner.cancelAllScansAndJoin()
        assertFalse(scanner.scanProgress.value.isScanning)
        assertEquals(3, db.trackDao().getTracksByState("inbox").first().size)
        assertZeroForeignKeyViolations()
    }

    // I2: LinkExtractor -> LinkValidator -> Room persistence -> LinkStatusInline state + 3 failure injections
    @Test
    fun seamI2_linkValidation_extractorValidatorRoomBadges_withFailures() = runBlocking {
        val srv = startProxyServer()
        val publicHostClient = clientRoutingTo(srv)
        val allowExampleDns: (String) -> List<InetAddress> = { host ->
            if (host == "redirect-priv.example") {
                listOf(InetAddress.getByAddress(host, byteArrayOf(10, 0, 0, 1)))
            } else {
                listOf(InetAddress.getByAddress(host, byteArrayOf(93.toByte(), 184.toByte(), 216.toByte(), 34)))
            }
        }
        val validator = LinkValidator(client = publicHostClient, dnsLookup = allowExampleDns)
        val extractor = LinkExtractor()

        val trackId = repository.insertTrack(
            TrackEntity(
                scTrackId = 2001L,
                title = "Link Seam Track",
                artist = "DJ Links",
                permalinkUrl = "https://soundcloud.com/dj/linkseam",
                durationMs = 150_000L,
                state = "inbox",
                addedAt = 1000L,
                stateChangedAt = 1000L
            )
        )

        val links = extractor.extractLinks(
            trackId = trackId,
            downloadable = false,
            downloadUrl = null,
            purchaseUrl = "https://public-cdn.example/dl/pack.zip",
            description = "Mirror: http://127.0.0.1/local-trap https://loop-site.example/hop",
            permalinkUrl = "https://soundcloud.com/dj/linkseam"
        )
        assertTrue(links.size >= 3)
        links.forEach { repository.insertLink(it) }

        val storedLinks = db.linkDao().getLinksForTrack(trackId).first()
        val dlPublic = storedLinks.first { it.url == "https://public-cdn.example/dl/pack.zip" }
        val dlLoopback = storedLinks.first { it.url == "http://127.0.0.1/local-trap" }
        val dlRedirectLoop = storedLinks.first { it.url == "https://loop-site.example/hop" }

        // Failure injection 1: HEAD 405 -> GET 200 fallback -> alive persists in Room
        srv.enqueue(MockResponse().setResponseCode(405))
        srv.enqueue(MockResponse().setResponseCode(200).setHeader("Content-Type", "application/zip").setBody("PK..."))
        validator.validateLink(dlPublic) { id, st, code, finalUrl, checkedAt ->
            repository.updateLinkStatus(id, st, code, finalUrl, checkedAt)
        }

        // Failure injection 2: Private/loopback IP refused as "blocked" without network hit
        validator.validateLink(dlLoopback) { id, st, code, finalUrl, checkedAt ->
            repository.updateLinkStatus(id, st, code, finalUrl, checkedAt)
        }

        // Failure injection 3: Redirect loop hits max hops -> "error", links never wiped
        repeat(7) {
            srv.enqueue(MockResponse().setResponseCode(302).setHeader("Location", "https://loop-site.example/hop"))
        }
        validator.validateLink(dlRedirectLoop) { id, st, code, finalUrl, checkedAt ->
            repository.updateLinkStatus(id, st, code, finalUrl, checkedAt)
        }

        val updated = db.linkDao().getLinksForTrack(trackId).first()
        assertEquals(storedLinks.size, updated.size)
        assertEquals("alive", updated.first { it.id == dlPublic.id }.status)
        assertEquals("blocked", updated.first { it.id == dlLoopback.id }.status)
        assertEquals("error", updated.first { it.id == dlRedirectLoop.id }.status)

        val nowMs = System.currentTimeMillis()
        assertEquals("alive", resolveLinkStateAndCount(listOf(updated.first { it.id == dlPublic.id }), nowMs).first)
        assertEquals("unverified", resolveLinkStateAndCount(listOf(updated.first { it.id == dlLoopback.id }), nowMs).first)
        assertZeroForeignKeyViolations()
    }

    // I3 & I4: Inbox -> Queue -> Undo & Queue Done / Not done + DB persistence across file DB reopen
    @Test
    fun seamI3_I4_inboxQueueLibraryStateMachine_undoAndProcessRestart() = runBlocking {
        val dbFile = File(context.cacheDir, "seam_i3_i4_${System.nanoTime()}.db")
        val fileDb = Room.databaseBuilder(context, AppDatabase::class.java, dbFile.absolutePath)
            .allowMainThreadQueries()
            .build()
        try {
            val fileRepo = DjRepository(fileDb)
            val scClient = SoundCloudClient(initialClientId = "cid")
            val lv = LinkValidator()
            val scanner = SoundCloudScanner(fileRepo, scClient, LinkExtractor(), lv)
            val inboxVm = InboxViewModel(fileRepo, scanner, fakePlayer, scClient, lv, testDispatcher)
            val queueVm = QueueViewModel(fileRepo, fakePlayer, scClient, lv, testDispatcher)
            val libraryVm = LibraryViewModel(fileRepo, fakePlayer, scClient, testDispatcher, testDispatcher, searchDebounceMillis = 0L)

            val tLinkedId = fileRepo.insertTrack(
                TrackEntity(
                    scTrackId = 3001L,
                    title = "Ready Track",
                    artist = "DJ Queue",
                    permalinkUrl = "https://soundcloud.com/dj/ready",
                    durationMs = 120_000L,
                    state = "inbox",
                    addedAt = 50_000L,
                    stateChangedAt = 50_000L,
                    tagGenre = "House",
                    tagEnergy = "Peak",
                    tagStatus = "Proven"
                )
            )
            fileRepo.insertLink(
                LinkEntity(trackId = tLinkedId, url = "https://example.com/ready.mp3", kind = "download_button", category = "download", host = "example.com", status = "alive")
            )
            val tNoLinkId = fileRepo.insertTrack(
                TrackEntity(
                    scTrackId = 3002L,
                    title = "No Download Track",
                    artist = "DJ StreamOnly",
                    permalinkUrl = "https://soundcloud.com/dj/nodl",
                    durationMs = 120_000L,
                    state = "inbox",
                    addedAt = 40_000L,
                    stateChangedAt = 40_000L
                )
            )

            // Failure injection 1: track without download link rejected for Queue selection
            assertFalse(inboxVm.toggleSelection(tNoLinkId, hasDownloadLink = false))
            // Failure injection 2: empty selection move is a safe no-op
            assertTrue(inboxVm.moveSelectedToQueue().isEmpty())

            // Select + move to Queue -> Inbox loses it, Queue gains it
            assertTrue(inboxVm.toggleSelection(tLinkedId, hasDownloadLink = true))
            val moved = inboxVm.moveSelectedToQueue()
            assertEquals(listOf(tLinkedId), moved)
            withTimeout(5000) { queueVm.orderedIds.first { tLinkedId in it } }
            withTimeout(5000) { inboxVm.orderedIds.first { tLinkedId !in it } }

            // Undo restores exact prior state ("inbox", original tags preserved)
            inboxVm.undoBulkMove(moved)
            withTimeout(5000) { inboxVm.orderedIds.first { tLinkedId in it } }
            val restored = fileRepo.getTrackById(tLinkedId)!!
            assertEquals("inbox", restored.state)
            assertEquals("House", restored.tagGenre)
            assertEquals("Proven", restored.tagStatus)

            // Re-move to Queue, mark Done -> Library, verify count & DB reopen persistence
            assertTrue(inboxVm.toggleSelection(tLinkedId, hasDownloadLink = true))
            inboxVm.moveSelectedToQueue()
            withTimeout(5000) { queueVm.orderedIds.first { tLinkedId in it } }

            queueVm.markDone(tLinkedId)
            withTimeout(5000) { libraryVm.orderedIds.first { tLinkedId in it } }
            assertEquals(1, fileDb.trackDao().getTracksByState("library").first().size)

            // Failure injection 3: markNotDone sends back to Inbox, then re-done and reopen DB file (simulating am kill)
            queueVm.markNotDone(tLinkedId)
            withTimeout(5000) { inboxVm.orderedIds.first { tLinkedId in it } }
            assertEquals("inbox", fileRepo.getTrackById(tLinkedId)!!.state)

            fileRepo.updateTrackState(tLinkedId, "library")
            fileDb.close()

            val reopenedDb = Room.databaseBuilder(context, AppDatabase::class.java, dbFile.absolutePath)
                .allowMainThreadQueries()
                .build()
            try {
                assertEquals("library", reopenedDb.trackDao().getTrackById(tLinkedId)!!.state)
                assertEquals(1, reopenedDb.trackDao().getTracksByState("library").first().size)
                assertZeroForeignKeyViolations(reopenedDb)
            } finally {
                reopenedDb.close()
            }
        } finally {
            fileDb.close()
            dbFile.delete()
        }
    }

    // I5 & I6: MyTag locked rules -> Room -> chip -> export + Library vs Download Crates + PRAGMA foreign_key_check
    @Test
    fun seamI5_I6_myTagRulesAndCrateIsolation_zeroForeignKeyOrphans() = runBlocking {
        // I5: Locked rules - Afro and House each need BOTH questions "Ya" (1 Ya + 1 No must NOT match)
        val afroWizard = GenreWizard()
        // Advance past Sample(3), Jersey(3), Baile(3), UKG(4) -> reaches Afro rule index 4
        repeat(4) {
            while (afroWizard.current?.ruleName != "Afro" && afroWizard.result == null) {
                afroWizard.answer(false)
            }
        }
        assertEquals("Afro", afroWizard.current?.ruleName)
        afroWizard.answer(true)
        afroWizard.answer(false) // Only 1 Ya out of 2 -> must NOT award Afro
        assertNull(afroWizard.result)
        assertEquals("Bass", afroWizard.current?.ruleName)

        val scClient = SoundCloudClient(initialClientId = "cid")
        val lv = LinkValidator()
        val libVm = LibraryViewModel(repository, fakePlayer, scClient, testDispatcher, testDispatcher)
        val cratesVm = CratesViewModel(repository, fakePlayer, scClient, ioDispatcher = testDispatcher, mainDispatcher = testDispatcher)

        val trackId = repository.insertTrack(
            TrackEntity(
                scTrackId = 5001L,
                title = "Afro House Anthem 🌴",
                artist = "DJ Lagos",
                permalinkUrl = "https://soundcloud.com/dj/afro",
                durationMs = 240_000L,
                state = "library",
                addedAt = 1000L,
                stateChangedAt = 1000L
            )
        )
        repository.insertLink(
            LinkEntity(trackId = trackId, url = "https://hypeddit.com/afro.mp3", kind = "download_button", category = "download", host = "hypeddit.com", status = "alive")
        )

        val tags = TrackTags(genre = "Afro", energy = MyTagValues.ENERGIES[3], vocal = "Indo", status = "Proven")
        libVm.saveTags(trackId, tags)
        val updatedTrack = withTimeout(3000) {
            while (repository.getTrackById(trackId)?.tagGenre != "Afro") {
                delay(15)
            }
            repository.getTrackById(trackId)!!
        }
        assertEquals("Afro · Peak · Indo · Proven", formatTagSummary(updatedTrack.tagGenre, updatedTrack.tagEnergy, updatedTrack.tagVocal, updatedTrack.tagStatus))

        // I6: Create Library Crate + enforce 40-char limit & duplicate rejection vs separate Download Crate
        var libCrateOk = false
        val createLatch = CountDownLatch(1)
        libVm.createCrate("Peak Set") { ok, _ -> libCrateOk = ok; createLatch.countDown() }
        assertTrue(createLatch.await(3, TimeUnit.SECONDS))
        assertTrue(libCrateOk)

        var overLimitOk = true
        var overLimitErr: String? = null
        libVm.createCrate("A".repeat(41)) { ok, err -> overLimitOk = ok; overLimitErr = err }
        assertFalse(overLimitOk)
        assertNotNull(overLimitErr)

        var dupOk = true
        val dupLatch = CountDownLatch(1)
        libVm.createCrate("Peak Set") { ok, _ -> dupOk = ok; dupLatch.countDown() }
        assertTrue(dupLatch.await(3, TimeUnit.SECONDS))
        assertFalse(dupOk)

        val libCrates = withTimeout(5000) { libVm.crates.first { it.isNotEmpty() } }
        libVm.toggleTrackCrate(trackId, libCrates[0].id, isCurrentlyIn = false)
        withTimeout(3000) {
            while (repository.getCrateIdsForTrackSync(trackId).isEmpty()) {
                delay(15)
            }
        }

        // Download crate is completely separate from Library crates
        val dlLatch = CountDownLatch(1)
        var dlCrateId = -1L
        cratesVm.createCrate("Friday USB") { id -> dlCrateId = id; dlLatch.countDown() }
        assertTrue(dlLatch.await(3, TimeUnit.SECONDS))
        repository.addTrackToDownloadCrate(dlCrateId, trackId)

        assertEquals(1, repository.getAllCrates().first().size)
        assertEquals(1, repository.getDownloadCratesWithCount().first().size)

        // Export Download Crate -> contains MyTag values
        val dlCrate = repository.getDownloadCrateById(dlCrateId)!!
        val dlTracks = repository.getDownloadCrateTracksWithLinks(dlCrateId).first()
        val exportedJson = DjCrateExporter.exportToJson(dlCrate, dlTracks, "1.6.0", 1_700_000_000_000L)
        assertTrue(exportedJson.contains("\"genre\": \"Afro\""))
        assertTrue(exportedJson.contains("\"status\": \"Proven\""))

        // Delete Library crate -> track itself survives + zero FK violations
        libVm.deleteCrate(libCrates[0].id)
        withTimeout(3000) {
            while (repository.getAllCrates().first().isNotEmpty()) {
                delay(15)
            }
        }
        assertNotNull(repository.getTrackById(trackId))
        assertEquals(1, repository.getDownloadCratesWithCount().first().size)
        assertZeroForeignKeyViolations()
    }

    // I7: MockWebServer StreamResolver -> PlaybackController + ShuffleOrder + FakeAudioPlayer + failure skips
    @Test
    fun seamI7_playback_streamResolverControllerShuffle_andFailures() = runBlocking {
        val srv = startProxyServer()
        val scClient = SoundCloudClient(client = clientRoutingTo(srv), initialClientId = "cid")
        val resolver = StreamResolver(scClient)
        val controller = PlaybackController(computeDispatcher = testDispatcher)
        val t1 = TrackEntity(id = 1L, scTrackId = 7001L, title = "First", artist = "A", permalinkUrl = "https://soundcloud.com/a/1", durationMs = 60_000L, state = "queue", addedAt = 1000L, stateChangedAt = 1000L)
        val t2 = TrackEntity(id = 2L, scTrackId = 7002L, title = "Second", artist = "B", permalinkUrl = "https://soundcloud.com/b/2", durationMs = 60_000L, state = "queue", addedAt = 1000L, stateChangedAt = 1000L)

        controller.setContextAsync(
            contextType = PlaybackContextType.QUEUE,
            ids = listOf(1L, 2L),
            currentTrackId = 1L,
            artistMap = mapOf(1L to "A", 2L to "B"),
            startShuffle = true
        )
        assertTrue(controller.shuffleOrder.isEnabled)

        // Happy path stream resolution
        srv.enqueue(
            MockResponse().setResponseCode(200).setBody(
                """{"id":7001,"title":"First","duration":60000,"media":{"transcodings":[{"url":"https://api-v2.soundcloud.com/media/p","format":{"protocol":"progressive","mime_type":"audio/mpeg"}}]}}"""
            )
        )
        srv.enqueue(MockResponse().setResponseCode(200).setBody("""{"url":"https://cf-media.sndcdn.com/first.mp3"}"""))
        val res1 = resolver.resolveStream(t1)
        assertTrue(res1 is StreamResolutionResult.Success)
        fakePlayer.playPreview(t1, (res1 as StreamResolutionResult.Success).streamUrl, false, null)
        assertTrue(fakePlayer.playerState.value.isPlaying)

        // Advance via PlaybackController nextId
        val nextId = controller.nextId(1L)
        assertEquals(2L, nextId)

        // Failure injection 1: 500 retries exhausted on getTrack + 404 on resolve fallback -> NetworkError
        repeat(3) { srv.enqueue(MockResponse().setResponseCode(500).setBody("server error")) }
        srv.enqueue(MockResponse().setResponseCode(404).setBody("not found"))
        val errRes = resolver.resolveStream(t2)
        assertTrue(errRes is StreamResolutionResult.NetworkError || errRes is StreamResolutionResult.NotStreamable)

        // Failure injection 2: empty transcodings -> NotStreamable
        srv.enqueue(MockResponse().setResponseCode(200).setBody("""{"id":7002,"title":"Second","duration":60000,"media":{"transcodings":[]}}"""))
        val noMediaRes = resolver.resolveStream(t2)
        assertTrue(noMediaRes is StreamResolutionResult.NotStreamable)

        // Failure injection 3: playError records recoverable error without crash
        fakePlayer.playError(t2, "Unavailable")
        assertFalse(fakePlayer.playerState.value.isPlaying)
        assertEquals("Unavailable", fakePlayer.playerState.value.errorMessage)
    }

    // I8: Settings DB reopen persistence + CrashLogger 7-day retention with injected clock + purge
    @Test
    fun seamI8_settingsPersistenceAndCrashLoggerInjectedClockPurge() = runBlocking {
        val dbFile = File(context.cacheDir, "seam_i8_${System.nanoTime()}.db")
        val fileDb = Room.databaseBuilder(context, AppDatabase::class.java, dbFile.absolutePath)
            .allowMainThreadQueries()
            .build()
        try {
            val fileRepo = DjRepository(fileDb)
            fileRepo.setSetting("haptics_enabled", "false")
            fileRepo.setSetting("shuffle_enabled", "true")
            fileDb.close()

            val reopenedDb = Room.databaseBuilder(context, AppDatabase::class.java, dbFile.absolutePath)
                .allowMainThreadQueries()
                .build()
            try {
                val repo2 = DjRepository(reopenedDb)
                assertEquals("false", repo2.getSetting("haptics_enabled"))
                assertEquals("true", repo2.getSetting("shuffle_enabled"))
            } finally {
                reopenedDb.close()
            }
        } finally {
            dbFile.delete()
        }

        // CrashLogger 7-day retention with injected clock + purge verification
        CrashLogger.purgeAllLogs(context)
        val dayMs = 24L * 60L * 60L * 1000L
        val t0 = 1_700_000_000_000L
        CrashLogger.writeCrashLog(context, IllegalStateException("Old Seam Crash"), "1.6.0", 22L, nowMillis = t0)
        val crashFile = CrashLogger.getCrashFile(context)
        assertTrue(crashFile.exists())
        crashFile.setLastModified(t0)

        // Within 6 days -> must STILL survive prune
        val withinWindow = CrashLogger.getAllDiagnostics(context, nowMillis = t0 + 6 * dayMs)
        assertTrue(withinWindow.contains("Old Seam Crash"))
        assertTrue(crashFile.exists())

        // Past 7 days (day 8) -> MUST be pruned automatically
        val afterWindow = CrashLogger.getAllDiagnostics(context, nowMillis = t0 + 8 * dayMs)
        assertFalse(afterWindow.contains("Old Seam Crash"))
        assertFalse(crashFile.exists())

        // Re-log fresh diagnostic & verify explicit purgeAllLogs really removes all files
        CrashLogger.logDiagnostic(context, "I8", "Active diagnostic entry", nowMillis = t0 + 8 * dayMs)
        assertTrue(CrashLogger.getAllDiagnostics(context, nowMillis = t0 + 8 * dayMs).contains("Active diagnostic entry"))
        assertTrue(CrashLogger.purgeAllLogs(context))
        assertEquals(0, CrashLogger.getCrashDir(context).listFiles()?.size ?: 0)
    }
}
