package com.example.crossword.data

import com.example.crossword.model.CellData
import com.example.crossword.model.CellValidation
import com.example.crossword.model.ClueEntry
import com.example.crossword.model.CrosswordLevel
import com.example.crossword.model.GridCoord
import com.example.crossword.model.WordDirection
import com.example.crossword.model.key

data class NumberedGrid(
  val level: CrosswordLevel,
  val cells: List<List<CellData>>,
  val clues: List<ClueEntry>,
) {
  fun cellAt(coord: GridCoord): CellData? = cells.getOrNull(coord.row)?.getOrNull(coord.col)

  fun clueFor(number: Int?, direction: WordDirection): ClueEntry? =
    if (number == null) null else clues.firstOrNull { it.number == number && it.direction == direction }

  fun activeClue(coord: GridCoord?, direction: WordDirection): ClueEntry? {
    val cell = coord?.let { cellAt(it) } ?: return null
    val num =
      when (direction) {
        WordDirection.ACROSS -> cell.acrossClueNumber
        WordDirection.DOWN -> cell.downClueNumber
      }
    return clueFor(num, direction)
      ?: clueFor(cell.acrossClueNumber, WordDirection.ACROSS)
      ?: clueFor(cell.downClueNumber, WordDirection.DOWN)
  }
}

object CrosswordEngine {

  fun buildGrid(level: CrosswordLevel): NumberedGrid {
    val expectedChars = Array(level.rows) { arrayOfNulls<Char>(level.cols) }
    val startPositions = sortedSetOf<GridCoord>(compareBy({ it.row }, { it.col }))

    for (clue in level.clues) {
      clue.coords().forEachIndexed { idx, coord ->
        expectedChars[coord.row][coord.col] = clue.answer[idx]
      }
      startPositions.add(GridCoord(clue.startRow, clue.startCol))
    }

    val numberMap = mutableMapOf<GridCoord, Int>()
    startPositions.forEachIndexed { idx, coord -> numberMap[coord] = idx + 1 }

    val numberedClues =
      level.clues
        .map { clue ->
          val num = numberMap[GridCoord(clue.startRow, clue.startCol)] ?: 0
          clue.copy(number = num)
        }
        .sortedWith(compareBy({ it.direction.ordinal }, { it.number }))

    val acrossAt = Array(level.rows) { arrayOfNulls<Int>(level.cols) }
    val downAt = Array(level.rows) { arrayOfNulls<Int>(level.cols) }
    for (clue in numberedClues) {
      for (coord in clue.coords()) {
        if (clue.direction == WordDirection.ACROSS) {
          acrossAt[coord.row][coord.col] = clue.number
        } else {
          downAt[coord.row][coord.col] = clue.number
        }
      }
    }

    val cells =
      List(level.rows) { r ->
        List(level.cols) { c ->
          val coord = GridCoord(r, c)
          CellData(
            row = r,
            col = c,
            expectedChar = expectedChars[r][c],
            numberLabel = numberMap[coord],
            acrossClueNumber = acrossAt[r][c],
            downClueNumber = downAt[r][c],
          )
        }
      }

    return NumberedGrid(level = level, cells = cells, clues = numberedClues)
  }

  fun firstPlayableCell(grid: NumberedGrid): GridCoord? {
    val firstClue = grid.clues.firstOrNull()
    if (firstClue != null) return GridCoord(firstClue.startRow, firstClue.startCol)
    for (row in grid.cells) {
      for (cell in row) {
        if (cell.isPlayable) return GridCoord(cell.row, cell.col)
      }
    }
    return null
  }

  fun resolveDirectionForCell(
    grid: NumberedGrid,
    coord: GridCoord,
    preferredDirection: WordDirection,
  ): WordDirection {
    val cell = grid.cellAt(coord) ?: return preferredDirection
    return when (preferredDirection) {
      WordDirection.ACROSS ->
        if (cell.acrossClueNumber != null) WordDirection.ACROSS else WordDirection.DOWN
      WordDirection.DOWN ->
        if (cell.downClueNumber != null) WordDirection.DOWN else WordDirection.ACROSS
    }
  }

  fun toggleDirectionIfPossible(
    grid: NumberedGrid,
    coord: GridCoord,
    currentDirection: WordDirection,
  ): WordDirection {
    val cell = grid.cellAt(coord) ?: return currentDirection
    return if (currentDirection == WordDirection.ACROSS && cell.downClueNumber != null) {
      WordDirection.DOWN
    } else if (currentDirection == WordDirection.DOWN && cell.acrossClueNumber != null) {
      WordDirection.ACROSS
    } else {
      currentDirection
    }
  }

  fun nextCellAfterInput(
    grid: NumberedGrid,
    current: GridCoord,
    direction: WordDirection,
    inputs: Map<String, String>,
  ): GridCoord {
    val activeClue = grid.activeClue(current, direction) ?: return current
    val coords = activeClue.coords()
    val currentIdx = coords.indexOf(current)
    if (currentIdx == -1) return current

    // Prefer the next empty cell in the active word after currentIdx
    for (i in (currentIdx + 1) until coords.size) {
      val nextCoord = coords[i]
      if (inputs[nextCoord.key()].isNullOrEmpty()) {
        return nextCoord
      }
    }
    // Otherwise step forward by 1 inside the same word if possible
    if (currentIdx + 1 < coords.size) {
      return coords[currentIdx + 1]
    }
    // Or if at the end of the word, look for any earlier unfilled cell in the word
    for (i in 0 until currentIdx) {
      val candidate = coords[i]
      if (inputs[candidate.key()].isNullOrEmpty()) {
        return candidate
      }
    }
    return current
  }

  fun stepMove(
    grid: NumberedGrid,
    current: GridCoord,
    dRow: Int,
    dCol: Int,
  ): GridCoord {
    var r = current.row + dRow
    var c = current.col + dCol
    while (r in 0 until grid.level.rows && c in 0 until grid.level.cols) {
      val cell = grid.cells[r][c]
      if (cell.isPlayable) return GridCoord(r, c)
      r += dRow
      c += dCol
    }
    return current
  }

  fun previousCellInWord(
    grid: NumberedGrid,
    current: GridCoord,
    direction: WordDirection,
  ): GridCoord? {
    val activeClue = grid.activeClue(current, direction)
    if (activeClue != null) {
      val coords = activeClue.coords()
      val idx = coords.indexOf(current)
      if (idx > 0) return coords[idx - 1]
    }
    val dRow = if (direction == WordDirection.DOWN) -1 else 0
    val dCol = if (direction == WordDirection.ACROSS) -1 else 0
    val candidate = stepMove(grid, current, dRow, dCol)
    return if (candidate != current) candidate else null
  }

  fun isWordSolved(
    clue: ClueEntry,
    grid: NumberedGrid,
    inputs: Map<String, String>,
    strictOrthography: Boolean,
  ): Boolean {
    return clue.coords().all { coord ->
      val expected = grid.cellAt(coord)?.expectedChar ?: return@all false
      val entered = inputs[coord.key()]?.firstOrNull()
      ArabicNormalizer.matches(entered, expected, strictOrthography)
    }
  }

  fun isGridSolved(
    grid: NumberedGrid,
    inputs: Map<String, String>,
    strictOrthography: Boolean,
  ): Boolean {
    for (row in grid.cells) {
      for (cell in row) {
        val expected = cell.expectedChar ?: continue
        val entered = inputs[GridCoord(cell.row, cell.col).key()]?.firstOrNull()
        if (!ArabicNormalizer.matches(entered, expected, strictOrthography)) {
          return false
        }
      }
    }
    return true
  }

  fun validateCells(
    grid: NumberedGrid,
    inputs: Map<String, String>,
    strictOrthography: Boolean,
  ): Map<String, CellValidation> {
    val result = mutableMapOf<String, CellValidation>()
    for (row in grid.cells) {
      for (cell in row) {
        val expected = cell.expectedChar ?: continue
        val key = GridCoord(cell.row, cell.col).key()
        val entered = inputs[key]?.firstOrNull()
        if (entered != null) {
          result[key] =
            if (ArabicNormalizer.matches(entered, expected, strictOrthography)) {
              CellValidation.CORRECT
            } else {
              CellValidation.INCORRECT
            }
        }
      }
    }
    return result
  }

  fun countFilledPlayableCells(grid: NumberedGrid, inputs: Map<String, String>): Pair<Int, Int> {
    var filled = 0
    var total = 0
    for (row in grid.cells) {
      for (cell in row) {
        if (!cell.isPlayable) continue
        total++
        if (!inputs[GridCoord(cell.row, cell.col).key()].isNullOrEmpty()) {
          filled++
        }
      }
    }
    return filled to total
  }
}
