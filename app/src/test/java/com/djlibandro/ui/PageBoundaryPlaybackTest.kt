package com.djlibandro.ui

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.djlibandro.data.db.AppDatabase
import com.djlibandro.data.db.entity.TrackEntity
import com.djlibandro.data.repo.DjRepository
import com.djlibandro.data.soundcloud.SoundCloudClient
import com.djlibandro.player.FakeAudioPlayer
import com.djlibandro.ui.library.LibraryViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.Timeout
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class PageBoundaryPlaybackTest {

    @get:Rule
    val globalTimeout: Timeout = Timeout.seconds(15)

    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var db: AppDatabase
    private lateinit var repository: DjRepository
    private lateinit var player: FakeAudioPlayer
    private lateinit var viewModel: LibraryViewModel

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
                    .code(200)
                    .message("OK")
                    .body("{\"id\":10001,\"media\":{\"transcodings\":[]}}".toResponseBody("application/json".toMediaType()))
                    .build()
            }
            .build()
        val soundCloudClient = SoundCloudClient(client = mockClient, initialClientId = "test_client_id")
        player = FakeAudioPlayer()
        viewModel = LibraryViewModel(
            repository = repository,
            player = player,
            soundCloudClient = soundCloudClient,
            ioDispatcher = testDispatcher,
            mainDispatcher = testDispatcher,
            searchDebounceMillis = 0L
        )
    }

    @After
    fun tearDown() {
        player.release()
        db.close()
        Dispatchers.resetMain()
    }

    @Test(timeout = 15000)
    fun testPlayNextAndPreviousAcrossPageBoundaries() = runBlocking {
        // Page size in DjRepository is 40. We insert 85 tracks to cross boundaries at track 40 and 80.
        val baseTime = 1000000L
        val trackIds = mutableListOf<Long>()
        for (i in 0 until 85) {
            val id = repository.insertTrack(
                TrackEntity(
                    scTrackId = 10000L + i,
                    title = "Track %03d".format(i),
                    artist = "Artist",
                    permalinkUrl = "https://soundcloud.com/track$i",
                    durationMs = 180000L,
                    state = "library",
                    addedAt = baseTime + (85 - i),
                    stateChangedAt = baseTime + (85 - i) // So track 0 is newest, track 84 is oldest
                )
            )
            trackIds.add(id)
        }

        delay(100)

        val ordered = viewModel.orderedIds.first { it.size == 85 }
        assertEquals(85, ordered.size)
        assertEquals(trackIds[0], ordered[0])
        assertEquals(trackIds[39], ordered[39])
        assertEquals(trackIds[40], ordered[40])
        assertEquals(trackIds[79], ordered[79])
        assertEquals(trackIds[80], ordered[80])

        // 1. Play track at index 39 (last item of page 1)
        val track39 = repository.getTrackById(ordered[39])!!
        viewModel.playPreview(track39)
        withTimeout(5000) { player.playerState.first { it.currentTrack?.id == track39.id } }
        assertEquals(track39.id, player.playerState.value.currentTrack?.id)

        // 2. PlayNext should cross boundary into page 2 (index 40)
        viewModel.playNext()
        withTimeout(5000) { player.playerState.first { it.currentTrack?.id == ordered[40] } }
        val track40 = repository.getTrackById(ordered[40])!!
        assertEquals(track40.id, player.playerState.value.currentTrack?.id)

        // 3. PlayNext again to index 41
        viewModel.playNext()
        withTimeout(5000) { player.playerState.first { it.currentTrack?.id == ordered[41] } }
        val track41 = repository.getTrackById(ordered[41])!!
        assertEquals(track41.id, player.playerState.value.currentTrack?.id)

        // 4. Play track at index 79 (last item of page 2)
        val track79 = repository.getTrackById(ordered[79])!!
        viewModel.playPreview(track79)
        withTimeout(5000) { player.playerState.first { it.currentTrack?.id == track79.id } }
        assertEquals(track79.id, player.playerState.value.currentTrack?.id)

        // 5. PlayNext should cross boundary into page 3 (index 80)
        viewModel.playNext()
        withTimeout(5000) { player.playerState.first { it.currentTrack?.id == ordered[80] } }
        val track80 = repository.getTrackById(ordered[80])!!
        assertEquals(track80.id, player.playerState.value.currentTrack?.id)

        // 6. PlayPrevious from index 80 should cross back to index 79
        viewModel.playPrevious()
        withTimeout(5000) { player.playerState.first { it.currentTrack?.id == track79.id } }
        assertEquals(track79.id, player.playerState.value.currentTrack?.id)

        // 7. Play track at index 40 and PlayPrevious back across boundary to index 39
        viewModel.playPreview(track40)
        withTimeout(5000) { player.playerState.first { it.currentTrack?.id == track40.id } }
        assertEquals(track40.id, player.playerState.value.currentTrack?.id)
        viewModel.playPrevious()
        withTimeout(5000) { player.playerState.first { it.currentTrack?.id == track39.id } }
        assertEquals(track39.id, player.playerState.value.currentTrack?.id)
    }
}
