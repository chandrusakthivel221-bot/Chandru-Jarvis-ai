package com.chandru.jarvis

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.chandru.jarvis.core.JarvisController
import com.chandru.jarvis.service.FloatingOrbService
import com.chandru.jarvis.ui.dashboard.DashboardScreen

class MainActivity : ComponentActivity() {

    private lateinit var controller: JarvisController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        controller = JarvisController(this)

        setContent {
            MaterialTheme {
                Surface {
                    DashboardScreen(
                        onVoiceClick = {
                            // Step 3-ல் SpeechRecognizer இணைக்கலாம்
                        },
                        onSendCommand = { command ->
                            controller.handleCommand(command)
                        },
                        onOpenSettings = {
                            startActivity(Intent(Settings.ACTION_SETTINGS))
                        },
                        onToggleOverlay = {
                            toggleFloatingOrb()
                        }
                    )
                }
            }
        }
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
}
