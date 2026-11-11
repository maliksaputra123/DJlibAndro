package com.djlibandro.ui.sources

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.djlibandro.DjLibAndroApplication
import com.djlibandro.R
import com.djlibandro.data.db.entity.SourceEntity
import com.djlibandro.data.repo.DjRepository
import com.djlibandro.data.soundcloud.SoundCloudClient
import com.djlibandro.data.soundcloud.SoundCloudResolveDto
import com.djlibandro.data.soundcloud.SoundCloudScanner
import com.djlibandro.data.soundcloud.SoundCloudUrlHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SourceWithCount(
    val source: SourceEntity,
    val trackCount: Int
)

class SourcesViewModel(
    private val repository: DjRepository,
    private val soundCloudClient: SoundCloudClient,
    private val scanner: SoundCloudScanner,
    private val resolveString: (Int) -> String = { resId ->
        DjLibAndroApplication.instance?.getString(resId) ?: ""
    }
) : ViewModel() {

    @OptIn(ExperimentalCoroutinesApi::class)
    val sources: StateFlow<List<SourceWithCount>> = repository.getAllSources()
        .flatMapLatest { sourceList ->
            flow {
                val withCounts = sourceList.map { source ->
                    val count = repository.countTracksForSource(source.id)
                    SourceWithCount(source, count)
                }
                emit(withCounts)
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private var resolveJob: Job? = null
    private val _isResolving = MutableStateFlow(false)
    val isResolving: StateFlow<Boolean> = _isResolving.asStateFlow()

    private val _resolvedData = MutableStateFlow<SoundCloudResolveDto?>(null)
    val resolvedData: StateFlow<SoundCloudResolveDto?> = _resolvedData.asStateFlow()

    private val _resolveError = MutableStateFlow<String?>(null)
    val resolveError: StateFlow<String?> = _resolveError.asStateFlow()

    fun resolveUrl(rawUrl: String) {
        if (rawUrl.isBlank()) {
            _resolveError.value = resolveString(R.string.sources_error_empty_url)
            return
        }

        if (SoundCloudUrlHelper.isPersonalYouUrl(rawUrl)) {
            _resolveError.value = resolveString(R.string.sources_error_personal_you)
            return
        }

        val cleanUrl = SoundCloudUrlHelper.sanitizeUrl(rawUrl)

        resolveJob?.cancel()
        val job = viewModelScope.launch(Dispatchers.IO) {
            _isResolving.value = true
            _resolveError.value = null
            _resolvedData.value = null
            try {
                val resolved = soundCloudClient.resolve(cleanUrl)
                if (resolved.kind == "user" || resolved.kind == "playlist") {
                    _resolvedData.value = resolved
                } else {
                    _resolveError.value = resolveString(R.string.sources_error_unrecognized)
                }
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                android.util.Log.e("SourcesViewModel", "Failed to resolve link: $cleanUrl", e)
                _resolveError.value = resolveString(SoundCloudUrlHelper.toFriendlyErrorRes(e))
            }
        }
        resolveJob = job
        job.invokeOnCompletion {
            if (resolveJob === job) {
                _isResolving.value = false
            }
        }
    }

    fun clearDialogState() {
        resolveJob?.cancel()
        _isResolving.value = false
        _resolvedData.value = null
        _resolveError.value = null
    }

    fun saveSource(scId: Long, kind: String, title: String, url: String) {
        val cleanUrl = SoundCloudUrlHelper.sanitizeUrl(url)
        viewModelScope.launch(Dispatchers.IO) {
            val source = SourceEntity(
                scId = scId,
                kind = kind,
                title = title,
                url = cleanUrl,
                active = true
            )
            val id = repository.insertSource(source)
            if (id > 0) {
                clearDialogState()
                val insertedSource = source.copy(id = id)
                // Trigger initial scan in background
                scanner.scanOneSource(insertedSource)
            } else {
                _resolveError.value = resolveString(R.string.sources_error_duplicate)
            }
        }
    }

    fun toggleSourceActive(source: SourceEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateSource(source.copy(active = !source.active))
        }
    }

    fun deleteSource(sourceId: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            scanner.cancelAllScansAndJoin()
            repository.deleteSourceAndInboxTracks(sourceId)
        }
    }
}
