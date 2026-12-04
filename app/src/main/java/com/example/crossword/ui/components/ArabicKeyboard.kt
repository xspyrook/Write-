package com.example.crossword.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import android.view.HapticFeedbackConstants
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.crossword.model.WordDirection
import com.example.ui.theme.CairoFontFamily

private val specialStripKeys = listOf('أ', 'إ', 'آ', 'ؤ', 'ئ', 'ء', 'ى', 'ة')
private val row1Keys = listOf('ض', 'ص', 'ث', 'ق', 'ف', 'غ', 'ع', 'ه', 'خ', 'ح', 'ج')
private val row2Keys = listOf('ش', 'س', 'ي', 'ب', 'ل', 'ا', 'ت', 'ن', 'م', 'ك', 'ط')
private val row3Keys = listOf('ذ', 'د', 'ز', 'ر', 'و', 'ظ')

@Composable
fun ArabicVirtualKeyboard(
  direction: WordDirection,
  onLetterClick: (Char) -> Unit,
  onBackspace: () -> Unit,
  onToggleDirection: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val haptic = LocalHapticFeedback.current
  val view = LocalView.current

  Surface(
    modifier = modifier.fillMaxWidth(),
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
    shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
    tonalElevation = 2.dp,
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      // Special Arabic forms + direction toggle strip
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(
          onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onToggleDirection()
          },
          modifier = Modifier.height(38.dp).testTag("keyboard_direction_toggle"),
          shape = RoundedCornerShape(10.dp),
          color = MaterialTheme.colorScheme.primaryContainer,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Default.SwapHoriz,
              contentDescription = "تبديل الاتجاه",
              tint = MaterialTheme.colorScheme.onPrimaryContainer,
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = direction.labelAr,
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
              fontWeight = FontWeight.Bold,
            )
          }
        }

        // Hamza and special forms in LTR order for tidy grouping
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
          Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            specialStripKeys.forEach { ch ->
              KeyTile(
                label = ch.toString(),
                modifier = Modifier.weight(1f).height(38.dp).testTag("key_$ch"),
                isSecondary = true,
                onClick = {
                  view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                  onLetterClick(ch)
                },
              )
            }
          }
        }
      }

      // Main 3 keyboard rows kept in standard Arabic QWERTY LTR physical alignment
      CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            row1Keys.forEach { ch ->
              KeyTile(
                label = ch.toString(),
                modifier = Modifier.weight(1f).height(46.dp).testTag("key_$ch"),
                onClick = {
                  view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                  onLetterClick(ch)
                },
              )
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            row2Keys.forEach { ch ->
              KeyTile(
                label = ch.toString(),
                modifier = Modifier.weight(1f).height(46.dp).testTag("key_$ch"),
                onClick = {
                  view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                  onLetterClick(ch)
                },
              )
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Spacer(modifier = Modifier.weight(0.5f))
            row3Keys.forEach { ch ->
              KeyTile(
                label = ch.toString(),
                modifier = Modifier.weight(1.1f).height(46.dp).testTag("key_$ch"),
                onClick = {
                  view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                  onLetterClick(ch)
                },
              )
            }
            Box(
              modifier =
                Modifier.weight(1.7f)
                  .height(46.dp)
                  .clip(RoundedCornerShape(10.dp))
                  .background(MaterialTheme.colorScheme.secondaryContainer)
                  .clickable {
                    view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                    onBackspace()
                  }
                  .testTag("key_backspace"),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.Backspace,
                contentDescription = "مسح حرف",
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.size(20.dp),
              )
            }
            Spacer(modifier = Modifier.weight(0.5f))
          }
        }
      }
    }
  }
}

@Composable
private fun KeyTile(
  label: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  isSecondary: Boolean = false,
) {
  Surface(
    onClick = onClick,
    modifier = modifier,
    shape = RoundedCornerShape(9.dp),
    color =
      if (isSecondary) MaterialTheme.colorScheme.surface.copy(alpha = 0.78f)
      else MaterialTheme.colorScheme.surface,
    shadowElevation = if (isSecondary) 0.dp else 1.dp,
    border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
  ) {
    Box(contentAlignment = Alignment.Center) {
      Text(
        text = label,
        fontFamily = CairoFontFamily,
        fontSize = if (isSecondary) 16.sp else 18.sp,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurface,
      )
    }
  }
}
