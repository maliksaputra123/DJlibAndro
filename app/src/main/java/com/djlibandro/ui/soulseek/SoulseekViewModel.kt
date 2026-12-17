package com.djlibandro.ui.soulseek

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.djlibandro.data.local.LocalLibraryRepository
import com.djlibandro.data.soulseek.SlskdClient
import com.djlibandro.data.soulseek.SoulseekConfigStore
import com.djlibandro.data.soulseek.SoulseekResult
import com.djlibandro.libcore.EventStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.io.File
import java.util.UUID

data class SoulseekUiState(
    val query: String = "",
    val hostUrl: String = "",
    val hasApiKey: Boolean = false,
    val isSearching: Boolean = false,
    val results: List<SoulseekResult> = emptyList(),
    val requestedKeys: Set<String> = emptySet(),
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
            _uiState.value = _uiState.value.copy(isSearching = true, errorMessage = null, statusMessage = null)
            val res = slskdClient.search(
                hostUrl = configStore.getHostUrl(),
                apiKey = configStore.getApiKey(),
                query = q
            )
            res.onSuccess { list ->
                _uiState.value = _uiState.value.copy(
                    isSearching = false,
                    results = list,
                    statusMessage = if (list.isEmpty()) "No matching audio files found" else null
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
        if (key in _uiState.value.requestedKeys) return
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
            }.onFailure { e ->
                _uiState.value = _uiState.value.copy(
                    errorMessage = e.message ?: "Could not write download request event"
                )
            }
        }
    }
}
