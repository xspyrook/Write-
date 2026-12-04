package com.example.crossword.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.crossword.data.ArabicNormalizer
import com.example.crossword.model.ClueEntry
import com.example.crossword.model.GridCoord
import com.example.crossword.model.PlayerProgressState
import com.example.crossword.model.ThemePreference
import com.example.crossword.ui.CompletionSummary
import com.example.crossword.ui.GameUiState
import com.example.crossword.ui.components.ActiveClueBanner
import com.example.crossword.ui.components.ArabicVirtualKeyboard
import com.example.crossword.ui.components.CluesDirectoryList
import com.example.crossword.ui.components.CrosswordBoard
import com.example.ui.theme.LocalCrosswordPalette
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameScreen(
  gameState: GameUiState,
  progress: PlayerProgressState,
  onBackToStages: () -> Unit,
  onCellTap: (GridCoord) -> Unit,
  onClueSelect: (ClueEntry) -> Unit,
  onToggleDirection: () -> Unit,
  onInputLetter: (Char) -> Unit,
  onBackspace: () -> Unit,
  onArrowMove: (Int, Int) -> Unit,
  onRevealCell: () -> Unit,
  onRevealWord: () -> Unit,
  onCheckErrors: () -> Unit,
  onRestartStage: () -> Unit,
  onNextStage: (Int) -> Unit,
  onToggleSound: () -> Unit,
  onToggleTheme: () -> Unit,
  onToggleStrictOrthography: () -> Unit,
  onToggleTimerVisibility: () -> Unit,
  onClearStatusMessage: () -> Unit,
  onDismissCompletion: () -> Unit,
) {
  var showCluesSheet by remember { mutableStateOf(false) }
  var showMenu by remember { mutableStateOf(false) }
  val snackbarHostState = remember { SnackbarHostState() }

  val activeClue = remember(gameState.grid, gameState.selectedCoord, gameState.direction) {
    gameState.grid.activeClue(gameState.selectedCoord, gameState.direction)
  }

  LaunchedEffect(gameState.statusMessage) {
    val msg = gameState.statusMessage
    if (msg != null) {
      snackbarHostState.showSnackbar(msg)
      onClearStatusMessage()
    }
  }

  Scaffold(
    containerColor = MaterialTheme.colorScheme.background,
    contentWindowInsets = WindowInsets(0, 0, 0, 0),
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    topBar = {
      GameTopBar(
        gameState = gameState,
        progress = progress,
        showMenu = showMenu,
        onToggleMenu = { showMenu = it },
        onBackClick = onBackToStages,
        onToggleSound = onToggleSound,
        onToggleTheme = onToggleTheme,
        onRestartStage = onRestartStage,
        onToggleStrictOrthography = onToggleStrictOrthography,
        onToggleTimerVisibility = onToggleTimerVisibility,
      )
    },
  ) { innerPadding ->
    BoxWithConstraints(
      modifier =
        Modifier.fillMaxSize()
          .padding(innerPadding)
          .navigationBarsPadding()
          .onPreviewKeyEvent { keyEvent ->
            if (keyEvent.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
            when (keyEvent.key) {
              Key.Backspace -> {
                onBackspace()
                true
              }
              Key.Tab, Key.Enter -> {
                onToggleDirection()
                true
              }
              Key.DirectionUp -> {
                onArrowMove(-1, 0)
                true
              }
              Key.DirectionDown -> {
                onArrowMove(1, 0)
                true
              }
              // In RTL: visual right arrow moves to smaller col, visual left moves to larger col
              Key.DirectionRight -> {
                onArrowMove(0, -1)
                true
              }
              Key.DirectionLeft -> {
                onArrowMove(0, 1)
                true
              }
              else -> {
                val unicodeChar = keyEvent.nativeKeyEvent.unicodeChar
                if (unicodeChar > 0) {
                  val ch = unicodeChar.toChar()
                  val clean = ArabicNormalizer.cleanSingleLetter(ch.toString())
                  if (clean != null) {
                    onInputLetter(clean)
                    true
                  } else {
                    false
                  }
                } else {
                  false
                }
              }
            }
          }
    ) {
      val isWideScreen = maxWidth >= 720.dp

      if (isWideScreen) {
        Row(
          modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 8.dp),
          horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          Column(
            modifier = Modifier.weight(1.15f).fillMaxHeight(),
            verticalArrangement = Arrangement.SpaceBetween,
          ) {
            ActiveClueBanner(
              activeClue = activeClue,
              allClues = gameState.grid.clues,
              strictOrthography = progress.strictOrthography,
              onSelectClue = onClueSelect,
              onOpenCluesList = {},
            )

            Box(
              modifier = Modifier.weight(1f).fillMaxWidth().padding(vertical = 8.dp),
              contentAlignment = Alignment.Center,
            ) {
              CrosswordBoard(
                grid = gameState.grid,
                selectedCoord = gameState.selectedCoord,
                direction = gameState.direction,
                inputs = gameState.inputs,
                revealedKeys = gameState.revealedKeys,
                validations = gameState.validations,
                onCellTap = onCellTap,
              )
            }

            AidActionsRow(
              hintTokens = progress.hintTokens,
              showCluesButton = false,
              onRevealCell = onRevealCell,
              onRevealWord = onRevealWord,
              onCheckErrors = onCheckErrors,
              onOpenClues = {},
            )

            Spacer(modifier = Modifier.height(6.dp))

            ArabicVirtualKeyboard(
              direction = gameState.direction,
              onLetterClick = onInputLetter,
              onBackspace = onBackspace,
              onToggleDirection = onToggleDirection,
            )
          }

          Surface(
            modifier = Modifier.weight(0.85f).fillMaxHeight(),
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
          ) {
            CluesDirectoryList(
              grid = gameState.grid,
              activeClue = activeClue,
              inputs = gameState.inputs,
              strictOrthography = progress.strictOrthography,
              onClueClick = onClueSelect,
              modifier = Modifier.fillMaxSize(),
            )
          }
        }
      } else {
        Column(
          modifier = Modifier.fillMaxSize(),
          verticalArrangement = Arrangement.SpaceBetween,
        ) {
          Column(
            modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            ActiveClueBanner(
              activeClue = activeClue,
              allClues = gameState.grid.clues,
              strictOrthography = progress.strictOrthography,
              onSelectClue = onClueSelect,
              onOpenCluesList = { showCluesSheet = true },
            )

            Box(
              modifier = Modifier.weight(1f).fillMaxWidth(),
              contentAlignment = Alignment.Center,
            ) {
              CrosswordBoard(
                grid = gameState.grid,
                selectedCoord = gameState.selectedCoord,
                direction = gameState.direction,
                inputs = gameState.inputs,
                revealedKeys = gameState.revealedKeys,
                validations = gameState.validations,
                onCellTap = onCellTap,
              )
            }

            AidActionsRow(
              hintTokens = progress.hintTokens,
              showCluesButton = true,
              onRevealCell = onRevealCell,
              onRevealWord = onRevealWord,
              onCheckErrors = onCheckErrors,
              onOpenClues = { showCluesSheet = true },
            )
          }

          Spacer(modifier = Modifier.height(6.dp))

          ArabicVirtualKeyboard(
            direction = gameState.direction,
            onLetterClick = onInputLetter,
            onBackspace = onBackspace,
            onToggleDirection = onToggleDirection,
          )
        }
      }
    }
  }

  if (showCluesSheet) {
    ModalBottomSheet(
      onDismissRequest = { showCluesSheet = false },
      sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
      CluesDirectoryList(
        grid = gameState.grid,
        activeClue = activeClue,
        inputs = gameState.inputs,
        strictOrthography = progress.strictOrthography,
        onClueClick = { clue ->
          onClueSelect(clue)
          showCluesSheet = false
        },
        modifier = Modifier.fillMaxWidth().height(480.dp),
      )
    }
  }

  gameState.completionSummary?.let { summary ->
    CompletionCelebrationDialog(
      summary = summary,
      onNextStage = {
        onDismissCompletion()
        onNextStage(summary.levelId + 1)
      },
      onReplay = {
        onDismissCompletion()
        onRestartStage()
      },
      onBackToStages = {
        onDismissCompletion()
        onBackToStages()
      },
    )
  }
}

@Composable
private fun GameTopBar(
  gameState: GameUiState,
  progress: PlayerProgressState,
  showMenu: Boolean,
  onToggleMenu: (Boolean) -> Unit,
  onBackClick: () -> Unit,
  onToggleSound: () -> Unit,
  onToggleTheme: () -> Unit,
  onRestartStage: () -> Unit,
  onToggleStrictOrthography: () -> Unit,
  onToggleTimerVisibility: () -> Unit,
) {
  Surface(
    color = MaterialTheme.colorScheme.background,
    modifier = Modifier.fillMaxWidth().windowInsetsPadding(WindowInsets.statusBars),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      IconButton(
        onClick = onBackClick,
        modifier = Modifier.size(44.dp).testTag("back_to_stages_button"),
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Filled.ArrowBack,
          contentDescription = "العودة للمراحل",
        )
      }

      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = "المرحلة ${gameState.level.id}: ${gameState.level.title}",
          style = MaterialTheme.typography.titleMedium,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text =
            "${gameState.level.difficulty.labelAr} • ${gameState.level.rows}×${gameState.level.cols}",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      if (gameState.timerVisible) {
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = MaterialTheme.colorScheme.surfaceVariant,
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Default.Timer,
              contentDescription = "الوقت",
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(15.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = formatSeconds(gameState.elapsedSeconds),
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
            )
          }
        }
        Spacer(modifier = Modifier.width(6.dp))
      }

      Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.secondaryContainer,
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector = Icons.Default.Lightbulb,
            contentDescription = "رصيد المساعدات",
            tint = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.size(15.dp),
          )
          Spacer(modifier = Modifier.width(3.dp))
          Text(
            text = "${progress.hintTokens}",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            fontWeight = FontWeight.Bold,
          )
        }
      }

      IconButton(
        onClick = onToggleSound,
        modifier = Modifier.size(44.dp).testTag("game_sound_toggle"),
      ) {
        Icon(
          imageVector =
            if (progress.soundEnabled) Icons.AutoMirrored.Filled.VolumeUp
            else Icons.AutoMirrored.Filled.VolumeOff,
          contentDescription = if (progress.soundEnabled) "كتم الصوت" else "تفعيل الصوت",
        )
      }

      Box {
        IconButton(
          onClick = { onToggleMenu(true) },
          modifier = Modifier.size(44.dp).testTag("game_options_menu"),
        ) {
          Icon(imageVector = Icons.Default.MoreVert, contentDescription = "خيارات")
        }

        DropdownMenu(expanded = showMenu, onDismissRequest = { onToggleMenu(false) }) {
          DropdownMenuItem(
            text = {
              Text(
                when (progress.themePreference) {
                  ThemePreference.DARK -> "الوضع النهاري"
                  else -> "الوضع الليلي"
                }
              )
            },
            leadingIcon = {
              Icon(
                imageVector =
                  if (progress.themePreference == ThemePreference.DARK) Icons.Default.LightMode
                  else Icons.Default.DarkMode,
                contentDescription = null,
              )
            },
            onClick = {
              onToggleTheme()
              onToggleMenu(false)
            },
          )
          DropdownMenuItem(
            text = {
              Text(
                if (progress.strictOrthography) "تفعيل الإملاء المرن (همزة/تاء)"
                else "تفعيل التدقيق الإملائي الصارم"
              )
            },
            leadingIcon = { Icon(imageVector = Icons.Default.Check, contentDescription = null) },
            onClick = {
              onToggleStrictOrthography()
              onToggleMenu(false)
            },
          )
          DropdownMenuItem(
            text = { Text(if (gameState.timerVisible) "إخفاء المؤقت" else "إظهار المؤقت") },
            leadingIcon = { Icon(imageVector = Icons.Default.Timer, contentDescription = null) },
            onClick = {
              onToggleTimerVisibility()
              onToggleMenu(false)
            },
          )
          DropdownMenuItem(
            text = { Text("إعادة بدء المرحلة") },
            leadingIcon = { Icon(imageVector = Icons.Default.Refresh, contentDescription = null) },
            onClick = {
              onRestartStage()
              onToggleMenu(false)
            },
          )
        }
      }
    }
  }
}

@Composable
private fun AidActionsRow(
  hintTokens: Int,
  showCluesButton: Boolean,
  onRevealCell: () -> Unit,
  onRevealWord: () -> Unit,
  onCheckErrors: () -> Unit,
  onOpenClues: () -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(6.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    AidChipButton(
      label = "حرف (1)",
      icon = Icons.Default.Lightbulb,
      enabled = hintTokens >= 1,
      onClick = onRevealCell,
      modifier = Modifier.weight(1f).testTag("aid_reveal_cell"),
    )
    AidChipButton(
      label = "كلمة (2)",
      icon = Icons.Default.AutoFixHigh,
      enabled = hintTokens >= 2,
      onClick = onRevealWord,
      modifier = Modifier.weight(1f).testTag("aid_reveal_word"),
    )
    AidChipButton(
      label = "تحقق",
      icon = Icons.Default.Check,
      enabled = true,
      onClick = onCheckErrors,
      modifier = Modifier.weight(1f).testTag("aid_check_errors"),
    )
    if (showCluesButton) {
      AidChipButton(
        label = "التلميحات",
        icon = Icons.AutoMirrored.Filled.List,
        enabled = true,
        onClick = onOpenClues,
        modifier = Modifier.weight(1f).testTag("aid_open_clues"),
      )
    }
  }
}

@Composable
private fun AidChipButton(
  label: String,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  enabled: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    onClick = onClick,
    modifier = modifier.height(40.dp),
    shape = RoundedCornerShape(10.dp),
    color =
      if (enabled) MaterialTheme.colorScheme.surface
      else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
    border =
      BorderStroke(
        1.dp,
        if (enabled) MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
        else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
      ),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Center,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = label,
        tint =
          if (enabled) MaterialTheme.colorScheme.primary
          else MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(16.dp),
      )
      Spacer(modifier = Modifier.width(4.dp))
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        color =
          if (enabled) MaterialTheme.colorScheme.onSurface
          else MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun CompletionCelebrationDialog(
  summary: CompletionSummary,
  onNextStage: () -> Unit,
  onReplay: () -> Unit,
  onBackToStages: () -> Unit,
) {
  val palette = LocalCrosswordPalette.current

  Dialog(onDismissRequest = onBackToStages) {
    Surface(
      shape = RoundedCornerShape(24.dp),
      color = MaterialTheme.colorScheme.surface,
      tonalElevation = 6.dp,
      modifier = Modifier.fillMaxWidth().testTag("completion_dialog"),
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Icon(
          imageVector = Icons.Default.EmojiEvents,
          contentDescription = null,
          tint = palette.goldStar,
          modifier = Modifier.size(48.dp),
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
          text = "أحسنت! اكتملت المرحلة",
          style = MaterialTheme.typography.headlineSmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = "المرحلة ${summary.levelId}: ${summary.levelTitle}",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(14.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          for (i in 1..3) {
            Icon(
              imageVector =
                if (i <= summary.starsEarned) Icons.Default.Star else Icons.Outlined.StarBorder,
              contentDescription = null,
              tint = palette.goldStar,
              modifier = Modifier.size(36.dp),
            )
          }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Surface(
          shape = RoundedCornerShape(14.dp),
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            SummaryStatRow("النقاط المكتسبة", "+${summary.scoreEarned} نقطة")
            SummaryStatRow("الوقت المستغرق", formatSeconds(summary.elapsedSeconds))
            SummaryStatRow("الأخطاء المسجلة", "${summary.mistakesCount}")
            SummaryStatRow("التلميحات المستخدمة", "${summary.hintsUsed}")
            SummaryStatRow("مكافأة المساعدات", "+${summary.bonusTokensEarned} مساعدة")
          }
        }

        Spacer(modifier = Modifier.height(18.dp))

        if (summary.hasNextStage) {
          Button(
            onClick = onNextStage,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("next_stage_button"),
          ) {
            Text("المرحلة التالية", fontWeight = FontWeight.Bold)
          }
          Spacer(modifier = Modifier.height(8.dp))
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          OutlinedButton(
            onClick = onReplay,
            shape = RoundedCornerShape(12.dp),
            contentPadding = PaddingValues(horizontal = 12.dp),
            modifier = Modifier.weight(1f).height(44.dp).testTag("replay_stage_button"),
          ) {
            Text("إعادة المحاولة")
          }
          TextButton(
            onClick = onBackToStages,
            modifier = Modifier.weight(1f).height(44.dp).testTag("stages_menu_button"),
          ) {
            Text("قائمة المراحل")
          }
        }
      }
    }
  }
}

@Composable
private fun SummaryStatRow(label: String, value: String) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Text(
      text = value,
      style = MaterialTheme.typography.titleSmall,
      color = MaterialTheme.colorScheme.onSurface,
      fontWeight = FontWeight.Bold,
    )
  }
}

private fun formatSeconds(totalSeconds: Int): String {
  val m = totalSeconds / 60
  val s = totalSeconds % 60
  return String.format(Locale.US, "%02d:%02d", m, s)
}
