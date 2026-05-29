package com.marblesolitaire.data.model

/** State of a single position on the board. */
enum class CellState { MARBLE, EMPTY, INVALID }

/** A board position together with its current state. */
data class Cell(val row: Int, val col: Int, val state: CellState)
