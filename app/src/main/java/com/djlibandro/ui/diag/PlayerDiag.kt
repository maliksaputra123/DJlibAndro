package com.djlibandro.ui.diag

import android.app.Activity
import android.app.Application
import android.content.Context
import android.os.Bundle
import android.os.SystemClock
import android.view.Choreographer
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.djlibandro.BuildConfig
import kotlinx.coroutines.delay
import java.io.BufferedWriter
import java.io.File
import java.util.ArrayDeque
import java.util.concurrent.Executors

object PlayerDiag {
    const val MAX_RING_BUFFER = 40

    @PublishedApi
    internal var isEnabledForTest: Boolean? = null

    @Suppress("NOTHING_TO_INLINE")
    inline val isEnabled: Boolean
        get() = isEnabledForTest ?: BuildConfig.PLAYER_DIAG

    var noGradientLoop by mutableStateOf(false)
    var noMarquee by mutableStateOf(false)
    var noClip by mutableStateOf(false)

    @PublishedApi
    internal val ringBuffer = ArrayDeque<String>(MAX_RING_BUFFER)
    @PublishedApi
    internal val bufferLock = Any()

    @PublishedApi
    internal var timeProvider: () -> Long = {
        try {
            SystemClock.elapsedRealtime()
        } catch (_: Throwable) {
            System.currentTimeMillis()
        }
    }

    private val executor = Executors.newSingleThreadExecutor()
    private var writer: BufferedWriter? = null
    private var linesSinceFlush = 0
    private var isInitialized = false
    private var jankStarted = false
    private val pendingLines = ArrayList<String>()

    fun init(context: Context) {
        if (!isEnabled || isInitialized) return
        isInitialized = true
        executor.execute {
            try {
                writer?.flush()
                writer?.close()
                val dir = context.getExternalFilesDir(null) ?: context.filesDir
                val file = File(dir, "player-diag.txt")
                if (file.exists()) file.delete()
                file.createNewFile()
                val bw = file.bufferedWriter()
                writer = bw
                linesSinceFlush = 0
                for (pending in pendingLines) {
                    bw.write(pending)
                    bw.newLine()
                }
                pendingLines.clear()
                bw.flush()
            } catch (_: Throwable) {}
        }

        val app = (context.applicationContext as? Application) ?: (context as? Application)
        app?.registerActivityLifecycleCallbacks(object : Application.ActivityLifecycleCallbacks {
            override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {}
            override fun onActivityStarted(activity: Activity) {}
            override fun onActivityResumed(activity: Activity) {}
            override fun onActivityPaused(activity: Activity) {}
            override fun onActivityStopped(activity: Activity) {
                flush()
            }
            override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {}
            override fun onActivityDestroyed(activity: Activity) {
                flush()
            }
        })

        startJankMonitoring()
    }

    fun startJankMonitoring() {
        if (!isEnabled || jankStarted) return
        jankStarted = true
        try {
            var lastFrameNanos = 0L
            val callback = object : Choreographer.FrameCallback {
                override fun doFrame(frameTimeNanos: Long) {
                    if (lastFrameNanos != 0L) {
                        val diffMs = (frameTimeNanos - lastFrameNanos) / 1_000_000L
                        if (diffMs > 40) {
                            log("JANK", "ms=$diffMs")
                        }
                    }
                    lastFrameNanos = frameTimeNanos
                    Choreographer.getInstance().postFrameCallback(this)
                }
            }
            Choreographer.getInstance().postFrameCallback(callback)
        } catch (_: Throwable) {}
    }

    fun formatLine(timestamp: Long, tag: String, msg: String = ""): String {
        val prefix = "%08d %-5s".format(timestamp % 100_000_000, tag)
        return if (msg.isEmpty()) prefix else "$prefix $msg"
    }

    @Suppress("NOTHING_TO_INLINE")
    inline fun log(tag: String, msg: String = "") {
        if (!isEnabled) return
        val t = timeProvider()
        val line = formatLine(t, tag, msg)
        appendLog(line)
    }

    @PublishedApi
    internal fun appendLog(line: String) {
        synchronized(bufferLock) {
            if (ringBuffer.size >= MAX_RING_BUFFER) {
                ringBuffer.removeFirst()
            }
            ringBuffer.addLast(line)
        }
        executor.execute {
            try {
                val w = writer
                if (w != null) {
                    w.write(line)
                    w.newLine()
                    linesSinceFlush++
                    if (linesSinceFlush >= 20) {
                        w.flush()
                        linesSinceFlush = 0
                    }
                } else {
                    pendingLines.add(line)
                }
            } catch (_: Throwable) {}
        }
    }

    fun getLastLines(count: Int = 8): List<String> = synchronized(bufferLock) {
        ringBuffer.toList().takeLast(count)
    }

    fun getRingBufferSize(): Int = synchronized(bufferLock) {
        ringBuffer.size
    }

    fun clearForTest() = synchronized(bufferLock) {
        ringBuffer.clear()
        linesSinceFlush = 0
    }

    fun flush() {
        executor.execute {
            try {
                writer?.flush()
                linesSinceFlush = 0
            } catch (_: Throwable) {}
        }
    }
}

@Composable
fun PlayerDiagHud(
    getProgress: () -> Float,
    getDragY: () -> Float,
    getIsOpen: () -> Boolean,
    getIsSettled: () -> Boolean,
    modifier: Modifier = Modifier
) {
    if (!PlayerDiag.isEnabled) return

    var tickMs by remember { mutableLongStateOf(0L) }
    var sampledP by remember { androidx.compose.runtime.mutableFloatStateOf(0f) }
    var sampledDy by remember { androidx.compose.runtime.mutableFloatStateOf(0f) }
    var sampledOpen by remember { mutableStateOf(false) }
    var sampledSettled by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        while (true) {
            tickMs = PlayerDiag.timeProvider()
            sampledP = getProgress()
            sampledDy = getDragY()
            sampledOpen = getIsOpen()
            sampledSettled = getIsSettled()
            delay(100) // <= 10 Hz
        }
    }

    val lines = remember(tickMs) { PlayerDiag.getLastLines(8) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Column(
            modifier = Modifier.align(Alignment.TopStart)
        ) {
            val status = "t=%08d p=%.2f dy=%.1f open=%b settled=%b [G:%s M:%s C:%s]".format(
                tickMs % 100_000_000,
                sampledP, sampledDy, sampledOpen, sampledSettled,
                if (PlayerDiag.noGradientLoop) "OFF" else "ON",
                if (PlayerDiag.noMarquee) "OFF" else "ON",
                if (PlayerDiag.noClip) "OFF" else "ON"
            )
            Text(
                text = status,
                fontFamily = FontFamily.Monospace,
                fontSize = 8.sp,
                color = Color.White.copy(alpha = 0.70f),
                lineHeight = 10.sp
            )
            lines.forEach { line ->
                Text(
                    text = line,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 8.sp,
                    color = Color.White.copy(alpha = 0.70f),
                    lineHeight = 10.sp
                )
            }
        }

        Row(
            modifier = Modifier.align(Alignment.TopEnd),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            DiagSwitch(
                label = "G",
                disabled = PlayerDiag.noGradientLoop,
                onToggle = { PlayerDiag.noGradientLoop = !PlayerDiag.noGradientLoop }
            )
            DiagSwitch(
                label = "M",
                disabled = PlayerDiag.noMarquee,
                onToggle = { PlayerDiag.noMarquee = !PlayerDiag.noMarquee }
            )
            DiagSwitch(
                label = "C",
                disabled = PlayerDiag.noClip,
                onToggle = { PlayerDiag.noClip = !PlayerDiag.noClip }
            )
        }
    }
}

@Composable
private fun DiagSwitch(
    label: String,
    disabled: Boolean,
    onToggle: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(24.dp)
            .background(
                if (disabled) Color(0x66FF3B30) else Color(0x6630D158),
                shape = RoundedCornerShape(4.dp)
            )
            .border(
                1.dp,
                if (disabled) Color(0xFFFF3B30) else Color(0xFF30D158),
                shape = RoundedCornerShape(4.dp)
            )
            .clickable(onClick = onToggle),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
    }
}
