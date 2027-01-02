package com.chandru.jarvis.ai

import com.chandru.jarvis.core.AssistantLanguage

data class ChatTurn(
    val role: String, // "user" or "model"
    val text: String
)

interface AIProvider {
    val name: String
    suspend fun generateReply(
        apiKey: String,
        model: String,
        language: AssistantLanguage,
        history: List<ChatTurn>,
        userPrompt: String,
        screenContext: String? = null,
        screenshotBase64: String? = null
    ): Result<String>
}
