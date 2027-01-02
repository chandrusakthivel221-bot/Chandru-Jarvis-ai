package com.chandru.jarvis

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.chandru.jarvis.core.JarvisController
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
                            // Voice trigger hook
                        },
                        onSendCommand = { command ->
                            controller.handleCommand(command)
                        }
                    )
                }
            }
        }
    }
}
