package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

@Immutable
data class CrosswordPalette(
  val gridBackdrop: Color,
  val blockCell: Color,
  val cellDefault: Color,
  val cellActiveWord: Color,
  val cellActive: Color,
  val cellIntersection: Color,
  val cellCorrect: Color,
  val cellError: Color,
  val cellHinted: Color,
  val errorText: Color,
  val successAccent: Color,
  val goldStar: Color,
  val cellBorder: Color,
  val activeCellBorder: Color,
)

private val LightCrosswordPalette =
  CrosswordPalette(
    gridBackdrop = LightGridBackdrop,
    blockCell = LightBlockCell,
    cellDefault = LightCellDefault,
    cellActiveWord = LightCellActiveWord,
    cellActive = LightCellActive,
    cellIntersection = LightCellIntersection,
    cellCorrect = LightCellCorrect,
    cellError = LightCellError,
    cellHinted = LightCellHinted,
    errorText = LightErrorText,
    successAccent = LightSuccessAccent,
    goldStar = LightGoldStar,
    cellBorder = LightOutline,
    activeCellBorder = LightPrimary,
  )

private val DarkCrosswordPalette =
  CrosswordPalette(
    gridBackdrop = DarkGridBackdrop,
    blockCell = DarkBlockCell,
    cellDefault = DarkCellDefault,
    cellActiveWord = DarkCellActiveWord,
    cellActive = DarkCellActive,
    cellIntersection = DarkCellIntersection,
    cellCorrect = DarkCellCorrect,
    cellError = DarkCellError,
    cellHinted = DarkCellHinted,
    errorText = DarkErrorText,
    successAccent = DarkSuccessAccent,
    goldStar = DarkGoldStar,
    cellBorder = DarkOutline,
    activeCellBorder = DarkSecondary,
  )

val LocalCrosswordPalette = staticCompositionLocalOf { LightCrosswordPalette }

private val DarkColorScheme =
  darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = DarkSecondary,
    onSecondary = DarkOnSecondary,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkOnSecondaryContainer,
    tertiary = DarkTertiary,
    onTertiary = DarkOnTertiary,
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline,
    error = DarkErrorText,
  )

private val LightColorScheme =
  lightColorScheme(
    primary = LightPrimary,
    onPrimary = LightOnPrimary,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = LightOnPrimaryContainer,
    secondary = LightSecondary,
    onSecondary = LightOnSecondary,
    secondaryContainer = LightSecondaryContainer,
    onSecondaryContainer = LightOnSecondaryContainer,
    tertiary = LightTertiary,
    onTertiary = LightOnTertiary,
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightOutline,
    error = LightErrorText,
  )

private val AppShapes =
  Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
  )

@Composable
fun ArabicCrosswordTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
  val crosswordPalette = if (darkTheme) DarkCrosswordPalette else LightCrosswordPalette

  CompositionLocalProvider(
    LocalCrosswordPalette provides crosswordPalette,
    LocalLayoutDirection provides LayoutDirection.Rtl,
  ) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = Typography,
      shapes = AppShapes,
      content = content,
    )
  }
}
