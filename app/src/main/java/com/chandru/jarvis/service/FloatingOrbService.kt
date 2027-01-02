package com.chandru.jarvis.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.provider.Settings
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.core.app.NotificationCompat
import com.chandru.jarvis.MainActivity
import kotlin.math.abs

class FloatingOrbService : Service() {

    private var windowManager: WindowManager? = null
    private var orbView: View? = null
    private var panelView: View? = null
    private var orbParams: WindowManager.LayoutParams? = null

    private val handler = Handler(Looper.getMainLooper())
    private var longPressTriggered = false
    private var lastTapTime = 0L

    private val longPressRunnable = Runnable {
        longPressTriggered = true
        Toast.makeText(this, "JARVIS: Full Command Mode", Toast.LENGTH_SHORT).show()
        openMainApp()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        startForegroundNotification()
        if (Settings.canDrawOverlays(this)) {
            showOrb()
        } else {
            stopSelf()
        }
    }

    private fun startForegroundNotification() {
        val channelId = "jarvis_orb_channel"
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "CHANDRU JARVIS Orb",
                NotificationManager.IMPORTANCE_LOW
            )
            nm.createNotificationChannel(channel)
        }

        val openIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE
        )

        val notification: Notification = NotificationCompat.Builder(this, channelId)
            .setContentTitle("CHANDRU JARVIS")
            .setContentText("Floating Orb active")
            .setSmallIcon(android.R.drawable.ic_btn_speak_now)
            .setContentIntent(openIntent)
            .setOngoing(true)
            .build()

        startForeground(1001, notification)
    }

    private fun showOrb() {
        if (orbView != null) return
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager

        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

        val sizePx = (74 * resources.displayMetrics.density).toInt()
        val params = WindowManager.LayoutParams(
            sizePx,
            sizePx,
            type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 24
            y = 420
        }
        orbParams = params

        val orb = TextView(this).apply {
            text = "JARVIS"
            setTextColor(Color.parseColor("#00FF66"))
            textSize = 11f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.parseColor("#0A1A11"))
                setStroke(dp(2), Color.parseColor("#00FF66"))
            }
            elevation = dp(8).toFloat()
        }

        var initialX = 0
        var initialY = 0
        var initialTouchX = 0f
        var initialTouchY = 0f

        orb.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    longPressTriggered = false
                    initialX = params.x
                    initialY = params.y
                    initialTouchX = event.rawX
                    initialTouchY = event.rawY
                    handler.postDelayed(longPressRunnable, 550)
                    true
                }

                MotionEvent.ACTION_MOVE -> {
                    val dx = (event.rawX - initialTouchX).toInt()
                    val dy = (event.rawY - initialTouchY).toInt()
                    if (abs(dx) > 10 || abs(dy) > 10) {
                        handler.removeCallbacks(longPressRunnable)
                    }
                    params.x = initialX + dx
                    params.y = initialY + dy
                    windowManager?.updateViewLayout(orb, params)
                    true
                }

                MotionEvent.ACTION_UP -> {
                    handler.removeCallbacks(longPressRunnable)
                    val moved = abs(event.rawX - initialTouchX) > 12 || abs(event.rawY - initialTouchY) > 12
                    val dy = event.rawY - initialTouchY

                    if (longPressTriggered) {
                        return@setOnTouchListener true
                    }

                    if (dy < -110) {
                        // Swipe Up -> Open Control Panel
                        togglePanel()
                        return@setOnTouchListener true
                    }

                    if (!moved) {
                        val now = System.currentTimeMillis()
                        if (now - lastTapTime < 320) {
                            // Double Tap -> Quick Task (YouTube)
                            lastTapTime = 0L
                            launchPackage("com.google.android.youtube", "Opening YouTube...")
                        } else {
                            // Single Tap -> Quick Listen / Panel
                            lastTapTime = now
                            Toast.makeText(this, "JARVIS: Listening...", Toast.LENGTH_SHORT).show()
                        }
                    }
                    true
                }

                else -> false
            }
        }

        orbView = orb
        windowManager?.addView(orb, params)
    }

    private fun togglePanel() {
        if (panelView != null) {
            removePanel()
            return
        }
        val wm = windowManager ?: return
        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.CENTER
        }

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(14), dp(16), dp(14))
            background = GradientDrawable().apply {
                cornerRadius = dp(16).toFloat()
                setColor(Color.parseColor("#0B1610"))
                setStroke(dp(1), Color.parseColor("#00FF66"))
            }
        }

        val title = TextView(this).apply {
            text = "CHANDRU JARVIS"
            setTextColor(Color.parseColor("#00FF66"))
            textSize = 15f
            typeface = Typeface.DEFAULT_BOLD
        }
        container.addView(title)

        fun addAction(label: String, action: () -> Unit) {
            val btn = Button(this).apply {
                text = label
                setTextColor(Color.WHITE)
                setBackgroundColor(Color.parseColor("#132A1D"))
                setOnClickListener {
                    removePanel()
                    action()
                }
            }
            val lp = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(8) }
            container.addView(btn, lp)
        }

        addAction("Open Control Panel") { openMainApp() }
        addAction("Open YouTube") { launchPackage("com.google.android.youtube", "Opening YouTube...") }
        addAction("Open WhatsApp") { launchPackage("com.whatsapp", "Opening WhatsApp...") }
        addAction("Hide Orb") { stopSelf() }

        panelView = container
        wm.addView(container, params)
    }

    private fun removePanel() {
        panelView?.let {
            windowManager?.removeViewImmediate(it)
            panelView = null
        }
    }

    private fun openMainApp() {
        val intent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }
        startActivity(intent)
    }

    private fun launchPackage(packageName: String, toastMsg: String) {
        val launchIntent = packageManager.getLaunchIntentForPackage(packageName)
        if (launchIntent != null) {
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            Toast.makeText(this, toastMsg, Toast.LENGTH_SHORT).show()
            startActivity(launchIntent)
        } else {
            Toast.makeText(this, "App not installed", Toast.LENGTH_SHORT).show()
        }
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    override fun onDestroy() {
        handler.removeCallbacks(longPressRunnable)
        removePanel()
        orbView?.let {
            windowManager?.removeViewImmediate(it)
            orbView = null
        }
        super.onDestroy()
    }
}
