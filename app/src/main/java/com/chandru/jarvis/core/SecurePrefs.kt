package com.chandru.jarvis.core

import android.content.Context
import android.content.SharedPreferences

class SecurePrefs(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("chandru_jarvis_prefs", Context.MODE_PRIVATE)

    fun saveApiKey(value: String) = putString("api_key", value)
    fun getApiKey(defaultValue: String = ""): String = getString("api_key", defaultValue)

    fun saveModel(value: String) = putString("model", value)
    fun getModel(defaultValue: String = "gemini-2.5-flash"): String = getString("model", defaultValue)

    fun saveLanguage(value: String) = putString("language", value)
    fun getLanguage(defaultValue: String = "ta-IN"): String = getString("language", defaultValue)

    fun putString(key: String, value: String) {
        prefs.edit().putString(key, value).apply()
    }

    fun getString(key: String, defaultValue: String = ""): String {
        return prefs.getString(key, defaultValue) ?: defaultValue
    }

    fun putBoolean(key: String, value: Boolean) {
        prefs.edit().putBoolean(key, value).apply()
    }

    fun getBoolean(key: String, defaultValue: Boolean = false): Boolean {
        return prefs.getBoolean(key, defaultValue)
    }

    fun clear() {
        prefs.edit().clear().apply()
    }
}
