package com.slate.widgets.data

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

/**
 * Android Keystore-backed secret vault.
 * Secrets (AI API keys, widget API tokens) are never exported inside .slate or .slate-backup.zip files.
 */
class SlateSecretVault(context: Context) {

    private val prefs: SharedPreferences = runCatching {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        EncryptedSharedPreferences.create(
            context,
            "slate_secret_vault",
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }.getOrElse {
        // Fallback only if Keystore is unavailable on a broken emulator image
        context.getSharedPreferences("slate_secret_vault_fallback", Context.MODE_PRIVATE)
    }

    fun putSecret(key: String, value: String) {
        prefs.edit().putString(key, value).apply()
    }

    fun getSecret(key: String): String? = prefs.getString(key, null)

    fun removeSecret(key: String) {
        prefs.edit().remove(key).apply()
    }

    fun hasSecret(key: String): Boolean = !getSecret(key).isNullOrBlank()

    fun getAiApiKey(provider: String): String = getSecret("ai_key_$provider").orEmpty()

    fun setAiApiKey(provider: String, apiKey: String) {
        if (apiKey.isBlank()) removeSecret("ai_key_$provider")
        else putSecret("ai_key_$provider", apiKey.trim())
    }
}
