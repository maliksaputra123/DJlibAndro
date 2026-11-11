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

    fun getCrashDir(context: Context): File {
        val dir = File(context.filesDir, "crash")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun getCrashFile(context: Context): File {
        return File(getCrashDir(context), "last_crash.txt")
    }

    fun pruneOldLogs(
        context: Context,
        retentionDays: Int = 7,
        nowMillis: Long = System.currentTimeMillis()
    ) {
        try {
            val cutoff = nowMillis - (retentionDays * 24L * 60L * 60L * 1000L)
            val dir = getCrashDir(context)
            dir.listFiles()?.forEach { file ->
                if (file.lastModified() < cutoff) {
                    file.delete()
                }
            }
        } catch (_: Exception) {}
    }

    fun logDiagnostic(
        context: Context,
        tag: String,
        message: String,
        nowMillis: Long = System.currentTimeMillis()
    ) {
        try {
            pruneOldLogs(context, nowMillis = nowMillis)
            val dir = getCrashDir(context)
            val file = File(dir, "diagnostics.log")
            val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date(nowMillis))
            val line = "[$timestamp][$tag] $message\n"
            file.appendText(line, Charsets.UTF_8)
            if (file.length() > MAX_CRASH_LOG_BYTES) {
                val text = file.readText(Charsets.UTF_8)
                val trimmed = text.takeLast((MAX_CRASH_LOG_BYTES * 0.75).toInt())
                file.writeText(trimmed, Charsets.UTF_8)
            }
        } catch (_: Exception) {}
    }

    fun writeCrashLog(
        context: Context,
        throwable: Throwable,
        versionName: String,
        versionCode: Long,
        nowMillis: Long = System.currentTimeMillis()
    ) {
        try {
            pruneOldLogs(context, nowMillis = nowMillis)
            val file = getCrashFile(context)
            val sw = StringWriter()
            val pw = PrintWriter(sw)
            throwable.printStackTrace(pw)
            val stackTrace = sw.toString()

            val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date(nowMillis))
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

    fun getAllDiagnostics(
        context: Context,
        nowMillis: Long = System.currentTimeMillis()
    ): String {
        return try {
            pruneOldLogs(context, nowMillis = nowMillis)
            val sb = StringBuilder()
            val crash = readCrashLog(context)
            if (!crash.isNullOrBlank()) {
                sb.append("=== LAST CRASH REPORT ===\n").append(crash).append("\n\n")
            }
            val diagFile = File(getCrashDir(context), "diagnostics.log")
            if (diagFile.exists() && diagFile.length() > 0) {
                sb.append("=== DIAGNOSTIC LOGS ===\n").append(diagFile.readText(Charsets.UTF_8))
            }
            if (sb.isEmpty()) {
                "No diagnostic or crash logs recorded."
            } else {
                sb.toString()
            }
        } catch (e: Exception) {
            "Error reading diagnostics: ${e.message}"
        }
    }

    fun purgeAllLogs(context: Context): Boolean {
        return try {
            getCrashDir(context).listFiles()?.forEach { it.delete() }
            true
        } catch (_: Exception) {
            false
        }
    }

    fun clearCrashLog(context: Context): Boolean {
        return try {
            val file = getCrashFile(context)
            if (file.exists()) {
                file.delete()
            } else {
                false
            }
        } catch (_: Exception) {
            false
        }
    }
}
