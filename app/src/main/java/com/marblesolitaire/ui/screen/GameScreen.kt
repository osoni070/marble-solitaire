package com.marblesolitaire.ui.screen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import com.marblesolitaire.ui.SoundManager
import com.marblesolitaire.ui.components.BoardGrid
import com.marblesolitaire.ui.components.GameControls
import com.marblesolitaire.ui.components.PlayerPanel
import com.marblesolitaire.ui.theme.AccentP1
import com.marblesolitaire.ui.theme.AccentP2
import com.marblesolitaire.viewmodel.GamePhase
import com.marblesolitaire.viewmodel.GameViewModel

@Composable
fun GameScreen(
    viewModel: GameViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()
    val haptics = LocalHapticFeedback.current
    val sound = remember { SoundManager() }
    DisposableEffect(Unit) { onDispose { sound.release() } }

    val accent = if (state.currentPlayer == 1) AccentP1 else AccentP2

    // Feedback: a marble was captured if total captures increased.
    val onCellTap: (Int, Int) -> Unit = { row, col ->
        val before = viewModel.uiState.value.let { it.score1 + it.score2 }
        viewModel.onCellTap(row, col)
        val after = viewModel.uiState.value
        if (after.score1 + after.score2 != before) {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            if (after.phase == GamePhase.FINISHED) sound.playWin() else sound.playMove()
        } else {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            PlayerPanel(
                name = state.player1Name,
                score = state.score1,
                timeSeconds = state.time1,
                accent = AccentP1,
                isActive = state.currentPlayer == 1,
                modifier = Modifier.weight(1f)
            )
            Box(Modifier.width(14.dp))
            PlayerPanel(
                name = state.player2Name,
                score = state.score2,
                timeSeconds = state.time2,
                accent = AccentP2,
                isActive = state.currentPlayer == 2,
                modifier = Modifier.weight(1f)
            )
        }

        TurnBanner(name = state.currentName, accent = accent)

        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
            BoardGrid(
                board = state.board,
                selectedCell = state.selectedCell,
                validDestinations = state.validDestinations,
                accent = accent,
                onCellTap = onCellTap
            )
        }

        GameControls(
            onRestart = viewModel::restart,
            onMenu = viewModel::quitToMenu,
            modifier = Modifier.padding(bottom = 4.dp)
        )
    }

    if (state.phase == GamePhase.FINISHED) {
        ResultDialog(
            state = state,
            onRematch = viewModel::restart,
            onMenu = viewModel::quitToMenu
        )
    }
}

@Composable
private fun TurnBanner(name: String, accent: Color, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .padding(vertical = 12.dp)
            .clip(RoundedCornerShape(50))
            .background(accent)
            .padding(horizontal = 20.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(9.dp)
                .clip(CircleShape)
                .background(Color.White)
        )
        Text(
            text = "  $name's turn",
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp
        )
    }
}
