package ktak.compose.toggle

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Immutable
public interface TakToggleDimensions {
  public val height: Dp
  public val thumbElevation: Dp
  public val thumbBorderWidth: Dp
  public val thumbWidth: Dp
  public val trackWidth: Dp
}

@Immutable
public data class DefaultTakToggleDimensions(
  override val height: Dp,
  override val thumbElevation: Dp,
  override val thumbBorderWidth: Dp,
  override val thumbWidth: Dp,
  override val trackWidth: Dp,
) : TakToggleDimensions {
  public companion object {
    @Stable
    public fun large(
      height: Dp = 29.dp,
      thumbElevation: Dp = 2.dp,
      thumbBorderWidth: Dp = 0.5.dp,
      thumbWidth: Dp = 70.dp,
      trackWidth: Dp = 140.dp,
    ): TakToggleDimensions = DefaultTakToggleDimensions(
      height = height,
      thumbElevation = thumbElevation,
      thumbBorderWidth = thumbBorderWidth,
      thumbWidth = thumbWidth,
      trackWidth = trackWidth,
    )

    @Stable
    public fun small(
      height: Dp = 17.dp,
      thumbElevation: Dp = 2.dp,
      thumbBorderWidth: Dp = 0.5.dp,
      thumbWidth: Dp = 28.dp,
      trackWidth: Dp = 47.dp,
    ): TakToggleDimensions = DefaultTakToggleDimensions(
      height = height,
      thumbElevation = thumbElevation,
      thumbBorderWidth = thumbBorderWidth,
      thumbWidth = thumbWidth,
      trackWidth = trackWidth,
    )
  }
}
