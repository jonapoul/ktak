package ktak.compose.core

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import androidx.fragment.app.Fragment
import com.atakmap.android.maps.MapView
import com.atakmap.coremap.log.Log

public class TakComposeFragment(
  private val mapView: MapView,
  private val composeContext: TakComposeContext,
) : Fragment() {
  public constructor(
    mapView: MapView,
    composeContext: TakComposeContext,
    content: @Composable () -> Unit,
  ) : this(mapView, composeContext) {
    setTakContent(content = content)
  }

  private lateinit var composeView: ComposeView
  private lateinit var content: @Composable () -> Unit

  override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
    Log.v(TAG, "onCreateView")
    composeView = ComposeView(composeContext)
    return composeView
  }

  override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
    super.onViewCreated(view, savedInstanceState)
    Log.v(TAG, "onViewCreated")
    composeView.setContent(content)
  }

  override fun onDestroyView() {
    super.onDestroyView()
    Log.v(TAG, "onDestroyView")
  }

  public fun setTakContent(
    colorScheme: @Composable () -> ColorScheme = { TakColorScheme },
    shapes: @Composable () -> Shapes = { TakShapes },
    typography: @Composable () -> Typography = { TakTypography },
    content: @Composable () -> Unit,
  ) {
    Log.v(TAG, "setTakContent")
    this.content = {
      TakTheme(colorScheme(), shapes(), typography()) {
        CompositionLocalProvider(
          LocalContext provides composeContext,
          LocalTakComposeContext provides composeContext,
          LocalTakContexts provides composeContext.contexts,
          LocalMapView provides mapView,
        ) {
          content()
        }
      }
    }
  }

  public fun applyTakContent(
    colorScheme: @Composable () -> ColorScheme = { TakColorScheme },
    shapes: @Composable () -> Shapes = { TakShapes },
    typography: @Composable () -> Typography = { TakTypography },
    content: @Composable () -> Unit,
  ) {
    Log.v(TAG, "applyTakContent")
    setTakContent(colorScheme, shapes, typography, content)
    composeView.setContent(this.content)
  }

  private companion object {
    private const val TAG = "TakComposeDropDownReceiver"
  }
}
