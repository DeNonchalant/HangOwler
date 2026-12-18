package com.hangowler.nativebeta

import java.nio.ByteBuffer
import java.security.SecureRandom
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.Mac
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64

/**
 * RFC 6238 TOTP primitives for HangOwler's App Lock second-factor flow.
 *
 * The caller is responsible for protecting the returned Base32 secret with Android Keystore
 * encryption. Never persist this secret in ordinary SharedPreferences or logs.
 */
internal object HangOwlerTotp {
    private const val BASE32 = "ABCDEFGHIJKLMNOPQRSTUVWXYZ234567"
    private const val PERIOD_SECONDS = 30L
    private const val KEYSTORE_ALIAS = "hangowler_app_lock_totp_v1"
    private const val SECRET_CIPHERTEXT_KEY = "app_lock_totp_ciphertext"
    private const val SECRET_IV_KEY = "app_lock_totp_iv"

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


    /** Encrypts a TOTP secret with an Android Keystore AES-256-GCM key before persistence. */
    fun saveSecret(context: android.content.Context, secret: String) {
        decodeBase32(secret)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, keystoreKey())
        val ciphertext = cipher.doFinal(secret.toByteArray(Charsets.UTF_8))
        context.getSharedPreferences("hangowler_security_preferences", android.content.Context.MODE_PRIVATE)
            .edit()
            .putString(SECRET_CIPHERTEXT_KEY, Base64.encodeToString(ciphertext, Base64.NO_WRAP))
            .putString(SECRET_IV_KEY, Base64.encodeToString(cipher.iv, Base64.NO_WRAP))
            .apply()
    }

    /** Returns the decrypted secret only in memory; plaintext is never written to preferences. */
    fun loadSecret(context: android.content.Context): String? {
        val prefs = context.getSharedPreferences("hangowler_security_preferences", android.content.Context.MODE_PRIVATE)
        val encrypted = prefs.getString(SECRET_CIPHERTEXT_KEY, null) ?: return null
        val ivText = prefs.getString(SECRET_IV_KEY, null) ?: return null
        return try {
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, keystoreKey(), GCMParameterSpec(128, Base64.decode(ivText, Base64.NO_WRAP)))
            cipher.doFinal(Base64.decode(encrypted, Base64.NO_WRAP)).toString(Charsets.UTF_8).also(::decodeBase32)
        } catch (_: Exception) {
            null
        }
    }

    fun clearSecret(context: android.content.Context) {
        context.getSharedPreferences("hangowler_security_preferences", android.content.Context.MODE_PRIVATE)
            .edit().remove(SECRET_CIPHERTEXT_KEY).remove(SECRET_IV_KEY).apply()
        try {
            val store = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
            if (store.containsAlias(KEYSTORE_ALIAS)) store.deleteEntry(KEYSTORE_ALIAS)
        } catch (_: Exception) { /* A missing key is already equivalent to a cleared factor. */ }
    }

    private fun keystoreKey(): java.security.Key {
        val store = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        val existing = store.getKey(KEYSTORE_ALIAS, null)
        if (existing != null) return existing
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        generator.init(
            KeyGenParameterSpec.Builder(
                KEYSTORE_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            ).setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .setRandomizedEncryptionRequired(true)
                .build()
        )
        return generator.generateKey()
    }

    /**
     * Returns the matched 30-second counter, accepting the current step and a bounded
     * adjacent window for clock drift. A counter (rather than a boolean) lets callers
     * reject reuse of an already accepted authenticator code.
     */
    fun matchingTimeStep(secret: String, candidate: String, unixTimeSeconds: Long, window: Int = 1): Long? {
        if (candidate.length != 6 || !candidate.all(Char::isDigit) || window !in 0..2) return null
        if (unixTimeSeconds < 0) return null
        val currentCounter = unixTimeSeconds / PERIOD_SECONDS
        for (offset in -window..window) {
            val counter = currentCounter + offset
            if (counter < 0) continue
            if (constantTimeEquals(code(secret, counter * PERIOD_SECONDS), candidate)) return counter
        }
        return null
    }

    /** Non-consuming validation for first-time enrollment only. */
    fun verify(secret: String, candidate: String, unixTimeSeconds: Long, window: Int = 1): Boolean =
        matchingTimeStep(secret, candidate, unixTimeSeconds, window) != null

    /**
     * Validates and atomically consumes a time step so the same TOTP cannot unlock twice.
     * This is local-device replay protection; the accepted counter is not synced to a server.
     */
    fun verifyAndConsume(
        context: android.content.Context,
        secret: String,
        candidate: String,
        unixTimeSeconds: Long,
        window: Int = 1
    ): Boolean {
        val matchedCounter = matchingTimeStep(secret, candidate, unixTimeSeconds, window) ?: return false
        val prefs = context.getSharedPreferences("hangowler_security_preferences", android.content.Context.MODE_PRIVATE)
        synchronized(this) {
            val lastAccepted = prefs.getLong("app_lock_totp_last_accepted_counter", -1L)
            if (matchedCounter <= lastAccepted) return false
            return prefs.edit().putLong("app_lock_totp_last_accepted_counter", matchedCounter).commit()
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
