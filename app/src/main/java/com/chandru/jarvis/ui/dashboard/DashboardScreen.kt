package com.chandru.jarvis.ui.dashboard

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BatteryChargingFull
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material.icons.outlined.Send
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.sin

private val NeonGreen = Color(0xFF00FF66)
private val NeonGreenSoft = Color(0xFF19E66D)
private val BgDark = Color(0xFF050B07)
private val CardDark = Color(0xFF0B1610)
private val BorderDark = Color(0xFF1B3A28)

private data class CommandLog(val title: String, val time: String)

@Composable
fun DashboardScreen(
    onVoiceClick: () -> Unit = {},
    onSendCommand: (String) -> Unit = {},
    onOpenSettings: () -> Unit = {},
    onToggleOverlay: () -> Unit = {}
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableStateOf("Dashboard") }
    var orbState by remember { mutableStateOf("READY") }
    var commandText by remember { mutableStateOf("") }
    var statusMessage by remember { mutableStateOf("I AM LISTENING, CHANDRU") }

    val recentCommands = remember {
        mutableStateListOf(
            CommandLog("Increase brightness", "11:25 AM"),
            CommandLog("Open YouTube", "11:24 AM"),
            CommandLog("Show my photos", "11:22 AM"),
            CommandLog("Battery percentage", "11:20 AM")
        )
    }

    val exampleCommands = remember {
        listOf(
            "Brightness 100 percent / அதிக செய்",
            "YouTube திற",
            "இந்த Screen-ல இருக்குறதை புரிஞ்சு சொல்லு",
            "WhatsApp-க்கு Message அனுப்பு",
            "Screenshot எடுத்து Gallery-ல save செய்",
            "Blue Light filter On பண்ணு"
        )
    }

    val batteryPct: Int = remember(context) { readBatteryPercent(context) }
    val ramText: String = remember(context) { readRamSummary(context) }

    val navItems = listOf(
        Triple("Dashboard", Icons.Outlined.Dashboard, "Dashboard"),
        Triple("Commands", Icons.Outlined.Terminal, "Commands"),
        Triple("Memory", Icons.Outlined.Memory, "Memory"),
        Triple("Automation", Icons.Outlined.AutoAwesome, "Automation"),
        Triple("Settings", Icons.Outlined.Settings, "Settings"),
        Triple("About Jarvis", Icons.Outlined.Info, "About")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CardDark)
                .border(1.dp, BorderDark)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "CHANDRU JARVIS",
                    color = NeonGreen,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "CONTROL PANEL • $orbState",
                    color = Color(0xFF8CB59B),
                    fontSize = 11.sp
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Surface(
                    color = Color(0xFF0F2619),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, NeonGreen.copy(alpha = 0.5f)),
                    modifier = Modifier.clickable {
                        orbState = "OVERLAY"
                        onToggleOverlay()
                    }
                ) {
                    Text(
                        text = "Orb",
                        color = NeonGreen,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
                IconButton(onClick = onOpenSettings) {
                    Icon(
                        imageVector = Icons.Outlined.Settings,
                        contentDescription = "Settings",
                        tint = NeonGreen
                    )
                }
            }
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(navItems) { (label, icon, key) ->
                val active = selectedTab == key
                Surface(
                    color = if (active) NeonGreen.copy(alpha = 0.16f) else CardDark,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, if (active) NeonGreen else BorderDark),
                    modifier = Modifier.clickable { selectedTab = key }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = label,
                            tint = if (active) NeonGreen else Color(0xFF9AB8A6),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = label,
                            color = if (active) Color.White else Color(0xFF9AB8A6),
                            fontSize = 12.sp,
                            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal
                        )
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Surface(
                    color = CardDark,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, BorderDark),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "How can I help you today?",
                            color = Color(0xFFB7D4C3),
                            fontSize = 13.sp
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        JarvisNeonOrb(
                            active = orbState == "LISTENING" || orbState == "THINKING",
                            label = "JARVIS",
                            onClick = {
                                orbState = if (orbState == "LISTENING") "READY" else "LISTENING"
                                statusMessage = if (orbState == "LISTENING") {
                                    "Listening..."
                                } else {
                                    "I AM LISTENING, CHANDRU"
                                }
                                onVoiceClick()
                            }
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = statusMessage,
                            color = NeonGreenSoft,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuickActionTile("Voice", Icons.Outlined.RecordVoiceOver, Modifier.weight(1f)) {
                        orbState = "LISTENING"
                        statusMessage = "Listening..."
                        onVoiceClick()
                    }
                    QuickActionTile("Screen", Icons.Outlined.Visibility, Modifier.weight(1f)) {
                        orbState = "THINKING"
                        statusMessage = "Reading current screen..."
                    }
                    QuickActionTile("Apps", Icons.Outlined.Apps, Modifier.weight(1f)) {
                        statusMessage = "App Control ready"
                    }
                    QuickActionTile("Files", Icons.Outlined.Folder, Modifier.weight(1f)) {
                        statusMessage = "Files & Media ready"
                    }
                }
            }

            item {
                Surface(
                    color = CardDark,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, BorderDark),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "STATUS",
                            color = NeonGreen,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        StatusRow(Icons.Outlined.BatteryChargingFull, "Battery", "$batteryPct%")
                        StatusRow(Icons.Outlined.Memory, "Memory", ramText)
                        StatusRow(Icons.Outlined.Wifi, "Network", "Good")
                    }
                }
            }

            item {
                Surface(
                    color = CardDark,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, BorderDark),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "RECENT COMMANDS",
                            color = NeonGreen,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        recentCommands.take(4).forEach { item ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = item.title,
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = item.time,
                                    color = Color(0xFF8CB59B),
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            }

            item {
                Surface(
                    color = CardDark,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, BorderDark),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "EXAMPLE COMMANDS",
                            color = NeonGreen,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(exampleCommands) { cmd ->
                                Surface(
                                    color = Color(0xFF07120C),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, BorderDark),
                                    modifier = Modifier.clickable { commandText = cmd }
                                ) {
                                    Text(
                                        text = cmd,
                                        color = Color(0xFFD6ECE0),
                                        fontSize = 12.sp,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Surface(
            color = CardDark,
            border = BorderStroke(1.dp, BorderDark),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = commandText,
                    onValueChange = { commandText = it },
                    modifier = Modifier.weight(1f),
                    placeholder = {
                        Text(
                            "Speak or type your command...",
                            color = Color(0xFF6F957F),
                            fontSize = 13.sp
                        )
                    },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonGreen,
                        unfocusedBorderColor = BorderDark,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        cursorColor = NeonGreen
                    )
                )
                IconButton(
                    onClick = {
                        orbState = "LISTENING"
                        statusMessage = "Listening..."
                        onVoiceClick()
                    }
                ) {
                    Icon(Icons.Outlined.Mic, contentDescription = "Mic", tint = NeonGreen)
                }
                Button(
                    onClick = {
                        val trimmed = commandText.trim()
                        if (trimmed.isNotEmpty()) {
                            val now = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
                            recentCommands.add(0, CommandLog(trimmed, now))
                            statusMessage = "Sent: $trimmed"
                            orbState = "PROCESSING"
                            onSendCommand(trimmed)
                            commandText = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NeonGreen,
                        contentColor = Color.Black
                    )
                ) {
                    Icon(Icons.Outlined.Send, contentDescription = "Send", modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}
@Composable
private fun JarvisNeonOrb(
    active: Boolean,
    label: String,
    onClick: () -> Unit
) {
    val transition = rememberInfiniteTransition(label = "orb")
    val pulse by transition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (active) 700 else 1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(156.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val baseRadius = size.minDimension * 0.34f

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(NeonGreen.copy(alpha = 0.35f), Color.Transparent),
                    center = center,
                    radius = size.minDimension * 0.5f * pulse
                )
            )
            drawCircle(
                color = NeonGreen.copy(alpha = 0.85f),
                radius = baseRadius * pulse,
                center = center,
                style = Stroke(width = 3.dp.toPx())
            )
            drawCircle(
                color = NeonGreen.copy(alpha = 0.35f),
                radius = baseRadius * 0.72f,
                center = center,
                style = Stroke(width = 1.5.dp.toPx())
            )

            val path = Path()
            val waveWidth = baseRadius * 1.4f
            val startX = center.x - waveWidth / 2f
            val steps = 28
            for (i in 0..steps) {
                val t = i.toFloat() / steps
                val x = startX + waveWidth * t
                val amp = if (active) 10.dp.toPx() else 4.dp.toPx()
                val y = center.y + sin(t * 4 * PI + phase).toFloat() * amp
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            drawPath(
                path = path,
                color = NeonGreen,
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
            )
        }
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 14.dp)
                .background(BgDark.copy(alpha = 0.85f), RoundedCornerShape(8.dp))
                .padding(horizontal = 8.dp, vertical = 2.dp)
        ) {
            Text(
                text = label,
                color = NeonGreen,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun QuickActionTile(
    title: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        color = CardDark,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, BorderDark),
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, contentDescription = title, tint = NeonGreen, modifier = Modifier.size(20.dp))
            Text(text = title, color = Color.White, fontSize = 11.sp, maxLines = 1)
        }
    }
}

@Composable
private fun StatusRow(icon: ImageVector, label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(icon, contentDescription = label, tint = NeonGreen, modifier = Modifier.size(16.dp))
            Text(text = label, color = Color(0xFFB7D4C3), fontSize = 13.sp)
        }
        Text(text = value, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
    }
}

private fun readBatteryPercent(context: Context): Int {
    val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
    val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
    val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
    return if (level >= 0 && scale > 0) (level * 100) / scale else 0
}

private fun readRamSummary(context: Context): String {
    val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager ?: return "N/A"
    val info = ActivityManager.MemoryInfo()
    am.getMemoryInfo(info)
    val availGb = info.availMem / (1024.0 * 1024.0 * 1024.0)
    val totalGb = info.totalMem / (1024.0 * 1024.0 * 1024.0)
    return String.format(Locale.US, "%.1f GB / %.1f GB", availGb, totalGb)
}

