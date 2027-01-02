package com.chandru.jarvis

import android.app.ActivityManager
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import android.os.BatteryManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.text.InputType
import android.widget.EditText
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.chandru.jarvis.core.JarvisController
import com.chandru.jarvis.core.JarvisPrefs
import com.chandru.jarvis.service.FloatingOrbService
import com.chandru.jarvis.ui.dashboard.DashboardScreen
import java.util.Locale

class MainActivity : ComponentActivity(), TextToSpeech.OnInitListener {

    private lateinit var controller: JarvisController
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var onSpokenResult: ((String) -> Unit)? = null

    private val speechLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK) {
                val matches = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                val spoken = matches?.firstOrNull()?.trim().orEmpty()
                if (spoken.isNotEmpty()) {
                    onSpokenResult?.invoke(spoken)
                }
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        controller = JarvisController(this)
        tts = TextToSpeech(this, this)

        setContent {
            MaterialTheme {
                Surface {
                    DashboardScreen(
                        onVoiceClick = {
                            startVoiceInput { spoken ->
                                handleCommandWithReply(spoken)
                            }
                        },
                        onSendCommand = { command ->
                            handleCommandWithReply(command)
                        },
                        onOpenSettings = {
                            showSettingsMenuDialog()
                        },
                        onToggleOverlay = {
                            toggleFloatingOrb()
                        }
                    )
                }
            }
        }

        if (intent?.action == FloatingOrbService.ACTION_TRIGGER_VOICE) {
            startVoiceInput { spoken ->
                handleCommandWithReply(spoken)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.action == FloatingOrbService.ACTION_TRIGGER_VOICE) {
            startVoiceInput { spoken ->
                handleCommandWithReply(spoken)
            }
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val tamilRes = tts?.setLanguage(Locale("ta", "IN"))
            if (tamilRes == TextToSpeech.LANG_MISSING_DATA || tamilRes == TextToSpeech.LANG_NOT_SUPPORTED) {
                tts?.language = Locale.ENGLISH
            }
            ttsReady = true
        }
    }

    private fun showSettingsMenuDialog() {
        val currentKey = JarvisPrefs.getGeminiApiKey(this)
        val status = if (currentKey.isNotEmpty()) "Saved" else "Not set"
        val options = arrayOf(
            "Set / Update Gemini API Key ($status)",
            "Clear Gemini API Key",
            "Open Phone Settings"
        )

        AlertDialog.Builder(this)
            .setTitle("JARVIS Settings")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> showGeminiKeyDialog()
                    1 -> {
                        JarvisPrefs.clearGeminiApiKey(this)
                        Toast.makeText(this, "API key cleared", Toast.LENGTH_SHORT).show()
                    }
                    2 -> startActivity(Intent(Settings.ACTION_SETTINGS))
                }
            }
            .setNegativeButton("Close", null)
            .show()
    }

    private fun showGeminiKeyDialog() {
        val density = resources.displayMetrics.density
        val pad = (16 * density).toInt()
        val input = EditText(this).apply {
            hint = "Paste Gemini API Key"
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            setText(JarvisPrefs.getGeminiApiKey(this@MainActivity))
            setPadding(pad, pad, pad, pad)
        }

        AlertDialog.Builder(this)
            .setTitle("Gemini API Key")
            .setView(input)
            .setPositiveButton("Save") { _, _ ->
                val key = input.text.toString().trim()
                if (key.isEmpty()) {
                    JarvisPrefs.clearGeminiApiKey(this)
                    Toast.makeText(this, "API key cleared", Toast.LENGTH_SHORT).show()
                } else {
                    JarvisPrefs.setGeminiApiKey(this, key)
                    Toast.makeText(this, "API key saved", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun startVoiceInput(onResult: (String) -> Unit) {
        onSpokenResult = onResult
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ta-IN")
            putExtra(RecognizerIntent.EXTRA_SUPPORTED_LANGUAGES, arrayOf("ta-IN", "en-IN"))
            putExtra(RecognizerIntent.EXTRA_PROMPT, "CHANDRU JARVIS-டம் பேசு...")
        }
        try {
            speechLauncher.launch(intent)
        } catch (_: Exception) {
            Toast.makeText(this, "Speech recognizer கிடைக்கவில்லை", Toast.LENGTH_SHORT).show()
        }
    }

    private fun handleCommandWithReply(command: String) {
        val lower = command.lowercase(Locale.ROOT)
        val reply = when {
            lower.contains("youtube") || lower.contains("யூடியூப்") -> {
                launchApp("com.google.android.youtube", "YouTube திறக்கிறேன்")
            }
            lower.contains("whatsapp") || lower.contains("வாட்ஸ்அப்") -> {
                launchApp("com.whatsapp", "WhatsApp திறக்கிறேன்")
            }
            lower.contains("settings") || lower.contains("செட்டிங்") -> {
                startActivity(Intent(Settings.ACTION_SETTINGS))
                "Settings திறக்கிறேன்"
            }
            lower.contains("battery") || lower.contains("பேட்டரி") -> {
                val pct = readBatteryPercent()
                "பேட்டரி $pct சதவீதம் இருக்கு"
            }
            lower.contains("ram") || lower.contains("memory") || lower.contains("மெமரி") -> {
                "மெமரி ${readRamSummary()}"
            }
            else -> {
                controller.handleCommand(command)
                "Command அனுப்பப்பட்டது: $command"
            }
        }
        speak(reply)
        Toast.makeText(this, reply, Toast.LENGTH_SHORT).show()
    }

    private fun launchApp(packageName: String, spokenReply: String): String {
        val launchIntent = packageManager.getLaunchIntentForPackage(packageName)
        return if (launchIntent != null) {
            startActivity(launchIntent)
            spokenReply
        } else {
            "இந்த ஆப் போன்ல install ஆகல"
        }
    }

    private fun speak(text: String) {
        if (ttsReady) {
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "jarvis_reply")
        }
    }

    private fun readBatteryPercent(): Int {
        val intent = registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
        return if (level >= 0 && scale > 0) (level * 100) / scale else 0
    }

    private fun readRamSummary(): String {
        val am = getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager ?: return "N/A"
        val info = ActivityManager.MemoryInfo()
        am.getMemoryInfo(info)
        val availGb = info.availMem / (1024.0 * 1024.0 * 1024.0)
        val totalGb = info.totalMem / (1024.0 * 1024.0 * 1024.0)
        return String.format(Locale.US, "%.1f GB / %.1f GB", availGb, totalGb)
    }

    private fun toggleFloatingOrb() {
        if (!Settings.canDrawOverlays(this)) {
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName")
            )
            startActivity(intent)
            return
        }

        val serviceIntent = Intent(this, FloatingOrbService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(serviceIntent)
        } else {
            startService(serviceIntent)
        }
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}
