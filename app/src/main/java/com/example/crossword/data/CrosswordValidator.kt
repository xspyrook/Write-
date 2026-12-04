package com.example.crossword.data

import com.example.crossword.model.CrosswordLevel
import com.example.crossword.model.GridCoord
import com.example.crossword.model.WordDirection

data class ValidationIssue(val levelId: Int, val message: String)

object CrosswordValidator {

  fun validateLevel(level: CrosswordLevel): List<ValidationIssue> {
    val issues = mutableListOf<ValidationIssue>()
    val grid = Array(level.rows) { arrayOfNulls<Char>(level.cols) }

    if (level.clues.isEmpty()) {
      issues.add(ValidationIssue(level.id, "Level has no clues"))
      return issues
    }

    for (clue in level.clues) {
      if (clue.answer.length < 2) {
        issues.add(ValidationIssue(level.id, "Clue '${clue.answer}' is shorter than 2 letters"))
      }
      clue.coords().forEachIndexed { idx, coord ->
        if (coord.row !in 0 until level.rows || coord.col !in 0 until level.cols) {
          issues.add(
            ValidationIssue(
              level.id,
              "Clue '${clue.answer}' out of bounds at (${coord.row}, ${coord.col})",
            )
          )
          return@forEachIndexed
        }
        val existing = grid[coord.row][coord.col]
        val ch = clue.answer[idx]
        if (existing != null && existing != ch) {
          issues.add(
            ValidationIssue(
              level.id,
              "Intersection conflict at (${coord.row}, ${coord.col}): '$existing' vs '$ch' in '${clue.answer}'",
            )
          )
        }
        grid[coord.row][coord.col] = ch
      }
    }

    // Verify every maximal horizontal run of length >= 2 matches a declared ACROSS clue
    val acrossKeys =
      level.clues
        .filter { it.direction == WordDirection.ACROSS }
        .associateBy { "${it.startRow},${it.startCol},${it.length}" }

    for (r in 0 until level.rows) {
      var c = 0
      while (c < level.cols) {
        if (grid[r][c] != null) {
          val start = c
          while (c < level.cols && grid[r][c] != null) c++
          val len = c - start
          if (len >= 2 && !acrossKeys.containsKey("$r,$start,$len")) {
            val runWord = (start until c).map { grid[r][it] }.joinToString("")
            issues.add(
              ValidationIssue(
                level.id,
                "Unclued horizontal run '$runWord' at row=$r, col=$start..${c - 1}",
              )
            )
          }
        } else {
          c++
        }
      }
    }

    // Verify every maximal vertical run of length >= 2 matches a declared DOWN clue
    val downKeys =
      level.clues
        .filter { it.direction == WordDirection.DOWN }
        .associateBy { "${it.startRow},${it.startCol},${it.length}" }

    for (c in 0 until level.cols) {
      var r = 0
      while (r < level.rows) {
        if (grid[r][c] != null) {
          val start = r
          while (r < level.rows && grid[r][c] != null) r++
          val len = r - start
          if (len >= 2 && !downKeys.containsKey("$start,$c,$len")) {
            val runWord = (start until r).map { grid[it][c] }.joinToString("")
            issues.add(
              ValidationIssue(
                level.id,
                "Unclued vertical run '$runWord' at col=$c, row=$start..${r - 1}",
              )
            )
          }
        } else {
          r++
        }
      }
    }

    // Verify single connected component of all playable cells
    val allCells = mutableSetOf<GridCoord>()
    for (r in 0 until level.rows) {
      for (c in 0 until level.cols) {
        if (grid[r][c] != null) allCells.add(GridCoord(r, c))
      }
    }
    if (allCells.isNotEmpty()) {
      val visited = mutableSetOf<GridCoord>()
      val queue = ArrayDeque<GridCoord>()
      val first = allCells.first()
      queue.add(first)
      visited.add(first)
      val dirs = listOf(1 to 0, -1 to 0, 0 to 1, 0 to -1)
      while (queue.isNotEmpty()) {
        val cur = queue.removeFirst()
        for ((dr, dc) in dirs) {
          val next = GridCoord(cur.row + dr, cur.col + dc)
          if (next in allCells && next !in visited) {
            visited.add(next)
            queue.add(next)
          }
        }
      }
      if (visited.size != allCells.size) {
        issues.add(
          ValidationIssue(
            level.id,
            "Grid is disconnected: visited ${visited.size} of ${allCells.size} playable cells",
          )
        )
      }
    }

    return issues
  }
}
