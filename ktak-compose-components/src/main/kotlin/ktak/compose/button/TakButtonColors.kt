package ktak.compose.button

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.graphics.Color
import ktak.compose.core.TakColors

@Stable
public interface TakButtonColors {
  @Composable
  public fun backgroundColor(enabled: Boolean, pressed: Boolean, error: Boolean): State<Color>

  @Composable
  public fun foregroundColor(enabled: Boolean, pressed: Boolean, error: Boolean): State<Color>
}

@Immutable
public data class DefaultTakButtonColors(
  val normalBackgroundColor: Color = TakColors.Sand,
  val pressedBackgroundColor: Color = TakColors.Ash,
  val errorBackgroundColor: Color = TakColors.Alert,
  val disabledBackgroundColor: Color = TakColors.Ash,
  val normalForegroundColor: Color = TakColors.Ink,
  val pressedForegroundColor: Color = normalForegroundColor,
  val errorForegroundColor: Color = normalForegroundColor,
  val disabledForegroundColor: Color = TakColors.Stone,
) : TakButtonColors {
  @Composable
  override fun backgroundColor(enabled: Boolean, pressed: Boolean, error: Boolean): State<Color> = rememberUpdatedState(
    newValue = when {
      !enabled -> disabledBackgroundColor
      pressed -> pressedBackgroundColor
      error -> errorBackgroundColor
      else -> normalBackgroundColor
    },
  )

  @Composable
  override fun foregroundColor(enabled: Boolean, pressed: Boolean, error: Boolean): State<Color> = rememberUpdatedState(
    newValue = when {
      !enabled -> disabledForegroundColor
      pressed -> pressedForegroundColor
      error -> errorForegroundColor
      else -> normalForegroundColor
    },
  )
}
