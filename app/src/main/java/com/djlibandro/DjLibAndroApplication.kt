package com.djlibandro

import android.app.Application
import android.graphics.Bitmap
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.disk.DiskCache
import coil.memory.MemoryCache

import com.djlibandro.crash.CrashLogger

class DjLibAndroApplication : Application(), ImageLoaderFactory {

    companion object {
        @Volatile
        internal var instance: DjLibAndroApplication? = null
    }

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        instance = this
        val oldHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            try {
                CrashLogger.writeCrashLog(
                    context = this,
                    throwable = throwable,
                    versionName = BuildConfig.VERSION_NAME,
                    versionCode = BuildConfig.VERSION_CODE.toLong()
                )
            } catch (_: Throwable) {
                // Must never throw in uncaught handler
            } finally {
                oldHandler?.uncaughtException(thread, throwable)
            }
        }
        container = DefaultAppContainer(this)
    }

    override fun newImageLoader(): ImageLoader {
        return ImageLoader.Builder(this)
            .memoryCache {
                MemoryCache.Builder(this)
                    .maxSizePercent(0.15)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(cacheDir.resolve("image_cache"))
                    .maxSizeBytes(25L * 1024 * 1024) // 25 MB disk cache limit
                    .build()
            }
            .bitmapConfig(Bitmap.Config.RGB_565) // 50% memory reduction for J7 Prime 3GB RAM
            .crossfade(true)
            .respectCacheHeaders(false) // Ensures artwork caching even if headers are restrictive
            .build()
    }
}

