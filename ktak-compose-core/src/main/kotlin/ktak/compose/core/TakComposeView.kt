@file:Suppress("FunctionName")

package ktak.compose.core

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import com.atakmap.android.maps.MapView

public fun TakComposeView(
  mapView: MapView,
  composeContext: TakComposeContext,
  colorScheme: @Composable () -> ColorScheme = { TakColorScheme },
  shapes: @Composable () -> Shapes = { TakShapes },
  typography: @Composable () -> Typography = { TakTypography },
  content: @Composable () -> Unit,
): ComposeView {
  val composeView = ComposeView(composeContext)
  composeView.setContent {
    TakTheme(colorScheme(), shapes(), typography()) {
      CompositionLocalProvider(
        LocalContext provides composeContext,
        LocalTakComposeContext provides composeContext,
        LocalTakContexts provides composeContext.contexts,
        LocalMapView provides mapView,
        content = content,
      )
    }
  }
  return composeView
}
