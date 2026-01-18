package ktak.compose.dialog

import androidx.compose.material3.LocalTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import ktak.compose.core.H3
import ktak.compose.core.TakColors
import ktak.compose.core.TakFontFamily

@Composable
public fun TakDialogTitleText(content: @Composable () -> Unit) {
  CompositionLocalProvider(
    LocalTextStyle provides TitleTextStyle,
    content = content,
  )
}

@Composable
public fun TakDialogContentText(content: @Composable () -> Unit) {
  CompositionLocalProvider(
    LocalTextStyle provides ContentTextStyle,
    content = content,
  )
}

private val TitleTextStyle = TextStyle(
  fontFamily = TakFontFamily,
  fontSize = 16.sp,
  fontWeight = FontWeight.Bold,
  color = TakColors.Ink,
)

private val ContentTextStyle = TakFontFamily.H3.copy(color = TakColors.Ink)
