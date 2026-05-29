package com.marblesolitaire.data.model

/**
 * Immutable 7x7 cross-shaped board.
 *
 * Not a `data class`: the auto-generated `equals`/`hashCode` would compare the
 * backing [Array] by reference. We override both with content-based
 * implementations so undo comparisons and BFS visited-state de-duplication work.
 */
class Board(val cells: Array<Array<CellState>>) {

    fun marbleCount(): Int = cells.sumOf { row -> row.count { it == CellState.MARBLE } }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Board) return false
        return cells.contentDeepEquals(other.cells)
    }

    override fun hashCode(): Int = cells.contentDeepHashCode()

    companion object {
        const val SIZE = 7

        /** The four 2x2 corner blocks that are off the cross. */
        val INVALID_POSITIONS: Set<Pair<Int, Int>> = setOf(
            0 to 0, 0 to 1, 1 to 0, 1 to 1,
            0 to 5, 0 to 6, 1 to 5, 1 to 6,
            5 to 0, 5 to 1, 6 to 0, 6 to 1,
            5 to 5, 5 to 6, 6 to 5, 6 to 6
        )

        /** Standard English-board start: every valid cell filled except the center hole. */
        fun initial(): Board {
            val cells = Array(SIZE) { r ->
                Array(SIZE) { c ->
                    when {
                        (r to c) in INVALID_POSITIONS -> CellState.INVALID
                        r == 3 && c == 3 -> CellState.EMPTY // center hole
                        else -> CellState.MARBLE
                    }
                }
            }
            return Board(cells)
        }
    }
}
