@file:Suppress("UnusedReceiverParameter")

package ktak.compose.core

import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.Stable
import androidx.compose.ui.graphics.Color

public val TakColorScheme: ColorScheme
  @Composable
  @ReadOnlyComposable
  get() = MaterialTheme.colorScheme

@Stable
public fun takColorScheme(): ColorScheme = darkColorScheme(
  background = TakColors.Ink,
  onBackground = TakColors.Cloud,
  primary = TakColors.Sand,
  secondary = TakColors.Cyber,
  error = TakColors.Alert,
  onError = TakColors.Cloud,
  onPrimary = TakColors.Ink,
  onSecondary = TakColors.Ink,
  surface = TakColors.Charcoal,
  onSurface = TakColors.Cloud,
)

public object TakColors {
  /**
   * The primary color leveraged throughout UI elements.
   */
  public val Sand: Color = Color(color = 0xFFDAD4BC)

  public val Cyber: Color = Color(color = 0xFFFFE35E)

  /**
   * Used for background fills and font color
   */
  public val Ink: Color = Color(color = 0xFF000000)

  /**
   * Used to express the pressed state of an element
   */
  public val Charcoal: Color = Color(color = 0xFF131415)

  /**
   * Used for divider lines for UI elements
   */
  public val Ash: Color = Color(color = 0xFF38362F)

  /**
   * Used for font color and icon default states
   */
  public val Stone: Color = Color(color = 0xFF979797)

  /**
   * Used for font color and icon default states
   */
  public val Cloud: Color = Color(color = 0xFFFFFFFF)

  public val Bronze: Color = Color(color = 0xFFBBAE79)

  public val Alert: Color = Color(color = 0xFFF52D2D)

  public val Success: Color = Color(color = 0xFF0EA900)

  public val Rho: Color = Color(color = 0xFFFF9D9D)

  public val Gamma: Color = Color(color = 0xFF9DFFAF)
}

@Stable
@Composable
public fun takCardColors(): CardColors = CardDefaults.cardColors(
  containerColor = TakColors.Sand,
  contentColor = TakColors.Ink,
  disabledContainerColor = TakColors.Ash,
  disabledContentColor = TakColors.Stone,
)
