package ktak.compose.preview

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import ktak.compose.core.LocalTakComposeContext
import ktak.compose.core.TakComposeContext
import ktak.compose.core.TakTheme
import ktak.core.AppContext
import ktak.core.PluginContext

@Composable
public fun TakPreview(modifier: Modifier = Modifier, content: @Composable () -> Unit): Unit = TakTheme {
  CompositionLocalProvider(LocalTakComposeContext provides previewComposeContext()) {
    Surface(
      modifier = modifier,
      content = content,
    )
  }
}

@Composable
@Suppress("MagicNumber")
public fun TakHalfPreview(modifier: Modifier = Modifier, content: @Composable () -> Unit): Unit = TakTheme {
  CompositionLocalProvider(LocalTakComposeContext provides previewComposeContext()) {
    Box(
      modifier = modifier.fillMaxSize(),
      contentAlignment = Alignment.BottomEnd,
    ) {
      Image(
        modifier = Modifier.fillMaxSize(),
        painter = painterResource(id = R.drawable.tak_screenshot),
        contentDescription = null,
      )

      Row(modifier = Modifier.fillMaxSize()) {
        Spacer(modifier = Modifier.weight(1f))
        Column(modifier = Modifier.weight(1f)) {
          Spacer(modifier = Modifier.weight(0.2f))
          Box(modifier = Modifier.weight(0.8f)) {
            content()
          }
        }
        Spacer(modifier = Modifier.weight(2f / 15f))
      }
    }
  }
}

/**
 * This is just a dummy [TakComposeContext] for the sake of the preview - should not be used in runtime.
 */
@Composable
private fun previewComposeContext(): TakComposeContext {
  val localContext = LocalContext.current
  return TakComposeContext(PluginContext(localContext), AppContext(localContext))
}
