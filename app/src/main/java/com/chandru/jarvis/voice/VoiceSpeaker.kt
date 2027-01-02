package com.chandru.jarvis.voice

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.chandru.jarvis.core.AssistantLanguage
import java.util.Locale

class VoiceSpeaker(
    context: Context,
    private val onSpeakingStart: () -> Unit = {},
    private val onSpeakingDone: () -> Unit = {}
) {
    private var isReady = false
    private var pendingText: String? = null
    private var pendingLang: AssistantLanguage = AssistantLanguage.AUTO

    private val tts: TextToSpeech = TextToSpeech(context.applicationContext) { status ->
        if (status == TextToSpeech.SUCCESS) {
            isReady = true
            pendingText?.let { text ->
                pendingText = null
                speak(text, pendingLang)
            }
        }
    }.apply {
        setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                onSpeakingStart()
            }

            override fun onDone(utteranceId: String?) {
                onSpeakingDone()
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                onSpeakingDone()
            }
        })
    }

    fun speak(text: String, language: AssistantLanguage = AssistantLanguage.AUTO) {
        val clean = text.trim()
        if (clean.isEmpty()) return

        if (!isReady) {
            pendingText = clean
            pendingLang = language
            return
        }

        val hasTamilScript = clean.any { it.code in 0x0B80..0x0BFF }
        val locale = when {
            language == AssistantLanguage.ENGLISH -> Locale("en", "IN")
            language == AssistantLanguage.TAMIL || hasTamilScript -> Locale("ta", "IN")
            else -> Locale("en", "IN")
        }

        val langResult = tts.setLanguage(locale)
        if (langResult == TextToSpeech.LANG_MISSING_DATA || langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
            tts.language = Locale.US
        }

        val utteranceId = "jarvis_${System.currentTimeMillis()}"
        tts.speak(clean, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
    }

    fun stop() {
        tts.stop()
        onSpeakingDone()
    }

    fun shutdown() {
        tts.stop()
        tts.shutdown()
    }
}
