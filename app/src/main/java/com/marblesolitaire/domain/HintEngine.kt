package com.marblesolitaire.domain

import com.marblesolitaire.data.model.Board
import com.marblesolitaire.data.model.Move

/**
 * Suggests a "good" next move by exploring a few moves ahead (breadth-first,
 * default [maxDepth] = 3) and returning the first move of the line that reaches
 * the fewest marbles. Visited-state de-duplication keeps the search bounded.
 *
 * Pure and CPU-bound — call from a background dispatcher (e.g. Dispatchers.Default),
 * not the main thread.
 */
class HintEngine(
    private val engine: GameEngine,
    private val maxDepth: Int = 3
) {
    private data class Node(val board: Board, val firstMove: Move, val depth: Int)

    /** First move of the best line found, or null if no moves are available. */
    fun getHint(board: Board): Move? {
        val validMoves = engine.getValidMoves(board)
        if (validMoves.isEmpty()) return null

        val queue = ArrayDeque<Node>()
        val visited = HashSet<Board>()

        // Default to a legal move so we always return something useful.
        var bestMove = validMoves.first()
        var bestMarbles = board.marbleCount()

        for (move in validMoves) {
            val next = engine.applyMove(board, move)
            if (visited.add(next)) queue.add(Node(next, move, 1))
        }

        while (queue.isNotEmpty()) {
            val node = queue.removeFirst()
            val marbles = node.board.marbleCount()
            if (marbles < bestMarbles) {
                bestMarbles = marbles
                bestMove = node.firstMove
            }
            if (node.depth < maxDepth) {
                for (next in engine.getValidMoves(node.board)) {
                    val nb = engine.applyMove(node.board, next)
                    if (visited.add(nb)) queue.add(Node(nb, node.firstMove, node.depth + 1))
                }
            }
        }
        return bestMove
    }
}
