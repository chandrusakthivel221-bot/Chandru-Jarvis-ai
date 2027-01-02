package com.chandru.jarvis.ai

import com.chandru.jarvis.core.AssistantLanguage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class GeminiProvider(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(25, TimeUnit.SECONDS)
        .readTimeout(45, TimeUnit.SECONDS)
        .build()
) : AIProvider {

    override val name: String = "Gemini"

    override suspend fun generateReply(
        apiKey: String,
        model: String,
        language: AssistantLanguage,
        history: List<ChatTurn>,
        userPrompt: String,
        screenContext: String?,
        screenshotBase64: String?
    ): Result<String> = withContext(Dispatchers.IO) {
        if (apiKey.isBlank()) {
            return@withContext Result.failure(
                IllegalStateException("Gemini API Key set pannala. Settings-la key podunga.")
            )
        }

        val safeModel = model.ifBlank { "gemini-2.5-flash" }
        val url = "https://generativelanguage.googleapis.com/v1beta/models/$safeModel:generateContent?key=$apiKey"

        val systemInstruction = buildSystemPrompt(language, screenContext)

        val contentsArray = JSONArray()
        for (turn in history) {
            val turnObj = JSONObject()
                .put("role", if (turn.role == "model") "model" else "user")
                .put(
                    "parts",
                    JSONArray().put(JSONObject().put("text", turn.text))
                )
            contentsArray.put(turnObj)
        }

        val currentParts = JSONArray().put(JSONObject().put("text", userPrompt))
        if (!screenshotBase64.isNullOrBlank()) {
            currentParts.put(
                JSONObject().put(
                    "inline_data",
                    JSONObject()
                        .put("mime_type", "image/jpeg")
                        .put("data", screenshotBase64)
                )
            )
        }

        contentsArray.put(
            JSONObject()
                .put("role", "user")
                .put("parts", currentParts)
        )

        val rootJson = JSONObject()
            .put(
                "system_instruction",
                JSONObject().put(
                    "parts",
                    JSONArray().put(JSONObject().put("text", systemInstruction))
                )
            )
            .put("contents", contentsArray)

        val body = rootJson.toString().toRequestBody("application/json; charset=utf-8".toMediaType())
        val request = Request.Builder()
            .url(url)
            .post(body)
            .build()

        runCatching {
            client.newCall(request).execute().use { response ->
                val responseBody = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    error("Gemini API error (${response.code}): $responseBody")
                }
                extractText(responseBody)
            }
        }
    }

    private fun buildSystemPrompt(language: AssistantLanguage, screenContext: String?): String {
        val langRule = when (language) {
            AssistantLanguage.TAMIL -> "Reply naturally in Tamil."
            AssistantLanguage.ENGLISH -> "Reply naturally in clear English."
            AssistantLanguage.AUTO -> "Match the user's language (Tamil or English, natural and concise)."
        }

        val screenInfo = if (!screenContext.isNullOrBlank()) {
            "\nCurrent visible screen text:\n$screenContext"
        } else {
            ""
        }

        return """
            You are CHANDRU JARVIS AI, a personal Android assistant for Chandru.
            $langRule
            Keep spoken replies short, helpful, and conversational.
            Never bypass Android security, authentication, or banking/payment screens.
            If a device action is requested, append at most ONE line at the end:
            ACTION: OPEN_APP|<app_name>
            ACTION: BRIGHTNESS|<0-100>
            ACTION: OPEN_SETTINGS|<wifi|bluetooth|display|accessibility>
            ACTION: SCREENSHOT
            ACTION: READ_SCREEN
            $screenInfo
        """.trimIndent()
    }

    private fun extractText(jsonStr: String): String {
        val root = JSONObject(jsonStr)
        val candidates = root.optJSONArray("candidates") ?: return "No response"
        val first = candidates.optJSONObject(0) ?: return "No response"
        val content = first.optJSONObject("content") ?: return "No response"
        val parts = content.optJSONArray("parts") ?: return "No response"

        val sb = StringBuilder()
        for (i in 0 until parts.length()) {
            val part = parts.optJSONObject(i)
            val text = part?.optString("text").orEmpty()
            if (text.isNotBlank()) {
                if (sb.isNotEmpty()) sb.append("\n")
                sb.append(text)
            }
        }
        return sb.toString().ifBlank { "No response" }
    }
}
