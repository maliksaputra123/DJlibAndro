package com.djlibandro.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.djlibandro.AppContainer
import com.djlibandro.ui.inbox.InboxViewModel
import com.djlibandro.ui.library.LibraryViewModel
import com.djlibandro.ui.queue.QueueViewModel
import com.djlibandro.ui.sources.SourcesViewModel

class DjViewModelFactory(
    private val container: AppContainer
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(InboxViewModel::class.java) -> {
                InboxViewModel(
                    repository = container.repository,
                    scanner = container.soundCloudScanner,
                    player = container.audioPreviewPlayer,
                    soundCloudClient = container.soundCloudClient,
                    linkValidator = container.linkValidator,
                    streamResolver = container.streamResolver,
                    playbackController = container.playbackController
                ) as T
            }
            modelClass.isAssignableFrom(QueueViewModel::class.java) -> {
                QueueViewModel(
                    repository = container.repository,
                    player = container.audioPreviewPlayer,
                    soundCloudClient = container.soundCloudClient,
                    linkValidator = container.linkValidator,
                    streamResolver = container.streamResolver,
                    playbackController = container.playbackController
                ) as T
            }
            modelClass.isAssignableFrom(LibraryViewModel::class.java) -> {
                LibraryViewModel(
                    repository = container.repository,
                    player = container.audioPreviewPlayer,
                    soundCloudClient = container.soundCloudClient,
                    streamResolver = container.streamResolver,
                    playbackController = container.playbackController,
                    resolveString = { resId, args -> container.appContext.getString(resId, *args) }
                ) as T
            }
            modelClass.isAssignableFrom(SourcesViewModel::class.java) -> {
                SourcesViewModel(
                    repository = container.repository,
                    soundCloudClient = container.soundCloudClient,
                    scanner = container.soundCloudScanner,
                    resolveString = { resId -> container.appContext.getString(resId) }
                ) as T
            }
            modelClass.isAssignableFrom(com.djlibandro.ui.crates.CratesViewModel::class.java) -> {
                com.djlibandro.ui.crates.CratesViewModel(
                    repository = container.repository,
                    player = container.audioPreviewPlayer,
                    soundCloudClient = container.soundCloudClient,
                    streamResolver = container.streamResolver,
                    playbackController = container.playbackController
                ) as T
            }
            modelClass.isAssignableFrom(com.djlibandro.ui.local.LocalLibraryViewModel::class.java) -> {
                com.djlibandro.ui.local.LocalLibraryViewModel(
                    localRepository = container.localLibraryRepository,
                    player = container.audioPreviewPlayer
                ) as T
            }
            modelClass.isAssignableFrom(com.djlibandro.ui.soulseek.SoulseekViewModel::class.java) -> {
                com.djlibandro.ui.soulseek.SoulseekViewModel(
                    slskdClient = container.slskdClient,
                    configStore = container.soulseekConfigStore
                ) as T
            }
            modelClass.isAssignableFrom(com.djlibandro.ui.settings.PcConnectionViewModel::class.java) -> {
                com.djlibandro.ui.settings.PcConnectionViewModel(
                    slskdClient = container.slskdClient,
                    configStore = container.soulseekConfigStore
                ) as T
            }
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
