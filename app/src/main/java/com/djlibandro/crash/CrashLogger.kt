package com.djlibandro.crash

import android.content.Context
import java.io.File
import java.io.PrintWriter
import java.io.StringWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object CrashLogger {
    const val MAX_CRASH_LOG_BYTES = 64 * 1024

    fun getCrashFile(context: Context): File {
        val dir = File(context.filesDir, "crash")
        if (!dir.exists()) dir.mkdirs()
        return File(dir, "last_crash.txt")
    }

    fun writeCrashLog(context: Context, throwable: Throwable, versionName: String = "1.1.2", versionCode: Long = 14L) {
        try {
            val file = getCrashFile(context)
            val sw = StringWriter()
            val pw = PrintWriter(sw)
            throwable.printStackTrace(pw)
            val stackTrace = sw.toString()

            val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())
            val content = buildString {
                appendLine("Timestamp: $timestamp")
                appendLine("App Version: $versionName ($versionCode)")
                appendLine("Exception: ${throwable::class.java.name}: ${throwable.message}")
                appendLine("Stack Trace:")
                append(stackTrace)
            }

            writeCapped(file, content, MAX_CRASH_LOG_BYTES)
        } catch (_: Throwable) {
            // Uncaught exception handler must never throw
        }
    }

    fun writeCapped(file: File, content: String, maxBytes: Int) {
        file.parentFile?.mkdirs()
        val bytes = content.toByteArray(Charsets.UTF_8)
        val finalBytes = if (bytes.size > maxBytes) {
            bytes.copyOf(maxBytes)
        } else {
            bytes
        }
        file.writeBytes(finalBytes)
    }

    fun readCrashLog(context: Context): String? {
        return try {
            val file = getCrashFile(context)
            if (file.exists() && file.length() > 0) {
                file.readText(Charsets.UTF_8)
            } else null
        } catch (_: Exception) {
            null
        }
    }

    fun clearCrashLog(context: Context): Boolean {
        return try {
            val file = getCrashFile(context)
            if (file.exists()) {
                file.delete()
            } else false
        } catch (_: Exception) {
            false
        }
    }
}
