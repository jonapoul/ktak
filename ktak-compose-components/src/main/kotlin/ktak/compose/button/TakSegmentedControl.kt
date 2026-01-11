package ktak.compose.button

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.datasource.CollectionPreviewParameterProvider
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastForEach
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import ktak.compose.core.H4
import ktak.compose.core.TakFontFamily
import ktak.compose.core.TakTypography
import ktak.compose.preview.DarkPreview
import ktak.compose.preview.TakPreview

@Composable
public fun TakSegmentedControl(
  activeButtonId: TakSegmentedControlButtonId,
  buttons: ImmutableList<TakSegmentedControlButton>,
  modifier: Modifier = Modifier,
  buttonModifier: Modifier = Modifier,
  isDisabled: Boolean = false,
  colors: TakSegmentedControlColors = DefaultTakSegmentedControlColors(),
  textStyle: TextStyle = TakTypography.headlineMedium,
) {
  Row(
    modifier = modifier.wrapContentHeight(),
  ) {
    buttons.fastForEach { button ->
      val isFirst = button == buttons.first()
      val isLast = button == buttons.last()
      val shape = when {
        isFirst && isLast -> TakButtonRoundedEdges
        isFirst -> TakButtonRoundedEdgesStart
        isLast -> TakButtonRoundedEdgesEnd
        else -> TakButtonRoundedEdgesMid
      }

      TakSegmentedControlButton(
        modifier = buttonModifier,
        text = button.text,
        shape = shape,
        isActive = button.id == activeButtonId,
        isDisabled = isDisabled || button.isDisabled,
        colors = colors,
        textStyle = textStyle,
        onClick = { button.onActivated(button.id) },
      )
    }
  }
}

public typealias TakSegmentedControlButtonId = Long

@Immutable
public class TakSegmentedControlButton(
  public val text: String,
  public val id: TakSegmentedControlButtonId,
  public val isDisabled: Boolean = false,
  public val onActivated: (TakSegmentedControlButtonId) -> Unit,
)

@Stable
@Composable
private fun RowScope.TakSegmentedControlButton(
  text: String,
  shape: Shape,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  isActive: Boolean = false,
  isDisabled: Boolean = false,
  colors: TakSegmentedControlColors = DefaultTakSegmentedControlColors(),
  textStyle: TextStyle = TakFontFamily.H4,
) {
  val foregroundColor by colors.foregroundColor(!isDisabled, isActive)
  val backgroundColor by colors.backgroundColor(!isDisabled, isActive)
  val borderColor by colors.borderColor(!isDisabled, isActive)
  val interactionSource = remember { MutableInteractionSource() }

  Box(
    modifier = Modifier
      .weight(1f)
      .height(IntrinsicSize.Max)
      .background(backgroundColor, shape = shape)
      .border(width = 1.dp, color = borderColor, shape = shape)
      .padding(horizontal = 16.dp, vertical = 8.dp)
      .clickable(interactionSource, indication = null, enabled = !isDisabled, onClick = onClick)
      .then(modifier),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = text.uppercase(),
      modifier = Modifier
        .fillMaxWidth()
        .wrapContentHeight(),
      textAlign = TextAlign.Center,
      color = foregroundColor,
      style = textStyle,
    )
  }
}

@DarkPreview
@Composable
private fun TakSegmentedControlPreview(
  @PreviewParameter(SegmentedControlParameterProvider::class) params: ImmutableList<String>,
) = TakPreview {
  var activeId by remember { mutableLongStateOf(0L) }
  TakSegmentedControl(
    modifier = Modifier,
    activeButtonId = activeId,
    buttons = params
      .mapIndexed { i, text -> TakSegmentedControlButton(text, id = i.toLong(), onActivated = { activeId = it }) }
      .toImmutableList(),
  )
}

private class SegmentedControlParameterProvider : CollectionPreviewParameterProvider<ImmutableList<String>>(
  listOf(
    persistentListOf("A", "B", "C"),
    persistentListOf("ABCD", "WXYZ", "1234"),
    persistentListOf("ABCD", "WXYZ"),
    persistentListOf("ABC", "DEF", "GHI", "JKL", "MNO"),
  ),
)
