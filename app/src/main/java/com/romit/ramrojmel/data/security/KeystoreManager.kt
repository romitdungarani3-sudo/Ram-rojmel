package com.romit.ramrojmel.data.security

import android.content.Context
import android.util.Base64
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import java.security.SecureRandom

object KeystoreManager {
    private const val PREF_FILE = "ram_rojmel_secure_prefs"
    private const val KEY_DB_PASS = "db_sqlcipher_pass"
    private const val KEY_FALLBACK_PIN = "fallback_pin"

    private fun getPrefs(context: Context) = EncryptedSharedPreferences.create(
        context,
        PREF_FILE,
        MasterKey.Builder(context).setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build(),
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    fun getDatabasePassphrase(context: Context): ByteArray {
        val prefs = getPrefs(context)
        var encoded = prefs.getString(KEY_DB_PASS, null)
        if (encoded == null) {
            val randomBytes = ByteArray(32)
            SecureRandom().nextBytes(randomBytes)
            encoded = Base64.encodeToString(randomBytes, Base64.NO_WRAP)
            prefs.edit().putString(KEY_DB_PASS, encoded).apply()
        }
        return Base64.decode(encoded, Base64.NO_WRAP)
    }

    fun getPin(context: Context): String = getPrefs(context).getString(KEY_FALLBACK_PIN, "1234") ?: "1234"
}
