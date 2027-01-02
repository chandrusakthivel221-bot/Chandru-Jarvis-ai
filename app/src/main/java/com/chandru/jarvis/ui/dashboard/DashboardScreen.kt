package com.chandru.jarvis.ui.dashboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.BatteryStd
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Screenshot
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chandru.jarvis.core.AssistantLanguage
import com.chandru.jarvis.core.JarvisUiState
import com.chandru.jarvis.ui.orb.JarvisOrbCanvas
import com.chandru.jarvis.ui.theme.JarvisBlack
import com.chandru.jarvis.ui.theme.JarvisBorder
import com.chandru.jarvis.ui.theme.JarvisMuted
import com.chandru.jarvis.ui.theme.JarvisNeon
import com.chandru.jarvis.ui.theme.JarvisPanel
import com.chandru.jarvis.ui.theme.JarvisText

private enum class NavSection(val label: String, val icon: ImageVector) {
    DASHBOARD("Dashboard", Icons.Default.Dashboard),
    COMMANDS("Commands", Icons.Default.Terminal),
    MEMORY("Memory", Icons.Default.Memory),
    SETTINGS("Settings", Icons.Default.Settings),
    ABOUT("About Jarvis", Icons.Default.Info)
}

@Composable
fun DashboardScreen(
    state: JarvisUiState,
    onMicClick: () -> Unit,
    onSendText: (String) -> Unit,
    onReadScreen: () -> Unit,
    onToggleOrb: () -> Unit,
    onRequestOverlay: () -> Unit,
    onRequestAccessibility: () -> Unit,
    onOpenApp: (String) -> Unit,
    onOpenSettings: (String) -> Unit,
    onSaveSettings: (String, String, AssistantLanguage) -> Unit,
    onClearMemory: () -> Unit,
    onConfirmAction: () -> Unit,
    onDismissAction: () -> Unit
) {
    var currentNav by remember { mutableStateOf(NavSection.DASHBOARD) }
    var inputText by remember { mutableStateOf("") }

    state.pendingConfirmation?.let { pending ->
        AlertDialog(
            onDismissRequest = onDismissAction,
            containerColor = JarvisPanel,
            title = { Text(pending.title, color = JarvisNeon) },
            text = { Text(pending.description, color = JarvisText) },
            confirmButton = {
                TextButton(onClick = onConfirmAction) {
                    Text("Allow", color = JarvisNeon)
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissAction) {
                    Text("Cancel", color = JarvisMuted)
                }
            }
        )
    }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(JarvisBlack)
            .padding(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Left Sidebar (matches mockup)
        Surface(
            modifier = Modifier
                .width(126.dp)
                .fillMaxHeight(),
            shape = RoundedCornerShape(14.dp),
            color = JarvisPanel,
            border = BorderStroke(1.dp, JarvisBorder)
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = "CHANDRU",
                    color = JarvisNeon,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
                Text(
                    text = "Owner • OPPO F29",
                    color = JarvisMuted,
                    fontSize = 10.sp
                )
                Spacer(modifier = Modifier.height(14.dp))
                NavSection.entries.forEach { section ->
                    val selected = section == currentNav
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                if (selected) JarvisNeon.copy(alpha = 0.16f) else Color.Transparent,
                                RoundedCornerShape(8.dp)
                            )
                            .clickable { currentNav = section }
                            .padding(horizontal = 8.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = section.icon,
                            contentDescription = section.label,
                            tint = if (selected) JarvisNeon else JarvisMuted,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = section.label,
                            color = if (selected) JarvisNeon else JarvisText,
                            fontSize = 11.sp,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // Center + Right Main Area
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            when (currentNav) {
                NavSection.DASHBOARD -> {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        color = JarvisPanel,
                        border = BorderStroke(1.dp, JarvisBorder)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "CHANDRU JARVIS",
                                    color = JarvisNeon,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    letterSpacing = 1.5.sp
                                )
                                Text(
                                    text = "${state.modeState.name} • ${state.statusBanner}",
                                    color = JarvisMuted,
                                    fontSize = 11.sp
                                )
                            }

                            JarvisOrbCanvas(
                                state = state.modeState,
                                orbSize = 116.dp,
                                label = "JARVIS"
                            )

                            Text(
                                text = state.partialSpeech.ifBlank { state.lastReply },
                                color = JarvisText,
                                fontSize = 12.sp,
                                maxLines = 3
                            )

                            // Quick Action Row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                QuickTile("Voice", Icons.Default.Mic, Modifier.weight(1f), onMicClick)
                                QuickTile("Screen", Icons.Default.Screenshot, Modifier.weight(1f), onReadScreen)
                                QuickTile("Apps", Icons.Default.Apps, Modifier.weight(1f)) { onOpenApp("youtube") }
                                QuickTile(
                                    if (state.orbRunning) "Orb ON" else "Orb OFF",
                                    Icons.Default.Wifi,
                                    Modifier.weight(1f),
                                    onToggleOrb
                                )
                            }

                            // Command Input
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = inputText,
                                    onValueChange = { inputText = it },
                                    modifier = Modifier.weight(1f),
                                    placeholder = {
                                        Text("Speak or type command...", color = JarvisMuted, fontSize = 12.sp)
                                    },
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = JarvisNeon,
                                        unfocusedBorderColor = JarvisBorder,
                                        focusedTextColor = JarvisText,
                                        unfocusedTextColor = JarvisText
                                    )
                                )
                                IconButton(onClick = {
                                    if (inputText.isNotBlank()) {
                                        onSendText(inputText)
                                        inputText = ""
                                    }
                                }) {
                                    Icon(Icons.Default.Send, contentDescription = "Send", tint = JarvisNeon)
                                }
                            }
                        }
                    }

                    // Bottom Status & Recent Commands Strip
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            color = JarvisPanel,
                            border = BorderStroke(1.dp, JarvisBorder)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text("RECENT COMMANDS", color = JarvisNeon, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                val latest = state.recentCommands.take(3)
                                if (latest.isEmpty()) {
                                    Text("No commands yet", color = JarvisMuted, fontSize = 11.sp)
                                } else {
                                    latest.forEach {
                                        Text(
                                            text = "• ${it.command} (${it.timestamp})",
                                            color = JarvisText,
                                            fontSize = 10.sp,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }

                        Surface(
                            modifier = Modifier.width(145.dp),
                            shape = RoundedCornerShape(12.dp),
                            color = JarvisPanel,
                            border = BorderStroke(1.dp, JarvisBorder)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text("STATUS", color = JarvisNeon, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.BatteryStd, contentDescription = null, tint = JarvisNeon, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Battery: ${state.batteryPercent}%", color = JarvisText, fontSize = 10.sp)
                                }
                                Text(
                                    text = "Overlay: ${if (state.overlayGranted) "ON" else "OFF"}",
                                    color = if (state.overlayGranted) JarvisNeon else JarvisMuted,
                                    fontSize = 10.sp
                                )
                                Text(
                                    text = "Access: ${if (state.accessibilityEnabled) "ON" else "OFF"}",
                                    color = if (state.accessibilityEnabled) JarvisNeon else JarvisMuted,
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }
                }

                NavSection.COMMANDS -> {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        shape = RoundedCornerShape(14.dp),
                        color = JarvisPanel,
                        border = BorderStroke(1.dp, JarvisBorder)
                    ) {
                        LazyColumn(modifier = Modifier.padding(14.dp)) {
                            item {
                                Text("COMMAND LOG", color = JarvisNeon, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(8.dp))
                            }
                            items(state.recentCommands) { log ->
                                Text(
                                    text = "${log.timestamp} — ${log.command} [${log.status}]",
                                    color = JarvisText,
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(vertical = 4.dp)
                                )
                            }
                        }
                    }
                }

                NavSection.MEMORY -> {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        shape = RoundedCornerShape(14.dp),
                        color = JarvisPanel,
                        border = BorderStroke(1.dp, JarvisBorder)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("CONVERSATION MEMORY", color = JarvisNeon, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Keeps recent chat context in memory for natural replies.", color = JarvisText, fontSize = 12.sp)
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = onClearMemory,
                                colors = ButtonDefaults.buttonColors(containerColor = JarvisNeon, contentColor = JarvisBlack)
                            ) {
                                Text("Clear Memory")
                            }
                        }
                    }
                }

                NavSection.SETTINGS -> {
                    SettingsPanel(
                        state = state,
                        onSave = onSaveSettings,
                        onRequestOverlay = onRequestOverlay,
                        onRequestAccessibility = onRequestAccessibility,
                        onOpenSettings = onOpenSettings
                    )
                }

                NavSection.ABOUT -> {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        shape = RoundedCornerShape(14.dp),
                        color = JarvisPanel,
                        border = BorderStroke(1.dp, JarvisBorder)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("CHANDRU JARVIS AI", color = JarvisNeon, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("Personal AI Assistant for OPPO F29 5G (Android 16).", color = JarvisText, fontSize = 12.sp)
                            Text("Not just an assistant, it's your digital brain.", color = JarvisMuted, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickTile(
    label: String,
    icon: ImageVector,
    modifier: Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(10.dp),
        color = Color(0xFF0E1D15),
        border = BorderStroke(1.dp, JarvisBorder)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = label, tint = JarvisNeon, modifier = Modifier.size(16.dp))
            Text(label, color = JarvisText, fontSize = 10.sp)
        }
    }
}

@Composable
private fun SettingsPanel(
    state: JarvisUiState,
    onSave: (String, String, AssistantLanguage) -> Unit,
    onRequestOverlay: () -> Unit,
    onRequestAccessibility: () -> Unit,
    onOpenSettings: (String) -> Unit
) {
    var apiKey by remember(state.apiKey) { mutableStateOf(state.apiKey) }
    var model by remember(state.modelName) { mutableStateOf(state.modelName) }
    var lang by remember(state.language) { mut
