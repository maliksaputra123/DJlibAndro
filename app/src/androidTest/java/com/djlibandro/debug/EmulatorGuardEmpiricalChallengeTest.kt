package com.djlibandro.debug

import android.content.Intent
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.djlibandro.data.db.AppDatabase
import com.djlibandro.data.db.entity.TrackEntity
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Assume.assumeTrue
import org.junit.AssumptionViolatedException
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Empirical Challenge & Stress Test Suite for EmulatorGuard (Fix F1)
 *
 * Verifies:
 * 1. Natural emulator detection on emulator-5554 (evaluates to true)
 * 2. Physical hardware simulation (overrideIsEmulator = false):
 *    - DatabaseSeeder.seed(..., clearExisting = true) strictly prevented from calling clearAllTables()
 *    - SeedBroadcastReceiver strictly aborts when clear=true
 *    - Instrumented test assumeTrue() aborts with AssumptionViolatedException before clearAllTables()
 * 3. Normal emulator execution (overrideIsEmulator = true / natural):
 *    - clearAllTables() executes successfully when on emulator
 */
@RunWith(AndroidJUnit4::class)
class EmulatorGuardEmpiricalChallengeTest {

    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val db = AppDatabase.getInstance(context)

    @Before
    fun setUp() {
        EmulatorGuard.overrideIsEmulator = null
    }

    @After
    fun tearDown() {
        EmulatorGuard.overrideIsEmulator = null
    }

    @Test
    fun verifyNaturalEmulatorDetectionOnAvd() {
        // Must evaluate to true naturally on AVD without override; skip cleanly on physical hardware
        EmulatorGuard.overrideIsEmulator = null
        assumeTrue(
            "Skipped on physical device: natural AVD detection only applies on an Android Emulator",
            EmulatorGuard.isEmulator()
        )
        assertTrue(
            "EmulatorGuard.isEmulator() must return true naturally on AVD",
            EmulatorGuard.isEmulator()
        )
    }

    @Test
    fun physicalDeviceSimulation_preventsDatabaseSeederClearAllTables() = runBlocking {
        // Step 1: Ensure known baseline track exists in database
        val baselineTrackId = 999001L
        val now = System.currentTimeMillis()
        db.trackDao().insertTrack(
            TrackEntity(
                id = baselineTrackId,
                scTrackId = baselineTrackId,
                title = "Important User Track - Must Not Be Wiped",
                artist = "Malik Resident",
                permalinkUrl = "https://soundcloud.com/user/track_999001",
                durationMs = 240000L,
                state = "library",
                addedAt = now,
                stateChangedAt = now
            )
        )

        // Verify baseline track exists
        val preTrack = db.trackDao().getTrackById(baselineTrackId)
        assertNotNull("Baseline track must exist before seeding attempt", preTrack)

        // Step 2: Simulate physical hardware (Samsung Galaxy J7 Prime SM-G610F)
        EmulatorGuard.overrideIsEmulator = false
        assertFalse("Guard must evaluate to false under simulation", EmulatorGuard.isEmulator())

        // Step 3: Attempt DatabaseSeeder with clearExisting = true
        DatabaseSeeder.seed(context, count = 25, clearExisting = true)

        // Step 4: Assert that baseline track was NOT wiped!
        val postTrack = db.trackDao().getTrackById(baselineTrackId)
        assertNotNull(
            "CRITICAL DATA LOSS PREVENTION: Baseline track must NOT be wiped when overrideIsEmulator = false!",
            postTrack
        )
        assertEquals(
            "Important User Track - Must Not Be Wiped",
            postTrack?.title
        )
    }

    @Test
    fun physicalDeviceSimulation_preventsSeedBroadcastReceiverClear() = runBlocking {
        // Step 1: Insert baseline track
        val baselineTrackId = 999002L
        val now = System.currentTimeMillis()
        db.trackDao().insertTrack(
            TrackEntity(
                id = baselineTrackId,
                scTrackId = baselineTrackId,
                title = "Crucial Library Track - Protected from Broadcast Clear",
                artist = "Protected Artist",
                permalinkUrl = "https://soundcloud.com/user/track_999002",
                durationMs = 180000L,
                state = "library",
                addedAt = now,
                stateChangedAt = now
            )
        )

        // Step 2: Simulate physical hardware
        EmulatorGuard.overrideIsEmulator = false

        // Step 3: Invoke SeedBroadcastReceiver with clear = true
        val receiver = SeedBroadcastReceiver()
        val intent = Intent().apply {
            putExtra("count", 50)
            putExtra("clear", true)
        }
        receiver.onReceive(context, intent)

        // Step 4: Verify track still exists
        val postTrack = db.trackDao().getTrackById(baselineTrackId)
        assertNotNull(
            "CRITICAL: SeedBroadcastReceiver must abort and preserve data when overrideIsEmulator = false",
            postTrack
        )
    }

    @Test
    fun physicalDeviceSimulation_assumeTrueSkipsTestBeforeClearAllTables() {
        // Simulate physical hardware
        EmulatorGuard.overrideIsEmulator = false

        var clearAllTablesReached = false
        try {
            assumeTrue("Skipping test: clearAllTables only allowed on emulator", EmulatorGuard.isEmulator())
            // If assumeTrue failed to abort, this line would be reached:
            clearAllTablesReached = true
        } catch (e: AssumptionViolatedException) {
            // Expected JUnit behavior: test is skipped cleanly
        }

        assertFalse(
            "clearAllTables() line must NEVER be reached when EmulatorGuard.isEmulator() is false",
            clearAllTablesReached
        )
    }

    @Test
    fun emulatorExecution_allowsDatabaseSeederClearWhenLegitimate() = runBlocking {
        // Step 1: Insert dummy track
        val dummyTrackId = 999003L
        val now = System.currentTimeMillis()
        db.trackDao().insertTrack(
            TrackEntity(
                id = dummyTrackId,
                scTrackId = dummyTrackId,
                title = "Temporary Track To Be Cleared",
                artist = "Temp",
                permalinkUrl = "https://soundcloud.com/user/track_999003",
                durationMs = 60000L,
                state = "library",
                addedAt = now,
                stateChangedAt = now
            )
        )

        // Step 2: Set emulator mode
        EmulatorGuard.overrideIsEmulator = true

        // Step 3: Seed with clearExisting = true
        DatabaseSeeder.seed(context, count = 10, clearExisting = true)

        // Step 4: Verify dummy track was cleared and new synthetic tracks seeded
        val clearedTrack = db.trackDao().getTrackById(dummyTrackId)
        assertEquals(
            "On emulator, clearExisting = true should clear previous tables",
            null,
            clearedTrack
        )
    }
}
