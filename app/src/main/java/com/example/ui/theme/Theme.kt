package com.example.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape
import com.example.model.MatrixPalette

private val MatrixShapes =
  Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(22.dp),
  )

@Composable
fun MatrixRainTheme(
  palette: MatrixPalette = MatrixPalette.EMERALD,
  content: @Composable () -> Unit,
) {
  val animSpec = tween<Color>(durationMillis = 380)
  val primary by animateColorAsState(palette.primary, animSpec, label = "primary")
  val secondary by animateColorAsState(palette.secondary, animSpec, label = "secondary")
  val background by animateColorAsState(palette.background, animSpec, label = "background")
  val surface by animateColorAsState(palette.surface, animSpec, label = "surface")
  val surfaceVariant by animateColorAsState(palette.surfaceVariant, animSpec, label = "surfaceVariant")
  val onSurface by animateColorAsState(palette.onSurface, animSpec, label = "onSurface")

  val colorScheme =
    darkColorScheme(
      primary = primary,
      onPrimary = Color(0xFF010602),
      primaryContainer = palette.tail,
      onPrimaryContainer = onSurface,
      secondary = secondary,
      onSecondary = Color(0xFF010602),
      tertiary = palette.head,
      onTertiary = Color(0xFF010602),
      background = background,
      onBackground = onSurface,
      surface = surface,
      onSurface = onSurface,
      surfaceVariant = surfaceVariant,
      onSurfaceVariant = onSurface.copy(alpha = 0.78f),
      outline = primary.copy(alpha = 0.34f),
      outlineVariant = primary.copy(alpha = 0.16f),
    )

  MaterialTheme(
    colorScheme = colorScheme,
    typography = MatrixTypography,
    shapes = MatrixShapes,
    content = content,
  )
}
