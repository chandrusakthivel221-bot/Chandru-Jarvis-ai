package com.chandru.jarvis.service

import android.app.Notification
import android.app.PendingIntent
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationCompat
import androidx.lifecycle.LifecycleService
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.chandru.jarvis.JarvisApp
import com.chandru.jarvis.MainActivity
import com.chandru.jarvis.R
import com.chandru.jarvis.core.JarvisModeState
import com.chandru.jarvis.ui.orb.FloatingOrbPanel
import com.chandru.jarvis.ui.orb.JarvisOrbCanvas
import com.chandru.jarvis.ui.theme.ChandruJarvisTheme
import kotlin.math.abs

class FloatingOrbService : LifecycleService(), SavedStateRegistryOwner {

    private val savedStateRegistryController = SavedStateRegistryController.create(this)
    override val savedStateRegistry: SavedStateRegistry
        get() = savedStateRegistryController.savedStateRegistry

    private lateinit var windowManager: WindowManager
    private var orbView: ComposeView? = null
    private lateinit var params: WindowManager.LayoutParams

    private var isExpanded by mutableStateOf(false)
    private var orbState by mutableStateOf(JarvisModeState.IDLE)
    private var statusText by mutableStateOf("Ready, Chandru")

    override fun onCreate() {
        super.onCreate()
        savedStateRegistryController.performRestore(null)
        startForeground(NOTIFICATION_ID, buildNotification())
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        setupFloatingView()
    }

    private fun buildNotification(): Notification {
        val openIntent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            openIntent,
            PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, JarvisApp.ORB_CHANNEL_ID)
            .setContentTitle("CHANDRU JARVIS")
            .setContentText("Floating Orb is active")
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .build()
    }

    private fun setupFloatingView() {
        val layoutType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

        params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            layoutType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 40
            y = 320
        }

        orbView = ComposeView(this).apply {
            setViewTreeLifecycleOwner(this@FloatingOrbService)
            setViewTreeSavedStateRegistryOwner(this@FloatingOrbService)
            setContent {
                ChandruJarvisTheme {
                    if (isExpanded) {
                        FloatingOrbPanel(
                            state = orbState,
                            statusText = statusText,
                            onVoiceClick = {
                                orbState = JarvisModeState.LISTENING
                                statusText = "Open dashboard to speak"
                                openDashboard()
                            },
                            onScreenClick = {
                                orbState = JarvisModeState.PROCESSING
                                statusText = "Reading screen..."
                                openDashboard()
                            },
                            onAppsClick = { openDashboard() },
                            onSettingsClick = { openDashboard() },
                            onOpenDashboard = { openDashboard() },
                            onClose = { isExpanded = false }
                        )
                    } else {
                        JarvisOrbCanvas(
                            state = orbState,
                            orbSize = 72.dp,
                            label = "JARVIS"
                        )
                    }
                }
            }
        }

        orbView?.setOnTouchListener(object : View.OnTouchListener {
            private var startX = 0
            private var startY = 0
            private var touchX = 0f
            private var touchY = 0f
            private var moved = false

            override fun onTouch(v: View?, event: MotionEvent): Boolean {
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        startX = params.x
                        startY = params.y
                        touchX = event.rawX
                        touchY = event.rawY
                        moved = false
                        return true
                    }
                    MotionEvent.ACTION_MOVE -> {
                        val dx = (event.rawX - touchX).toInt()
                        val dy = (event.rawY - touchY).toInt()
                        if (abs(dx) > 10 || abs(dy) > 10) {
                            moved = true
                            params.x = startX + dx
                            params.y = startY + dy
                            orbView?.let { windowManager.updateViewLayout(it, params) }
                        }
                        return true
                    }
                    MotionEvent.ACTION_UP -> {
                        if (!moved) {
                            isExpanded = !isExpanded
                        }
                        return true
                    }
                }
                return false
            }
        })

        windowManager.addView(orbView, params)
    }

    private fun openDashboard() {
        val intent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }
        startActivity(intent)
        isExpanded = false
    }

    override fun onDestroy() {
        orbView?.let { windowManager.removeView(it) }
        orbView = null
        super.onDestroy()
    }

    companion object {
        private const val NOTIFICATION_ID = 1001
    }
}
