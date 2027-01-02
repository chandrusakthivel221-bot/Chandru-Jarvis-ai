package com.chandru.jarvis.core

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

class SecurePrefs(context: Context) {

    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val prefs = EncryptedSharedPreferences.create(
        context,
        "chandru_jarvis_secure_prefs",
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_GCM,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    fun saveApiKey(key: String) {
        prefs.edit().putString("gemini_api_key", key.trim()).apply()
    }

    fun getApiKey(): String = prefs.getString("gemini_api_key", "").orEmpty()

    fun saveModel(model: String) {
        prefs.edit().putString("gemini_model", model.trim()).apply()
    }

    fun getModel(): String = prefs.getString("gemini_model", "gemini-2.5-flash").orEmpty()

    fun saveLanguage(lang: AssistantLanguage) {
        prefs.edit().putString("language", lang.name).apply()
    }

    fun getLanguage(): AssistantLanguage {
        val raw = prefs.getString("language", AssistantLanguage.AUTO.name)
        return runCatching { AssistantLanguage.valueOf(raw ?: "AUTO") }
            .getOrDefault(AssistantLanguage.AUTO)
    }
}
