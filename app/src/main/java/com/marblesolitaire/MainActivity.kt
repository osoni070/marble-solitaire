package com.marblesolitaire

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.lifecycle.viewmodel.compose.viewModel
import com.marblesolitaire.ui.screen.GameScreen
import com.marblesolitaire.ui.screen.SetupScreen
import com.marblesolitaire.ui.theme.BgBottom
import com.marblesolitaire.ui.theme.BgMid
import com.marblesolitaire.ui.theme.BgTop
import com.marblesolitaire.ui.theme.MarbleSolitaireTheme
import com.marblesolitaire.viewmodel.GamePhase
import com.marblesolitaire.viewmodel.GameViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Light system bars (dark icons) to match the bright background.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
        )
        setContent {
            MarbleSolitaireTheme {
                MarbleSolitaireApp()
            }
        }
    }
}

@Composable
private fun MarbleSolitaireApp() {
    val viewModel: GameViewModel = viewModel()
    val state by viewModel.uiState.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(BgTop, BgMid, BgBottom)))
    ) {
        when (state.phase) {
            GamePhase.SETUP -> SetupScreen(
                defaultName1 = state.player1Name,
                defaultName2 = state.player2Name,
                onStart = viewModel::startMatch,
                modifier = Modifier
                    .statusBarsPadding()
                    .navigationBarsPadding()
            )

            else -> GameScreen(viewModel = viewModel)
        }
    }
}
