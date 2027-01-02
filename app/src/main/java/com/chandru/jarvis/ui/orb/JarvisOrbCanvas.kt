package com.chandru.jarvis.ui.orb

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chandru.jarvis.core.JarvisModeState
import com.chandru.jarvis.ui.theme.JarvisBlack
import com.chandru.jarvis.ui.theme.JarvisNeon
import com.chandru.jarvis.ui.theme.JarvisNeonSoft

@Composable
fun JarvisOrbCanvas(
    state: JarvisModeState,
    modifier: Modifier = Modifier,
    orbSize: Dp = 76.dp,
    label: String = "JARVIS"
) {
    val transition = rememberInfiniteTransition(label = "jarvis_orb")

    val speedMs = when (state) {
        JarvisModeState.IDLE -> 5200
        JarvisModeState.LISTENING -> 1800
        JarvisModeState.THINKING -> 2600
        JarvisModeState.PROCESSING -> 1400
        JarvisModeState.SPEAKING -> 1600
    }

    val rotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = speedMs, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    val pulse by transition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = if (state == JarvisModeState.IDLE) 1800 else 650,
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    val coreColor = when (state) {
        JarvisModeState.IDLE -> JarvisNeon
        JarvisModeState.LISTENING -> Color(0xFF00FFA3)
        JarvisModeState.THINKING -> Color(0xFF7BFF4D)
        JarvisModeState.PROCESSING -> Color(0xFF39FF14)
        JarvisModeState.SPEAKING -> JarvisNeonSoft
    }

    Box(
        modifier = modifier.size(orbSize),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val r = size.minDimension / 2f
            val center = Offset(size.width / 2f, size.height / 2f)

            // Outer neon radial glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        coreColor.copy(alpha = 0.42f * pulse),
                        coreColor.copy(alpha = 0.14f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = r
                ),
                radius = r,
                center = center
            )

            // Dark core sphere
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF0F291A),
                        JarvisBlack
                    ),
                    center = center,
                    radius = r * 0.62f
                ),
                radius = r * 0.62f,
                center = center
            )

            // Outer rotating tech ring
            rotate(degrees = rotation, pivot = center) {
                val arcRadius = r * 0.82f
                val topLeft = Offset(center.x - arcRadius, center.y - arcRadius)
                val arcSize = Size(arcRadius * 2f, arcRadius * 2f)
                drawArc(
                    color = coreColor,
                    startAngle = 0f,
                    sweepAngle = 110f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                )
                drawArc(
                    color = coreColor.copy(alpha = 0.65f),
                    startAngle = 180f,
                    sweepAngle = 95f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            // Inner counter-rotating ring
            rotate(degrees = -rotation * 1.4f, pivot = center) {
                val innerRadius = r * 0.66f
                val topLeft = Offset(center.x - innerRadius, center.y - innerRadius)
                val arcSize = Size(innerRadius * 2f, innerRadius * 2f)
                drawArc(
                    color = coreColor.copy(alpha = 0.9f),
                    startAngle = 35f,
                    sweepAngle = 80f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                )
                drawArc(
                    color = coreColor.copy(alpha = 0.5f),
                    startAngle = 210f,
                    sweepAngle = 100f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
                )
            }
        }

        Text(
            text = label,
            color = JarvisNeonSoft,
            fontSize = if (orbSize >= 90.dp) 13.sp else 9.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )
    }
}
