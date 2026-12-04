package com.example.crossword.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.crossword.model.PlayerProgressState
import com.example.crossword.model.StageProgress
import com.example.crossword.model.ThemePreference
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.crosswordDataStore by preferencesDataStore(name = "arabic_crossword_progress")

class ProgressRepository(private val context: Context) {

  private val stateKey = stringPreferencesKey("player_progress_json")

  val progressFlow: Flow<PlayerProgressState> =
    context.crosswordDataStore.data.map { prefs ->
      val raw = prefs[stateKey]
      if (raw.isNullOrBlank()) {
        defaultProgress()
      } else {
        decodeProgress(raw)
      }
    }

  suspend fun updateProgress(transform: (PlayerProgressState) -> PlayerProgressState) {
    context.crosswordDataStore.edit { prefs ->
      val current =
        prefs[stateKey]?.takeIf { it.isNotBlank() }?.let(::decodeProgress) ?: defaultProgress()
      val updated = transform(current)
      prefs[stateKey] = encodeProgress(updated)
    }
  }

  private fun defaultProgress(): PlayerProgressState {
    val initialStages =
      CrosswordLevels.levels.associate { level ->
        level.id to StageProgress(levelId = level.id, isUnlocked = level.id == 1)
      }
    return PlayerProgressState(
      currentLevelId = 1,
      totalPoints = 0,
      hintTokens = 6,
      soundEnabled = true,
      strictOrthography = false,
      themePreference = ThemePreference.SYSTEM,
      stages = initialStages,
    )
  }

  private fun encodeProgress(state: PlayerProgressState): String {
    val root = JSONObject()
    root.put("currentLevelId", state.currentLevelId)
    root.put("totalPoints", state.totalPoints)
    root.put("hintTokens", state.hintTokens)
    root.put("soundEnabled", state.soundEnabled)
    root.put("strictOrthography", state.strictOrthography)
    root.put("themePreference", state.themePreference.name)

    val stagesObj = JSONObject()
    state.stages.forEach { (id, stage) ->
      val sObj = JSONObject()
      sObj.put("levelId", stage.levelId)
      sObj.put("isUnlocked", stage.isUnlocked)
      sObj.put("isCompleted", stage.isCompleted)
      sObj.put("bestScore", stage.bestScore)
      sObj.put("bestStars", stage.bestStars)
      if (stage.bestTimeSeconds != null) {
        sObj.put("bestTimeSeconds", stage.bestTimeSeconds)
      }
      val inputsObj = JSONObject()
      stage.savedInputs.forEach { (k, v) -> inputsObj.put(k, v) }
      sObj.put("savedInputs", inputsObj)

      val revealedArr = JSONArray()
      stage.revealedKeys.forEach { revealedArr.put(it) }
      sObj.put("revealedKeys", revealedArr)

      stagesObj.put(id.toString(), sObj)
    }
    root.put("stages", stagesObj)
    return root.toString()
  }

  private fun decodeProgress(raw: String): PlayerProgressState {
    return try {
      val root = JSONObject(raw)
      val stagesMap = mutableMapOf<Int, StageProgress>()
      val stagesObj = root.optJSONObject("stages")

      for (level in CrosswordLevels.levels) {
        val sObj = stagesObj?.optJSONObject(level.id.toString())
        if (sObj == null) {
          stagesMap[level.id] = StageProgress(levelId = level.id, isUnlocked = level.id == 1)
        } else {
          val inputsMap = mutableMapOf<String, String>()
          val inputsObj = sObj.optJSONObject("savedInputs")
          if (inputsObj != null) {
            val keys = inputsObj.keys()
            while (keys.hasNext()) {
              val k = keys.next()
              inputsMap[k] = inputsObj.optString(k, "")
            }
          }
          val revealedSet = mutableSetOf<String>()
          val revealedArr = sObj.optJSONArray("revealedKeys")
          if (revealedArr != null) {
            for (i in 0 until revealedArr.length()) {
              revealedSet.add(revealedArr.optString(i))
            }
          }
          stagesMap[level.id] =
            StageProgress(
              levelId = level.id,
              isUnlocked = sObj.optBoolean("isUnlocked", level.id == 1),
              isCompleted = sObj.optBoolean("isCompleted", false),
              bestScore = sObj.optInt("bestScore", 0),
              bestStars = sObj.optInt("bestStars", 0),
              bestTimeSeconds =
                if (sObj.has("bestTimeSeconds")) sObj.optInt("bestTimeSeconds") else null,
              savedInputs = inputsMap,
              revealedKeys = revealedSet,
            )
        }
      }

      val themeName = root.optString("themePreference", ThemePreference.SYSTEM.name)
      val themePref =
        ThemePreference.entries.firstOrNull { it.name == themeName } ?: ThemePreference.SYSTEM

      PlayerProgressState(
        currentLevelId = root.optInt("currentLevelId", 1),
        totalPoints = root.optInt("totalPoints", 0),
        hintTokens = root.optInt("hintTokens", 6),
        soundEnabled = root.optBoolean("soundEnabled", true),
        strictOrthography = root.optBoolean("strictOrthography", false),
        themePreference = themePref,
        stages = stagesMap,
      )
    } catch (_: Exception) {
      defaultProgress()
    }
  }
}
