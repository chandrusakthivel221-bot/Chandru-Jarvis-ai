package com.chandru.jarvis

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.chandru.jarvis.core.JarvisController
import com.chandru.jarvis.ui.dashboard.DashboardScreen
import com.chandru.jarvis.ui.theme.ChandruJarvisTheme

class MainActivity : ComponentActivity() {

    private lateinit var controller: JarvisController

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        controller.refreshPermissionsAndStatus()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        controller = JarvisController(this, lifecycleScope)
        requestRuntimePermissionsIfNeeded()

        setContent {
            ChandruJarvisTheme {
                val state by controller.uiState.collectAsState()
                DashboardScreen(
                    state = state,
                    onMicClick = { controller.startVoiceListening() },
                    onSendText = { controller.submitCommand(it) },
                    onReadScreen = { controller.understandCurrentScreen() },
                    onToggleOrb = { controller.toggleFloatingOrb() },
                    onRequestOverlay = { controller.requestOverlayPermission() },
                    onRequestAccessibility = { controller.requestAccessibilityPermission() },
                    onOpenApp = { controller.openAppDirect(it) },
                    onOpenSettings = { controller.openSettingsDirect(it) },
                    onSaveSettings = { key, model, lang -> controller.saveSettings(key, model, lang) },
                    onClearMemory = { controller.clearMemory() },
                    onConfirmAction = { controller.confirmPendingAction() },
                    onDismissAction = { controller.dismissPendingAction() }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        controller.refreshPermissionsAndStatus()
    }

    override fun onDestroy() {
        controller.shutdown()
        super.onDestroy()
    }

    private fun requestRuntimePermissionsIfNeeded() {
        val needed = mutableListOf<String>()
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
            != PackageManager.PERMISSION_GRANTED
        ) {
            needed.add(Manifest.permission.RECORD_AUDIO)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            needed.add(Manifest.permission.POST_NOTIFICATIONS)
        }
        if (needed.isNotEmpty()) {
            permissionLauncher.launch(needed.toTypedArray())
        }
    }
}
