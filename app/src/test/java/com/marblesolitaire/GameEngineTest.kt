package com.marblesolitaire

import com.marblesolitaire.data.model.Board
import com.marblesolitaire.data.model.CellState
import com.marblesolitaire.data.model.Move
import com.marblesolitaire.domain.GameEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class GameEngineTest {

    private val engine = GameEngine()

    /** Build a board with [marbles] filled, valid corners INVALID, everything else EMPTY. */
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
    fun initialBoardHas32Marbles() {
        assertEquals(32, Board.initial().marbleCount())
    }

    @Test
    fun initialBoardHasFourValidMoves() {
        // Only the four marbles two cells from the center can jump into the hole.
        assertEquals(4, engine.getValidMoves(Board.initial()).size)
    }

    @Test
    fun allInitialMovesAreOrthogonalDistanceTwoInBounds() {
        for (m in engine.getValidMoves(Board.initial())) {
            val dr = m.toRow - m.fromRow
            val dc = m.toCol - m.fromCol
            // Exactly one axis changes, by 2 (no diagonal, no distance-1).
            assertTrue((abs(dr) == 2 && dc == 0) || (abs(dc) == 2 && dr == 0))
            // The jumped cell is the midpoint.
            assertEquals((m.fromRow + m.toRow) / 2, m.overRow)
            assertEquals((m.fromCol + m.toCol) / 2, m.overCol)
            // Destination in bounds.
            assertTrue(m.toRow in 0 until Board.SIZE && m.toCol in 0 until Board.SIZE)
        }
    }

    @Test
    fun applyMoveTransformsExactlyThreeCells() {
        val board = Board.initial()
        val move = engine.getValidMoves(board).first()
        val result = engine.applyMove(board, move)

        assertEquals(CellState.EMPTY, result.cells[move.fromRow][move.fromCol])
        assertEquals(CellState.EMPTY, result.cells[move.overRow][move.overCol])
        assertEquals(CellState.MARBLE, result.cells[move.toRow][move.toCol])
        assertEquals(board.marbleCount() - 1, result.marbleCount())
    }

    @Test
    fun applyMoveDoesNotMutateOriginalBoard() {
        val board = Board.initial()
        val before = board.marbleCount()
        val move = engine.getValidMoves(board).first()
        engine.applyMove(board, move)
        assertEquals(before, board.marbleCount())
    }

    @Test
    fun singleMarbleIsWonAndHasNoMoves() {
        val board = boardOf(setOf(3 to 3))
        assertTrue(engine.isWon(board))
        assertTrue(engine.isLost(board))
    }

    @Test
    fun strandedMarblesAreLostButNotWon() {
        // Two marbles with an empty gap between them: no jump possible.
        val board = boardOf(setOf(3 to 2, 3 to 4))
        assertFalse(engine.isWon(board))
        assertTrue(engine.isLost(board))
        assertTrue(engine.getValidMoves(board).isEmpty())
    }

    @Test
    fun jumpBlockedWhenDestinationIsInvalidCorner() {
        // (0,2) over (0,3) -> (0,4) is the only legal jump. The reverse would land
        // on the invalid corner cell (0,1), so it must not be generated.
        val board = boardOf(setOf(0 to 2, 0 to 3))
        val moves = engine.getValidMoves(board)
        assertEquals(1, moves.size)
        assertEquals(Move(0, 2, 0, 3, 0, 4), moves.first())
    }
}
