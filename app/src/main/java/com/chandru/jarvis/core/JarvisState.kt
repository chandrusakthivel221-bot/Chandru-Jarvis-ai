package com.chandru.jarvis.core

enum class JarvisModeState {
    IDLE,
    LISTENING,
    THINKING,
    PROCESSING,
    SPEAKING
}

enum class AssistantLanguage(val sttTag: String, val label: String) {
    AUTO("ta-IN", "Tamil / English"),
    TAMIL("ta-IN", "தமிழ்"),
    ENGLISH("en-IN", "English")
}

data class CommandLogItem(
    val command: String,
    val timestamp: String,
    val status: String = "Done"
)

data class PendingConfirmation(
    val title: String,
    val description: String,
    val actionType: String,
    val target: String
)
