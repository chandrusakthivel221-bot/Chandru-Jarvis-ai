package com.chandru.jarvis.service

import android.Manifest
import android.app.ActivityManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.BatteryManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.provider.Settings
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.chandru.jarvis.MainActivity
import java.util.Locale
import kotlin.math.abs

class FloatingOrbService : Service(), TextToSpeech.OnInitListener {

    companion object {
        const val ACTION_TRIGGER_VOICE = "com.chandru.jarvis.ACTION_TRIGGER_VOICE"
        private const val CHANNEL_ID = "jarvis_orb_channel"
        private const val NOTIFICATION_ID = 1001
    }

    private var windowManager: WindowManager? = null
    private var orbView: View? = null
    private var orbLabel: TextView? = null
    private var orbBackground: GradientDrawable? = null
    private var orbParams: WindowManager.LayoutParams? = null

    private var replyView: View? = null
    private var replyTitle: TextView? = null
    private var replyBody: TextView? = null

    private var speechRecognizer: SpeechRecognizer? = null
    private var isMicActive = false
    private var isListeningNow = false

    private var tts: TextToSpeech? = null
    private var ttsReady = false

    private val mainHandler = Handler(Looper.getMainLooper())

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        startForegroundNotification()
        tts = TextToSpeech(this, this)
        attachFloatingOrb()
        initSpeechRecognizer()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_TRIGGER_VOICE) {
            if (!isMicActive) {
                startContinuousMic()
            }
        }
        return START_STICKY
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

    private fun startForegroundNotification() {
        val manager = getSystemService(NotificationManager::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "CHANDRU JARVIS Orb",
                NotificationManager.IMPORTANCE_LOW
            )
            manager?.createNotificationChannel(channel)
        }

        val openIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            openIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val notification: Notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("CHANDRU JARVIS")
            .setContentText("Floating Orb ready — tap to toggle continuous mic")
            .setSmallIcon(android.R.drawable.ic_btn_speak_now)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .build()

        startForeground(NOTIFICATION_ID, notification)
    }

    private fun overlayType(): Int {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }
    }

    private fun attachFloatingOrb() {
        if (orbView != null) return
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager

        val density = resources.displayMetrics.density
        val sizePx = (68 * density).toInt()

        val drawable = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(Color.parseColor("#0B1610"))
            setStroke((3 * density).toInt(), Color.parseColor("#00FF66"))
        }
        orbBackground = drawable

        val container = FrameLayout(this).apply {
            background = drawable
        }

        val label = TextView(this).apply {
            text = "MIC"
            setTextColor(Color.parseColor("#00FF66"))
            textSize = 12f
            gravity = Gravity.CENTER
        }
        orbLabel = label

        container.addView(
            label,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        )

        val params = WindowManager.LayoutParams(
            sizePx,
            sizePx,
            overlayType(),
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 24
            y = 320
        }

        var initialX = 0
        var initialY = 0
        var initialTouchX = 0f
        var initialTouchY = 0f
        var moved = false

        container.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    initialX = params.x
                    initialY = params.y
                    initialTouchX = event.rawX
                    initialTouchY = event.rawY
                    moved = false
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = (event.rawX - initialTouchX).toInt()
                    val dy = (event.rawY - initialTouchY).toInt()
                    if (abs(dx) > 10 || abs(dy) > 10) {
                        moved = true
                    }
                    params.x = initialX + dx
                    params.y = initialY + dy
                    windowManager?.updateViewLayout(container, params)
                    true
                }
                MotionEvent.ACTION_UP -> {
                    if (!moved) {
                        toggleContinuousMic()
                    }
                    true
                }
                else -> false
            }
        }

        orbParams = params
        orbView = container
        windowManager?.addView(container, params)
    }

    private fun updateOrbVisual(active: Boolean) {
        val density = resources.displayMetrics.density
        mainHandler.post {
            orbLabel?.text = if (active) "ON" else "MIC"
            orbLabel?.setTextColor(if (active) Color.BLACK else Color.parseColor("#00FF66"))
            orbBackground?.setColor(
                if (active) Color.parseColor("#00FF66") else Color.parseColor("#0B1610")
            )
            orbBackground?.setStroke((3 * density).toInt(), Color.parseColor("#00FF66"))
        }
    }

    private fun showFloatingReply(title: String, message: String) {
        val wm = windowManager ?: return
        val density = resources.displayMetrics.density

        mainHandler.post {
            if (replyView == null) {
                val card = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    setPadding(
                        (14 * density).toInt(),
                        (12 * density).toInt(),
                        (14 * density).toInt(),
                        (12 * density).toInt()
                    )
                    background = GradientDrawable().apply {
                        cornerRadius = 16f * density
                        setColor(Color.parseColor("#E60B1610"))
                        setStroke((2 * density).toInt(), Color.parseColor("#00FF66"))
                    }
                }

                val tvTitle = TextView(this).apply {
                    setTextColor(Color.parseColor("#00FF66"))
                    textSize = 12f
                }
                val tvBody = TextView(this).apply {
                    setTextColor(Color.WHITE)
                    textSize = 14f
                    setPadding(0, (4 * density).toInt(), 0, 0)
                }

                card.addView(tvTitle)
                card.addView(tvBody)
                card.setOnClickListener { hideFloatingReply() }

                val params = WindowManager.LayoutParams(
                    WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.WRAP_CONTENT,
                    overlayType(),
                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                    PixelFormat.TRANSLUCENT
                ).apply {
                    gravity = Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
                    x = (16 * density).toInt()
                    y = (90 * density).toInt()
                }

                replyTitle = tvTitle
                replyBody = tvBody
                replyView = card
                try {
                    wm.addView(card, params)
                } catch (_: Exception) {
                }
            }

            replyTitle?.text = title
            replyBody?.text = message
        }
    }

    private fun hideFloatingReply() {
        val view = replyView ?: return
        mainHandler.post {
            try {
                windowManager?.removeView(view)
            } catch (_: Exception) {
            }
            replyView = null
            replyTitle = null
            replyBody = null
        }
    }

    private fun initSpeechRecognizer() {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) return
        speechRecognizer?.destroy()
        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this).apply {
            setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {
                    isListeningNow = true
                }

                override fun onBeginningOfSpeech() {}

                override fun onRmsChanged(rmsdB: Float) {}

                override fun onBufferReceived(buffer: ByteArray?) {}

                override fun onEndOfSpeech() {
                    isListeningNow = false
                }

                override fun onError(error: Int) {
                    isListeningNow = false
                    if (isMicActive) {
                        scheduleNextListen(700L)
                    }
                }

                override fun onResults(results: Bundle?) {
                    isListeningNow = false
                    val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    val spoken = matches?.firstOrNull()?.trim().orEmpty()
                    if (spoken.isNotEmpty()) {
                        processSpokenCommand(spoken)
                    }
                    if (isMicActive) {
                        scheduleNextListen(1200L)
                    }
                }

                override fun onPartialResults(partialResults: Bundle?) {
                    val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    val partial = matches?.firstOrNull()?.trim().orEmpty()
                    if (partial.isNotEmpty() && isMicActive) {
                        showFloatingReply("KEKKUREN...", partial)
                    }
                }

                override fun onEvent(eventType: Int, params: Bundle?) {}
            })
        }
    }

    private fun toggleContinuousMic() {
        if (isMicActive) {
            stopContinuousMic()
        } else {
            startContinuousMic()
        }
    }

    private fun startContinuousMic() {
        val hasAudioPerm = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED

        if (!hasAudioPerm) {
            showFloatingReply("PERMISSION NEEDED", "Mic permission allow pannu (App open pannuren)")
            val permIntent = Intent(this, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            }
            startActivity(permIntent)
            return
        }

        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            showFloatingReply("MIC ERROR", "Speech service phone-la kidaikkala")
            return
        }

        isMicActive = true
        updateOrbVisual(true)
        showFloatingReply("JARVIS MIC ON", "Kelvi kelu... stop panna Orb-ai tap pannu")
        launchRecognizerOnce()
    }

    private fun stopContinuousMic() {
        isMicActive = false
        isListeningNow = false
        mainHandler.removeCallbacksAndMessages(null)
        mainHandler.post {
            try {
                speechRecognizer?.stopListening()
                speechRecognizer?.cancel()
            } catch (_: Exception) {
            }
        }
        updateOrbVisual(false)
        showFloatingReply("JARVIS MIC OFF", "Mic off aagiruchu")
        mainHandler.postDelayed({ hideFloatingReply() }, 1800L)
    }

    private fun scheduleNextListen(delayMs: Long) {
        mainHandler.removeCallbacksAndMessages(null)
        mainHandler.postDelayed({
            if (isMicActive && !isListeningNow) {
                launchRecognizerOnce()
            }
        }, delayMs)
    }

    private fun launchRecognizerOnce() {
        if (!isMicActive) return
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ta-IN")
            putExtra(RecognizerIntent.EXTRA_SUPPORTED_LANGUAGES, arrayOf("ta-IN", "en-IN"))
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        }
        try {
            speechRecognizer?.startListening(intent)
        } catch (_: Exception) {
            initSpeechRecognizer()
            scheduleNextListen(1000L)
        }
    }

    private fun processSpokenCommand(command: String) {
        val lower = command.lowercase(Locale.ROOT)
        val reply = when {
            lower.contains("mic off") || lower.contains("stop mic") || lower.contains("ஆஃப்") -> {
                stopContinuousMic()
                "Mic off panniten"
            }
            lower.contains("battery") || lower.contains("பேட்டரி") -> {
                "Battery ${readBatteryPercent()} percent irukku"
            }
            lower.contains("ram") || lower.contains("memory") || lower.contains("மெமரி") -> {
                "Memory ${readRamSummary()}"
            }
            lower.contains("youtube") || lower.contains("யூடியூப்") -> {
                launchPackage("com.google.android.youtube", "YouTube open panren")
            }
            lower.contains("whatsapp") || lower.contains("வாட்ஸ்அப்") -> {
                launchPackage("com.whatsapp", "WhatsApp open panren")
            }
            lower.contains("settings") || lower.contains("செட்டிங்") -> {
                val i = Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                startActivity(i)
                "Settings open panren"
            }
            else -> {
                "Kelvi: $command — Intha kelvikku offline-la pathil illa, AI API connect pannanum"
            }
        }

        showFloatingReply("Q: $command", reply)
        speak(reply)
    }

    private fun launchPackage(pkg: String, reply: String): String {
        val launch = packageManager.getLaunchIntentForPackage(pkg)
        return if (launch != null) {
            launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(launch)
            reply
        } else {
            "Intha app install aagala"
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

    private fun speak(text: String) {
        if (ttsReady) {
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "jarvis_orb_reply")
        }
    }

    override fun onDestroy() {
        isMicActive = false
        mainHandler.removeCallbacksAndMessages(null)
        try {
            speechRecognizer?.destroy()
        } catch (_: Exception) {
        }
        tts?.stop()
        tts?.shutdown()
        hideFloatingReply()
        orbView?.let { view ->
            try {
                windowManager?.removeView(view)
            } catch (_: Exception) {
            }
        }
        orbView = null
        super.onDestroy()
    }
}
