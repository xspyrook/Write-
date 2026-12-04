package com.example.crossword.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.crossword.data.CrosswordEngine
import com.example.crossword.data.NumberedGrid
import com.example.crossword.model.ClueEntry
import com.example.crossword.model.WordDirection
import com.example.ui.theme.LocalCrosswordPalette

@Composable
fun ActiveClueBanner(
  activeClue: ClueEntry?,
  allClues: List<ClueEntry>,
  strictOrthography: Boolean,
  onSelectClue: (ClueEntry) -> Unit,
  onOpenCluesList: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier.fillMaxWidth().testTag("active_clue_banner"),
    shape = RoundedCornerShape(14.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
    tonalElevation = 1.dp,
  ) {
    if (activeClue == null) {
      Box(modifier = Modifier.padding(12.dp)) {
        Text(
          text = "اختر مربعاً لبدء الحل",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      return@Surface
    }

    val currentIndex = allClues.indexOfFirst {
      it.number == activeClue.number && it.direction == activeClue.direction
    }

    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      IconButton(
        onClick = {
          if (allClues.isNotEmpty()) {
            val prevIdx = if (currentIndex <= 0) allClues.lastIndex else currentIndex - 1
            onSelectClue(allClues[prevIdx])
          }
        },
        modifier = Modifier.size(44.dp).testTag("prev_clue_button"),
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
          contentDescription = "التلميح السابق",
          tint = MaterialTheme.colorScheme.primary,
        )
      }

      Column(
        modifier =
          Modifier.weight(1f)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onOpenCluesList)
            .padding(horizontal = 6.dp, vertical = 2.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Surface(
            color = MaterialTheme.colorScheme.primaryContainer,
            shape = RoundedCornerShape(6.dp),
          ) {
            Text(
              text = "${activeClue.number} • ${activeClue.direction.labelAr}",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
              fontWeight = FontWeight.Bold,
              modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
            )
          }
          Text(
            text = "(${activeClue.length} حروف)",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }

        Spacer(modifier = Modifier.height(3.dp))

        Text(
          text = activeClue.clue,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )

        if (strictOrthography && activeClue.orthographyNote != null) {
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = activeClue.orthographyNote,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.secondary,
          )
        }
      }

      IconButton(
        onClick = {
          if (allClues.isNotEmpty()) {
            val nextIdx = if (currentIndex >= allClues.lastIndex) 0 else currentIndex + 1
            onSelectClue(allClues[nextIdx])
          }
        },
        modifier = Modifier.size(44.dp).testTag("next_clue_button"),
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
          contentDescription = "التلميح التالي",
          tint = MaterialTheme.colorScheme.primary,
        )
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CluesDirectoryList(
  grid: NumberedGrid,
  activeClue: ClueEntry?,
  inputs: Map<String, String>,
  strictOrthography: Boolean,
  onClueClick: (ClueEntry) -> Unit,
  modifier: Modifier = Modifier,
) {
  var selectedTab by remember(activeClue?.direction) {
    mutableIntStateOf(if (activeClue?.direction == WordDirection.DOWN) 1 else 0)
  }

  val acrossClues = remember(grid) {
    grid.clues.filter { it.direction == WordDirection.ACROSS }.sortedBy { it.number }
  }
  val downClues = remember(grid) {
    grid.clues.filter { it.direction == WordDirection.DOWN }.sortedBy { it.number }
  }

  val displayedClues = if (selectedTab == 0) acrossClues else downClues

  Column(modifier = modifier) {
    PrimaryTabRow(selectedTabIndex = selectedTab) {
      Tab(
        selected = selectedTab == 0,
        onClick = { selectedTab = 0 },
        text = { Text("أفقي (${acrossClues.size})", fontWeight = FontWeight.Bold) },
        modifier = Modifier.testTag("tab_across_clues"),
      )
      Tab(
        selected = selectedTab == 1,
        onClick = { selectedTab = 1 },
        text = { Text("رأسي (${downClues.size})", fontWeight = FontWeight.Bold) },
        modifier = Modifier.testTag("tab_down_clues"),
      )
    }

    LazyColumn(
      contentPadding = PaddingValues(12.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      items(displayedClues, key = { "${it.direction.name}_${it.number}" }) { clue ->
        val isSelected =
          activeClue?.number == clue.number && activeClue.direction == clue.direction
        val isSolved = CrosswordEngine.isWordSolved(clue, grid, inputs, strictOrthography)
        ClueListItem(
          clue = clue,
          isSelected = isSelected,
          isSolved = isSolved,
          showOrthographyNote = strictOrthography,
          onClick = { onClueClick(clue) },
        )
      }
    }
  }
}

@Composable
private fun ClueListItem(
  clue: ClueEntry,
  isSelected: Boolean,
  isSolved: Boolean,
  showOrthographyNote: Boolean,
  onClick: () -> Unit,
) {
  val palette = LocalCrosswordPalette.current
  val containerColor =
    when {
      isSelected -> MaterialTheme.colorScheme.primaryContainer
      isSolved -> palette.cellCorrect.copy(alpha = 0.55f)
      else -> MaterialTheme.colorScheme.surface
    }

  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(12.dp),
    color = containerColor,
    border =
      BorderStroke(
        width = if (isSelected) 1.5.dp else 1.dp,
        color =
          if (isSelected) MaterialTheme.colorScheme.primary
          else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
      ),
    modifier = Modifier.fillMaxWidth().testTag("clue_item_${clue.direction.name}_${clue.number}"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier =
          Modifier.size(30.dp)
            .clip(CircleShape)
            .background(
              if (isSelected) MaterialTheme.colorScheme.primary
              else MaterialTheme.colorScheme.secondaryContainer
            ),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = clue.number.toString(),
          style = MaterialTheme.typography.labelLarge,
          color =
            if (isSelected) MaterialTheme.colorScheme.onPrimary
            else MaterialTheme.colorScheme.onSecondaryContainer,
        )
      }

      Spacer(modifier = Modifier.width(12.dp))

      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = clue.clue,
          style = MaterialTheme.typography.bodyLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Row(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "${clue.length} حروف",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          if (showOrthographyNote && clue.orthographyNote != null) {
            Text(
              text = clue.orthographyNote,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.secondary,
            )
          }
        }
      }

      if (isSolved) {
        Spacer(modifier = Modifier.width(8.dp))
        Icon(
          imageVector = Icons.Default.CheckCircle,
          contentDescription = "تم حل الكلمة",
          tint = palette.successAccent,
          modifier = Modifier.size(20.dp),
        )
      }
    }
  }
}
