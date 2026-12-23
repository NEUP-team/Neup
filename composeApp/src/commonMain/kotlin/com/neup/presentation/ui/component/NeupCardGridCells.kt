package com.neup.presentation.ui.component

import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp

private object NeupCardGridCellsDimens {
    val minCardWidth = 300.dp
}

private const val MAX_COLUMN_COUNT = 4

object NeupCardGridCells : GridCells {
    override fun Density.calculateCrossAxisCellSizes(availableSize: Int, spacing: Int): List<Int> {
        val adaptiveCells = GridCells.Adaptive(minSize = NeupCardGridCellsDimens.minCardWidth)
        val adaptiveCellSizes = with(adaptiveCells) {
            calculateCrossAxisCellSizes(availableSize = availableSize, spacing = spacing)
        }
        val columnCount = adaptiveCellSizes.size.coerceAtMost(MAX_COLUMN_COUNT)

        return with(GridCells.Fixed(columnCount)) {
            calculateCrossAxisCellSizes(availableSize = availableSize, spacing = spacing)
        }
    }
}