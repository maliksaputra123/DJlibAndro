package com.djlibandro.ui.soulseek

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.djlibandro.data.local.LocalLibraryRepository
import com.djlibandro.data.soulseek.SlskdClient
import com.djlibandro.data.soulseek.SoulseekConfigStore
import com.djlibandro.data.soulseek.SoulseekResult
import com.djlibandro.libcore.EventEnvelope
import com.djlibandro.libcore.EventStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import java.io.File
import java.util.UUID

enum class SoulseekDownloadState { REQUESTED, DONE, FAILED }

/** Download state per "user|file" key, read from the synced event log (Hub writes done/failed). */
internal fun soulseekDownloadStates(events: List<EventEnvelope>): Map<String, SoulseekDownloadState> {
    val keyByRequest = mutableMapOf<String, String>()
    val out = mutableMapOf<String, SoulseekDownloadState>()
    for (ev in events) {
        val rid = ev.payload["request_id"]?.jsonPrimitive?.contentOrNull ?: continue
        when (ev.type) {
            "download.requested" -> {
                val user = ev.payload["user"]?.jsonPrimitive?.contentOrNull ?: continue
                val file = ev.payload["file"]?.jsonPrimitive?.contentOrNull ?: continue
                val key = "$user|$file"
                keyByRequest[rid] = key
                if (out[key] != SoulseekDownloadState.DONE) out[key] = SoulseekDownloadState.REQUESTED
            }
        }
    }
    for (ev in events) {
        val rid = ev.payload["request_id"]?.jsonPrimitive?.contentOrNull ?: continue
        val key = keyByRequest[rid] ?: continue
        when (ev.type) {
            "download.done" -> out[key] = SoulseekDownloadState.DONE
            "download.failed" -> if (out[key] != SoulseekDownloadState.DONE) out[key] = SoulseekDownloadState.FAILED
        }
    }
    return out
}

data class SoulseekUiState(
    val query: String = "",
    val hostUrl: String = "",
    val hasApiKey: Boolean = false,
    val isSearching: Boolean = false,
    /** Seconds since the search started and answers collected so far (A1: show progress, not a bare spinner). */
    val searchSeconds: Int = 0,
    val answersSoFar: Int = 0,
    val results: List<SoulseekResult> = emptyList(),
    val requestedKeys: Set<String> = emptySet(),
    val downloadStates: Map<String, SoulseekDownloadState> = emptyMap(),
    val statusMessage: String? = null,
    val errorMessage: String? = null
)

class SoulseekViewModel(
    private val slskdClient: SlskdClient,
    private val configStore: SoulseekConfigStore,
    private val libraryRootProvider: () -> File = { LocalLibraryRepository.defaultLibraryRoot() },
    private val deviceId: String = LocalLibraryRepository.DEFAULT_DEVICE_ID
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        SoulseekUiState(
            hostUrl = configStore.getHostUrl(),
            hasApiKey = configStore.getApiKey().isNotBlank()
        )
    )
    val uiState: StateFlow<SoulseekUiState> = _uiState.asStateFlow()

    private var watchJob: Job? = null

    init {
        refreshDownloadStates()
    }

    /** Re-reads the event log; while something is still requested, checks again every 5 s. */
    fun refreshDownloadStates() {
        if (watchJob?.isActive == true) return
        watchJob = viewModelScope.launch {
            while (isActive) {
                val states = runCatching {
                    withContext(Dispatchers.IO) {
                        soulseekDownloadStates(EventStore(libraryRootProvider(), deviceId).readAllEvents())
                    }
                }.getOrNull() ?: break
                _uiState.value = _uiState.value.copy(downloadStates = states)
                if (states.values.none { it == SoulseekDownloadState.REQUESTED }) break
                delay(5_000)
            }
        }
    }

    fun setInitialQuery(initial: String) {
        if (initial.isNotBlank() && _uiState.value.query.isBlank()) {
            _uiState.value = _uiState.value.copy(query = initial)
        }
    }

    fun setQuery(q: String) {
        _uiState.value = _uiState.value.copy(query = q)
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(statusMessage = null, errorMessage = null)
    }

    fun reloadHostConfig() {
        _uiState.value = _uiState.value.copy(
            hostUrl = configStore.getHostUrl(),
            hasApiKey = configStore.getApiKey().isNotBlank()
        )
    }

    fun saveHostConfig(hostUrl: String, apiKey: String) {
        try {
            configStore.saveConfig(hostUrl, apiKey)
            _uiState.value = _uiState.value.copy(
                hostUrl = configStore.getHostUrl(),
                hasApiKey = configStore.getApiKey().isNotBlank(),
                statusMessage = "Soulseek host settings saved securely",
                errorMessage = null
            )
        } catch (e: Exception) {
            _uiState.value = _uiState.value.copy(errorMessage = e.message ?: "Invalid host settings")
        }
    }

    fun search() {
        val q = _uiState.value.query.trim()
        if (q.isEmpty() || _uiState.value.isSearching) return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isSearching = true, searchSeconds = 0, answersSoFar = 0, errorMessage = null, statusMessage = null
            )
            val ticker = launch {
                while (isActive) {
                    delay(1_000)
                    _uiState.value = _uiState.value.copy(searchSeconds = _uiState.value.searchSeconds + 1)
                }
            }
            val res = slskdClient.search(
                hostUrl = configStore.getHostUrl(),
                apiKey = configStore.getApiKey(),
                query = q,
                onProgress = { n -> _uiState.value = _uiState.value.copy(answersSoFar = n) }
            )
            ticker.cancel()
            res.onSuccess { list ->
                _uiState.value = _uiState.value.copy(
                    isSearching = false,
                    results = list,
                    statusMessage = if (list.isEmpty()) "No matching audio files found. Try fewer words." else null
                )
            }.onFailure { err ->
                _uiState.value = _uiState.value.copy(
                    isSearching = false,
                    errorMessage = err.message ?: "PC host unreachable"
                )
            }
        }
    }

    fun requestDownload(result: SoulseekResult) {
        val key = "${result.username}|${result.filename}"
        val st = _uiState.value.downloadStates[key]
        if (st == SoulseekDownloadState.REQUESTED || st == SoulseekDownloadState.DONE) return
        if (key in _uiState.value.requestedKeys && st == null) return
        viewModelScope.launch {
            runCatching {
                withContext(Dispatchers.IO) {
                    val store = EventStore(libraryRootProvider(), deviceId)
                    store.append(
                        type = "download.requested",
                        payload = buildJsonObject {
                            put("request_id", UUID.randomUUID().toString())
                            put("query", _uiState.value.query.trim().ifEmpty { result.displayName })
                            put("user", result.username)
                            put("file", result.filename)
                            put("size", result.sizeBytes)
                            put("requested_by", deviceId)
                        }
                    )
                }
            }.onSuccess {
                _uiState.value = _uiState.value.copy(
                    requestedKeys = _uiState.value.requestedKeys + key,
                    statusMessage = "Queued for PC download: ${result.displayName}",
                    errorMessage = null
                )
                refreshDownloadStates()
            }.onFailure { e ->
                _uiState.value = _uiState.value.copy(
                    errorMessage = e.message ?: "Could not write download request event"
                )
            }
        }
    }
}
