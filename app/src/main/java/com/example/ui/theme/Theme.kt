package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val OxionDarkColorScheme = darkColorScheme(
  primary = ElectricCyan,
  onPrimary = Color(0xFF021F27),
  primaryContainer = ElectricCyanContainer,
  onPrimaryContainer = Color(0xFFA5F3FC),
  secondary = WarmAmber,
  onSecondary = Color(0xFF261900),
  secondaryContainer = WarmAmberContainer,
  onSecondaryContainer = Color(0xFFFDE68A),
  tertiary = IndigoAccent,
  onTertiary = Color(0xFF0E133F),
  tertiaryContainer = IndigoContainer,
  onTertiaryContainer = Color(0xFFE0E7FF),
  background = ObsidianBg,
  onBackground = TextPrimary,
  surface = ObsidianSurface,
  onSurface = TextPrimary,
  surfaceVariant = ObsidianSurfaceHigh,
  onSurfaceVariant = TextSecondary,
  surfaceContainerLowest = ObsidianBg,
  surfaceContainerLow = ObsidianSurface,
  surfaceContainer = ObsidianSurfaceHigh,
  surfaceContainerHigh = ObsidianSurfaceHighest,
  outline = ObsidianOutline,
  outlineVariant = ObsidianOutlineSubtle,
  error = CoralError,
  onError = Color(0xFF330610),
  errorContainer = CoralContainer,
  onErrorContainer = Color(0xFFFECDD3)
)

private val OxionShapes = Shapes(
  small = RoundedCornerShape(10.dp),
  medium = RoundedCornerShape(16.dp),
  large = RoundedCornerShape(22.dp),
  extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun OxionStudioTheme(
  content: @Composable () -> Unit
) {
  MaterialTheme(
    colorScheme = OxionDarkColorScheme,
    typography = OxionTypography,
    shapes = OxionShapes,
    content = content
  )
}
