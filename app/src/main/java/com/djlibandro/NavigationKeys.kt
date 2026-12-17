package com.djlibandro

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

sealed interface AppNavKey : NavKey

@Serializable
data object HomeNavKey : AppNavKey

@Serializable
data object SourcesNavKey : AppNavKey

@Serializable
data object CratesNavKey : AppNavKey

@Serializable
data class CrateDetailNavKey(val crateId: Long) : AppNavKey

@Serializable
data object SettingsNavKey : AppNavKey

@Serializable
data object DiagnosticsNavKey : AppNavKey

@Serializable
data object LocalLibraryNavKey : AppNavKey

@Serializable
data class SoulseekNavKey(val initialQuery: String = "") : AppNavKey

