package com.marblesolitaire.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.marblesolitaire.ui.theme.TextMuted
import com.marblesolitaire.ui.theme.TextPrimary
import java.util.Locale

private fun formatTime(seconds: Long) =
    String.format(Locale.US, "%02d:%02d", seconds / 60, seconds % 60)

/** White card showing one player's name, captured marbles and time. Glows in [accent] when active. */
@Composable
fun PlayerPanel(
    name: String,
    score: Int,
    timeSeconds: Long,
    accent: Color,
    isActive: Boolean,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(24.dp)
    val borderColor by animateColorAsState(
        targetValue = if (isActive) accent else Color.Transparent,
        label = "panelBorder"
    )

    Column(
        modifier = modifier
            .shadow(
                elevation = if (isActive) 14.dp else 5.dp,
                shape = shape,
                ambientColor = accent,
                spotColor = accent,
                clip = false
            )
            .clip(shape)
            .background(Color.White)
            .border(if (isActive) 3.dp else 0.dp, borderColor, shape)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(9.dp)
                    .clip(CircleShape)
                    .background(accent)
            )
            Text(
                text = "  $name",
                color = accent,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Text(
            text = score.toString(),
            color = TextPrimary,
            fontWeight = FontWeight.Black,
            fontSize = 38.sp
        )
        Text(text = "marbles", color = TextMuted, fontSize = 11.sp)
        Text(
            text = "⏱ ${formatTime(timeSeconds)}",
            color = TextMuted,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp
        )
    }
}
