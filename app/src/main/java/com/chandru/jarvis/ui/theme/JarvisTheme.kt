package com.chandru.jarvis.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val JarvisBlack = Color(0xFF050A07)
val JarvisPanel = Color(0xFF0B1510)
val JarvisBorder = Color(0xFF1A4D30)
val JarvisNeon = Color(0xFF00FF66)
val JarvisNeonSoft = Color(0xFF4DFF9A)
val JarvisText = Color(0xFFE8FFF1)
val JarvisMuted = Color(0xFF8DB59D)

private val DarkScheme = darkColorScheme(
    primary = JarvisNeon,
    onPrimary = JarvisBlack,
    secondary = JarvisNeonSoft,
    background = JarvisBlack,
    onBackground = JarvisText,
    surface = JarvisPanel,
    onSurface = JarvisText,
    outline = JarvisBorder
)

@Composable
fun ChandruJarvisTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkScheme,
        content = content
    )
}
