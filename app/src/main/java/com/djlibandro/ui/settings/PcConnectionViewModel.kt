package com.djlibandro.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.djlibandro.data.local.LocalLibraryRepository
import com.djlibandro.data.soulseek.SlskdClient
import com.djlibandro.data.soulseek.SlskdConnectionCheck
import com.djlibandro.data.soulseek.SoulseekConfigStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.long
import java.io.File

/** Library folder state shown in Settings > Library & PC. */
data class LibraryFolderStatus(
    val path: String,
    val exists: Boolean,
    val isSyncedLibrary: Boolean,
    val audioFiles: Int,
    /** When the PC last wrote its sync heartbeat (`_HUB/log/pc-*.json`), epoch ms. Null = never. */
    val pcLastSeenMs: Long? = null
)

/** How fresh the sync with the PC is (R1 saran H3). */
enum class SyncFreshness { FRESH, STALE, OLD, NEVER }

object PcHeartbeat {
    private const val MIN = 60_000L

    fun read(root: File): Long? = File(root, "_HUB/log")
        .listFiles { f -> f.isFile && f.name.startsWith("pc-") && f.name.endsWith(".json") }
        ?.mapNotNull { f ->
            runCatching {
                Json.parseToJsonElement(f.readText()).jsonObject["unix_ms"]?.jsonPrimitive?.long
            }.getOrNull()
        }
        ?.maxOrNull()

    fun freshness(lastMs: Long?, nowMs: Long): SyncFreshness = when {
        lastMs == null -> SyncFreshness.NEVER
        nowMs - lastMs <= 30 * MIN -> SyncFreshness.FRESH
        nowMs - lastMs <= 24 * 60 * MIN -> SyncFreshness.STALE
        else -> SyncFreshness.OLD
    }

    /** "just now", "12 min ago", "3 h ago", "2 days ago". */
    fun age(lastMs: Long, nowMs: Long): String {
        val mins = ((nowMs - lastMs).coerceAtLeast(0)) / MIN
        return when {
            mins < 1 -> "just now"
            mins < 60 -> "$mins min ago"
            mins < 48 * 60 -> "${mins / 60} h ago"
            else -> "${mins / (24 * 60)} days ago"
        }
    }
}

data class PcConnectionUiState(
    val hostUrl: String = "",
    val hasApiKey: Boolean = false,
    val isChecking: Boolean = false,
    val check: SlskdConnectionCheck? = null,
    val saveError: String? = null,
    val saved: Boolean = false,
    val library: LibraryFolderStatus? = null
)

/**
 * One place for everything the phone needs to work with the PC (audit A1):
 * the slskd host address + API key (stored encrypted, never shown back) and a
 * "Test connection" that tells the user exactly what to fix.
 */
class PcConnectionViewModel(
    private val slskdClient: SlskdClient,
    private val configStore: SoulseekConfigStore,
    private val libraryRootProvider: () -> File = { LocalLibraryRepository.defaultLibraryRoot() }
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        PcConnectionUiState(hostUrl = configStore.getHostUrl(), hasApiKey = configStore.getApiKey().isNotBlank())
    )
    val uiState: StateFlow<PcConnectionUiState> = _uiState.asStateFlow()

    init {
        refreshLibraryStatus()
    }

    fun refreshLibraryStatus() {
        viewModelScope.launch {
            val status = runCatching {
                withContext(Dispatchers.IO) { readLibraryStatus(libraryRootProvider()) }
            }.getOrNull()
            _uiState.value = _uiState.value.copy(library = status)
        }
    }

    /** Saves (when changed) and then tests, so one tap does both. A blank key keeps the stored key. */
    fun saveAndTest(hostUrl: String, apiKey: String) {
        if (_uiState.value.isChecking) return
        try {
            configStore.saveConfig(hostUrl, apiKey)
        } catch (e: Exception) {
            _uiState.value = _uiState.value.copy(saveError = e.message ?: "Invalid address", saved = false, check = null)
            return
        }
        _uiState.value = _uiState.value.copy(
            hostUrl = configStore.getHostUrl(),
            hasApiKey = configStore.getApiKey().isNotBlank(),
            saveError = null,
            saved = true,
            isChecking = true,
            check = null
        )
        viewModelScope.launch {
            val result = slskdClient.checkConnection(configStore.getHostUrl(), configStore.getApiKey())
            _uiState.value = _uiState.value.copy(isChecking = false, check = result)
        }
    }

    companion object {
        internal fun readLibraryStatus(root: File): LibraryFolderStatus {
            val exists = root.isDirectory
            val synced = exists && File(root, ".djlib/library.json").isFile
            val audio = if (exists) LocalLibraryRepository.collectAudioFiles(root).size else 0
            val pc = if (exists) PcHeartbeat.read(root) else null
            return LibraryFolderStatus(root.absolutePath, exists, synced, audio, pc)
        }
    }
}
