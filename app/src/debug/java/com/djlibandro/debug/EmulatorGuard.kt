package com.djlibandro.debug

import android.os.Build
import androidx.annotation.VisibleForTesting

/**
 * Data container representing hardware and build identity properties for emulator detection.
 * Decoupled from android.os.Build to enable hermetic JVM unit testing.
 */
data class DeviceProperties(
    val fingerprint: String = "",
    val model: String = "",
    val manufacturer: String = "",
    val brand: String = "",
    val device: String = "",
    val product: String = "",
    val hardware: String = "",
    val board: String = ""
) {
    companion object {
        fun fromSystem(): DeviceProperties = DeviceProperties(
            fingerprint = Build.FINGERPRINT.orEmpty(),
            model = Build.MODEL.orEmpty(),
            manufacturer = Build.MANUFACTURER.orEmpty(),
            brand = Build.BRAND.orEmpty(),
            device = Build.DEVICE.orEmpty(),
            product = Build.PRODUCT.orEmpty(),
            hardware = Build.HARDWARE.orEmpty(),
            board = Build.BOARD.orEmpty()
        )

        fun fromMap(properties: Map<String, String>): DeviceProperties {
            fun get(key: String): String =
                properties[key] ?: properties[key.lowercase()] ?: properties[key.uppercase()] ?: ""
            return DeviceProperties(
                fingerprint = get("FINGERPRINT"),
                model = get("MODEL"),
                manufacturer = get("MANUFACTURER"),
                brand = get("BRAND"),
                device = get("DEVICE"),
                product = get("PRODUCT"),
                hardware = get("HARDWARE"),
                board = get("BOARD")
            )
        }
    }
}

/**
 * Utility guard to detect whether the application is running inside an Android Virtual Device (AVD)
 * / emulator or on physical hardware (such as Samsung Galaxy J7 Prime SM-G610F).
 *
 * Used to protect against catastrophic data loss (wiping library data) via clearAllTables()
 * in DatabaseSeeder or instrumented tests.
 */
object EmulatorGuard {

    @VisibleForTesting
    @Volatile
    var overrideIsEmulator: Boolean? = null

    /**
     * Returns true if running on an Android SDK emulator (ranchu, goldfish, generic_x86, etc.).
     * Returns false on physical hardware like Samsung Galaxy J7 Prime (SM-G610F).
     */
    fun isEmulator(): Boolean {
        overrideIsEmulator?.let { return it }
        return checkIsEmulator(DeviceProperties.fromSystem())
    }

    /**
     * Internal hardware inspection logic evaluated against provided [props].
     * Exposed for unit testing without modifying runtime Android statics.
     */
    @VisibleForTesting
    internal fun checkIsEmulator(props: DeviceProperties): Boolean {
        val fingerprint = props.fingerprint
        val model = props.model
        val manufacturer = props.manufacturer
        val brand = props.brand
        val device = props.device
        val product = props.product
        val hardware = props.hardware
        val board = props.board

        val isEmulatorFingerprint = fingerprint.startsWith("generic") ||
                fingerprint.startsWith("unknown") ||
                fingerprint.contains("google_sdk") ||
                fingerprint.contains("Emulator") ||
                fingerprint.contains("Android SDK built for")

        val isEmulatorModel = model.contains("google_sdk") ||
                model.contains("Emulator") ||
                model.contains("Android SDK built for") ||
                model.startsWith("sdk_gphone")

        val isEmulatorHardware = hardware in setOf("ranchu", "goldfish", "vbox86") ||
                hardware.contains("ranchu") ||
                hardware.contains("goldfish")

        val isEmulatorBoard = board.contains("goldfish") || board.contains("ranchu")

        // Tightened: product.startsWith("sdk_") or exact match in setOf("sdk", "google_sdk")
        val isEmulatorProduct = product.startsWith("sdk_") ||
                product.startsWith("google_sdk") ||
                product in setOf("sdk", "google_sdk") ||
                product.contains("emulator")

        val isEmulatorBrandDevice = (brand.startsWith("generic") && device.startsWith("generic")) ||
                (brand.contains("google") && device.startsWith("generic"))

        val isGenymotion = manufacturer.contains("Genymotion")

        return isEmulatorFingerprint ||
                isEmulatorModel ||
                isEmulatorHardware ||
                isEmulatorBoard ||
                isEmulatorProduct ||
                isEmulatorBrandDevice ||
                isGenymotion
    }

    /**
     * Helper overload accepting a property map for flexible unit testing.
     */
    @VisibleForTesting
    internal fun checkIsEmulator(properties: Map<String, String>): Boolean =
        checkIsEmulator(DeviceProperties.fromMap(properties))
}
