package com.marblesolitaire.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.marblesolitaire.data.model.Board
import com.marblesolitaire.ui.theme.marbleColorAt

/**
 * The 7x7 board on a soft white "tray". Marbles are candy-colored per cell;
 * [accent] tints the active player's selection and destination highlights.
 */
@Composable
fun BoardGrid(
    board: Board,
    selectedCell: Pair<Int, Int>?,
    validDestinations: Set<Pair<Int, Int>>,
    accent: Color,
    onCellTap: (row: Int, col: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(30.dp)
    Column(
        modifier = modifier
            .shadow(10.dp, shape, clip = false)
            .clip(shape)
            .background(Color.White.copy(alpha = 0.66f))
            .padding(10.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        for (r in 0 until Board.SIZE) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                for (c in 0 until Board.SIZE) {
                    MarbleCell(
                        state = board.cells[r][c],
                        isSelected = selectedCell == r to c,
                        isValidDestination = (r to c) in validDestinations,
                        marbleColor = marbleColorAt(r, c),
                        accent = accent,
                        onClick = { onCellTap(r, c) }
                    )
                }
            }
        }
    }
}
