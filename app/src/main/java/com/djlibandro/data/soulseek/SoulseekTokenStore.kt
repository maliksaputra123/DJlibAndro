package com.djlibandro.data.soulseek

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.net.URI
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

interface SoulseekConfigStore {
    fun getHostUrl(): String
    fun getApiKey(): String
    fun saveConfig(hostUrl: String, apiKey: String)
}

/**
 * PRD §18B U14 & §17-R10: Stores slskd LAN host & API key encrypted via AndroidKeyStore AES-GCM
 * in app-private storage (never in git, docs, or synced folders).
 */
class EncryptedSoulseekTokenStore(context: Context) : SoulseekConfigStore {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun getHostUrl(): String =
        prefs.getString(KEY_HOST_URL, DEFAULT_HOST_URL)?.trim().orEmpty().ifEmpty { DEFAULT_HOST_URL }

    override fun getApiKey(): String {
        val enc = prefs.getString(KEY_API_KEY_ENC, null) ?: return ""
        return runCatching { decrypt(enc) }.getOrDefault("")
    }

    override fun saveConfig(hostUrl: String, apiKey: String) {
        val cleanHost = hostUrl.trim().trimEnd('/')
        require(isAllowedPrivateHostUrl(cleanHost)) {
            "Host must be a private LAN or Tailscale IP (e.g. http://192.168.0.103:5030)"
        }
        val editor = prefs.edit().putString(KEY_HOST_URL, cleanHost)
        val cleanKey = apiKey.trim()
        if (cleanKey.isNotEmpty()) {
            editor.putString(KEY_API_KEY_ENC, encrypt(cleanKey))
        }
        editor.apply()
    }

    private fun getOrCreateKey(): SecretKey {
        val ks = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        (ks.getKey(KEY_ALIAS, null) as? SecretKey)?.let { return it }
        val gen = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
        gen.init(
            KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build()
        )
        return gen.generateKey()
    }

    private fun encrypt(plain: String): String {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey())
        val iv = cipher.iv
        val ct = cipher.doFinal(plain.toByteArray(Charsets.UTF_8))
        val combined = ByteArray(1 + iv.size + ct.size)
        combined[0] = iv.size.toByte()
        System.arraycopy(iv, 0, combined, 1, iv.size)
        System.arraycopy(ct, 0, combined, 1 + iv.size, ct.size)
        return Base64.encodeToString(combined, Base64.NO_WRAP)
    }

    private fun decrypt(encoded: String): String {
        val combined = Base64.decode(encoded, Base64.NO_WRAP)
        if (combined.size < 2) return ""
        val ivLen = combined[0].toInt() and 0xFF
        val iv = combined.copyOfRange(1, 1 + ivLen)
        val ct = combined.copyOfRange(1 + ivLen, combined.size)
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, getOrCreateKey(), GCMParameterSpec(128, iv))
        return String(cipher.doFinal(ct), Charsets.UTF_8)
    }

    companion object {
        const val DEFAULT_HOST_URL = "http://192.168.0.103:5030"
        private const val PREFS_NAME = "djlib_soulseek_secure_prefs"
        private const val KEY_HOST_URL = "slskd_host_url"
        private const val KEY_API_KEY_ENC = "slskd_api_key_enc"
        private const val ANDROID_KEYSTORE = "AndroidKeyStore"
        private const val KEY_ALIAS = "djlibandro_slskd_token_v1"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"

        /** PRD §18B U14: Only allow loopback, private RFC1918 LAN IPs, or Tailscale 100.64.0.0/10. */
        fun isAllowedPrivateHostUrl(url: String): Boolean {
            val uri = runCatching { URI(url) }.getOrNull() ?: return false
            if (uri.scheme != "http" && uri.scheme != "https") return false
            val host = uri.host?.lowercase() ?: return false
            if (host == "localhost" || host == "127.0.0.1" || host == "::1" || host == "[::1]") return true
            val parts = host.split(".")
            if (parts.size != 4) return false
            val octets = parts.map { it.toIntOrNull() ?: return false }
            if (octets.any { it !in 0..255 }) return false
            val (a, b) = octets[0] to octets[1]
            return a == 10 ||
                (a == 192 && b == 168) ||
                (a == 172 && b in 16..31) ||
                (a == 100 && b in 64..127)
        }
    }
}
