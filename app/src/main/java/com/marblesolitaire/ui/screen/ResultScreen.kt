package com.marblesolitaire.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.marblesolitaire.ui.theme.AccentP1
import com.marblesolitaire.ui.theme.AccentP2
import com.marblesolitaire.ui.theme.TextMuted
import com.marblesolitaire.ui.theme.TextPrimary
import com.marblesolitaire.viewmodel.GameUiState
import java.util.Locale

private fun formatTime(seconds: Long) =
    String.format(Locale.US, "%02d:%02d", seconds / 60, seconds % 60)

/** Modal winner announcement shown when the board is exhausted. */
@Composable
fun ResultDialog(
    state: GameUiState,
    onRematch: () -> Unit,
    onMenu: () -> Unit
) {
    val isDraw = state.winner == 0
    val winnerAccent = when (state.winner) {
        1 -> AccentP1
        2 -> AccentP2
        else -> AccentP1
    }
    val shape = RoundedCornerShape(28.dp)

    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(Color.White)
                .border(3.dp, winnerAccent, shape)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = if (isDraw) "🤝" else "🏆", fontSize = 48.sp)
            Text(
                text = if (isDraw) "It's a draw!" else "Winner!",
                color = TextMuted,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                letterSpacing = 1.sp
            )
            if (!isDraw) {
                Text(
                    text = state.winnerName,
                    color = winnerAccent,
                    fontWeight = FontWeight.Black,
                    fontSize = 32.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 22.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ResultColumn(
                    name = state.player1Name,
                    score = state.score1,
                    timeSeconds = state.time1,
                    accent = AccentP1,
                    isWinner = state.winner == 1,
                    modifier = Modifier.weight(1f)
                )
                ResultColumn(
                    name = state.player2Name,
                    score = state.score2,
                    timeSeconds = state.time2,
                    accent = AccentP2,
                    isWinner = state.winner == 2,
                    modifier = Modifier.weight(1f)
                )
            }

            Button(
                onClick = onRematch,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 26.dp)
                    .height(54.dp),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF36C76F),
                    contentColor = Color.White
                )
            ) {
                Text("🔄  Rematch", fontWeight = FontWeight.Black, fontSize = 17.sp)
            }
            TextButton(
                onClick = onMenu,
                colors = ButtonDefaults.textButtonColors(contentColor = TextMuted)
            ) {
                Text("Change players")
            }
        }
    }
}

@Composable
private fun ResultColumn(
    name: String,
    score: Int,
    timeSeconds: Long,
    accent: Color,
    isWinner: Boolean,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(18.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(if (isWinner) accent.copy(alpha = 0.14f) else Color(0xFFF1F2F7))
            .border(2.dp, if (isWinner) accent else Color.Transparent, shape)
            .padding(vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(name, color = accent, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 1)
        Text(score.toString(), color = TextPrimary, fontWeight = FontWeight.Black, fontSize = 30.sp)
        Text("marbles", color = TextMuted, fontSize = 10.sp)
        Text(
            "⏱ ${formatTime(timeSeconds)}",
            color = TextMuted,
            fontSize = 13.sp,
            modifier = Modifier.padding(top = 2.dp)
        )
    }
}
