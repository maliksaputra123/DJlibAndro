package com.djlibandro.ui.crates

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.djlibandro.BuildConfig
import com.djlibandro.crate.DjCrateExporter
import com.djlibandro.data.db.dao.DownloadCrateWithCount
import com.djlibandro.data.db.entity.DownloadCrateEntity
import com.djlibandro.data.db.entity.TrackWithLinks
import com.djlibandro.data.repo.DjRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class CratesViewModel(
    private val repository: DjRepository,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : ViewModel() {

    val crates: StateFlow<List<DownloadCrateWithCount>> = repository.getDownloadCratesWithCount()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun getTracksForCrate(crateId: Long): Flow<List<TrackWithLinks>> =
        repository.getDownloadCrateTracksWithLinks(crateId)

    suspend fun getCrateById(crateId: Long): DownloadCrateEntity? =
        repository.getDownloadCrateById(crateId)

    fun createCrate(name: String, onCreated: ((Long) -> Unit)? = null) {
        viewModelScope.launch(ioDispatcher) {
            val newId = repository.insertDownloadCrate(name)
            if (newId > 0 && onCreated != null) {
                withContext(Dispatchers.Main) {
                    onCreated(newId)
                }
            }
        }
    }

    fun deleteCrate(crateId: Long, onDeleted: (() -> Unit)? = null) {
        viewModelScope.launch(ioDispatcher) {
            repository.deleteDownloadCrate(crateId)
            if (onDeleted != null) {
                withContext(Dispatchers.Main) {
                    onDeleted()
                }
            }
        }
    }

    fun removeTrackFromCrate(crateId: Long, trackId: Long) {
        viewModelScope.launch(ioDispatcher) {
            repository.removeTrackFromDownloadCrate(crateId, trackId)
        }
    }

    fun saveTags(trackId: Long, tags: com.djlibandro.mytag.TrackTags) {
        viewModelScope.launch(ioDispatcher) {
            repository.updateTags(trackId, tags)
        }
    }

    suspend fun exportCrate(
        context: Context,
        uri: Uri,
        crateId: Long,
        appVersionName: String = BuildConfig.VERSION_NAME
    ): Result<Int> = withContext(ioDispatcher) {
        try {
            val crate = repository.getDownloadCrateById(crateId)
                ?: return@withContext Result.failure(IllegalStateException("Crate not found"))
            val tracks = repository.getDownloadCrateTracksWithLinks(crateId).first()
            val jsonString = DjCrateExporter.exportToJson(
                crate = crate,
                tracks = tracks,
                appVersionName = appVersionName
            )
            val outputStream = context.contentResolver.openOutputStream(uri, "wt")
                ?: return@withContext Result.failure(IllegalStateException("Unable to open output stream"))
            outputStream.use { os ->
                os.write(jsonString.toByteArray(Charsets.UTF_8))
                os.flush()
            }
            Result.success(tracks.size)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
