package com.djlibandro.ui.components

/**
 * Pure state store mapping a key K to a cached state object T created via factory.
 * Pure Kotlin without Compose runtime dependencies so it can be verified in JVM tests.
 */
class ListStateStore<K>(private val factory: () -> Any) {
    private val map = mutableMapOf<K, Any>()

    @Suppress("UNCHECKED_CAST")
    fun <T> get(key: K): T = map.getOrPut(key, factory) as T
}
