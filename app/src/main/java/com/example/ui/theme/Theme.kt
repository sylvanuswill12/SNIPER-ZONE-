package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val BentoColorScheme = darkColorScheme(
  primary = BentoPrimary,
  onPrimary = BentoOnPrimary,
  primaryContainer = BentoPrimaryContainer,
  onPrimaryContainer = BentoOnPrimaryContainer,
  secondary = BentoSage,
  onSecondary = BentoSageDark,
  secondaryContainer = BentoSageContainer,
  onSecondaryContainer = BentoTextPrimary,
  tertiary = BentoSage,
  background = BentoBackground,
  onBackground = BentoTextPrimary,
  surface = BentoSurfaceDark,
  onSurface = BentoTextPrimary,
  surfaceVariant = BentoSurfaceElevated,
  onSurfaceVariant = BentoTextSecondary,
  outline = BentoBorder,
  outlineVariant = BentoBorderLight,
  error = TacticalRed,
  onError = BentoTextPrimary
)

@Composable
fun MyApplicationTheme(
  content: @Composable () -> Unit,
) {
  MaterialTheme(
    colorScheme = BentoColorScheme,
    typography = Typography,
    content = content
  )
}


