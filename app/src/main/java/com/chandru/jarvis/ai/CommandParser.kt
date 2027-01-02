package com.chandru.jarvis.ai

sealed class JarvisAction {
    data class OpenApp(val appName: String) : JarvisAction()
    data class SetBrightness(val percent: Int) : JarvisAction()
    data class OpenSettings(val section: String) : JarvisAction()
    data object TakeScreenshot : JarvisAction()
    data object ReadScreen : JarvisAction()
    data object None : JarvisAction()
}

data class ParsedBrainOutput(
    val spokenReply: String,
    val action: JarvisAction,
    val needsConfirmation: Boolean = false
)

object CommandParser {

    fun parse(rawResponse: String): ParsedBrainOutput {
        val clean = rawResponse.trim()
        val actionLine = clean.lineSequence()
            .firstOrNull { it.startsWith("ACTION:", ignoreCase = true) }

        val replyText = clean.lineSequence()
            .filterNot { it.startsWith("ACTION:", ignoreCase = true) }
            .joinToString("\n")
            .trim()
            .ifEmpty { clean }

        if (actionLine == null) {
            return ParsedBrainOutput(spokenReply = replyText, action = JarvisAction.None)
        }

        val payload = actionLine.substringAfter(":", "").trim()
        val parts = payload.split("|").map { it.trim() }
        val type = parts.firstOrNull()?.uppercase().orEmpty()
        val arg = parts.getOrNull(1).orEmpty()

        return when (type) {
            "OPEN_APP" -> ParsedBrainOutput(
                spokenReply = replyText,
                action = JarvisAction.OpenApp(arg)
            )
            "BRIGHTNESS" -> {
                val pct = arg.filter { it.isDigit() }.toIntOrNull()?.coerceIn(0, 100) ?: 80
                ParsedBrainOutput(
                    spokenReply = replyText,
                    action = JarvisAction.SetBrightness(pct)
                )
            }
            "OPEN_SETTINGS" -> ParsedBrainOutput(
                spokenReply = replyText,
                action = JarvisAction.OpenSettings(arg)
            )
            "SCREENSHOT" -> ParsedBrainOutput(
                spokenReply = replyText,
                action = JarvisAction.TakeScreenshot
            )
            "READ_SCREEN" -> ParsedBrainOutput(
                spokenReply = replyText,
                action = JarvisAction.ReadScreen
            )
            else -> ParsedBrainOutput(spokenReply = replyText, action = JarvisAction.None)
        }
    }
}
