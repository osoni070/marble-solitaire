package com.marblesolitaire.domain

import com.marblesolitaire.data.model.Board
import com.marblesolitaire.data.model.CellState
import com.marblesolitaire.data.model.Move

/**
 * Pure game logic for peg/marble solitaire. Stateless — every method takes a
 * [Board] and returns a result (or a new [Board]); nothing is mutated in place.
 */
class GameEngine {

    /** Orthogonal jumps only: up, down, left, right (distance 2). */
    private val directions = listOf(-2 to 0, 2 to 0, 0 to -2, 0 to 2)

    /** All legal jumps available on [board]. */
    fun getValidMoves(board: Board): List<Move> {
        val moves = mutableListOf<Move>()
        for (r in 0 until Board.SIZE) {
            for (c in 0 until Board.SIZE) {
                if (board.cells[r][c] != CellState.MARBLE) continue
                for ((dr, dc) in directions) {
                    val mr = r + dr / 2
                    val mc = c + dc / 2
                    val tr = r + dr
                    val tc = c + dc
                    if (tr !in 0 until Board.SIZE || tc !in 0 until Board.SIZE) continue
                    if (board.cells[mr][mc] == CellState.MARBLE &&
                        board.cells[tr][tc] == CellState.EMPTY
                    ) {
                        moves.add(Move(r, c, mr, mc, tr, tc))
                    }
                }
            }
        }
        return moves
    }

    /** Returns a new board with [move] applied; the input board is unchanged. */
    fun applyMove(board: Board, move: Move): Board {
        val newCells = Array(Board.SIZE) { r -> board.cells[r].clone() }
        newCells[move.fromRow][move.fromCol] = CellState.EMPTY
        newCells[move.overRow][move.overCol] = CellState.EMPTY
        newCells[move.toRow][move.toCol] = CellState.MARBLE
        return Board(newCells)
    }

    /** Win: exactly one marble left. */
    fun isWon(board: Board): Boolean = board.marbleCount() == 1

    /** Lost/stuck: no legal moves remain (also true on a win — callers check [isWon] first). */
    fun isLost(board: Board): Boolean = getValidMoves(board).isEmpty()
}
