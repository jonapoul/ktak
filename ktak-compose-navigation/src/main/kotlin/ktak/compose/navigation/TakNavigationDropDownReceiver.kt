package ktak.compose.navigation

import android.annotation.SuppressLint
import androidx.annotation.CallSuper
import androidx.compose.runtime.Composable
import androidx.lifecycle.ViewModelProvider
import com.atakmap.android.dropdown.DropDown
import com.atakmap.android.maps.MapView
import com.atakmap.coremap.log.Log
import ktak.compose.core.TakComposeDropDownReceiver
import ktak.compose.core.TakComposeFragment
import ktak.compose.core.TakDimensions
import ktak.core.TakContexts

public abstract class TakNavigationDropDownReceiver(
  contexts: TakContexts,
  mapView: MapView,
  viewModelFactory: ViewModelProvider.Factory,
) : TakComposeDropDownReceiver(contexts, mapView, viewModelFactory), TakScreenNavigator {
  protected val navStack: ArrayDeque<TakScreen> = ArrayDeque()

  @CallSuper
  override fun disposeImpl() {
    super.disposeImpl()
    Log.v(TAG, "disposeImpl")
    navStack.clear()
  }

  protected fun showDropDown(
    dimensions: TakDimensions = TakDimensions.HalfScreen,
    ignoreBackButton: Boolean = false,
    switchable: Boolean = false,
    stateListener: DropDown.OnStateListener? = null,
    screen: TakScreen,
  ) {
    Log.v(TAG, "showDropDown $dimensions $ignoreBackButton $switchable $stateListener $screen")
    navStack.add(screen)
    fragment = TakComposeFragment(mapView, composeContext) {
      ContentWithViewModels {
        screen.Compose()
      }
    }
    showDropDown(
      fragment,
      dimensions.lwFraction,
      dimensions.lhFraction,
      dimensions.pwFraction,
      dimensions.phFraction,
      ignoreBackButton,
      switchable,
      stateListener,
    )
  }

  @SuppressLint("MissingSuperCall")
  @Suppress("DeprecatedCallableAddReplaceWith")
  @Deprecated(
    message = "Use the showDropDown method with TakScreen",
    level = DeprecationLevel.ERROR,
  )
  override fun showDropDown(
    dimensions: TakDimensions,
    ignoreBackButton: Boolean,
    switchable: Boolean,
    stateListener: DropDown.OnStateListener?,
    content: @Composable () -> Unit,
  ): Unit = error("Invalid method")

  override fun navigateForward(screen: TakScreen) {
    Log.v(TAG, "navigateForward $screen")
    navStack.add(screen)
    composeScreen(screen)
  }

  override fun navigateReplace(screen: TakScreen) {
    Log.v(TAG, "navigateReplace $screen")
    navStack.removeLastOrNull()
    navigateForward(screen)
  }

  override fun navigateBack(forceNavBack: Boolean) {
    Log.v(TAG, "navigateBack $forceNavBack")
    when (navStack.size) {
      0 -> {
        error("Can't navigate back, nav stack is empty!")
      }

      1 -> {
        close()
      }

      else -> {
        navStack.removeLastOrNull()
        composeScreen(navStack.last())
      }
    }
  }

  override fun close() {
    Log.v(TAG, "close")
    disposeImpl()
    closeDropDown()
  }

  override fun onBackButtonPressed(): Boolean {
    Log.v(TAG, "onBackButtonPressed")
    navigateBack()
    return true // ignore the signal
  }

  protected fun composeScreen(screen: TakScreen) {
    Log.v(TAG, "composeScreen $screen")
    composeContent { screen.Compose() }
  }

  private companion object {
    private const val TAG = "TakNavigationDropDownReceiver"
  }
}
