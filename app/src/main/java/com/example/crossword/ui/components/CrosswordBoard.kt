package com.example.crossword.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.crossword.data.NumberedGrid
import com.example.crossword.model.CellData
import com.example.crossword.model.CellValidation
import com.example.crossword.model.GridCoord
import com.example.crossword.model.WordDirection
import com.example.crossword.model.key
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.LocalCrosswordPalette

@Composable
fun CrosswordBoard(
  grid: NumberedGrid,
  selectedCoord: GridCoord?,
  direction: WordDirection,
  inputs: Map<String, String>,
  revealedKeys: Set<String>,
  validations: Map<String, CellValidation>,
  onCellTap: (GridCoord) -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = LocalCrosswordPalette.current
  val activeClue = remember(grid, selectedCoord, direction) {
    grid.activeClue(selectedCoord, direction)
  }
  val activeWordCoords = remember(activeClue) {
    activeClue?.coords()?.toSet() ?: emptySet()
  }

  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(18.dp),
    color = palette.gridBackdrop,
    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
    tonalElevation = 2.dp,
    shadowElevation = 3.dp,
  ) {
    BoxWithConstraints(
      modifier = Modifier.padding(8.dp),
      contentAlignment = Alignment.Center,
    ) {
      val cols = grid.level.cols
      val rows = grid.level.rows
      val spacing = if (cols >= 9) 2.5.dp else 3.5.dp
      val maxBoardSize = minOf(maxWidth, maxHeight)
      val cellDim = ((maxBoardSize - spacing * (cols - 1)) / cols).coerceAtLeast(24.dp)
      val letterSizeSp = when {
        cols <= 5 -> 22.sp
        cols <= 7 -> 18.sp
        cols <= 9 -> 15.sp
        else -> 13.5.sp
      }
      val numberSizeSp = when {
        cols <= 6 -> 10.sp
        cols <= 8 -> 8.5.sp
        else -> 7.5.sp
      }

      Column(
        verticalArrangement = Arrangement.spacedBy(spacing),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        for (r in 0 until rows) {
          Row(
            horizontalArrangement = Arrangement.spacedBy(spacing),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            for (c in 0 until cols) {
              val cell = grid.cells[r][c]
              val coord = GridCoord(r, c)
              val key = coord.key()
              val isSelected = selectedCoord == coord
              val isInActiveWord = coord in activeWordCoords

              CrosswordCellView(
                cell = cell,
                enteredText = inputs[key].orEmpty(),
                isSelected = isSelected,
                isInActiveWord = isInActiveWord,
                isRevealed = key in revealedKeys,
                validation = validations[key] ?: CellValidation.NONE,
                letterSize = letterSizeSp,
                numberSize = numberSizeSp,
                onClick = { onCellTap(coord) },
                modifier = Modifier.size(cellDim),
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun CrosswordCellView(
  cell: CellData,
  enteredText: String,
  isSelected: Boolean,
  isInActiveWord: Boolean,
  isRevealed: Boolean,
  validation: CellValidation,
  letterSize: androidx.compose.ui.unit.TextUnit,
  numberSize: androidx.compose.ui.unit.TextUnit,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = LocalCrosswordPalette.current
  val cornerShape = RoundedCornerShape(6.dp)

  if (!cell.isPlayable) {
    Box(
      modifier =
        modifier
          .aspectRatio(1f)
          .clip(cornerShape)
          .background(palette.blockCell)
    )
    return
  }

  val targetBg =
    when {
      isSelected -> palette.cellActive
      validation == CellValidation.INCORRECT -> palette.cellError
      validation == CellValidation.CORRECT -> palette.cellCorrect
      isInActiveWord && cell.isIntersection -> palette.cellIntersection
      isInActiveWord -> palette.cellActiveWord
      isRevealed -> palette.cellHinted
      else -> palette.cellDefault
    }

  val bgColor by animateColorAsState(
    targetValue = targetBg,
    animationSpec = tween(durationMillis = 150),
    label = "cell_bg",
  )

  val borderColor =
    when {
      isSelected -> palette.activeCellBorder
      validation == CellValidation.INCORRECT -> palette.errorText
      isInActiveWord -> palette.activeCellBorder.copy(alpha = 0.45f)
      else -> palette.cellBorder.copy(alpha = 0.7f)
    }

  val borderWidth = if (isSelected) 2.dp else 1.dp

  val textColor =
    when {
      validation == CellValidation.INCORRECT -> palette.errorText
      isRevealed -> MaterialTheme.colorScheme.secondary
      else -> MaterialTheme.colorScheme.onSurface
    }

  Box(
    modifier =
      modifier
        .aspectRatio(1f)
        .clip(cornerShape)
        .background(bgColor)
        .border(borderWidth, borderColor, cornerShape)
        .clickable(onClick = onClick)
        .testTag("cell_${cell.row}_${cell.col}"),
  ) {
    if (cell.numberLabel != null) {
      Text(
        text = cell.numberLabel.toString(),
        fontSize = numberSize,
        fontWeight = FontWeight.Bold,
        lineHeight = numberSize,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.align(Alignment.TopStart).padding(start = 3.dp, top = 1.dp),
      )
    }

    if (isRevealed) {
      Box(
        modifier =
          Modifier.align(Alignment.BottomEnd)
            .padding(3.dp)
            .size(4.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.secondary)
      )
    }

    Text(
      text = enteredText,
      fontFamily = CairoFontFamily,
      fontSize = letterSize,
      fontWeight = FontWeight.Bold,
      color = textColor,
      modifier = Modifier.align(Alignment.Center).padding(top = 2.dp),
    )
  }
}
