package com.djlibandro

import android.content.Context
import android.net.ConnectivityManager
import com.djlibandro.data.db.AppDatabase
import com.djlibandro.data.links.LinkExtractor
import com.djlibandro.data.links.LinkValidator
import com.djlibandro.data.local.LocalLibraryRepository
import com.djlibandro.data.repo.DjRepository
import com.djlibandro.data.soulseek.EncryptedSoulseekTokenStore
import com.djlibandro.data.soulseek.SlskdClient
import com.djlibandro.data.soulseek.SoulseekConfigStore
import com.djlibandro.data.soundcloud.SoundCloudClient
import com.djlibandro.data.soundcloud.SoundCloudScanner
import com.djlibandro.data.soundcloud.StreamResolver
import com.djlibandro.player.AudioPreviewPlayer

/**
 * Manual Dependency Injection container to eliminate Dagger/Hilt overhead on J7 Prime.
 */
interface AppContainer {
    val appContext: Context
    val database: AppDatabase
    val repository: DjRepository
    val localLibraryRepository: LocalLibraryRepository
    val slskdClient: SlskdClient
    val soulseekConfigStore: SoulseekConfigStore
    val soundCloudClient: SoundCloudClient
    val linkExtractor: LinkExtractor
    val linkValidator: LinkValidator
    val soundCloudScanner: SoundCloudScanner
    val streamResolver: StreamResolver
    val audioPreviewPlayer: AudioPreviewPlayer
    val playbackController: com.djlibandro.player.PlaybackController
}

class DefaultAppContainer(private val context: Context) : AppContainer {
    override val appContext: Context = context.applicationContext

    override val database: AppDatabase by lazy {
        AppDatabase.getInstance(context)
    }

    override val repository: DjRepository by lazy {
        DjRepository(database)
    }

    override val localLibraryRepository: LocalLibraryRepository by lazy {
        LocalLibraryRepository(
            localTrackDao = database.localTrackDao(),
            downloadSeenStore = com.djlibandro.data.local.PrefsDownloadSeenStore(appContext)
        )
    }

    override val slskdClient: SlskdClient by lazy {
        SlskdClient()
    }

    override val soulseekConfigStore: SoulseekConfigStore by lazy {
        EncryptedSoulseekTokenStore(appContext)
    }

    override val soundCloudClient: SoundCloudClient by lazy {
        SoundCloudClient(
            loadClientId = { repository.getSetting("soundcloud_client_id") },
            saveClientId = { id -> repository.setSetting("soundcloud_client_id", id) }
        )
    }

    override val linkExtractor: LinkExtractor by lazy {
        LinkExtractor()
    }

    override val linkValidator: LinkValidator by lazy {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        LinkValidator(
            isOnline = {
                @Suppress("DEPRECATION")
                connectivityManager?.activeNetworkInfo?.isConnected == true
            }
        )
    }

    override val soundCloudScanner: SoundCloudScanner by lazy {
        SoundCloudScanner(
            repository = repository,
            soundCloudClient = soundCloudClient,
            linkExtractor = linkExtractor,
            linkValidator = linkValidator
        )
    }

    override val streamResolver: StreamResolver by lazy {
        StreamResolver(soundCloudClient)
    }

    override val audioPreviewPlayer: AudioPreviewPlayer by lazy {
        AudioPreviewPlayer(context)
    }

    override val playbackController: com.djlibandro.player.PlaybackController by lazy {
        com.djlibandro.player.PlaybackController()
    }
}
