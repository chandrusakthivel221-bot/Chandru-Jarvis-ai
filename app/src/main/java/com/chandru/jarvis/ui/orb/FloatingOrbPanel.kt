package com.chandru.jarvis.ui.orb

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Screenshot
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chandru.jarvis.core.JarvisModeState
import com.chandru.jarvis.ui.theme.JarvisBlack
import com.chandru.jarvis.ui.theme.JarvisBorder
import com.chandru.jarvis.ui.theme.JarvisMuted
import com.chandru.jarvis.ui.theme.JarvisNeon
import com.chandru.jarvis.ui.theme.JarvisPanel
import com.chandru.jarvis.ui.theme.JarvisText

@Composable
fun FloatingOrbPanel(
    state: JarvisModeState,
    statusText: String,
    onVoiceClick: () -> Unit,
    onScreenClick: () -> Unit,
    onAppsClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onOpenDashboard: () -> Unit,
    onClose: () -> Unit
) {
    Surface(
        modifier = Modifier.width(268.dp),
        shape = RoundedCornerShape(22.dp),
        color = JarvisPanel.copy(alpha = 0.96f),
        border = BorderStroke(1.2.dp, JarvisNeon.copy(alpha = 0.55f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "CHANDRU JARVIS",
                    color = JarvisNeon,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    letterSpacing = 1.2.sp
                )
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.size(26.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = JarvisMuted
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                JarvisOrbCanvas(state = state, orbSize = 54.dp, label = "AI")
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = state.name,
                        color = JarvisNeon,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp
                    )
                    Text(
                        text = statusText,
                        color = JarvisText,
                        fontSize = 11.sp,
                        maxLines = 2
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QuickOrbButton(
                    icon = Icons.Default.Mic,
                    label = "Voice",
                    modifier = Modifier.weight(1f),
                    onClick = onVoiceClick
                )
                QuickOrbButton(
                    icon = Icons.Default.Screenshot,
                    label = "Screen",
                    modifier = Modifier.weight(1f),
                    onClick = onScreenClick
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QuickOrbButton(
                    icon = Icons.Default.Apps,
                    label = "Apps",
                    modifier = Modifier.weight(1f),
                    onClick = onAppsClick
                )
                QuickOrbButton(
                    icon = Icons.Default.Settings,
                    label = "Settings",
                    modifier = Modifier.weight(1f),
                    onClick = onSettingsClick
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Open Full Control Panel",
                color = JarvisBlack,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(JarvisNeon, RoundedCornerShape(10.dp))
                    .clickable { onOpenDashboard() }
                    .padding(vertical = 8.dp)
                    .align(Alignment.CenterHorizontally)
            )
        }
    }
}

@Composable
private fun QuickOrbButton(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFF0E1D15),
        border = BorderStroke(1.dp, JarvisBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = JarvisNeon,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                color = JarvisText,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
