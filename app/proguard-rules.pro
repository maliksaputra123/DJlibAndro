# Proguard / R8 optimization and keep rules for djlibandro

# Keep Room database, entities, and DAOs
-keep class androidx.room.RoomDatabase
-keep class * extends androidx.room.RoomDatabase { *; }
-dontwarn androidx.room.paging.**
-keep class com.djlibandro.data.db.AppDatabase { *; }
-keep class com.djlibandro.data.db.entity.** { *; }
-keep interface com.djlibandro.data.db.dao.** { *; }
-keep class com.djlibandro.data.db.dao.**_Impl { *; }

# Keep Kotlinx Serialization models
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.SerializationKt
-keepclassmembers class * {
    *** Companion;
}
-keepclasseswithmembers class * {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep @kotlinx.serialization.Serializable class com.djlibandro.data.soundcloud.** { *; }
-keep class com.djlibandro.data.soundcloud.** { *; }

# Keep Compose Navigation keys
-keep class com.djlibandro.*NavKey { *; }
-keep class com.djlibandro.**NavKey { *; }

# Keep Services declared in Manifest
-keep class com.djlibandro.player.PlaybackService { *; }

# Coil image loading
-keep class coil.** { *; }
-dontwarn coil.**

# OkHttp & Okio
-dontwarn okhttp3.**
-dontwarn okio.**

# Media3 / ExoPlayer
-dontwarn androidx.media3.**
-keep class androidx.media3.exoplayer.hls.** { *; }
-keep class androidx.media3.exoplayer.source.** { *; }
-keep class androidx.media3.session.** { *; }
-keep class androidx.media3.common.** { *; }

# TagLib 1.0.5 JNI bindings & libcore serialization models
-keep class com.kyant.taglib.** { *; }
-keep class com.djlibandro.libcore.** { *; }
