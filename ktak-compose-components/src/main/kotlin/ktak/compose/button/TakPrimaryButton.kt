package ktak.compose.button

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.datasource.CollectionPreviewParameterProvider
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ktak.compose.core.H2
import ktak.compose.core.TakFontFamily
import ktak.compose.preview.TakPreview

@Composable
public fun TakPrimaryButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  icon: ImageVector? = null,
  isError: Boolean = false,
  enabled: Boolean = true,
  colors: TakButtonColors = DefaultTakButtonColors(),
  textStyle: TextStyle = TakFontFamily.H2,
  interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
  shape: Shape = TakButtonRoundedEdges,
) {
  val isPressed by interactionSource.collectIsPressedAsState()
  val foregroundColor by colors.foregroundColor(enabled, isPressed, isError)
  val backgroundColor by colors.backgroundColor(enabled, isPressed, isError)

  Row(
    modifier = modifier
      .background(backgroundColor, shape = shape)
      .padding(horizontal = 16.dp, vertical = 8.dp)
      .clickable(interactionSource, indication = ripple(bounded = false), enabled, onClick = onClick),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    if (icon != null) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = foregroundColor,
        modifier = Modifier
          .align(Alignment.CenterVertically)
          .size(TakButtonIconSize),
      )

      Spacer(modifier = Modifier.width(ButtonDefaults.IconSpacing))
    }

    Text(
      text = text.uppercase(),
      modifier = Modifier
        .align(Alignment.CenterVertically)
        .fillMaxWidth()
        .wrapContentHeight(),
      textAlign = TextAlign.Center,
      color = foregroundColor,
      style = textStyle,
    )
  }
}

@Preview(widthDp = 200)
@Composable
private fun TakPrimaryButtonPreview(
  @PreviewParameter(PrimaryButtonParameterProvider::class) params: PrimaryButtonParams,
) = TakPreview {
  TakPrimaryButton(
    modifier = Modifier
      .width(params.width)
      .padding(params.padding),
    text = params.text,
    icon = params.icon,
    enabled = params.enabled,
    isError = params.isError,
    onClick = {},
  )
}

private class PrimaryButtonParams(
  val text: String = "Confirm",
  val icon: ImageVector? = Icons.Filled.SwapHoriz,
  val enabled: Boolean = true,
  val isError: Boolean = false,
  val padding: Dp = 0.dp,
  val width: Dp = Dp.Unspecified,
)

private class PrimaryButtonParameterProvider : CollectionPreviewParameterProvider<PrimaryButtonParams>(
  listOf(
    PrimaryButtonParams(),
    PrimaryButtonParams(enabled = false),
    PrimaryButtonParams(isError = true),
    PrimaryButtonParams(padding = 8.dp),
    PrimaryButtonParams(icon = null),
    PrimaryButtonParams(text = "Really long label"),
    PrimaryButtonParams(text = "Really long label", width = 100.dp),
  ),
)
