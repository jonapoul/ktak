package ktak.compose.button

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

internal val RoundedEdgesSize = 2.dp
internal val TakButtonIconSize = 16.dp
internal val TakButtonRoundedEdges = RoundedCornerShape(RoundedEdgesSize)
internal val TakButtonRoundedEdgesMid = RoundedCornerShape(0.dp)

internal val TakButtonRoundedEdgesStart = RoundedCornerShape(
  topStart = RoundedEdgesSize,
  topEnd = 0.dp,
  bottomStart = RoundedEdgesSize,
  bottomEnd = 0.dp,
)

internal val TakButtonRoundedEdgesEnd = RoundedCornerShape(
  topStart = 0.dp,
  topEnd = RoundedEdgesSize,
  bottomStart = 0.dp,
  bottomEnd = RoundedEdgesSize,
)

/**
 * Copied from [androidx.compose.material3.Button], but with the minimum width now configurable (but with the same
 * default)
 */
@Composable
internal fun ButtonWithNoMinimumWidth(
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  shape: Shape = MaterialTheme.shapes.small,
  colors: ButtonColors = ButtonDefaults.buttonColors(),
  border: BorderStroke? = null,
  contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
  interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
  minWidth: Dp = ButtonDefaults.MinWidth,
  content: @Composable RowScope.() -> Unit,
) {
  val containerColor = if (enabled) colors.containerColor else colors.disabledContainerColor
  val contentColor = if (enabled) colors.contentColor else colors.disabledContentColor
  Surface(
    onClick = onClick,
    modifier = modifier.semantics { role = Role.Button },
    enabled = enabled,
    shape = shape,
    color = containerColor,
    contentColor = contentColor.copy(alpha = 1f),
    border = border,
    shadowElevation = 0.dp,
    interactionSource = interactionSource,
  ) {
    CompositionLocalProvider(
      LocalContentColor provides contentColor,
      LocalTextStyle provides LocalTextStyle.current.merge(MaterialTheme.typography.labelLarge),
    ) {
      Row(
        modifier = Modifier
          .defaultMinSize(minWidth = minWidth, minHeight = ButtonDefaults.MinHeight)
          .padding(contentPadding),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
        content = content,
      )
    }
  }
}
