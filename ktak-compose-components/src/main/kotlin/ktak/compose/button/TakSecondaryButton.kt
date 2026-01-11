package ktak.compose.button

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.datasource.CollectionPreviewParameterProvider
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ktak.compose.core.H4
import ktak.compose.core.TakColors
import ktak.compose.core.TakFontFamily
import ktak.compose.preview.DarkPreview
import ktak.compose.preview.TakPreview

@Composable
public fun TakSecondaryButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  forceUppercase: Boolean = true,
  paddingValues: PaddingValues = DefaultPadding,
  colors: TakSecondaryButtonColors = DefaultTakSecondaryButtonColors(),
  textStyle: TextStyle = TakFontFamily.H4,
  fontSize: TextUnit = textStyle.fontSize,
  interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
  shape: Shape = TakButtonRoundedEdges,
) {
  val isPressed by interactionSource.collectIsPressedAsState()
  val foregroundColor by colors.foregroundColor(enabled, isPressed)
  val backgroundColor by colors.backgroundColor(enabled, isPressed)
  val borderColor by colors.borderColor(enabled, isPressed)

  Box(
    modifier = modifier
      .background(backgroundColor, shape = shape)
      .border(width = 1.dp, color = borderColor, shape = shape)
      .padding(paddingValues)
      .clickable(interactionSource, indication = ripple(bounded = false), enabled, onClick = onClick),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = if (forceUppercase) text.uppercase() else text,
      modifier = Modifier
        .fillMaxWidth()
        .wrapContentHeight(),
      textAlign = TextAlign.Center,
      color = foregroundColor,
      style = textStyle,
      fontSize = fontSize,
    )
  }
}

private val DefaultPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)

@Preview(widthDp = 200)
@Composable
private fun TakSecondaryButtonPreview(
  @PreviewParameter(SecondaryButtonParameterProvider::class) params: SecondaryButtonParams,
) = TakPreview {
  TakSecondaryButton(
    modifier = Modifier.width(params.width),
    text = params.text,
    enabled = params.enabled,
    forceUppercase = params.forceUppercase,
    paddingValues = params.paddingValues,
    fontSize = params.fontSize,
    colors = params.colors,
    onClick = {},
  )
}

private class SecondaryButtonParams(
  val text: String = "Confirm",
  val enabled: Boolean = true,
  val forceUppercase: Boolean = true,
  val width: Dp = Dp.Unspecified,
  val paddingValues: PaddingValues = DefaultPadding,
  val fontSize: TextUnit = TakFontFamily.H4.fontSize,
  val colors: TakSecondaryButtonColors = DefaultTakSecondaryButtonColors(),
)

private class SecondaryButtonParameterProvider : CollectionPreviewParameterProvider<SecondaryButtonParams>(
  listOf(
    SecondaryButtonParams(),
    SecondaryButtonParams(forceUppercase = false),
    SecondaryButtonParams(paddingValues = PaddingValues(2.dp), fontSize = 8.sp),
    SecondaryButtonParams(paddingValues = PaddingValues(4.dp)),
    SecondaryButtonParams(paddingValues = PaddingValues(16.dp)),
    SecondaryButtonParams(colors = DefaultTakSecondaryButtonColors(TakColors.Cyber)),
    SecondaryButtonParams(enabled = false),
  ),
)
