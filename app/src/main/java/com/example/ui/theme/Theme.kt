package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DragonTigerColorScheme = darkColorScheme(
  primary = ImperialGold,
  onPrimary = ObsidianNight,
  primaryContainer = ImperialGoldDark,
  onPrimaryContainer = ImperialGoldBright,
  secondary = DragonCrimsonLight,
  onSecondary = TextPearl,
  secondaryContainer = DragonCrimsonDark,
  onSecondaryContainer = DragonAccent,
  tertiary = TigerAmberLight,
  onTertiary = TextPearl,
  tertiaryContainer = TigerAmberDark,
  onTertiaryContainer = TigerAccent,
  background = ObsidianNight,
  onBackground = TextPearl,
  surface = ObsidianSurface,
  onSurface = TextPearl,
  surfaceVariant = ObsidianElevated,
  onSurfaceVariant = TextMuted,
  outline = ObsidianCardBorder,
  error = LossRose,
  onError = ObsidianNight
)

@Composable
fun DragonTigerTheme(
  content: @Composable () -> Unit
) {
  MaterialTheme(
    colorScheme = DragonTigerColorScheme,
    typography = AppTypography,
    content = content
  )
}
