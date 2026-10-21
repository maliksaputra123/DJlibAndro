package com.djlibandro.data.soundcloud

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.djlibandro.data.db.AppDatabase
import com.djlibandro.data.db.entity.SourceEntity
import com.djlibandro.data.links.LinkExtractor
import com.djlibandro.data.repo.DjRepository
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import kotlinx.coroutines.flow.first
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.IOException
import java.util.concurrent.atomic.AtomicInteger

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class SoundCloudScannerRobustnessTest {

    private lateinit var db: AppDatabase
    private lateinit var repository: DjRepository
    private lateinit var linkExtractor: LinkExtractor

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = DjRepository(db)
        linkExtractor = LinkExtractor()
    }

    @After
    fun teardown() {
        db.close()
    }

    @Test
    fun scanOneSource_withClientThrowingIOException_doesNotThrowAndSetsError() = runBlocking {
        val mockClient = OkHttpClient.Builder()
            .addInterceptor {
                throw IOException("Network is unreachable")
            }
            .build()
        val scClient = SoundCloudClient(mockClient, "fake_client_id")
        val scanner = SoundCloudScanner(repository, scClient, linkExtractor)

        val source = SourceEntity(
            id = 1L,
            scId = 101L,
            kind = "likes",
            title = "Test Likes",
            url = "https://soundcloud.com/testuser"
        )
        val sourceId = repository.insertSource(source)
        val insertedSource = source.copy(id = sourceId)

        val job = scanner.scanOneSource(insertedSource)
        withTimeout(30_000) {
            job.join()
        }

        assertFalse("Scanner should not be scanning after completion", scanner.scanProgress.value.isScanning)
        assertNotNull("Error should be set", scanner.scanProgress.value.error)
        assertEquals("SoundCloud isn't responding. Try again in a moment.", scanner.scanProgress.value.error)
    }

    @Test
    fun scanAllActiveSources_calledTwiceInARow_returnsSameJobAndSingleScanExecution() = runBlocking {
        val requestCount = AtomicInteger(0)
        val mockClient = OkHttpClient.Builder()
            .addInterceptor { chain ->
                requestCount.incrementAndGet()
                Response.Builder()
                    .request(chain.request())
                    .protocol(Protocol.HTTP_1_1)
                    .code(200)
                    .message("OK")
                    .body("""{"collection": [], "next_href": null}""".toResponseBody("application/json".toMediaType()))
                    .build()
            }
            .build()
        val scClient = SoundCloudClient(mockClient, "fake_client_id")
        val scanner = SoundCloudScanner(repository, scClient, linkExtractor)

        // Mark fix3 and backfills done so scan goes straight to active sources
        repository.setSetting("fix3_rescan_sources_done", "true")
        repository.setSetting("liked_at_backfilled", "true")
        repository.setSetting("acted_at_backfilled", "true")

        val source = SourceEntity(
            id = 1L,
            scId = 102L,
            kind = "likes",
            title = "Test Likes 2",
            url = "https://soundcloud.com/testuser2"
        )
        repository.insertSource(source)

        val job1 = scanner.scanAllActiveSources()
        val job2 = scanner.scanAllActiveSources()

        assertSame("Both calls must return the same active scan job", job1, job2)
        withTimeout(30_000) {
            job1.join()
        }

        assertEquals("getCollection must be called corresponding to 1 scan", 1, requestCount.get())
        assertFalse(scanner.scanProgress.value.isScanning)
    }

    @Test
    fun backfillThrowsIOException_scanSourceStillCalledAndBackfillSettingNotWritten() = runBlocking {
        val backfillFailures = AtomicInteger(2)
        val mockClient = OkHttpClient.Builder()
            .addInterceptor { chain ->
                if (backfillFailures.getAndDecrement() > 0) {
                    throw IOException("Backfill network error")
                }
                Response.Builder()
                    .request(chain.request())
                    .protocol(Protocol.HTTP_1_1)
                    .code(200)
                    .message("OK")
                    .body("""
                        {
                            "collection": [
                                {
                                    "id": 8888,
                                    "title": "Track During Scan",
                                    "user": {"id": 1, "username": "artist"},
                                    "permalink_url": "https://soundcloud.com/artist/track",
                                    "created_at": "2024-01-01T00:00:00Z"
                                }
                            ],
                            "next_href": null
                        }
                    """.trimIndent().toResponseBody("application/json".toMediaType()))
                    .build()
            }
            .build()
        val scClient = SoundCloudClient(mockClient, "fake_client_id")
        val scanner = SoundCloudScanner(repository, scClient, linkExtractor)

        repository.setSetting("fix3_rescan_sources_done", "true")

        val source = SourceEntity(
            id = 1L,
            scId = 103L,
            kind = "likes",
            title = "Test Likes 3",
            url = "https://soundcloud.com/testuser3"
        )
        repository.insertSource(source)

        val job = scanner.scanAllActiveSources()
        withTimeout(30_000) {
            job.join()
        }

        // Setting liked_at_backfilled must NOT be written
        assertNull("liked_at_backfilled should not be marked true on error", repository.getSetting("liked_at_backfilled"))

        // scanSource must still have been called and track inserted
        val track = repository.getTrackByScId(8888L)
        assertNotNull("Track should have been inserted by scanSource", track)
        assertEquals("Track During Scan", track?.title)
        assertFalse(scanner.scanProgress.value.isScanning)
    }

    @Test
    fun scanOneSource_whileScanAllActiveSourcesRunning_serializesExecutionWithoutConcurrentWrite() = runBlocking {
        val activeConcurrentCount = AtomicInteger(0)
        val maxConcurrentSeen = AtomicInteger(0)
        val allSourcesStarted = CompletableDeferred<Unit>()

        val mockClient = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val current = activeConcurrentCount.incrementAndGet()
                maxConcurrentSeen.updateAndGet { maxOf(it, current) }
                val url = chain.request().url.toString()
                if (url.contains("201")) {
                    allSourcesStarted.complete(Unit)
                    Thread.sleep(60)
                } else if (url.contains("202")) {
                    Thread.sleep(30)
                }
                activeConcurrentCount.decrementAndGet()

                Response.Builder()
                    .request(chain.request())
                    .protocol(Protocol.HTTP_1_1)
                    .code(200)
                    .message("OK")
                    .body("""{"collection": [], "next_href": null}""".toResponseBody("application/json".toMediaType()))
                    .build()
            }
            .build()
        val scClient = SoundCloudClient(mockClient, "fake_client_id")
        val scanner = SoundCloudScanner(repository, scClient, linkExtractor)

        repository.setSetting("fix3_rescan_sources_done", "true")
        repository.setSetting("liked_at_backfilled", "true")
        repository.setSetting("acted_at_backfilled", "true")

        val sourceAll = SourceEntity(
            id = 1L,
            scId = 201L,
            kind = "likes",
            title = "source_all",
            url = "https://soundcloud.com/source_all"
        )
        repository.insertSource(sourceAll)

        val sourceOne = SourceEntity(
            id = 2L,
            scId = 202L,
            kind = "likes",
            title = "source_one",
            url = "https://soundcloud.com/source_one"
        )
        val sourceOneId = repository.insertSource(sourceOne)

        val jobAll = scanner.scanAllActiveSources()
        withTimeout(30_000) {
            allSourcesStarted.await()
        }

        val jobOne = scanner.scanOneSource(sourceOne.copy(id = sourceOneId))

        withTimeout(30_000) {
            jobAll.join()
        }
        withTimeout(30_000) {
            jobOne.join()
        }

        assertEquals("Requests must never run concurrently due to scanMutex", 1, maxConcurrentSeen.get())
        assertFalse(scanner.scanProgress.value.isScanning)
    }

    @Test
    fun saveTrackItem_whenLinkInsertFails_rollsBackTransactionAndLeavesNoOrphanTrack() = runBlocking {
        // Trigger SQLite failure on links table insert
        db.openHelper.writableDatabase.execSQL(
            "CREATE TRIGGER fail_link_insert BEFORE INSERT ON links BEGIN SELECT RAISE(ABORT, 'forced trigger failure'); END;"
        )

        val scClient = SoundCloudClient(OkHttpClient(), "fake_client_id")
        val scanner = SoundCloudScanner(repository, scClient, linkExtractor)

        val source = SourceEntity(
            id = 1L,
            scId = 501L,
            kind = "likes",
            title = "source_atomic",
            url = "https://soundcloud.com/source_atomic"
        )
        val sourceId = repository.insertSource(source)

        val trackDto = SoundCloudTrackDto(
            id = 99999L,
            title = "Atomic Test Track",
            user = SoundCloudUserDto(id = 10L, username = "Test Artist", avatar_url = null),
            artwork_url = null,
            permalink_url = "https://soundcloud.com/test/atomic",
            duration = 180000L,
            downloadable = true,
            download_url = "https://mediafire.com/file/atomic"
        )

        var threw = false
        try {
            scanner.saveTrackItem(trackDto, sourceId)
        } catch (e: Exception) {
            threw = true
        }

        assertTrue("Expected SQLite exception from abort trigger", threw)
        // Verify transaction rolled back: track must NOT exist in repository
        val trackInDb = repository.getTrackByScId(99999L)
        assertNull("Track must not exist because transaction was rolled back", trackInDb)
        val allInbox = repository.getInboxTracks().first()
        assertTrue("Inbox must be empty", allInbox.isEmpty())
    }

    @Test
    fun scanSource_whenTransientIOExceptionTwiceThenSuccess_persistsPageAndNoError() = runBlocking {
        val attempts = AtomicInteger(0)
        val mockClient = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val count = attempts.incrementAndGet()
                if (count <= 2) {
                    throw IOException("Temporary connection reset (attempt $count)")
                }
                Response.Builder()
                    .request(chain.request())
                    .protocol(Protocol.HTTP_1_1)
                    .code(200)
                    .message("OK")
                    .body(
                        """
                        {
                            "collection": [
                                {
                                    "track": {
                                        "id": 88888,
                                        "title": "Retry Success Track",
                                        "duration": 120000,
                                        "user": {"id": 1, "username": "Retry Artist"}
                                    }
                                }
                            ],
                            "next_href": null
                        }
                        """.trimIndent().toResponseBody("application/json".toMediaType())
                    )
                    .build()
            }
            .build()

        val scClient = SoundCloudClient(mockClient, "fake_client_id")
        val scanner = SoundCloudScanner(repository, scClient, linkExtractor)

        val source = SourceEntity(
            id = 1L,
            scId = 701L,
            kind = "likes",
            title = "source_retry",
            url = "https://soundcloud.com/source_retry"
        )
        val sourceId = repository.insertSource(source)
        val insertedSource = source.copy(id = sourceId)

        val count = scanner.scanSource(insertedSource)
        assertEquals("Should have scanned 1 track successfully after retries", 1, count)
        assertNull("Error should be null on successful retry", scanner.scanProgress.value.error)
        assertNotNull("Track should be persisted", repository.getTrackByScId(88888L))
        assertEquals("Interceptor should have been called 3 times total", 3, attempts.get())
    }

    @Test
    fun scanAllActiveSources_when429OnFirstAccount_haltsRunAndDoesNotCallRemainingAccounts() = runBlocking {
        val calledUrls = mutableListOf<String>()
        val mockClient = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val url = chain.request().url.toString()
                calledUrls.add(url)
                if (url.contains("801")) {
                    Response.Builder()
                        .request(chain.request())
                        .protocol(Protocol.HTTP_1_1)
                        .code(429)
                        .message("Too Many Requests")
                        .body("{}".toResponseBody("application/json".toMediaType()))
                        .build()
                } else {
                    Response.Builder()
                        .request(chain.request())
                        .protocol(Protocol.HTTP_1_1)
                        .code(200)
                        .message("OK")
                        .body("""{"collection": [], "next_href": null}""".toResponseBody("application/json".toMediaType()))
                        .build()
                }
            }
            .build()

        val scClient = SoundCloudClient(mockClient, "fake_client_id")
        val scanner = SoundCloudScanner(repository, scClient, linkExtractor)

        repository.setSetting("fix3_rescan_sources_done", "true")
        repository.setSetting("liked_at_backfilled", "true")
        repository.setSetting("acted_at_backfilled", "true")

        val s1 = SourceEntity(id = 1L, scId = 801L, kind = "likes", title = "Account 1", url = "https://soundcloud.com/acc1")
        val s2 = SourceEntity(id = 2L, scId = 802L, kind = "likes", title = "Account 2", url = "https://soundcloud.com/acc2")
        val s3 = SourceEntity(id = 3L, scId = 803L, kind = "likes", title = "Account 3", url = "https://soundcloud.com/acc3")
        repository.insertSource(s1)
        repository.insertSource(s2)
        repository.insertSource(s3)

        val job = scanner.scanAllActiveSources()
        withTimeout(30_000) {
            job.join()
        }

        assertFalse("Scanner should stop scanning", scanner.scanProgress.value.isScanning)
        assertEquals(
            "Friendly 429 message expected",
            "SoundCloud isn't responding. Try again in a moment.",
            scanner.scanProgress.value.error
        )

        // Verify accounts 2 and 3 were never called
        assertTrue("Account 1 was called", calledUrls.any { it.contains("801") })
        assertFalse("Account 2 was not called", calledUrls.any { it.contains("802") })
        assertFalse("Account 3 was not called", calledUrls.any { it.contains("803") })
    }
}
