package com.example.crossword.model

enum class WordDirection(val labelAr: String) {
  ACROSS("أفقي"),
  DOWN("رأسي"),
}

enum class Difficulty(val labelAr: String, val badgeOrder: Int) {
  EASY("سهل", 1),
  MEDIUM("متوسط", 2),
  HARD("صعب", 3),
}

enum class ThemePreference {
  SYSTEM,
  LIGHT,
  DARK,
}

data class GridCoord(val row: Int, val col: Int)

data class ClueEntry(
  val number: Int,
  val direction: WordDirection,
  val startRow: Int,
  val startCol: Int,
  val answer: String,
  val clue: String,
  val orthographyNote: String? = null,
) {
  val length: Int
    get() = answer.length

  fun coords(): List<GridCoord> =
    List(answer.length) { index ->
      when (direction) {
        WordDirection.ACROSS -> GridCoord(startRow, startCol + index)
        WordDirection.DOWN -> GridCoord(startRow + index, startCol)
      }
    }
}

data class CrosswordLevel(
  val id: Int,
  val title: String,
  val category: String,
  val difficulty: Difficulty,
  val rows: Int,
  val cols: Int,
  val clues: List<ClueEntry>,
)

data class CellData(
  val row: Int,
  val col: Int,
  val expectedChar: Char?,
  val numberLabel: Int? = null,
  val acrossClueNumber: Int? = null,
  val downClueNumber: Int? = null,
) {
  val isPlayable: Boolean
    get() = expectedChar != null

  val isIntersection: Boolean
    get() = acrossClueNumber != null && downClueNumber != null
}

enum class CellValidation {
  NONE,
  CORRECT,
  INCORRECT,
}

data class StageProgress(
  val levelId: Int,
  val isUnlocked: Boolean = false,
  val isCompleted: Boolean = false,
  val bestScore: Int = 0,
  val bestStars: Int = 0,
  val bestTimeSeconds: Int? = null,
  val savedInputs: Map<String, String> = emptyMap(),
  val revealedKeys: Set<String> = emptySet(),
)

data class PlayerProgressState(
  val currentLevelId: Int = 1,
  val totalPoints: Int = 0,
  val hintTokens: Int = 6,
  val soundEnabled: Boolean = true,
  val strictOrthography: Boolean = false,
  val themePreference: ThemePreference = ThemePreference.SYSTEM,
  val stages: Map<Int, StageProgress> = emptyMap(),
)

fun GridCoord.key(): String = "$row,$col"
