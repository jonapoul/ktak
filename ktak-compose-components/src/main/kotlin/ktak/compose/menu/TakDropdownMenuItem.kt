package ktak.compose.menu

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ktak.compose.core.TakTypography
import ktak.compose.icons.TakIcons
import ktak.compose.icons.utility.Walking
import ktak.compose.preview.DarkPreview
import ktak.compose.preview.TakPreview

@Composable
public fun TakDropdownMenuItem(
  icon: ImageVector,
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  style: TextStyle = TakTypography.bodyMedium,
  color: Color = Color.White,
) {
  DropdownMenuItem(
    modifier = modifier,
    onClick = onClick,
    leadingIcon = {
      Icon(
        modifier = Modifier.size(IconSize),
        imageVector = icon,
        contentDescription = null,
        tint = color,
      )
    },
    text = {
      Text(
        modifier = Modifier,
        text = text,
        color = color,
        style = style,
        fontSize = FontSize,
      )
    },
  )
}

private val IconSize = 24.dp

private val FontSize = 14.sp

@Composable
@DarkPreview
private fun Preview() = TakPreview {
  TakDropdownMenuItem(
    icon = TakIcons.Utility.Walking,
    text = "Something",
    onClick = {},
  )
}

@DarkPreview
@Composable
private fun PreviewMenuItem() = TakPreview {
  TakDropdownMenuItem(
    icon = Icons.Filled.Edit,
    text = "Some Text",
    onClick = {},
  )
}
