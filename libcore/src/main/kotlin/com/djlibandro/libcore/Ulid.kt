package com.djlibandro.libcore

import java.security.SecureRandom

object Ulid {
    private const val CROCKFORD = "0123456789ABCDEFGHJKMNPQRSTVWXYZ"
    private val rng = SecureRandom()

    fun generate(nowMs: Long = System.currentTimeMillis()): String {
        val out = CharArray(26)
        var v = nowMs
        for (i in 9 downTo 0) {
            out[i] = CROCKFORD[(v and 0x1FL).toInt()]
            v = v ushr 5
        }
        for (i in 10 until 26) {
            out[i] = CROCKFORD[rng.nextInt(32)]
        }
        return String(out)
    }
}
