package com.marblesolitaire.data.model

/**
 * A single jump: the marble at [fromRow,fromCol] hops over the marble at
 * [overRow,overCol] into the empty cell at [toRow,toCol].
 */
data class Move(
    val fromRow: Int, val fromCol: Int,
    val overRow: Int, val overCol: Int,
    val toRow: Int, val toCol: Int
)
