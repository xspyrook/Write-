package com.example

import com.example.crossword.data.ArabicNormalizer
import com.example.crossword.data.CrosswordEngine
import com.example.crossword.data.CrosswordLevels
import com.example.crossword.data.CrosswordValidator
import com.example.crossword.model.GridCoord
import com.example.crossword.model.WordDirection
import com.example.crossword.model.key
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CrosswordValidationTest {

  @Test
  fun `all 10 levels have zero coordinate, intersection, run, or connectivity issues`() {
    assertEquals(10, CrosswordLevels.levels.size)
    val allIssues = CrosswordLevels.levels.flatMap { CrosswordValidator.validateLevel(it) }
    assertTrue(
      "Expected 0 validation issues across all 10 levels, found:\n" +
        allIssues.joinToString("\n") { "Stage ${it.levelId}: ${it.message}" },
      allIssues.isEmpty(),
    )
  }

  @Test
  fun `rtl numbering and cursor advancement work accurately`() {
    val stage1 = CrosswordLevels.findById(1)
    val grid = CrosswordEngine.buildGrid(stage1)

    val start = GridCoord(0, 0)
    val nextAcross = CrosswordEngine.nextCellAfterInput(grid, start, WordDirection.ACROSS, emptyMap())
    assertEquals(GridCoord(0, 1), nextAcross)

    val nextDown = CrosswordEngine.nextCellAfterInput(grid, start, WordDirection.DOWN, emptyMap())
    assertEquals(GridCoord(1, 0), nextDown)

    val prevAcross = CrosswordEngine.previousCellInWord(grid, GridCoord(0, 2), WordDirection.ACROSS)
    assertEquals(GridCoord(0, 1), prevAcross)
  }

  @Test
  fun `arabic flexible vs strict orthography matching behaves accurately`() {
    assertTrue(ArabicNormalizer.matches('ا', 'أ', strictOrthography = false))
    assertTrue(ArabicNormalizer.matches('ه', 'ة', strictOrthography = false))
    assertFalse(ArabicNormalizer.matches('ا', 'أ', strictOrthography = true))
    assertFalse(ArabicNormalizer.matches('ه', 'ة', strictOrthography = true))
    assertTrue(ArabicNormalizer.matches('أ', 'أ', strictOrthography = true))
  }

  @Test
  fun `grid solved check detects complete puzzle`() {
    val stage1 = CrosswordLevels.findById(1)
    val grid = CrosswordEngine.buildGrid(stage1)
    val filled = mutableMapOf<String, String>()
    for (row in grid.cells) {
      for (cell in row) {
        val ch = cell.expectedChar ?: continue
        filled[GridCoord(cell.row, cell.col).key()] = ch.toString()
      }
    }
    assertTrue(CrosswordEngine.isGridSolved(grid, filled, strictOrthography = true))
  }
}
