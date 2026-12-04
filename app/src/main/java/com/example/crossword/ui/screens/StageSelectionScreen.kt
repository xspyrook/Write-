package com.example.crossword.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.crossword.data.CrosswordEngine
import com.example.crossword.data.CrosswordLevels
import com.example.crossword.model.CrosswordLevel
import com.example.crossword.model.Difficulty
import com.example.crossword.model.PlayerProgressState
import com.example.crossword.model.StageProgress
import com.example.crossword.model.ThemePreference
import com.example.ui.theme.LocalCrosswordPalette

@Composable
fun StageSelectionScreen(
  progress: PlayerProgressState,
  onSelectStage: (Int) -> Unit,
  onUnlockForPractice: (Int) -> Unit,
  onToggleSound: () -> Unit,
  onToggleTheme: () -> Unit,
) {
  var selectedDifficulty by remember { mutableStateOf<Difficulty?>(null) }
  var lockedPromptLevel by remember { mutableStateOf<CrosswordLevel?>(null) }

  val filteredLevels = remember(selectedDifficulty) {
    val diff = selectedDifficulty
    if (diff == null) CrosswordLevels.levels
    else CrosswordLevels.levels.filter { it.difficulty == diff }
  }

  val completedCount = progress.stages.values.count { it.isCompleted }
  val totalStars = progress.stages.values.sumOf { it.bestStars }
  val maxStars = CrosswordLevels.levels.size * 3

  val resumeLevelId = remember(progress) {
    val cur = progress.stages[progress.currentLevelId]
    if (cur != null && cur.isUnlocked && !cur.isCompleted) cur.levelId
    else progress.stages.values
      .filter { it.isUnlocked && !it.isCompleted }
      .minByOrNull { it.levelId }
      ?.levelId ?: progress.currentLevelId
  }

  Scaffold(
    containerColor = MaterialTheme.colorScheme.background,
    contentWindowInsets = WindowInsets(0, 0, 0, 0),
  ) { innerPadding ->
    Box(
      modifier = Modifier.fillMaxSize().padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 165.dp),
        modifier = Modifier.fillMaxSize().widthIn(max = 960.dp),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 40.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        // Hero Header Card
        item(span = { GridItemSpan(maxLineSpan) }) {
          HeroHeaderCard(
            progress = progress,
            completedCount = completedCount,
            totalLevels = CrosswordLevels.levels.size,
            totalStars = totalStars,
            maxStars = maxStars,
            resumeLevelId = resumeLevelId,
            onResumeClick = { onSelectStage(resumeLevelId) },
            onToggleSound = onToggleSound,
            onToggleTheme = onToggleTheme,
          )
        }

        // Difficulty Filter Chips
        item(span = { GridItemSpan(maxLineSpan) }) {
          LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 4.dp),
          ) {
            item {
              FilterChip(
                selected = selectedDifficulty == null,
                onClick = { selectedDifficulty = null },
                label = { Text("الكل (${CrosswordLevels.levels.size})") },
                modifier = Modifier.testTag("filter_all"),
              )
            }
            item {
              FilterChip(
                selected = selectedDifficulty == Difficulty.EASY,
                onClick = { selectedDifficulty = Difficulty.EASY },
                label = { Text("سهل (1–3)") },
                modifier = Modifier.testTag("filter_easy"),
              )
            }
            item {
              FilterChip(
                selected = selectedDifficulty == Difficulty.MEDIUM,
                onClick = { selectedDifficulty = Difficulty.MEDIUM },
                label = { Text("متوسط (4–7)") },
                modifier = Modifier.testTag("filter_medium"),
              )
            }
            item {
              FilterChip(
                selected = selectedDifficulty == Difficulty.HARD,
                onClick = { selectedDifficulty = Difficulty.HARD },
                label = { Text("صعب (8–10)") },
                modifier = Modifier.testTag("filter_hard"),
              )
            }
          }
        }

        // Stage Cards
        items(filteredLevels, key = { it.id }) { level ->
          val stageProgress = progress.stages[level.id] ?: StageProgress(level.id, level.id == 1)
          StageCard(
            level = level,
            stageProgress = stageProgress,
            onClick = {
              if (stageProgress.isUnlocked) {
                onSelectStage(level.id)
              } else {
                lockedPromptLevel = level
              }
            },
          )
        }
      }
    }
  }

  lockedPromptLevel?.let { level ->
    AlertDialog(
      onDismissRequest = { lockedPromptLevel = null },
      title = {
        Text(
          text = "المرحلة ${level.id}: ${level.title}",
          style = MaterialTheme.typography.headlineSmall,
        )
      },
      text = {
        Text(
          text =
            "هذه المرحلة مقفلة حالياً ضمن التقدم التدريجي (المستوى: ${level.difficulty.labelAr}). يمكنك إكمال المرحلة السابقة لفتحها تلقائياً، أو فتحها الآن للتجربة الحرة.",
          style = MaterialTheme.typography.bodyMedium,
        )
      },
      confirmButton = {
        Button(
          onClick = {
            onUnlockForPractice(level.id)
            lockedPromptLevel = null
            onSelectStage(level.id)
          },
          modifier = Modifier.testTag("unlock_practice_confirm"),
        ) {
          Text("فتح للتجربة الآن")
        }
      },
      dismissButton = {
        TextButton(onClick = { lockedPromptLevel = null }) {
          Text("إلغاء")
        }
      },
    )
  }
}

@Composable
private fun HeroHeaderCard(
  progress: PlayerProgressState,
  completedCount: Int,
  totalLevels: Int,
  totalStars: Int,
  maxStars: Int,
  resumeLevelId: Int,
  onResumeClick: () -> Unit,
  onToggleSound: () -> Unit,
  onToggleTheme: () -> Unit,
) {
  val palette = LocalCrosswordPalette.current

  Card(
    shape = RoundedCornerShape(24.dp),
    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Box(modifier = Modifier.fillMaxWidth()) {
      Image(
        painter = painterResource(id = R.drawable.img_hero_banner_1796418107749),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = Modifier.matchParentSize(),
      )
      Box(
        modifier =
          Modifier.matchParentSize()
            .background(
              Brush.verticalGradient(
                colors =
                  listOf(
                    Color(0xD9102A1F),
                    Color(0xEB153528),
                  )
              )
            )
      )

      Column(modifier = Modifier.fillMaxWidth().padding(18.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "كلمات متقاطعة",
              style = MaterialTheme.typography.displaySmall,
              color = Color(0xFFFDFBF5),
            )
            Text(
              text = "تحديات ذهنية وثقافية متدرجة الصعوبة",
              style = MaterialTheme.typography.bodyMedium,
              color = Color(0xFFD5E6DC),
            )
          }

          Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            IconButton(
              onClick = onToggleSound,
              modifier = Modifier.size(44.dp).testTag("home_sound_toggle"),
            ) {
              Icon(
                imageVector =
                  if (progress.soundEnabled) Icons.AutoMirrored.Filled.VolumeUp
                  else Icons.AutoMirrored.Filled.VolumeOff,
                contentDescription = if (progress.soundEnabled) "كتم الصوت" else "تفعيل الصوت",
                tint = Color(0xFFFDFBF5),
              )
            }
            IconButton(
              onClick = onToggleTheme,
              modifier = Modifier.size(44.dp).testTag("home_theme_toggle"),
            ) {
              Icon(
                imageVector =
                  when (progress.themePreference) {
                    ThemePreference.DARK -> Icons.Default.LightMode
                    else -> Icons.Default.DarkMode
                  },
                contentDescription = "تبديل المظهر",
                tint = Color(0xFFF3C669),
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          StatPill(
            icon = Icons.Default.EmojiEvents,
            value = "${progress.totalPoints}",
            label = "نقطة",
            iconTint = Color(0xFFF3C669),
            modifier = Modifier.weight(1f),
          )
          StatPill(
            icon = Icons.Default.Star,
            value = "$totalStars/$maxStars",
            label = "نجمة",
            iconTint = palette.goldStar,
            modifier = Modifier.weight(1f),
          )
          StatPill(
            icon = Icons.Default.Lightbulb,
            value = "${progress.hintTokens}",
            label = "مساعدة",
            iconTint = Color(0xFF8BE2B6),
            modifier = Modifier.weight(1f),
          )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = "التقدم العام: $completedCount من $totalLevels مراحل",
            style = MaterialTheme.typography.labelMedium,
            color = Color(0xFFD5E6DC),
          )
          Button(
            onClick = onResumeClick,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.testTag("resume_stage_button"),
          ) {
            Icon(
              imageVector = Icons.Default.PlayArrow,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = if (completedCount == 0) "ابدأ المرحلة $resumeLevelId" else "متابعة ($resumeLevelId)",
              fontWeight = FontWeight.Bold,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun StatPill(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  value: String,
  label: String,
  iconTint: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(12.dp),
    color = Color.White.copy(alpha = 0.12f),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Center,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = label,
        tint = iconTint,
        modifier = Modifier.size(18.dp),
      )
      Spacer(modifier = Modifier.width(6.dp))
      Column {
        Text(
          text = value,
          style = MaterialTheme.typography.titleMedium,
          color = Color.White,
          fontWeight = FontWeight.Bold,
        )
        Text(
          text = label,
          style = MaterialTheme.typography.labelSmall,
          color = Color(0xFFD5E6DC),
        )
      }
    }
  }
}

@Composable
private fun StageCard(
  level: CrosswordLevel,
  stageProgress: StageProgress,
  onClick: () -> Unit,
) {
  val palette = LocalCrosswordPalette.current
  val grid = remember(level.id) { CrosswordEngine.buildGrid(level) }
  val (filledCount, totalCount) = remember(stageProgress.savedInputs) {
    CrosswordEngine.countFilledPlayableCells(grid, stageProgress.savedInputs)
  }
  val fillFraction = if (totalCount > 0) filledCount.toFloat() / totalCount else 0f

  val difficultyColor =
    when (level.difficulty) {
      Difficulty.EASY -> MaterialTheme.colorScheme.primary
      Difficulty.MEDIUM -> MaterialTheme.colorScheme.secondary
      Difficulty.HARD -> MaterialTheme.colorScheme.tertiary
    }

  val borderColor =
    when {
      stageProgress.isCompleted -> palette.successAccent.copy(alpha = 0.55f)
      stageProgress.isUnlocked -> MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
      else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
    }

  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(18.dp),
    color =
      if (stageProgress.isUnlocked) MaterialTheme.colorScheme.surface
      else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
    border = BorderStroke(1.2.dp, borderColor),
    tonalElevation = if (stageProgress.isUnlocked) 2.dp else 0.dp,
    modifier = Modifier.fillMaxWidth().testTag("stage_card_${level.id}"),
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Box(
          modifier =
            Modifier.size(34.dp)
              .clip(CircleShape)
              .background(
                if (stageProgress.isCompleted) palette.successAccent
                else if (stageProgress.isUnlocked) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.surfaceVariant
              ),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = level.id.toString(),
            style = MaterialTheme.typography.titleMedium,
            color =
              if (stageProgress.isCompleted) Color.White
              else if (stageProgress.isUnlocked) MaterialTheme.colorScheme.onPrimaryContainer
              else MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }

        Surface(
          color = difficultyColor.copy(alpha = 0.14f),
          shape = RoundedCornerShape(8.dp),
        ) {
          Text(
            text = "${level.difficulty.labelAr} • ${level.rows}×${level.cols}",
            style = MaterialTheme.typography.labelSmall,
            color = difficultyColor,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      Text(
        text = level.title,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = "${level.category} • ${level.clues.size} كلمات",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )

      Spacer(modifier = Modifier.height(12.dp))

      if (stageProgress.isCompleted) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            for (i in 1..3) {
              Icon(
                imageVector =
                  if (i <= stageProgress.bestStars) Icons.Default.Star
                  else Icons.Outlined.StarBorder,
                contentDescription = null,
                tint = palette.goldStar,
                modifier = Modifier.size(18.dp),
              )
            }
          }
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Default.CheckCircle,
              contentDescription = "مكتملة",
              tint = palette.successAccent,
              modifier = Modifier.size(15.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = "${stageProgress.bestScore} ن",
              style = MaterialTheme.typography.labelMedium,
              color = palette.successAccent,
              fontWeight = FontWeight.Bold,
            )
          }
        }
      } else if (stageProgress.isUnlocked) {
        if (filledCount > 0) {
          LinearProgressIndicator(
            progress = { fillFraction },
            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
          )
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = "قيد اللعب (${(fillFraction * 100).toInt()}%)",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
          )
        } else {
          OutlinedButton(
            onClick = onClick,
            shape = RoundedCornerShape(10.dp),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
            modifier = Modifier.fillMaxWidth().height(34.dp),
          ) {
            Text("ابدأ المرحلة", style = MaterialTheme.typography.labelMedium)
          }
        }
      } else {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Icon(
            imageVector = Icons.Default.Lock,
            contentDescription = "مقفلة",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(16.dp),
          )
          Text(
            text = "مقفلة • اضغط للتجربة",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
  }
}
