package com.example.crossword.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.crossword.audio.SoundEffectsPlayer
import com.example.crossword.data.ArabicNormalizer
import com.example.crossword.data.CrosswordEngine
import com.example.crossword.data.CrosswordLevels
import com.example.crossword.data.NumberedGrid
import com.example.crossword.data.ProgressRepository
import com.example.crossword.model.CellValidation
import com.example.crossword.model.ClueEntry
import com.example.crossword.model.CrosswordLevel
import com.example.crossword.model.Difficulty
import com.example.crossword.model.GridCoord
import com.example.crossword.model.PlayerProgressState
import com.example.crossword.model.StageProgress
import com.example.crossword.model.ThemePreference
import com.example.crossword.model.WordDirection
import com.example.crossword.model.key
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CompletionSummary(
  val levelId: Int,
  val levelTitle: String,
  val scoreEarned: Int,
  val starsEarned: Int,
  val elapsedSeconds: Int,
  val mistakesCount: Int,
  val hintsUsed: Int,
  val bonusTokensEarned: Int,
  val hasNextStage: Boolean,
)

data class GameUiState(
  val level: CrosswordLevel = CrosswordLevels.levels.first(),
  val grid: NumberedGrid = CrosswordEngine.buildGrid(CrosswordLevels.levels.first()),
  val selectedCoord: GridCoord? = CrosswordEngine.firstPlayableCell(CrosswordEngine.buildGrid(CrosswordLevels.levels.first())),
  val direction: WordDirection = WordDirection.ACROSS,
  val inputs: Map<String, String> = emptyMap(),
  val revealedKeys: Set<String> = emptySet(),
  val validations: Map<String, CellValidation> = emptyMap(),
  val elapsedSeconds: Int = 0,
  val timerVisible: Boolean = true,
  val mistakesCount: Int = 0,
  val hintsUsed: Int = 0,
  val isSolved: Boolean = false,
  val completionSummary: CompletionSummary? = null,
  val statusMessage: String? = null,
)

class CrosswordViewModel(application: Application) : AndroidViewModel(application) {

  private val repository = ProgressRepository(application.applicationContext)
  private val soundPlayer = SoundEffectsPlayer()

  val progressState: StateFlow<PlayerProgressState> =
    repository.progressFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5_000),
      initialValue = PlayerProgressState(
        stages = CrosswordLevels.levels.associate { it.id to StageProgress(it.id, isUnlocked = it.id == 1) }
      ),
    )

  private val _gameState = MutableStateFlow(GameUiState())
  val gameState: StateFlow<GameUiState> = _gameState.asStateFlow()

  private var timerJob: Job? = null
  private var solvedClueKeys: Set<String> = emptySet()

  init {
    viewModelScope.launch {
      progressState.collect { progress ->
        soundPlayer.enabled = progress.soundEnabled
      }
    }
  }

  fun startStage(levelId: Int, resetBoard: Boolean = false) {
    val level = CrosswordLevels.findById(levelId)
    val grid = CrosswordEngine.buildGrid(level)
    val stage = progressState.value.stages[levelId]

    val initialInputs = if (resetBoard) emptyMap() else stage?.savedInputs ?: emptyMap()
    val initialRevealed = if (resetBoard) emptySet() else stage?.revealedKeys ?: emptySet()
    val firstCoord = CrosswordEngine.firstPlayableCell(grid)
    val initialDir =
      firstCoord?.let { CrosswordEngine.resolveDirectionForCell(grid, it, WordDirection.ACROSS) }
        ?: WordDirection.ACROSS

    val strict = progressState.value.strictOrthography
    val alreadySolved =
      CrosswordEngine.isGridSolved(grid, initialInputs, strictOrthography = strict)

    solvedClueKeys = computeSolvedClueKeys(grid, initialInputs, strict)

    _gameState.value =
      GameUiState(
        level = level,
        grid = grid,
        selectedCoord = firstCoord,
        direction = initialDir,
        inputs = initialInputs,
        revealedKeys = initialRevealed,
        validations = emptyMap(),
        elapsedSeconds = 0,
        timerVisible = _gameState.value.timerVisible,
        mistakesCount = 0,
        hintsUsed = initialRevealed.size,
        isSolved = alreadySolved,
        completionSummary = null,
        statusMessage = null,
      )

    viewModelScope.launch {
      repository.updateProgress { cur -> cur.copy(currentLevelId = levelId) }
    }

    if (!alreadySolved) {
      startTimer()
    } else {
      stopTimer()
    }
  }

  fun unlockStageForPractice(levelId: Int) {
    viewModelScope.launch {
      repository.updateProgress { cur ->
        val existing = cur.stages[levelId] ?: StageProgress(levelId)
        cur.copy(stages = cur.stages + (levelId to existing.copy(isUnlocked = true)))
      }
    }
  }

  fun toggleSound() {
    viewModelScope.launch {
      repository.updateProgress { cur -> cur.copy(soundEnabled = !cur.soundEnabled) }
    }
  }

  fun toggleTheme() {
    viewModelScope.launch {
      repository.updateProgress { cur ->
        val nextTheme =
          when (cur.themePreference) {
            ThemePreference.SYSTEM -> ThemePreference.LIGHT
            ThemePreference.LIGHT -> ThemePreference.DARK
            ThemePreference.DARK -> ThemePreference.SYSTEM
          }
        cur.copy(themePreference = nextTheme)
      }
    }
  }

  fun setThemePreference(pref: ThemePreference) {
    viewModelScope.launch {
      repository.updateProgress { cur -> cur.copy(themePreference = pref) }
    }
  }

  fun toggleStrictOrthography() {
    viewModelScope.launch {
      repository.updateProgress { cur -> cur.copy(strictOrthography = !cur.strictOrthography) }
    }
  }

  fun toggleTimerVisibility() {
    _gameState.update { it.copy(timerVisible = !it.timerVisible) }
  }

  fun clearStatusMessage() {
    _gameState.update { it.copy(statusMessage = null) }
  }

  fun onCellTapped(coord: GridCoord) {
    val state = _gameState.value
    val cell = state.grid.cellAt(coord) ?: return
    if (!cell.isPlayable) return

    val newDir =
      if (state.selectedCoord == coord) {
        CrosswordEngine.toggleDirectionIfPossible(state.grid, coord, state.direction)
      } else {
        CrosswordEngine.resolveDirectionForCell(state.grid, coord, state.direction)
      }

    _gameState.update { it.copy(selectedCoord = coord, direction = newDir, statusMessage = null) }
  }

  fun onClueSelected(clue: ClueEntry) {
    val coord = GridCoord(clue.startRow, clue.startCol)
    _gameState.update {
      it.copy(
        selectedCoord = coord,
        direction = clue.direction,
        statusMessage = null,
      )
    }
  }

  fun switchDirection() {
    val state = _gameState.value
    val coord = state.selectedCoord ?: return
    val toggled = CrosswordEngine.toggleDirectionIfPossible(state.grid, coord, state.direction)
    _gameState.update { it.copy(direction = toggled) }
  }

  fun moveArrow(dRow: Int, dCol: Int) {
    val state = _gameState.value
    val coord = state.selectedCoord ?: return
    val next = CrosswordEngine.stepMove(state.grid, coord, dRow, dCol)
    if (next != coord) {
      val resolvedDir = CrosswordEngine.resolveDirectionForCell(state.grid, next, state.direction)
      _gameState.update { it.copy(selectedCoord = next, direction = resolvedDir) }
    }
  }

  fun onInputLetter(letter: Char) {
    val state = _gameState.value
    if (state.isSolved) return
    val coord = state.selectedCoord ?: return
    val cell = state.grid.cellAt(coord) ?: return
    if (!cell.isPlayable) return

    val coordKey = coord.key()
    val updatedInputs = state.inputs.toMutableMap()
    if (coordKey !in state.revealedKeys) {
      updatedInputs[coordKey] = letter.toString()
      soundPlayer.playKeyTap()
    }

    val updatedValidations = state.validations.toMutableMap().apply { remove(coordKey) }
    val nextCoord =
      CrosswordEngine.nextCellAfterInput(state.grid, coord, state.direction, updatedInputs)

    applyInputUpdate(updatedInputs, updatedValidations, nextCoord)
  }

  fun onBackspace() {
    val state = _gameState.value
    if (state.isSolved) return
    val coord = state.selectedCoord ?: return
    val coordKey = coord.key()

    val updatedInputs = state.inputs.toMutableMap()
    val updatedValidations = state.validations.toMutableMap()

    val currentVal = updatedInputs[coordKey]
    if (!currentVal.isNullOrEmpty() && coordKey !in state.revealedKeys) {
      updatedInputs.remove(coordKey)
      updatedValidations.remove(coordKey)
      soundPlayer.playBackspace()
      applyInputUpdate(updatedInputs, updatedValidations, coord)
    } else {
      val prev = CrosswordEngine.previousCellInWord(state.grid, coord, state.direction)
      if (prev != null) {
        val prevKey = prev.key()
        if (prevKey !in state.revealedKeys) {
          updatedInputs.remove(prevKey)
          updatedValidations.remove(prevKey)
        }
        soundPlayer.playBackspace()
        applyInputUpdate(updatedInputs, updatedValidations, prev)
      }
    }
  }

  fun revealActiveCell() {
    val state = _gameState.value
    if (state.isSolved) return
    val coord = state.selectedCoord ?: return
    val cell = state.grid.cellAt(coord) ?: return
    val expected = cell.expectedChar ?: return
    val coordKey = coord.key()

    if (coordKey in state.revealedKeys) {
      val next = CrosswordEngine.nextCellAfterInput(state.grid, coord, state.direction, state.inputs)
      _gameState.update { it.copy(selectedCoord = next, statusMessage = "هذا الحرف مكشوف مسبقاً") }
      return
    }

    if (progressState.value.hintTokens < 1) {
      soundPlayer.playError()
      _gameState.update {
        it.copy(statusMessage = "لا توجد نقاط مساعدة كافية! أكمل المراحل لكسب المزيد.")
      }
      return
    }

    val updatedInputs = state.inputs.toMutableMap().apply { put(coordKey, expected.toString()) }
    val updatedRevealed = state.revealedKeys + coordKey
    val updatedValidations = state.validations.toMutableMap().apply { put(coordKey, CellValidation.CORRECT) }
    val nextCoord = CrosswordEngine.nextCellAfterInput(state.grid, coord, state.direction, updatedInputs)

    soundPlayer.playHint()
    viewModelScope.launch {
      repository.updateProgress { cur -> cur.copy(hintTokens = (cur.hintTokens - 1).coerceAtLeast(0)) }
    }
    _gameState.update { it.copy(revealedKeys = updatedRevealed, hintsUsed = it.hintsUsed + 1) }
    applyInputUpdate(updatedInputs, updatedValidations, nextCoord, updatedRevealed)
  }

  fun revealActiveWord() {
    val state = _gameState.value
    if (state.isSolved) return
    val clue = state.grid.activeClue(state.selectedCoord, state.direction) ?: return

    val cost = 2
    if (progressState.value.hintTokens < cost) {
      soundPlayer.playError()
      _gameState.update {
        it.copy(statusMessage = "تحتاج إلى نقطتي مساعدة لكشف الكلمة كاملة")
      }
      return
    }

    val updatedInputs = state.inputs.toMutableMap()
    val updatedRevealed = state.revealedKeys.toMutableSet()
    val updatedValidations = state.validations.toMutableMap()
    var newlyRevealedCount = 0

    clue.coords().forEachIndexed { idx, c ->
      val key = c.key()
      if (key !in updatedRevealed) {
        newlyRevealedCount++
      }
      updatedInputs[key] = clue.answer[idx].toString()
      updatedRevealed.add(key)
      updatedValidations[key] = CellValidation.CORRECT
    }

    if (newlyRevealedCount == 0) {
      _gameState.update { it.copy(statusMessage = "الكلمة مكشوفة بالكامل") }
      return
    }

    soundPlayer.playHint()
    viewModelScope.launch {
      repository.updateProgress { cur ->
        cur.copy(hintTokens = (cur.hintTokens - cost).coerceAtLeast(0))
      }
    }
    _gameState.update { it.copy(revealedKeys = updatedRevealed, hintsUsed = it.hintsUsed + 1) }
    applyInputUpdate(updatedInputs, updatedValidations, state.selectedCoord, updatedRevealed)
  }

  fun checkErrors() {
    val state = _gameState.value
    if (state.isSolved) return
    val strict = progressState.value.strictOrthography
    val validations = CrosswordEngine.validateCells(state.grid, state.inputs, strict)
    val errorCount = validations.values.count { it == CellValidation.INCORRECT }

    if (errorCount > 0) {
      soundPlayer.playError()
      _gameState.update {
        it.copy(
          validations = validations,
          mistakesCount = it.mistakesCount + errorCount,
          statusMessage = "تم العثور على $errorCount حروف تحتاج لتصحيح",
        )
      }
    } else {
      val (filled, total) = CrosswordEngine.countFilledPlayableCells(state.grid, state.inputs)
      soundPlayer.playHint()
      val msg =
        if (filled == 0) "ابدأ بكتابة الحروف أولاً للتحقق منها"
        else "جميع الحروف المكتوبة ($filled من $total) صحيحة!"
      _gameState.update { it.copy(validations = validations, statusMessage = msg) }
    }
  }

  fun restartCurrentStage() {
    startStage(_gameState.value.level.id, resetBoard = true)
    viewModelScope.launch {
      val levelId = _gameState.value.level.id
      repository.updateProgress { cur ->
        val existing = cur.stages[levelId] ?: StageProgress(levelId, isUnlocked = true)
        cur.copy(
          stages =
            cur.stages +
              (levelId to existing.copy(savedInputs = emptyMap(), revealedKeys = emptySet()))
        )
      }
    }
  }

  fun dismissCompletionModal() {
    _gameState.update { it.copy(completionSummary = null) }
  }

  private fun applyInputUpdate(
    updatedInputs: Map<String, String>,
    updatedValidations: Map<String, CellValidation>,
    nextCoord: GridCoord?,
    updatedRevealed: Set<String> = _gameState.value.revealedKeys,
  ) {
    val state = _gameState.value
    val strict = progressState.value.strictOrthography

    val newSolvedClues = computeSolvedClueKeys(state.grid, updatedInputs, strict)
    val newlyCompletedWord = newSolvedClues.size > solvedClueKeys.size
    solvedClueKeys = newSolvedClues

    val solvedNow = CrosswordEngine.isGridSolved(state.grid, updatedInputs, strict)

    if (solvedNow) {
      stopTimer()
      // Normalize canonical answers cleanly upon full puzzle completion
      val canonicalInputs = updatedInputs.toMutableMap()
      for (row in state.grid.cells) {
        for (cell in row) {
          val ch = cell.expectedChar ?: continue
          canonicalInputs[GridCoord(cell.row, cell.col).key()] = ch.toString()
        }
      }

      val summary = computeCompletionSummary(state, canonicalInputs)
      soundPlayer.playStageComplete()

      _gameState.update {
        it.copy(
          inputs = canonicalInputs,
          revealedKeys = updatedRevealed,
          validations = emptyMap(),
          selectedCoord = nextCoord,
          isSolved = true,
          completionSummary = summary,
          statusMessage = null,
        )
      }

      persistStageCompletion(state.level.id, summary, canonicalInputs, updatedRevealed)
    } else {
      if (newlyCompletedWord) {
        soundPlayer.playWordSolved()
      }
      _gameState.update {
        it.copy(
          inputs = updatedInputs,
          revealedKeys = updatedRevealed,
          validations = updatedValidations,
          selectedCoord = nextCoord,
          statusMessage = null,
        )
      }
      persistBoardDraft(state.level.id, updatedInputs, updatedRevealed)
    }
  }

  private fun computeSolvedClueKeys(
    grid: NumberedGrid,
    inputs: Map<String, String>,
    strict: Boolean,
  ): Set<String> =
    grid.clues
      .filter { CrosswordEngine.isWordSolved(it, grid, inputs, strict) }
      .map { "${it.direction.name}_${it.number}" }
      .toSet()

  private fun computeCompletionSummary(
    state: GameUiState,
    finalInputs: Map<String, String>,
  ): CompletionSummary {
    val base =
      when (state.level.difficulty) {
        Difficulty.EASY -> 120
        Difficulty.MEDIUM -> 200
        Difficulty.HARD -> 320
      }
    val timeBonus = (180 - state.elapsedSeconds).coerceIn(0, 90)
    val penalty = (state.hintsUsed * 12) + (state.mistakesCount * 10)
    val score = (base + timeBonus - penalty).coerceAtLeast(40)

    val stars =
      when {
        state.hintsUsed <= 1 && state.mistakesCount <= 1 -> 3
        state.hintsUsed <= 3 && state.mistakesCount <= 4 -> 2
        else -> 1
      }

    val wasCompletedBefore = progressState.value.stages[state.level.id]?.isCompleted == true
    val bonusTokens = if (wasCompletedBefore) 1 else 2
    val hasNext = CrosswordLevels.levels.any { it.id == state.level.id + 1 }

    return CompletionSummary(
      levelId = state.level.id,
      levelTitle = state.level.title,
      scoreEarned = score,
      starsEarned = stars,
      elapsedSeconds = state.elapsedSeconds,
      mistakesCount = state.mistakesCount,
      hintsUsed = state.hintsUsed,
      bonusTokensEarned = bonusTokens,
      hasNextStage = hasNext,
    )
  }

  private fun persistBoardDraft(
    levelId: Int,
    inputs: Map<String, String>,
    revealedKeys: Set<String>,
  ) {
    viewModelScope.launch {
      repository.updateProgress { cur ->
        val existing = cur.stages[levelId] ?: StageProgress(levelId, isUnlocked = true)
        cur.copy(
          stages =
            cur.stages +
              (levelId to existing.copy(savedInputs = inputs, revealedKeys = revealedKeys))
        )
      }
    }
  }

  private fun persistStageCompletion(
    levelId: Int,
    summary: CompletionSummary,
    inputs: Map<String, String>,
    revealedKeys: Set<String>,
  ) {
    viewModelScope.launch {
      repository.updateProgress { cur ->
        val existing = cur.stages[levelId] ?: StageProgress(levelId, isUnlocked = true)
        val prevBestScore = existing.bestScore
        val newBestScore = maxOf(prevBestScore, summary.scoreEarned)
        val pointDelta =
          if (!existing.isCompleted) summary.scoreEarned
          else (newBestScore - prevBestScore).coerceAtLeast(0)

        val updatedCurrent =
          existing.copy(
            isUnlocked = true,
            isCompleted = true,
            bestScore = newBestScore,
            bestStars = maxOf(existing.bestStars, summary.starsEarned),
            bestTimeSeconds =
              existing.bestTimeSeconds?.let { minOf(it, summary.elapsedSeconds) }
                ?: summary.elapsedSeconds,
            savedInputs = inputs,
            revealedKeys = revealedKeys,
          )

        val updatedMap = cur.stages.toMutableMap()
        updatedMap[levelId] = updatedCurrent

        val nextId = levelId + 1
        if (CrosswordLevels.levels.any { it.id == nextId }) {
          val nextStage = updatedMap[nextId] ?: StageProgress(nextId)
          updatedMap[nextId] = nextStage.copy(isUnlocked = true)
        }

        cur.copy(
          totalPoints = cur.totalPoints + pointDelta,
          hintTokens = cur.hintTokens + summary.bonusTokensEarned,
          stages = updatedMap,
        )
      }
    }
  }

  private fun startTimer() {
    timerJob?.cancel()
    timerJob =
      viewModelScope.launch {
        while (true) {
          delay(1_000L)
          _gameState.update { state ->
            if (!state.isSolved && state.completionSummary == null) {
              state.copy(elapsedSeconds = state.elapsedSeconds + 1)
            } else {
              state
            }
          }
        }
      }
  }

  fun pauseTimer() {
    timerJob?.cancel()
  }

  fun resumeTimerIfPlaying() {
    val state = _gameState.value
    if (!state.isSolved && state.completionSummary == null && (timerJob == null || timerJob?.isActive != true)) {
      startTimer()
    }
  }

  private fun stopTimer() {
    timerJob?.cancel()
    timerJob = null
  }

  override fun onCleared() {
    super.onCleared()
    stopTimer()
  }
}
