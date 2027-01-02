package com.chandru.jarvis.core

import android.content.Context

class JarvisController(context: Context) {

    private val securePrefs = SecurePrefs(context)

    fun getLanguage(): String = securePrefs.getLanguage()
    fun saveLanguage(language: String) = securePrefs.saveLanguage(language)

    fun getApiKey(): String = securePrefs.getApiKey()
    fun saveApiKey(apiKey: String) = securePrefs.saveApiKey(apiKey)

    fun getModel(): String = securePrefs.getModel()
    fun saveModel(model: String) = securePrefs.saveModel(model)

    fun handleCommand(command: String): String {
        if (command.isBlank()) return "Empty command"
        return "JARVIS processed: $command"
    }
}
