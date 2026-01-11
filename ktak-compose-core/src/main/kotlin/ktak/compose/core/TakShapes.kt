package ktak.compose.core

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.Stable

public val TakShapes: Shapes
  @Composable
  @ReadOnlyComposable
  get() = MaterialTheme.shapes

@Stable
public fun takShapes(): Shapes {
  // TBC
  return Shapes()
}
