package com.marblesolitaire.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.marblesolitaire.data.model.Board
import com.marblesolitaire.data.model.CellState
import com.marblesolitaire.data.repository.GameRepository
import com.marblesolitaire.domain.GameEngine
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class GamePhase { SETUP, PLAYING, FINISHED }

/** Full UI state for the two-player duel. */
data class GameUiState(
    val phase: GamePhase = GamePhase.SETUP,
    val player1Name: String = "Player 1",
    val player2Name: String = "Player 2",
    val board: Board = Board.initial(),
    val currentPlayer: Int = 1,                 // 1 or 2; whose turn it is
    val selectedCell: Pair<Int, Int>? = null,
    val validDestinations: Set<Pair<Int, Int>> = emptySet(),
    val score1: Int = 0,                        // marbles captured by P1
    val score2: Int = 0,
    val time1: Long = 0L,                       // thinking-seconds used by P1
    val time2: Long = 0L,
    val winner: Int = 0                         // 0 = draw/none, 1, or 2 (meaningful when FINISHED)
) {
    val currentName: String get() = if (currentPlayer == 1) player1Name else player2Name
    val winnerName: String get() = when (winner) {
        1 -> player1Name
        2 -> player2Name
        else -> ""
    }
}

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val engine = GameEngine()
    private val repository = GameRepository(application)

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null

    init {
        // Prefill the setup screen with the last-used names.
        viewModelScope.launch {
            repository.playerNames.collect { (n1, n2) ->
                _uiState.update {
                    if (it.phase == GamePhase.SETUP) {
                        it.copy(
                            player1Name = n1.ifBlank { "Player 1" },
                            player2Name = n2.ifBlank { "Player 2" }
                        )
                    } else it
                }
            }
        }
        startTimer()
    }

    /** Begin a fresh match with the given names. */
    fun startMatch(name1: String, name2: String) {
        val p1 = name1.trim().ifBlank { "Player 1" }
        val p2 = name2.trim().ifBlank { "Player 2" }
        viewModelScope.launch { repository.savePlayerNames(p1, p2) }
        _uiState.value = GameUiState(
            phase = GamePhase.PLAYING,
            player1Name = p1,
            player2Name = p2
        )
    }

    /** Restart with the same players. */
    fun restart() {
        val s = _uiState.value
        _uiState.value = GameUiState(
            phase = GamePhase.PLAYING,
            player1Name = s.player1Name,
            player2Name = s.player2Name
        )
    }

    /** Go back to the name-entry screen. */
    fun quitToMenu() {
        val s = _uiState.value
        _uiState.value = GameUiState(
            phase = GamePhase.SETUP,
            player1Name = s.player1Name,
            player2Name = s.player2Name
        )
    }

    fun onCellTap(row: Int, col: Int) {
        val state = _uiState.value
        if (state.phase != GamePhase.PLAYING) return
        val board = state.board

        // Tapping the selected cell again deselects it.
        if (state.selectedCell == row to col) {
            _uiState.update { it.copy(selectedCell = null, validDestinations = emptySet()) }
            return
        }

        // A destination is selected -> execute the matching move and score it.
        if (state.selectedCell != null && (row to col) in state.validDestinations) {
            val (fromRow, fromCol) = state.selectedCell
            val move = engine.getValidMoves(board).first {
                it.fromRow == fromRow && it.fromCol == fromCol && it.toRow == row && it.toCol == col
            }
            val newBoard = engine.applyMove(board, move)
            val movesLeft = engine.getValidMoves(newBoard).isNotEmpty()

            _uiState.update {
                val s1 = it.score1 + if (it.currentPlayer == 1) 1 else 0
                val s2 = it.score2 + if (it.currentPlayer == 2) 1 else 0
                val finished = !movesLeft
                it.copy(
                    board = newBoard,
                    selectedCell = null,
                    validDestinations = emptySet(),
                    score1 = s1,
                    score2 = s2,
                    currentPlayer = if (finished) it.currentPlayer else (if (it.currentPlayer == 1) 2 else 1),
                    phase = if (finished) GamePhase.FINISHED else GamePhase.PLAYING,
                    winner = if (finished) decideWinner(s1, s2, it.time1, it.time2) else 0
                )
            }
            return
        }

        // Otherwise select a marble and compute its destinations.
        if (board.cells[row][col] == CellState.MARBLE) {
            val destinations = engine.getValidMoves(board)
                .filter { it.fromRow == row && it.fromCol == col }
                .map { it.toRow to it.toCol }
                .toSet()
            if (destinations.isNotEmpty()) {
                _uiState.update {
                    it.copy(selectedCell = row to col, validDestinations = destinations)
                }
            }
        }
    }

    /** Most marbles wins; ties go to whoever used less thinking-time. */
    private fun decideWinner(s1: Int, s2: Int, t1: Long, t2: Long): Int = when {
        s1 > s2 -> 1
        s2 > s1 -> 2
        t1 < t2 -> 1
        t2 < t1 -> 2
        else -> 0
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000)
                _uiState.update {
                    if (it.phase != GamePhase.PLAYING) it
                    else if (it.currentPlayer == 1) it.copy(time1 = it.time1 + 1)
                    else it.copy(time2 = it.time2 + 1)
                }
            }
        }
    }
}
