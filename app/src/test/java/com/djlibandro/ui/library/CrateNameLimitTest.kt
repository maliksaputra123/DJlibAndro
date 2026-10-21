package com.djlibandro.ui.library

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.djlibandro.data.db.AppDatabase
import com.djlibandro.data.repo.DjRepository
import com.djlibandro.data.soundcloud.SoundCloudClient
import com.djlibandro.player.FakeAudioPlayer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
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
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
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
class CrateNameLimitTest {

    @get:Rule
    val globalTimeout: Timeout = Timeout.seconds(15)

    private val testDispatcher = UnconfinedTestDispatcher()

    private lateinit var db: AppDatabase
    private lateinit var repository: DjRepository
    private lateinit var soundCloudClient: SoundCloudClient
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
                    .code(404)
                    .message("Not Found")
                    .body("{}".toResponseBody("application/json".toMediaType()))
                    .build()
            }
            .build()
        soundCloudClient = SoundCloudClient(client = mockClient, initialClientId = "test_client_id")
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
        db.close()
        Dispatchers.resetMain()
    }

    @Test
    fun testCapCrateName_boundaries() {
        // 39 chars -> returns same 39 chars
        val str39 = "a".repeat(39)
        assertEquals(39, capCrateName(str39).length)
        assertEquals(str39, capCrateName(str39))

        // 40 chars -> returns same 40 chars
        val str40 = "a".repeat(40)
        assertEquals(40, capCrateName(str40).length)
        assertEquals(str40, capCrateName(str40))

        // 41 chars -> returns 40 chars
        val str41 = "a".repeat(41)
        assertEquals(40, capCrateName(str41).length)
        assertEquals(str40, capCrateName(str41))
    }

    @Test
    fun testCapCrateName_emojiBoundaryDoesNotSplit() {
        // "🔥" is a surrogate pair (2 Chars: high surrogate + low surrogate)
        // 39 ASCII chars + "🔥" -> total 41 chars.
        // At limit 40, taking 40 would split the surrogate pair leaving a trailing high surrogate.
        // capCrateName must drop that trailing high surrogate to avoid broken emoji.
        val inputWithEmojiSplit = "a".repeat(39) + "🔥"
        val capped = capCrateName(inputWithEmojiSplit)
        assertEquals(39, capped.length)
        assertEquals("a".repeat(39), capped)
        assertFalse(capped.last().isHighSurrogate())

        // 38 ASCII chars + "🔥" -> total 40 chars. Complete emoji preserved.
        val inputWithCompleteEmoji = "a".repeat(38) + "🔥"
        val cappedComplete = capCrateName(inputWithCompleteEmoji)
        assertEquals(40, cappedComplete.length)
        assertEquals(inputWithCompleteEmoji, cappedComplete)
    }

    @Test
    fun testCreateCrate_40CharsSucceeds_41CharsFails() = runBlocking {
        val name40 = "a".repeat(40)
        val latch40 = java.util.concurrent.CountDownLatch(1)
        var resultSuccess: Boolean? = null
        var resultError: String? = null
        viewModel.createCrate(name40) { success, error ->
            resultSuccess = success
            resultError = error
            latch40.countDown()
        }

        assertTrue("Callback should be invoked", latch40.await(5, java.util.concurrent.TimeUnit.SECONDS))
        assertTrue(resultSuccess == true)
        assertNull(resultError)
        val crates = repository.getAllCrates().first()
        assertEquals(1, crates.size)
        assertEquals(name40, crates[0].name)

        // 41 chars must fail
        val name41 = "b".repeat(41)
        var failSuccess: Boolean? = null
        var failError: String? = null
        viewModel.createCrate(name41) { success, error ->
            failSuccess = success
            failError = error
        }

        assertFalse(failSuccess == true)
        assertEquals("Crate name must be 40 characters or fewer", failError)
        val cratesAfter = repository.getAllCrates().first()
        assertEquals(1, cratesAfter.size) // No new row in database
    }

    @Test
    fun testCreateCrate_41CharsEndingWithSpaceSucceedsAfterTrim() = runBlocking {
        // 40 chars + 1 space = 41 chars, becomes 40 chars after trim
        val name41WithSpace = "c".repeat(40) + " "
        val latch = java.util.concurrent.CountDownLatch(1)
        var resultSuccess: Boolean? = null
        var resultError: String? = null
        viewModel.createCrate(name41WithSpace) { success, error ->
            resultSuccess = success
            resultError = error
            latch.countDown()
        }

        assertTrue("Callback should be invoked", latch.await(5, java.util.concurrent.TimeUnit.SECONDS))
        assertTrue(resultSuccess == true)
        assertNull(resultError)
        val crates = repository.getAllCrates().first()
        assertTrue(crates.any { it.name == "c".repeat(40) })
    }

    @Test
    fun testRenameCrate_41CharsFails() = runBlocking {
        val initialName = "Initial Crate"
        val crateId = repository.insertCrate(initialName)

        val newName41 = "d".repeat(41)
        var renameSuccess: Boolean? = null
        var renameError: String? = null
        viewModel.renameCrate(crateId, newName41) { success, error ->
            renameSuccess = success
            renameError = error
        }

        assertFalse(renameSuccess == true)
        assertEquals("Crate name must be 40 characters or fewer", renameError)
        val crate = repository.getAllCrates().first().first { it.id == crateId }
        assertEquals(initialName, crate.name) // Name in DB unchanged
    }

    @Test
    fun testExisting55CharCrate_readDirectlyFromRepository() = runBlocking {
        val long55Name = "x".repeat(55)
        val crateId = repository.insertCrate(long55Name)
        assertTrue(crateId > 0)

        val crates = repository.getAllCrates().first()
        val found = crates.firstOrNull { it.id == crateId }
        assertTrue(found != null)
        assertEquals(55, found?.name?.length)
        assertEquals(long55Name, found?.name)
    }
}
