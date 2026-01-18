package ktak.compose.core

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.Stable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.collections.immutable.ImmutableMap
import kotlinx.collections.immutable.persistentMapOf
import ktak.res.R as TakR

public val TakTypography: Typography
  @Composable
  @ReadOnlyComposable
  get() = MaterialTheme.typography

public val TakFontFamily: FontFamily = FontFamily(
  Font(TakR.font.nunito_bold, FontWeight.Bold),
  Font(TakR.font.nunito_regular, FontWeight.Normal),
)

/**
 * Used for dropdown menu headers
 */
@get:Stable
public val FontFamily.H1: TextStyle
  get() = TextStyle(
    fontFamily = this,
    fontSize = 14.sp,
    fontWeight = FontWeight.Bold,
    color = TakColors.Cloud,
  )

/**
 * Used for large buttons and modal buttons
 */
@get:Stable
public val FontFamily.H2: TextStyle
  get() = TextStyle(
    fontFamily = this,
    fontSize = 14.sp,
    fontWeight = FontWeight.Normal,
    color = TakColors.Ink,
  )

/**
 * Used for interactive menu options
 */
@get:Stable
public val FontFamily.H3: TextStyle
  get() = TextStyle(
    fontFamily = this,
    fontSize = 14.sp,
    fontWeight = FontWeight.Normal,
    color = TakColors.Cloud,
  )

/**
 * Used for small buttons
 */
@get:Stable
public val FontFamily.H4: TextStyle
  get() = TextStyle(
    fontFamily = this,
    fontSize = 12.sp,
    fontWeight = FontWeight.Bold,
    color = TakColors.Sand,
  )

/**
 * Used for module headers
 */
@get:Stable
public val FontFamily.Body1: TextStyle
  get() = TextStyle(
    fontFamily = this,
    fontSize = 14.sp,
    fontWeight = FontWeight.Normal,
    color = TakColors.Cloud,
  )

/**
 * Standard font for all other cases
 */
@get:Stable
public val FontFamily.Body2: TextStyle
  get() = TextStyle(
    fontFamily = this,
    fontSize = 12.sp,
    fontWeight = FontWeight.Normal,
    color = TakColors.Cloud,
  )

@get:Stable
public val FontFamily.Subtitle1: TextStyle
  get() = TextStyle(
    fontFamily = this,
    fontSize = 12.sp,
    fontWeight = FontWeight.Normal,
    color = TakColors.Stone,
  )

@Stable
public fun takTypography(colorScheme: ColorScheme): Typography = with(TakFontFamily) {
  val display = textStyle(weight = FontWeight.Bold, color = colorScheme.onBackground)
  val headline = textStyle(weight = FontWeight.W700, color = colorScheme.onBackground)
  val title = textStyle(weight = FontWeight.W700, color = colorScheme.onBackground)
  val body = textStyle(weight = FontWeight.Normal, color = colorScheme.primary)
  val label = textStyle(weight = FontWeight.Normal, color = colorScheme.secondary)

  Typography(
    displayLarge = display.copy(fontSize = 20.sp),
    displayMedium = display.copy(fontSize = 18.sp),
    displaySmall = display.copy(fontSize = 16.sp),
    headlineLarge = headline.copy(fontSize = 18.sp),
    headlineMedium = headline.copy(fontSize = 16.sp),
    headlineSmall = headline.copy(fontSize = 14.sp),
    titleLarge = title.copy(fontSize = 16.sp),
    titleMedium = title.copy(fontSize = 14.sp),
    titleSmall = title.copy(fontSize = 12.sp),
    bodyLarge = body.copy(fontSize = 14.sp),
    bodyMedium = body.copy(fontSize = 12.sp),
    bodySmall = body.copy(fontSize = 11.sp),
    labelLarge = label.copy(fontSize = 12.sp),
    labelMedium = label.copy(fontSize = 11.sp),
    labelSmall = label.copy(fontSize = 10.sp),
  )
}

private fun FontFamily.textStyle(
  weight: FontWeight? = null,
  size: TextUnit = TextUnit.Unspecified,
  color: Color = Color.Unspecified,
  height: TextUnit = TextUnit.Unspecified,
): TextStyle = TextStyle(
  fontSize = size,
  fontWeight = weight,
  fontFamily = this,
  color = color,
  lineHeight = height,
)

@Preview(widthDp = 700)
@Composable
private fun PreviewTypography() = TakTheme {
  PreviewTextStyles(
    with(takTypography(TakColorScheme)) {
      persistentMapOf(
        "displayLarge" to displayLarge,
        "displayMedium" to displayMedium,
        "displaySmall" to displaySmall,
        "headlineLarge" to headlineLarge,
        "headlineMedium" to headlineMedium,
        "headlineSmall" to headlineSmall,
        "titleLarge" to titleLarge,
        "titleMedium" to titleMedium,
        "titleSmall" to titleSmall,
        "bodyLarge" to bodyLarge,
        "bodyMedium" to bodyMedium,
        "bodySmall" to bodySmall,
        "labelLarge" to labelLarge,
        "labelMedium" to labelMedium,
        "labelSmall" to labelSmall,
      )
    },
  )
}

@Preview(widthDp = 700)
@Composable
private fun PreviewStyles() = TakTheme {
  PreviewTextStyles(
    with(TakFontFamily) {
      persistentMapOf(
        "H1" to H1,
        "H2" to H2,
        "H3" to H3,
        "H4" to H4,
        "Body1" to Body1,
        "Body2" to Body2,
        "Subtitle1" to Subtitle1,
      )
    },
  )
}

@Composable
private fun PreviewTextStyles(
  styles: ImmutableMap<String, TextStyle>,
) = Column {
  for ((name, style) in styles) {
    Row(
      modifier = Modifier.height(IntrinsicSize.Min),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier = Modifier
          .fillMaxHeight()
          .width(150.dp),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          modifier = Modifier.fillMaxWidth(),
          text = name,
          textAlign = TextAlign.Start,
        )
      }

      Text(
        modifier = Modifier.weight(1f),
        text = "Quick brown fox? Jumped over the lazy dog!",
        style = style,
      )
    }
  }
}
