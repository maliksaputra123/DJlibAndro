package com.djlibandro.crash

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class CrashLoggerTest {

    private lateinit var context: Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        CrashLogger.clearCrashLog(context)
    }

    @After
    fun tearDown() {
        CrashLogger.clearCrashLog(context)
    }

    @Test
    fun writeAndReadCrashLog_success() {
        val testException = RuntimeException("Test crash message")
        CrashLogger.writeCrashLog(context, testException, versionName = "1.2.0", versionCode = 15L)

        val log = CrashLogger.readCrashLog(context)
        assertNotNull(log)
        assertTrue(log!!.contains("App Version: 1.2.0 (15)"))
        assertTrue(log.contains("RuntimeException: Test crash message"))
        assertTrue(log.contains("CrashLoggerTest"))
    }

    @Test
    fun writeCrashLog_recordsGivenVersion() {
        val testException = RuntimeException("Version test")
        CrashLogger.writeCrashLog(context, testException, versionName = "9.9.9", versionCode = 99L)
        val log = CrashLogger.readCrashLog(context)
        assertNotNull(log)
        assertTrue(log!!.contains("App Version: 9.9.9 (99)"))
    }

    @Test
    fun clearCrashLog_deletesFile() {
        val testException = IllegalStateException("Boom")
        CrashLogger.writeCrashLog(context, testException, versionName = "1.2.0", versionCode = 15L)
        assertTrue(CrashLogger.getCrashFile(context).exists())

        val cleared = CrashLogger.clearCrashLog(context)
        assertTrue(cleared)
        assertNull(CrashLogger.readCrashLog(context))
        assertFalse(CrashLogger.getCrashFile(context).exists())

        // Clearing again returns false
        assertFalse(CrashLogger.clearCrashLog(context))
    }

    @Test
    fun writeCapped_truncatesAtMaxBytes() {
        val file = File(context.cacheDir, "test_capped.txt")
        val longContent = "A".repeat(100_000)
        CrashLogger.writeCapped(file, longContent, CrashLogger.MAX_CRASH_LOG_BYTES)

        assertTrue(file.exists())
        assertEquals(CrashLogger.MAX_CRASH_LOG_BYTES.toLong(), file.length())
        file.delete()
    }

    @Test
    fun writeCrashLog_largeStackTrace_cappedAt64KB() {
        val rootCause = StringBuilder()
        for (i in 0 until 5000) {
            rootCause.append("Very long stack frame information line $i with lots of details\n")
        }
        val ex = RuntimeException(rootCause.toString())
        CrashLogger.writeCrashLog(context, ex, versionName = "1.2.0", versionCode = 15L)

        val file = CrashLogger.getCrashFile(context)
        assertTrue(file.exists())
        assertEquals(CrashLogger.MAX_CRASH_LOG_BYTES.toLong(), file.length())
    }
}
