package com.marblesolitaire

import com.marblesolitaire.data.model.Board
import com.marblesolitaire.data.model.CellState
import com.marblesolitaire.domain.GameEngine
import com.marblesolitaire.domain.HintEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HintEngineTest {

    private val engine = GameEngine()
    private val hintEngine = HintEngine(engine)

    private fun boardOf(marbles: Set<Pair<Int, Int>>): Board {
        val cells = Array(Board.SIZE) { r ->
            Array(Board.SIZE) { c ->
                when {
                    (r to c) in Board.INVALID_POSITIONS -> CellState.INVALID
                    (r to c) in marbles -> CellState.MARBLE
                    else -> CellState.EMPTY
                }
            }
        }
        return Board(cells)
    }

    @Test
    fun hintFromInitialBoardIsALegalMove() {
        val board = Board.initial()
        val hint = hintEngine.getHint(board)
        assertNotNull(hint)
        assertTrue(hint in engine.getValidMoves(board))
    }

    @Test
    fun hintReducesMarbleCountWhenApplied() {
        val board = Board.initial()
        val hint = hintEngine.getHint(board)!!
        val after = engine.applyMove(board, hint)
        assertEquals(board.marbleCount() - 1, after.marbleCount())
    }

    @Test
    fun hintOnDeadBoardIsNull() {
        val board = boardOf(setOf(3 to 2, 3 to 4)) // stranded marbles, no moves
        assertNull(hintEngine.getHint(board))
    }

    @Test
    fun hintOnSingleMarbleIsNull() {
        val board = boardOf(setOf(3 to 3))
        assertNull(hintEngine.getHint(board))
    }

    @Test
    fun hintFindsWinningMoveNearEndGame() {
        // Marbles at (3,3),(3,4) with (3,5) empty: the only line leaves one marble.
        val board = boardOf(setOf(3 to 3, 3 to 4))
        val hint = hintEngine.getHint(board)!!
        val after = engine.applyMove(board, hint)
        assertEquals(1, after.marbleCount())
        assertTrue(engine.isWon(after))
    }
}
