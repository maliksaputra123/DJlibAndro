package com.djlibandro.ui.queue

import android.content.Context
import androidx.paging.testing.asSnapshot
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.djlibandro.data.db.AppDatabase
import com.djlibandro.data.db.entity.LinkEntity
import com.djlibandro.data.db.entity.TrackEntity
import com.djlibandro.data.links.LinkValidator
import com.djlibandro.data.repo.DjRepository
import com.djlibandro.data.soundcloud.SoundCloudClient
import com.djlibandro.player.AudioPreviewPlayer
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import com.djlibandro.mytag.TrackTags
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.Timeout
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class QueueViewModelTest {

    @get:Rule
    val globalTimeout: Timeout = Timeout.seconds(15)

    private val testDispatcher = UnconfinedTestDispatcher()

    private lateinit var db: AppDatabase
    private lateinit var repository: DjRepository
    private lateinit var soundCloudClient: SoundCloudClient
    private lateinit var linkValidator: LinkValidator
    private lateinit var player: com.djlibandro.player.FakeAudioPlayer
    private lateinit var viewModel: QueueViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = DjRepository(db)
        val mockClient = OkHttpClient.Builder()
            .addInterceptor { chain ->
                Response.Builder()
                    .request(chain.request())
                    .protocol(Protocol.HTTP_1_1)
                    .code(404)
                    .message("Not Found")
                    .body("{}".toResponseBody("application/json".toMediaType()))
                    .build()
            }
            .build()
        soundCloudClient = SoundCloudClient(client = mockClient, initialClientId = "test_client_id")
        linkValidator = LinkValidator()
        player = com.djlibandro.player.FakeAudioPlayer()
        viewModel = QueueViewModel(
            repository = repository,
            player = player,
            soundCloudClient = soundCloudClient,
            linkValidator = linkValidator,
            ioDispatcher = testDispatcher
        )
    }

    @After
    fun tearDown() {
        player.release()
        db.close()
        Dispatchers.resetMain()
    }

    @Test
    fun testQueueTracksLoadingAndStateIsolation() = runBlocking {
        val now = System.currentTimeMillis()
        val queueTrackId = repository.insertTrack(
            TrackEntity(
                scTrackId = 101L,
                title = "Queue Track 1",
                artist = "Artist A",
                permalinkUrl = "https://soundcloud.com/track1",
                durationMs = 210000L,
                state = "queue",
                addedAt = now,
                stateChangedAt = now
            )
        )
        repository.insertTrack(
            TrackEntity(
                scTrackId = 102L,
                title = "Inbox Track 2",
                artist = "Artist B",
                permalinkUrl = "https://soundcloud.com/track2",
                durationMs = 210000L,
                state = "inbox",
                addedAt = now,
                stateChangedAt = now
            )
        )
        repository.insertTrack(
            TrackEntity(
                scTrackId = 103L,
                title = "Library Track 3",
                artist = "Artist C",
                permalinkUrl = "https://soundcloud.com/track3",
                durationMs = 210000L,
                state = "library",
                addedAt = now,
                stateChangedAt = now
            )
        )

        repository.insertLink(
            LinkEntity(
                trackId = queueTrackId,
                url = "https://hypeddit.com/track/101",
                kind = "download_button",
                category = "download",
                host = "hypeddit.com",
                status = "alive"
            )
        )

        val snapshot = viewModel.pagedTracks.asSnapshot()
        val queueTracks = snapshot.filter { it.links.isNotEmpty() }
        assertEquals(1, queueTracks.size)
        assertEquals("Queue Track 1", queueTracks[0].track.title)
        assertEquals(1, queueTracks[0].links.size)
        assertEquals("alive", queueTracks[0].links[0].status)
    }

    @Test
    fun testMarkDoneMovesToLibraryAndSetsPendingAnalysis() = runBlocking {
        val now = System.currentTimeMillis()
        val trackId = repository.insertTrack(
            TrackEntity(
                scTrackId = 201L,
                title = "Done Track",
                artist = "Artist",
                permalinkUrl = "https://soundcloud.com/track",
                durationMs = 240000L,
                state = "queue",
                addedAt = now,
                stateChangedAt = now
            )
        )

        viewModel.markDone(trackId)

        // Wait briefly for IO thread
        kotlinx.coroutines.delay(100)

        val track = repository.getTrackById(trackId)
        assertEquals("library", track?.state)
        assertEquals("pending", track?.analysisStatus)
    }

    @Test
    fun testMarkNotDoneMovesToInbox() = runBlocking {
        val now = System.currentTimeMillis()
        val trackId = repository.insertTrack(
            TrackEntity(
                scTrackId = 301L,
                title = "Not Done Track",
                artist = "Artist",
                permalinkUrl = "https://soundcloud.com/track",
                durationMs = 240000L,
                state = "queue",
                addedAt = now,
                stateChangedAt = now
            )
        )

        viewModel.markNotDone(trackId)
        kotlinx.coroutines.delay(100)

        val track = repository.getTrackById(trackId)
        assertEquals("inbox", track?.state)
    }

    @Test
    fun testUndoMoveRestoresTrackToQueue() = runBlocking {
        val now = System.currentTimeMillis()
        val trackId = repository.insertTrack(
            TrackEntity(
                scTrackId = 401L,
                title = "Undo Track",
                artist = "Artist",
                permalinkUrl = "https://soundcloud.com/track",
                durationMs = 240000L,
                state = "queue",
                addedAt = now,
                stateChangedAt = now
            )
        )

        viewModel.markDone(trackId)
        kotlinx.coroutines.delay(100)
        assertEquals("library", repository.getTrackById(trackId)?.state)

        viewModel.undoMove(trackId)
        kotlinx.coroutines.delay(100)
        assertEquals("queue", repository.getTrackById(trackId)?.state)
    }

    @Test
    fun testPlayNextFallbackWhenNoCurrentOrNotMatching() = runBlocking {
        val now = System.currentTimeMillis()
        val trackId = repository.insertTrack(
            TrackEntity(
                scTrackId = 501L,
                title = "Next Target",
                artist = "Artist",
                permalinkUrl = "https://soundcloud.com/next",
                durationMs = 240000L,
                state = "queue",
                addedAt = now,
                stateChangedAt = now
            )
        )

        kotlinx.coroutines.delay(100)
        assertEquals(1, viewModel.orderedIds.value.size)

        // When no track is playing, playNext starts first track in queue
        viewModel.playNext()
        withTimeout(5000) {
            player.playerState.first { it.currentTrack?.id == trackId }
        }
        assertEquals(trackId, player.playerState.value.currentTrack?.id)
    }

    @Test
    fun testPlayPreviousInQueue() = runBlocking {
        val now = System.currentTimeMillis()
        val t1 = repository.insertTrack(
            TrackEntity(
                scTrackId = 601L,
                title = "Queue Track 1",
                artist = "Artist",
                permalinkUrl = "https://soundcloud.com/q1",
                durationMs = 180000L,
                state = "queue",
                addedAt = now,
                stateChangedAt = now + 10
            )
        )
        val t2 = repository.insertTrack(
            TrackEntity(
                scTrackId = 602L,
                title = "Queue Track 2",
                artist = "Artist",
                permalinkUrl = "https://soundcloud.com/q2",
                durationMs = 190000L,
                state = "queue",
                addedAt = now,
                stateChangedAt = now
            )
        )

        kotlinx.coroutines.delay(100)
        assertEquals(2, viewModel.orderedIds.value.size)

        val track1 = repository.getTrackById(t1)!!
        val track2 = repository.getTrackById(t2)!!

        // Playing track2, then calling playPrevious should jump to track1
        player.playPreview(track2, "https://stream.example.com/2")
        assertEquals(track2.id, player.playerState.value.currentTrack?.id)

        viewModel.playPrevious()
        withTimeout(5000) {
            player.playerState.first { it.currentTrack?.id == track1.id }
        }
        assertEquals(track1.id, player.playerState.value.currentTrack?.id)
    }

    @Test
    fun testPlayPreviousFallbackWhenNotMatching() = runBlocking {
        val now = System.currentTimeMillis()
        val t1 = repository.insertTrack(
            TrackEntity(
                scTrackId = 699L,
                title = "Queue Target",
                artist = "Artist",
                permalinkUrl = "https://soundcloud.com/qtarget",
                durationMs = 180000L,
                state = "queue",
                addedAt = now,
                stateChangedAt = now
            )
        )
        val foreignTrack = TrackEntity(
            id = 8888L,
            scTrackId = 8888L,
            title = "Foreign Track",
            artist = "Artist",
            permalinkUrl = "https://soundcloud.com/foreign",
            durationMs = 180000L,
            state = "inbox",
            addedAt = now,
            stateChangedAt = now
        )

        kotlinx.coroutines.delay(100)
        assertTrue(viewModel.orderedIds.value.isNotEmpty())

        player.playPreview(foreignTrack, "https://example.com/foreign")
        viewModel.playPrevious()
        withTimeout(5000) {
            player.playerState.first { it.currentTrack?.id == t1 }
        }
        assertEquals(t1, player.playerState.value.currentTrack?.id)
    }

    @Test
    fun testSaveTags() = runBlocking {
        val now = System.currentTimeMillis()
        val trackId = repository.insertTrack(
            TrackEntity(
                scTrackId = 55512L,
                title = "Queue Track For Tagging",
                artist = "Artist",
                permalinkUrl = "https://soundcloud.com/qtrack",
                durationMs = 180000L,
                state = "queue",
                addedAt = now,
                stateChangedAt = now
            )
        )
        val tags = TrackTags(genre = "UK Garage", energy = "High", vocal = "Rap", status = "Untested")
        viewModel.saveTags(trackId, tags)
        val updated = repository.getTrackById(trackId)
        assertNotNull(updated)
        assertEquals("UK Garage", updated?.tagGenre)
        assertEquals("High", updated?.tagEnergy)
        assertEquals("Rap", updated?.tagVocal)
        assertEquals("Untested", updated?.tagStatus)
    }

    @Test
    fun testAddTrackToDownloadCrate_successAndDuplicate() = runBlocking {
        val now = System.currentTimeMillis()
        val trackId = repository.insertTrack(
            TrackEntity(
                scTrackId = 66601L,
                title = "Queue Track 1",
                artist = "Artist",
                permalinkUrl = "https://soundcloud.com/q1",
                durationMs = 180000L,
                state = "queue",
                addedAt = now,
                stateChangedAt = now
            )
        )
        val crateId = repository.insertDownloadCrate("Test Crate")

        val firstAdd = viewModel.addTrackToDownloadCrate(crateId, trackId)
        assertTrue(firstAdd)

        val secondAdd = viewModel.addTrackToDownloadCrate(crateId, trackId)
        org.junit.Assert.assertFalse(secondAdd)
    }

    @Test
    fun testCreateDownloadCrateAndAddTrack() = runBlocking {
        val now = System.currentTimeMillis()
        val trackId = repository.insertTrack(
            TrackEntity(
                scTrackId = 66602L,
                title = "Queue Track 2",
                artist = "Artist",
                permalinkUrl = "https://soundcloud.com/q2",
                durationMs = 180000L,
                state = "queue",
                addedAt = now,
                stateChangedAt = now
            )
        )
        val newCrateId = viewModel.createDownloadCrateAndAddTrack("New Crate 2", trackId)
        assertTrue(newCrateId > 0)

        val crateTracks = repository.getDownloadCrateTracksWithLinks(newCrateId).first()
        assertEquals(1, crateTracks.size)
        assertEquals(trackId, crateTracks[0].track.id)
    }
}
