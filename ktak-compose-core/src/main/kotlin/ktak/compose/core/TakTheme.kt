package ktak.compose.core

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable

/**
 * Yes I know ATAK uses Holo instead of Material, but this'll do for now.
 */
@Composable
public fun TakTheme(
  colorScheme: ColorScheme = takColorScheme(),
  shapes: Shapes = takShapes(),
  typography: Typography = takTypography(colorScheme),
  content: @Composable () -> Unit,
) {
  MaterialTheme(
    colorScheme = colorScheme,
    shapes = shapes,
    typography = typography,
    content = content,
  )
}
