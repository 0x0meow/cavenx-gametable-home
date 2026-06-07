package com.cavenx.launcher.data

import android.content.Context
import android.content.SharedPreferences
import android.util.Base64
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * Stores the manager PIN as a salted PBKDF2 hash inside EncryptedSharedPreferences.
 * The plaintext PIN is never persisted. Default PIN on first run is "1234" — the UI nags the
 * manager to change it (see [isUsingDefaultPin]).
 */
class SecurePrefs(context: Context) {

    private val prefs: SharedPreferences = run {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        EncryptedSharedPreferences.create(
            context,
            "cavenx_secure",
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
        )
    }

    init {
        if (!prefs.contains(KEY_HASH)) {
            writePin(DEFAULT_PIN, isDefault = true)
        }
    }

    fun verifyPin(candidate: String): Boolean {
        val salt = prefs.getString(KEY_SALT, null)?.let { decode(it) } ?: return false
        val stored = prefs.getString(KEY_HASH, null)?.let { decode(it) } ?: return false
        val computed = hash(candidate, salt)
        return constantTimeEquals(stored, computed)
    }

    fun setPin(newPin: String) = writePin(newPin, isDefault = newPin == DEFAULT_PIN)

    fun isUsingDefaultPin(): Boolean = prefs.getBoolean(KEY_IS_DEFAULT, true)

    private fun writePin(pin: String, isDefault: Boolean) {
        val salt = ByteArray(SALT_BYTES).also { SecureRandom().nextBytes(it) }
        prefs.edit()
            .putString(KEY_SALT, encode(salt))
            .putString(KEY_HASH, encode(hash(pin, salt)))
            .putBoolean(KEY_IS_DEFAULT, isDefault)
            .apply()
    }

    private fun hash(pin: String, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(pin.toCharArray(), salt, ITERATIONS, KEY_LENGTH_BITS)
        return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
    }

    private fun constantTimeEquals(a: ByteArray, b: ByteArray): Boolean {
        if (a.size != b.size) return false
        var result = 0
        for (i in a.indices) result = result or (a[i].toInt() xor b[i].toInt())
        return result == 0
    }

    private fun encode(b: ByteArray) = Base64.encodeToString(b, Base64.NO_WRAP)
    private fun decode(s: String) = Base64.decode(s, Base64.NO_WRAP)

    companion object {
        const val DEFAULT_PIN = "1234"
        private const val KEY_SALT = "pin_salt"
        private const val KEY_HASH = "pin_hash"
        private const val KEY_IS_DEFAULT = "pin_is_default"
        private const val SALT_BYTES = 16
        private const val ITERATIONS = 120_000
        private const val KEY_LENGTH_BITS = 256
    }
}
