package com.marblesolitaire.ui.theme

import androidx.compose.ui.graphics.Color

// Bright, warm, playful background gradient (top -> bottom)
val BgTop = Color(0xFFFFF1C2)    // warm cream
val BgMid = Color(0xFFFFD9E6)    // soft pink
val BgBottom = Color(0xFFDCE3FF) // soft periwinkle

// Cards / surfaces
val CardSurface = Color(0xFFFFFFFF)

// Per-player accent colors (fun + distinct, not blue)
val AccentP1 = Color(0xFFFF7A3D) // orange
val AccentP2 = Color(0xFFB25CE6) // purple

// Text
val TextPrimary = Color(0xFF2A2E45) // dark charcoal-navy (readable on light)
val TextMuted = Color(0xFF8A8FA8)

// Candy palette for the marbles — looks like a jar of real marbles.
val CandyColors = listOf(
    Color(0xFFFF5A5F), // red
    Color(0xFFFFB300), // amber
    Color(0xFF36C76F), // green
    Color(0xFF3DA5FF), // blue
    Color(0xFFB25CE6), // purple
    Color(0xFFFF8A3D), // orange
)

/** Stable, scattered candy color for the marble at [row],[col]. */
fun marbleColorAt(row: Int, col: Int): Color {
    val i = ((row * 5 + col * 3) % CandyColors.size + CandyColors.size) % CandyColors.size
    return CandyColors[i]
}
