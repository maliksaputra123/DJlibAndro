package com.djlibandro.debug

import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EmulatorGuardTest {

    @After
    fun tearDown() {
        EmulatorGuard.overrideIsEmulator = null
    }

    // ==========================================
    // 1. Explicit Override Tests
    // ==========================================

    @Test
    fun isEmulator_respectsOverrideTrue() {
        EmulatorGuard.overrideIsEmulator = true
        assertTrue("Expected isEmulator to return true when overridden to true", EmulatorGuard.isEmulator())
    }

    @Test
    fun isEmulator_respectsOverrideFalse() {
        EmulatorGuard.overrideIsEmulator = false
        assertFalse("Expected isEmulator to return false when overridden to false", EmulatorGuard.isEmulator())
    }

    // ==========================================
    // 2. Realistic Simulated Emulator Profiles
    // ==========================================

    @Test
    fun checkIsEmulator_identifiesAvdApi27RanchuX86() {
        val avdApi27 = DeviceProperties(
            fingerprint = "google/sdk_gphone_x86/generic_x86:8.1.0/OSM1.180201.037/6739391:userdebug/dev-keys",
            model = "Android SDK built for x86",
            manufacturer = "Google",
            brand = "google",
            device = "generic_x86",
            product = "sdk_gphone_x86",
            hardware = "ranchu",
            board = "unknown"
        )
        assertTrue("AVD API 27 ranchu must be detected as an emulator", EmulatorGuard.checkIsEmulator(avdApi27))
    }

    @Test
    fun checkIsEmulator_identifiesModernAvdApi34Arm64() {
        val avdApi34 = DeviceProperties(
            fingerprint = "google/sdk_gphone64_arm64/emu64a:14/UE1A.230829.036/11223344:userdebug/dev-keys",
            model = "sdk_gphone64_arm64",
            manufacturer = "Google",
            brand = "google",
            device = "emu64a",
            product = "sdk_gphone64_arm64",
            hardware = "ranchu",
            board = "goldfish_arm64"
        )
        assertTrue("Modern AVD ARM64 must be detected as an emulator", EmulatorGuard.checkIsEmulator(avdApi34))
    }

    @Test
    fun checkIsEmulator_identifiesLegacyGoldfishAvd() {
        val goldfish = DeviceProperties(
            fingerprint = "generic/google_sdk/generic:4.4.2/KK/123456:eng/test-keys",
            model = "google_sdk",
            manufacturer = "unknown",
            brand = "generic",
            device = "generic",
            product = "google_sdk",
            hardware = "goldfish",
            board = "goldfish"
        )
        assertTrue("Legacy Goldfish AVD must be detected as an emulator", EmulatorGuard.checkIsEmulator(goldfish))
    }

    @Test
    fun checkIsEmulator_identifiesGenymotionEmulator() {
        val genymotion = DeviceProperties(
            fingerprint = "genymotion/vbox86p/vbox86p:8.0.0/OPR6.170623.013/compiler09121634:userdebug/test-keys",
            model = "Samsung Galaxy S9 - 8.0 - API 26",
            manufacturer = "Genymotion",
            brand = "generic",
            device = "vbox86p",
            product = "vbox86p",
            hardware = "vbox86",
            board = "unknown"
        )
        assertTrue("Genymotion VM must be detected as an emulator", EmulatorGuard.checkIsEmulator(genymotion))
    }

    // ==========================================
    // 3. Realistic Simulated Physical Devices (Must Return FALSE)
    // ==========================================

    @Test
    fun checkIsEmulator_identifiesSamsungGalaxyJ7PrimeAsPhysical() {
        // Target Malik physical test device: SM-G610F
        val j7Prime = DeviceProperties(
            fingerprint = "samsung/on7xeltejv/on7xelte:8.1.0/M1AJQ/G610FDDU1CRI1:user/release-keys",
            model = "SM-G610F",
            manufacturer = "samsung",
            brand = "samsung",
            device = "on7xelte",
            product = "on7xeltejv",
            hardware = "samsungexynos7870",
            board = "universal7870"
        )
        assertFalse(
            "CRITICAL: Samsung Galaxy J7 Prime (SM-G610F) must NEVER be detected as an emulator!",
            EmulatorGuard.checkIsEmulator(j7Prime)
        )
    }

    @Test
    fun checkIsEmulator_identifiesPhysicalGooglePixelAsPhysical() {
        // Real Google device: brand is 'google', but device is 'panther' (not 'generic')
        val pixel7 = DeviceProperties(
            fingerprint = "google/panther/panther:14/UQ1A.240205.002/11265370:user/release-keys",
            model = "Pixel 7",
            manufacturer = "Google",
            brand = "google",
            device = "panther",
            product = "panther",
            hardware = "panther",
            board = "cloudripper"
        )
        assertFalse(
            "Real Google Pixel 7 hardware must NOT be detected as an emulator",
            EmulatorGuard.checkIsEmulator(pixel7)
        )
    }

    @Test
    fun checkIsEmulator_identifiesPhysicalSamsungS23AsPhysical() {
        val s23 = DeviceProperties(
            fingerprint = "samsung/dm1qxxx/dm1q:14/UP1A.231005.007/S911BXXU3BWJM:user/release-keys",
            model = "SM-S911B",
            manufacturer = "samsung",
            brand = "samsung",
            device = "dm1q",
            product = "dm1qxxx",
            hardware = "qcom",
            board = "kalama"
        )
        assertFalse("Real Samsung Galaxy S23 must NOT be detected as an emulator", EmulatorGuard.checkIsEmulator(s23))
    }

    // ==========================================
    // 4. Isolated Property Trigger Verification
    // ==========================================

    @Test
    fun checkIsEmulator_singlePropertyTriggers() {
        assertTrue("hardware 'ranchu' must trigger emulator", EmulatorGuard.checkIsEmulator(DeviceProperties(hardware = "ranchu")))
        assertTrue("hardware 'goldfish' must trigger emulator", EmulatorGuard.checkIsEmulator(DeviceProperties(hardware = "goldfish")))
        assertTrue("hardware 'vbox86' must trigger emulator", EmulatorGuard.checkIsEmulator(DeviceProperties(hardware = "vbox86")))
        assertTrue("model 'Android SDK built for x86' must trigger", EmulatorGuard.checkIsEmulator(DeviceProperties(model = "Android SDK built for x86")))
        assertTrue("model 'sdk_gphone_arm64' must trigger", EmulatorGuard.checkIsEmulator(DeviceProperties(model = "sdk_gphone_arm64")))
        assertTrue("manufacturer 'Genymotion' must trigger", EmulatorGuard.checkIsEmulator(DeviceProperties(manufacturer = "Genymotion")))
        assertTrue("fingerprint starting with 'generic' must trigger", EmulatorGuard.checkIsEmulator(DeviceProperties(fingerprint = "generic_x86")))
        assertTrue("board containing 'ranchu' must trigger", EmulatorGuard.checkIsEmulator(DeviceProperties(board = "ranchu_board")))
        assertTrue("board containing 'goldfish' must trigger", EmulatorGuard.checkIsEmulator(DeviceProperties(board = "goldfish_x86")))
    }

    // ==========================================
    // 5. Tightened Product String Matching & Edge Cases
    // ==========================================

    @Test
    fun checkIsEmulator_tightenedProductMatching() {
        // Valid emulator prefixes
        assertTrue("product 'sdk_gphone' must match", EmulatorGuard.checkIsEmulator(DeviceProperties(product = "sdk_gphone_x86")))
        assertTrue("product 'sdk_x86' must match", EmulatorGuard.checkIsEmulator(DeviceProperties(product = "sdk_x86")))
        assertTrue("product exact 'sdk' must match", EmulatorGuard.checkIsEmulator(DeviceProperties(product = "sdk")))
        assertTrue("product exact 'google_sdk' must match", EmulatorGuard.checkIsEmulator(DeviceProperties(product = "google_sdk")))
        assertTrue("product containing 'emulator' must match", EmulatorGuard.checkIsEmulator(DeviceProperties(product = "my_custom_emulator_v2")))

        // Edge case: product starting with "sdk" without delimiter or exact match must NOT trigger
        assertFalse("product 'sdkart' must NOT trigger (avoid overly broad startsWith('sdk'))", EmulatorGuard.checkIsEmulator(DeviceProperties(product = "sdkart")))
        assertFalse("product 'sdkphone' must NOT trigger", EmulatorGuard.checkIsEmulator(DeviceProperties(product = "sdkphone")))
        assertFalse("product 'sdk123' must NOT trigger", EmulatorGuard.checkIsEmulator(DeviceProperties(product = "sdk123")))
    }

    @Test
    fun checkIsEmulator_emptyPropertiesReturnFalse() {
        val empty = DeviceProperties()
        assertFalse("Empty properties must return false", EmulatorGuard.checkIsEmulator(empty))
    }

    @Test
    fun checkIsEmulator_brandGoogleAloneDoesNotTrigger() {
        val googleAlone = DeviceProperties(brand = "google", device = "non_generic_device")
        assertFalse("brand 'google' without generic device must NOT trigger emulator", EmulatorGuard.checkIsEmulator(googleAlone))
    }

    @Test
    fun checkIsEmulator_brandGoogleWithGenericDeviceTriggers() {
        val googleGeneric = DeviceProperties(brand = "google", device = "generic_arm64")
        assertTrue("brand 'google' with device 'generic_arm64' must trigger emulator", EmulatorGuard.checkIsEmulator(googleGeneric))
    }

    // ==========================================
    // 6. Map-Based Overload Verification
    // ==========================================

    @Test
    fun checkIsEmulator_mapOverloadWorks() {
        val emulatorMap = mapOf(
            "HARDWARE" to "ranchu",
            "MODEL" to "sdk_gphone_x86"
        )
        assertTrue("Map overload must recognize emulator properties", EmulatorGuard.checkIsEmulator(emulatorMap))

        val physicalMap = mapOf(
            "hardware" to "samsungexynos7870",
            "model" to "SM-G610F",
            "brand" to "samsung",
            "device" to "on7xelte"
        )
        assertFalse("Map overload must recognize physical device properties", EmulatorGuard.checkIsEmulator(physicalMap))
    }
}
