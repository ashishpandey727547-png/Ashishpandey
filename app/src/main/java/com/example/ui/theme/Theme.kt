package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val LuminaDarkColorScheme = darkColorScheme(
  primary = LuminaPrimary,
  onPrimary = LuminaOnPrimary,
  primaryContainer = LuminaPrimaryContainer,
  onPrimaryContainer = LuminaOnPrimaryContainer,
  secondary = LuminaSecondary,
  onSecondary = LuminaOnSecondary,
  secondaryContainer = LuminaSecondaryContainer,
  onSecondaryContainer = LuminaOnSecondaryContainer,
  tertiary = LuminaTertiary,
  background = LuminaBackground,
  onBackground = LuminaOnSurface,
  surface = LuminaSurface,
  onSurface = LuminaOnSurface,
  surfaceVariant = LuminaSurfaceHighest,
  onSurfaceVariant = LuminaOnSurfaceVariant,
  outline = LuminaOutline,
  outlineVariant = LuminaOutlineVariant,
  error = LuminaError
)

@Composable
fun LuminaTheme(
  content: @Composable () -> Unit
) {
  MaterialTheme(
    colorScheme = LuminaDarkColorScheme,
    typography = Typography,
    content = content
  )
}
