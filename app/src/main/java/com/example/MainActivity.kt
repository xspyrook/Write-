package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.crossword.model.ThemePreference
import com.example.crossword.ui.CrosswordViewModel
import com.example.crossword.ui.screens.GameScreen
import com.example.crossword.ui.screens.StageSelectionScreen
import com.example.ui.theme.ArabicCrosswordTheme

private const val ROUTE_STAGES = "stages"
private const val ROUTE_GAME = "game/{levelId}"

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      val viewModel: CrosswordViewModel = viewModel()
      val progress by viewModel.progressState.collectAsStateWithLifecycle()
      val gameState by viewModel.gameState.collectAsStateWithLifecycle()

      val darkTheme =
        when (progress.themePreference) {
          ThemePreference.SYSTEM -> isSystemInDarkTheme()
          ThemePreference.LIGHT -> false
          ThemePreference.DARK -> true
        }

      val lifecycleOwner = LocalLifecycleOwner.current
      DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
          when (event) {
            Lifecycle.Event.ON_PAUSE -> viewModel.pauseTimer()
            Lifecycle.Event.ON_RESUME -> viewModel.resumeTimerIfPlaying()
            else -> {}
          }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
      }

      ArabicCrosswordTheme(darkTheme = darkTheme) {
        val navController = rememberNavController()
        NavHost(navController = navController, startDestination = ROUTE_STAGES) {
          composable(ROUTE_STAGES) {
            StageSelectionScreen(
              progress = progress,
              onSelectStage = { levelId ->
                viewModel.startStage(levelId)
                navController.navigate("game/$levelId")
              },
              onUnlockForPractice = viewModel::unlockStageForPractice,
              onToggleSound = viewModel::toggleSound,
              onToggleTheme = viewModel::toggleTheme,
            )
          }

          composable(
            route = ROUTE_GAME,
            arguments = listOf(navArgument("levelId") { type = NavType.IntType }),
          ) {
            GameScreen(
              gameState = gameState,
              progress = progress,
              onBackToStages = {
                viewModel.pauseTimer()
                navController.popBackStack()
              },
              onCellTap = viewModel::onCellTapped,
              onClueSelect = viewModel::onClueSelected,
              onToggleDirection = viewModel::switchDirection,
              onInputLetter = viewModel::onInputLetter,
              onBackspace = viewModel::onBackspace,
              onArrowMove = viewModel::moveArrow,
              onRevealCell = viewModel::revealActiveCell,
              onRevealWord = viewModel::revealActiveWord,
              onCheckErrors = viewModel::checkErrors,
              onRestartStage = viewModel::restartCurrentStage,
              onNextStage = { nextId ->
                viewModel.startStage(nextId)
                navController.navigate("game/$nextId") {
                  popUpTo(ROUTE_STAGES) { inclusive = false }
                }
              },
              onToggleSound = viewModel::toggleSound,
              onToggleTheme = viewModel::toggleTheme,
              onToggleStrictOrthography = viewModel::toggleStrictOrthography,
              onToggleTimerVisibility = viewModel::toggleTimerVisibility,
              onClearStatusMessage = viewModel::clearStatusMessage,
              onDismissCompletion = viewModel::dismissCompletionModal,
            )
          }
        }
      }
    }
  }
}
