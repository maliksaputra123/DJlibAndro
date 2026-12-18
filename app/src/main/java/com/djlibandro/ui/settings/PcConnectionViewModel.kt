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
import java.io.File

/** Library folder state shown in Settings > Library & PC. */
data class LibraryFolderStatus(
    val path: String,
    val exists: Boolean,
    val isSyncedLibrary: Boolean,
    val audioFiles: Int
)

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
            return LibraryFolderStatus(root.absolutePath, exists, synced, audio)
        }
    }
}
