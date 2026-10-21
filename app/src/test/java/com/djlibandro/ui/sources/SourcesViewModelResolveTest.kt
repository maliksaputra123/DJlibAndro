package com.djlibandro.ui.sources

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.djlibandro.data.db.AppDatabase
import com.djlibandro.data.links.LinkExtractor
import com.djlibandro.data.repo.DjRepository
import com.djlibandro.data.soundcloud.SoundCloudClient
import com.djlibandro.data.soundcloud.SoundCloudScanner
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withTimeout
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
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
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class SourcesViewModelResolveTest {

    @get:Rule
    val globalTimeout: Timeout = Timeout.seconds(15)

    private val testDispatcher = UnconfinedTestDispatcher()

    private lateinit var db: AppDatabase
    private lateinit var repository: DjRepository
    private lateinit var soundCloudClient: SoundCloudClient
    private lateinit var scanner: SoundCloudScanner
    private lateinit var viewModel: SourcesViewModel

    private var firstStartedLatch = CountDownLatch(1)
    private var firstGateLatch = CountDownLatch(1)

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
                val requestUrl = chain.request().url.toString()
                if (requestUrl.contains("first")) {
                    firstStartedLatch.countDown()
                    firstGateLatch.await(5, TimeUnit.SECONDS)
                    Response.Builder()
                        .request(chain.request())
                        .protocol(Protocol.HTTP_1_1)
                        .code(200)
                        .message("OK")
                        .body(
                            """{"kind":"user","id":101,"username":"first_user","permalink_url":"https://soundcloud.com/first"}"""
                                .toResponseBody("application/json".toMediaType())
                        )
                        .build()
                } else if (requestUrl.contains("second")) {
                    Response.Builder()
                        .request(chain.request())
                        .protocol(Protocol.HTTP_1_1)
                        .code(200)
                        .message("OK")
                        .body(
                            """{"kind":"user","id":102,"username":"second_user","permalink_url":"https://soundcloud.com/second"}"""
                                .toResponseBody("application/json".toMediaType())
                        )
                        .build()
                } else {
                    Response.Builder()
                        .request(chain.request())
                        .protocol(Protocol.HTTP_1_1)
                        .code(404)
                        .message("Not Found")
                        .body("{}".toResponseBody("application/json".toMediaType()))
                        .build()
                }
            }
            .build()

        soundCloudClient = SoundCloudClient(client = mockClient, initialClientId = "test_client_id")
        scanner = SoundCloudScanner(repository, soundCloudClient, LinkExtractor())
        viewModel = SourcesViewModel(repository, soundCloudClient, scanner)
    }

    @After
    fun tearDown() {
        firstGateLatch.countDown()
        db.close()
        Dispatchers.resetMain()
    }

    @Test
    fun testDualResolveUrl_firstCancelled_secondWins() = runBlocking {
        // Start first resolve
        viewModel.resolveUrl("https://soundcloud.com/first")

        // Wait until first resolve reaches network call
        assertTrue("First resolve must start", firstStartedLatch.await(5, TimeUnit.SECONDS))
        assertTrue(viewModel.isResolving.value)

        // Immediately trigger second resolve while first is in-flight
        viewModel.resolveUrl("https://soundcloud.com/second")

        // Unblock first resolve interceptor
        firstGateLatch.countDown()

        // Wait for resolve to complete
        withTimeout(5000) {
            viewModel.isResolving.first { !it }
        }

        // Only second resolve result should be present
        assertFalse(viewModel.isResolving.value)
        assertNull(viewModel.resolveError.value)
        assertNotNull(viewModel.resolvedData.value)
        assertEquals("second_user", viewModel.resolvedData.value?.username)
        assertEquals(102L, viewModel.resolvedData.value?.id)
    }

    @Test
    fun testClearDialogState_whileResolving_cancelsAndClears() = runBlocking {
        // Start first resolve
        viewModel.resolveUrl("https://soundcloud.com/first")

        // Wait until first resolve reaches network call
        assertTrue("First resolve must start", firstStartedLatch.await(5, TimeUnit.SECONDS))
        assertTrue(viewModel.isResolving.value)

        // Clear dialog state while resolving
        viewModel.clearDialogState()

        // isResolving must immediately be false and resolvedData empty
        assertFalse(viewModel.isResolving.value)
        assertNull(viewModel.resolvedData.value)
        assertNull(viewModel.resolveError.value)

        // Unblock first resolve interceptor
        firstGateLatch.countDown()
        delay(100)

        // Even after network call finishes, state must remain cleared and not resolved
        assertFalse(viewModel.isResolving.value)
        assertNull(viewModel.resolvedData.value)
        assertNull(viewModel.resolveError.value)
    }
}
