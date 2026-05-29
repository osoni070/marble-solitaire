package com.marblesolitaire.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp
import com.marblesolitaire.data.model.CellState

private val CellSize = 46.dp

/** Draws a glossy candy sphere from any [base] color, with an offset light source. */
private fun DrawScope.drawMarble(radius: Float, base: Color, ring: Color?) {
    val c = center
    val light = Offset(c.x - radius * 0.34f, c.y - radius * 0.40f)
    val highlight = lerp(base, Color.White, 0.60f)
    val deep = lerp(base, Color.Black, 0.28f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(highlight, base, deep),
            center = light,
            radius = radius * 1.55f
        ),
        radius = radius,
        center = c
    )
    // Glossy specular dot.
    drawCircle(Color.White.copy(alpha = 0.55f), radius = radius * 0.22f, center = light)
    if (ring != null) {
        drawCircle(ring, radius = radius, center = c, style = Stroke(width = radius * 0.14f))
    }
}

/**
 * One board position. INVALID = empty space; EMPTY = a soft dimple (a pulsing
 * accent target when it's a legal destination); MARBLE = a glossy candy sphere
 * in [marbleColor]. [accent] is the current player's color (selection/target).
 */
@Composable
fun MarbleCell(
    state: CellState,
    isSelected: Boolean,
    isValidDestination: Boolean,
    marbleColor: Color,
    accent: Color,
    onClick: () -> Unit
) {
    val selectionScale by animateFloatAsState(
        targetValue = if (isSelected) 1.14f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "selectionScale"
    )

    val landScale = remember { Animatable(1f) }
    val exitScale = remember { Animatable(0f) }
    var prevState by remember { mutableStateOf(state) }
    LaunchedEffect(state) {
        val appeared = prevState != CellState.MARBLE && state == CellState.MARBLE
        val removed = prevState == CellState.MARBLE && state != CellState.MARBLE
        prevState = state
        if (appeared) {
            landScale.snapTo(0.4f)
            landScale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
        }
        if (removed) {
            exitScale.snapTo(1f)
            exitScale.animateTo(0f, tween(durationMillis = 180))
        }
    }

    val pulse = rememberInfiniteTransition(label = "pulse")
    val pulseAlpha by pulse.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(tween(820), RepeatMode.Reverse),
        label = "pulseAlpha"
    )

    Box(
        modifier = Modifier
            .size(CellSize)
            .clickable(enabled = state != CellState.INVALID, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        when (state) {
            CellState.INVALID -> Unit

            CellState.EMPTY -> Canvas(modifier = Modifier.size(CellSize)) {
                val r = size.minDimension / 2f
                if (isValidDestination) {
                    drawCircle(accent.copy(alpha = pulseAlpha * 0.40f), radius = r * 0.40f, center = center)
                    drawCircle(
                        accent.copy(alpha = pulseAlpha),
                        radius = r * 0.42f,
                        center = center,
                        style = Stroke(width = r * 0.12f)
                    )
                } else {
                    // Soft dimple on the light tray.
                    drawCircle(Color.Black.copy(alpha = 0.08f), radius = r * 0.30f, center = center)
                }
                if (exitScale.value > 0.01f) {
                    drawMarble(r * 0.82f * exitScale.value, base = marbleColor, ring = null)
                }
            }

            CellState.MARBLE -> Canvas(
                modifier = Modifier
                    .size(CellSize)
                    .scale(selectionScale * landScale.value)
            ) {
                val r = size.minDimension / 2f
                if (isSelected) {
                    drawCircle(accent.copy(alpha = 0.18f), radius = r * 0.98f, center = center)
                    drawCircle(accent.copy(alpha = 0.32f), radius = r * 0.88f, center = center)
                }
                drawMarble(r * 0.80f, base = marbleColor, ring = if (isSelected) accent else null)
            }
        }
    }
}
