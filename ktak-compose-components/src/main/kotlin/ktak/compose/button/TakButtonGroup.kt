package ktak.compose.button

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.datasource.CollectionPreviewParameterProvider
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastForEachIndexed
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import ktak.compose.core.H2
import ktak.compose.core.TakFontFamily
import ktak.compose.preview.DarkPreview
import ktak.compose.preview.TakPreview

@Composable
public fun TakButtonGroup(
  buttons: ImmutableList<TakGroupedButton>,
  modifier: Modifier = Modifier,
  buttonModifier: Modifier = Modifier,
  enabled: Boolean = true,
  colors: TakButtonColors = DefaultTakButtonColors(),
  textStyle: TextStyle = TakFontFamily.H2,
) {
  Row(
    modifier = modifier
      .height(IntrinsicSize.Min)
      .fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(1.dp),
  ) {
    buttons.fastForEachIndexed { i, button ->
      val isFirst = i == 0
      val isLast = i == buttons.lastIndex
      val shape = when {
        isFirst && isLast -> TakButtonRoundedEdges
        isFirst -> TakButtonRoundedEdgesStart
        isLast -> TakButtonRoundedEdgesEnd
        else -> TakButtonRoundedEdgesMid
      }

      TakPrimaryButton(
        modifier = buttonModifier
          .weight(1f)
          .fillMaxHeight(),
        text = button.text,
        shape = shape,
        enabled = enabled && button.enabled,
        colors = colors,
        textStyle = textStyle,
        onClick = { button.onClick() },
      )
    }
  }
}

@Immutable
public class TakGroupedButton(
  public val text: String,
  public val enabled: Boolean = true,
  public val onClick: () -> Unit,
)

@DarkPreview
@Composable
private fun TakSegmentedControlPreview(
  @PreviewParameter(TakButtonGroupParameterProvider::class) params: ImmutableList<String>,
) = TakPreview {
  Box(modifier = Modifier.width(300.dp)) {
    TakButtonGroup(
      modifier = Modifier,
      buttons = params
        .map { text -> TakGroupedButton(text, onClick = {}) }
        .toImmutableList(),
    )
  }
}

private class TakButtonGroupParameterProvider : CollectionPreviewParameterProvider<ImmutableList<String>>(
  listOf(
    persistentListOf("A", "B", "C"),
    persistentListOf("ABCD"),
    persistentListOf("ABCD", "WXYZ"),
    persistentListOf("ABCD", "EFGH", "IJKL"),
    persistentListOf("ABC", "DEF", "GHI", "JKL"),
    persistentListOf("ABC", "DEF", "GHI", "JKL", "MNO"),
    persistentListOf("ABC", "DEF", "GHI", "JKL", "MNO", "PQR"),
  ),
)
