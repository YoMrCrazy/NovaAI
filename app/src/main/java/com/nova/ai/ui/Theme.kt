package com.nova.ai.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val NovaBg = Color(0xFF0A0A14)
val NovaBgDeep = Color(0xFF050509)
val NovaSurface = Color(0xFF14142A)
val NovaSurfaceHigh = Color(0xFF1C1C3A)
val NovaPurple = Color(0xFF8B5CF6)
val NovaBlue = Color(0xFF00B4FF)
val NovaText = Color(0xFFEAEAF7)
val NovaMuted = Color(0xFF8C8CAA)
val NovaDanger = Color(0xFFFF3B5C)
val NovaOk = Color(0xFF2EE6A6)

private val NovaColors = darkColorScheme(
    primary = NovaPurple,
    secondary = NovaBlue,
    background = NovaBg,
    surface = NovaSurface,
    onPrimary = Color.White,
    onSecondary = Color.Black,
    onBackground = NovaText,
    onSurface = NovaText,
    error = NovaDanger
)

@Composable
fun NovaTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = NovaColors, content = content)
}
