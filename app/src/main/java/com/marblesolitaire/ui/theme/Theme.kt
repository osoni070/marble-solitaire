package com.marblesolitaire.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/** Fixed bright/playful light scheme. */
private val LightScheme = lightColorScheme(
    primary = AccentP1,
    onPrimary = Color.White,
    secondary = AccentP2,
    onSecondary = Color.White,
    background = BgMid,
    onBackground = TextPrimary,
    surface = CardSurface,
    onSurface = TextPrimary,
)

@Composable
fun MarbleSolitaireTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightScheme,
        typography = Typography,
        content = content
    )
}
