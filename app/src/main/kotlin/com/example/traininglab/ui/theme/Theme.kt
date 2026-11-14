package com.example.traininglab.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val VoltLime = Color(0xFFCCFF00)
val CyberCyan = Color(0xFF00E5FF)
val HighEnergyOrange = Color(0xFFFF5722)
val DarkSurface = Color(0xFF0D0E11)
val PitchBlack = Color(0xFF000000)
val CardSurface = Color(0xFF17191E)
val CardBorder = Color(0xFF262A34)
val TextMuted = Color(0xFF8E95A5)
val TextWhite = Color(0xFFF0F4F8)

private val DarkColorScheme = darkColorScheme(
    primary = VoltLime,
    secondary = CyberCyan,
    background = PitchBlack,
    surface = DarkSurface,
    onPrimary = PitchBlack,
    onSecondary = PitchBlack,
    onBackground = TextWhite,
    onSurface = TextWhite
)

@Composable
fun TrainingLabTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        content = content
    )
}
