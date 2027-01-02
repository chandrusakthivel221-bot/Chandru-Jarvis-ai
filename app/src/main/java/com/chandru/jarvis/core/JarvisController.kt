package com.chandru.jarvis.core

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.BatteryManager
import android.provider.Settings
import com.chandru.jarvis.actions.ActionExecutor
import com.chandru.jarvis.actions.ActionOutcome
import com.chandru.jarvis.actions.AppLauncher
import com.chandru.jarvis.actions.SystemControl
import com.chandru.jarvis.ai.AIProvider
import com.chandru.jarvis.ai.CommandParser
import com.chandru.jarvis.ai.ConversationMemory
import com.chandru.jarvis.ai.GeminiProvider
import com.chandru.jarvis.ai.JarvisAction
import com.chandru.jarvis.service.FloatingOrbService
import com.chandru.jarvis.service.JarvisAccessibilityService
import com.chandru.jarvis.voice.VoiceRecognizer
import com.chandru.jarvis.voice.VoiceSpeaker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class JarvisUiState(
    val modeState: JarvisModeState = JarvisModeState.IDLE,
    val language: AssistantLanguage = AssistantLanguage.AUTO,
    val apiKey: String = "",
    val modelName: String = "gemini-2.5-flash",
    val partialSpeech: String = "",
    val lastReply: String = "I am listening, Chandru.",
    val recentCommands: List<CommandLogItem> = emptyList(),
    val pendingConfirmation: PendingConfirmation? = null,
    val overlayGranted: Boolean = false,
    val accessibilityEnabled: Boolean = false,
    val orbRunning: Boolean = false,
    val batteryPercent: Int = 0,
    val statusBanner: String = "Ready"
)

class JarvisController(
    private val context: Context,
    private val scope: CoroutineScope,
    private val aiProvider: AIProvider = GeminiProvider()
) {
    private val prefs = SecurePrefs(context)
    private val memory = ConversationMemory(maxTurns = 16)

    private val _uiState = MutableStateFlow(
        JarvisUiState(
            language = prefs.getLanguage(),
            apiKey = prefs.getApiKey(),
            modelName = prefs.getModel(),
            overlayGranted = Settings.canDrawOverlays(context),
            accessibilityEnabled = JarvisAccessibilityService.isEnabled(),
            batteryPercent = readBatteryPercent()
        )
    )
    val uiState: StateFlow<JarvisUiState> = _uiState.asStateFlow()

    private val speaker = VoiceSpeaker(
        context = context,
        onSpeakingStart = {
            _uiState.update { it.copy(modeState = JarvisModeState.SPEAKING) }
        },
        onSpeakingDone = {
            _uiState.update {
                if (it.modeState == JarvisModeState.SPEAKING) {
                    it.copy(modeState = JarvisModeState.IDLE)
                } else it
            }
        }
    )

    private val recognizer = VoiceRecognizer(
        context = context,
        onListeningStarted = {
            _uiState.update {
                it.copy(modeState = JarvisModeState.LISTENING, statusBanner = "Listening...")
            }
        },
        onPartialResult = { partial ->
            _uiState.update { it.copy(partialSpeech = partial) }
        },
        onFinalResult = { text ->
            _uiState.update { it.copy(partialSpeech = "") }
            submitCommand(text)
        },
        onError = { err ->
            _uiState.update {
                it.copy(modeState = JarvisModeState.IDLE, statusBanner = err)
            }
        }
    )

    fun refreshPermissionsAndStatus() {
        _uiState.update {
            it.copy(
                overlayGranted = Settings.canDrawOverlays(context),
                accessibilityEnabled = JarvisAccessibilityService.isEnabled(),
                batteryPercent = readBatteryPercent()
            )
        }
    }

    fun saveSettings(apiKey: String, model: String, language: AssistantLanguage) {
        prefs.saveApiKey(apiKey)
        prefs.saveModel(model.ifBlank { "gemini-2.5-flash" })
        prefs.saveLanguage(language)
        _uiState.update {
            it.copy(
                apiKey = apiKey.trim(),
                modelName = model.ifBlank { "gemini-2.5-flash" },
                language = language,
                statusBanner = "Settings saved"
            )
        }
    }

    fun startVoiceListening() {
        val lang = _uiState.value.language
        recognizer.startListening(lang)
    }

    fun stopVoiceListening() {
        recognizer.stopListening()
        _uiState.update { it.copy(modeState = JarvisModeState.IDLE, statusBanner = "Stopped") }
    }

    fun submitCommand(command: String, includeScreenContext: Boolean = false) {
        val clean = command.trim()
        if (clean.isEmpty()) return

        addLog(clean, "Running")
        _uiState.update {
            it.copy(
                modeState = JarvisModeState.THINKING,
                statusBanner = "Thinking..."
            )
        }

        val screenText = if (includeScreenContext) {
            JarvisAccessibilityService.instance?.extractCurrentScreenText()
        } else {
            null
        }

        val stateSnapshot = _uiState.value
        val historySnapshot = memory.snapshot()

        scope.launch {
            val result = aiProvider.generateReply(
                apiKey = stateSnapshot.apiKey,
                model = stateSnapshot.modelName,
                language = stateSnapshot.language,
                history = historySnapshot,
                userPrompt = clean,
                screenContext = screenText
            )

            result.fold(
                onSuccess = { raw ->
                    memory.addUserMessage(clean)
                    memory.addAssistantMessage(raw)

                    val parsed = CommandParser.parse(raw)
                    _uiState.update {
                        it.copy(
                            modeState = JarvisModeState.PROCESSING,
                            lastReply = parsed.spokenReply,
                            statusBanner = "Processing action..."
                        )
                    }

                    handleParsedAction(parsed.action)
                    speaker.speak(parsed.spokenReply, stateSnapshot.language)
                },
                onFailure = { err ->
                    val msg = err.message ?: "AI error"
                    _uiState.update {
                        it.copy(
                            modeState = JarvisModeState.IDLE,
                            lastReply = msg,
                            statusBanner = "Error"
                        )
                    }
                }
            )
        }
    }

    fun understandCurrentScreen() {
        val screenText = JarvisAccessibilityService.instance?.extractCurrentScreenText().orEmpty()
        if (screenText.isBlank()) {
            val msg = "Accessibility Service off-la irukku. Settings-la enable pannunga."
            _uiState.update { it.copy(lastReply = msg, statusBanner = msg) }
            speaker.speak(msg, _uiState.value.language)
            return
        }
        submitCommand(
            command = "Explain what is currently shown on my phone screen in short.",
            includeScreenContext = true
        )
    }

    fun openAppDirect(appName: String) {
        addLog("Open $appName", "Done")
        AppLauncher.openApp(context, appName).onFailure { err ->
            _uiState.update { it.copy(statusBanner = err.message ?: "App error") }
        }
    }

    fun openSettingsDirect(section: String) {
        SystemControl.openSettingsSection(context, section)
    }

    fun requestOverlayPermission() {
        val intent = Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:${context.packageName}")
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }

    fun requestAccessibilityPermission() {
        val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }

    fun toggleFloatingOrb() {
        if (!Settings.canDrawOverlays(context)) {
            requestOverlayPermission()
            return
        }
        val intent = Intent(context, FloatingOrbService::class.java)
        if (_uiState.value.orbRunning) {
            context.stopService(intent)
            _uiState.update { it.copy(orbRunning = false, statusBanner = "Orb stopped") }
        } else {
            context.startForegroundService(intent)
            _uiState.update { it.copy(orbRunning = true, statusBanner = "Orb active") }
        }
    }

    fun confirmPendingAction() {
        val pending = _uiState.value.pendingConfirmation ?: return
        _uiState.update { it.copy(pendingConfirmation = null) }
        val action = when (pending.actionType) {
            "OPEN_SETTINGS" -> JarvisAction.OpenSettings(pending.target)
            else -> JarvisAction.None
        }
        ActionExecutor.execute(context, action, confirmed = true)
    }

    fun dismissPendingAction() {
        _uiState.update { it.copy(pendingConfirmation = null) }
    }

    fun clearMemory() {
        memory.clear()
        _uiState.update { it.copy(statusBanner = "Memory cleared") }
    }

    private fun handleParsedAction(action: JarvisAction) {
        when (val outcome = ActionExecutor.execute(context, action)) {
            is ActionOutcome.Completed -> {
                _uiState.update {
                    it.copy(
                        statusBanner = outcome.message.ifBlank { "Completed" }
                    )
                }
            }
            is ActionOutcome.NeedsConfirmation -> {
                _uiState.update {
                    it.copy(pendingConfirmation = outcome.confirmation)
                }
            }
            is ActionOutcome.Failed -> {
                _uiState.update { it.copy(statusBanner = outcome.reason) }
            }
        }
    }

    private fun addLog(command: String, status: String) {
        val now = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
        val item = CommandLogItem(command = command, timestamp = now, status = status)
        _uiState.update { state ->
            val updated = (listOf(item) + state.recentCommands).take(15)
            state.copy(recentCommands = updated)
        }
    }

    private fun readBatteryPercent(): Int {
        val bm = context.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager
        val pct = bm?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY) ?: -1
        return if (pct >= 0) pct else 0
    }

    fun shutdown() {
        recognizer.stopListening()
        speaker.shutdown()
    }
}
