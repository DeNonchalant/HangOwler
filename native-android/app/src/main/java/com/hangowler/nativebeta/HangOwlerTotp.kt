package com.hangowler.nativebeta

import java.nio.ByteBuffer
import java.security.SecureRandom
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

/**
 * RFC 6238 TOTP primitives for HangOwler's App Lock second-factor flow.
 *
 * The caller is responsible for protecting the returned Base32 secret with Android Keystore
 * encryption. Never persist this secret in ordinary SharedPreferences or logs.
 */
internal object HangOwlerTotp {
    private const val BASE32 = "ABCDEFGHIJKLMNOPQRSTUVWXYZ234567"
    private const val PERIOD_SECONDS = 30L

    fun generateSecret(byteCount: Int = 20): String {
        require(byteCount in 16..64) { "TOTP secret must contain 16–64 random bytes." }
        val bytes = ByteArray(byteCount).also(SecureRandom()::nextBytes)
        return encodeBase32(bytes)
    }

    fun encodeBase32(bytes: ByteArray): String {
        require(bytes.isNotEmpty()) { "Secret cannot be empty." }
        val output = StringBuilder()
        var buffer = 0
        var bitsLeft = 0
        for (byte in bytes) {
            buffer = (buffer shl 8) or (byte.toInt() and 0xff)
            bitsLeft += 8
            while (bitsLeft >= 5) {
                bitsLeft -= 5
                output.append(BASE32[(buffer shr bitsLeft) and 31])
            }
        }
        if (bitsLeft > 0) output.append(BASE32[(buffer shl (5 - bitsLeft)) and 31])
        return output.toString()
    }

    fun decodeBase32(secret: String): ByteArray {
        val normalized = secret.uppercase().replace("=", "").replace(" ", "")
        require(normalized.isNotEmpty() && normalized.all { it in BASE32 }) { "Invalid Base32 secret." }
        val output = ArrayList<Byte>()
        var buffer = 0
        var bitsLeft = 0
        for (char in normalized) {
            buffer = (buffer shl 5) or BASE32.indexOf(char)
            bitsLeft += 5
            if (bitsLeft >= 8) {
                bitsLeft -= 8
                output.add(((buffer shr bitsLeft) and 0xff).toByte())
            }
        }
        return output.toByteArray()
    }

    fun code(secret: String, unixTimeSeconds: Long, digits: Int = 6): String {
        require(digits in 6..8) { "TOTP digits must be between 6 and 8." }
        require(unixTimeSeconds >= 0) { "Time cannot be negative." }
        val key = decodeBase32(secret)
        val counter = unixTimeSeconds / PERIOD_SECONDS
        val message = ByteBuffer.allocate(8).putLong(counter).array()
        val mac = Mac.getInstance("HmacSHA1")
        mac.init(SecretKeySpec(key, "HmacSHA1"))
        val hash = mac.doFinal(message)
        val offset = hash.last().toInt() and 0x0f
        val binary = ((hash[offset].toInt() and 0x7f) shl 24) or
            ((hash[offset + 1].toInt() and 0xff) shl 16) or
            ((hash[offset + 2].toInt() and 0xff) shl 8) or
            (hash[offset + 3].toInt() and 0xff)
        val modulus = if (digits == 6) 1_000_000 else 100_000_000
        return (binary % modulus).toString().padStart(digits, '0')
    }

    /** Accepts the current 30-second step and one adjacent step on either side for clock drift. */
    fun verify(secret: String, candidate: String, unixTimeSeconds: Long, window: Int = 1): Boolean {
        if (candidate.length != 6 || !candidate.all(Char::isDigit) || window !in 0..2) return false
        if (unixTimeSeconds < 0) return false
        return (-window..window).any { step ->
            val adjusted = unixTimeSeconds + step * PERIOD_SECONDS
            adjusted >= 0 && constantTimeEquals(code(secret, adjusted), candidate)
        }
    }

    fun provisioningUri(secret: String, account: String, issuer: String = "HangOwler"): String {
        require(account.isNotBlank() && account.length <= 254) { "Account label is invalid." }
        require(issuer.isNotBlank() && issuer.length <= 64) { "Issuer is invalid." }
        val label = java.net.URLEncoder.encode("$issuer:$account", Charsets.UTF_8.name())
        val encodedIssuer = java.net.URLEncoder.encode(issuer, Charsets.UTF_8.name())
        return "otpauth://totp/$label?secret=$secret&issuer=$encodedIssuer&algorithm=SHA1&digits=6&period=30"
    }

    private fun constantTimeEquals(expected: String, actual: String): Boolean {
        if (expected.length != actual.length) return false
        var difference = 0
        for (index in expected.indices) difference = difference or (expected[index].code xor actual[index].code)
        return difference == 0
    }
}
