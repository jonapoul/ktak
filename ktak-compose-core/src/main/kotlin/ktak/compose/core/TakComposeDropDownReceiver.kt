package ktak.compose.core

import androidx.annotation.CallSuper
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Stable
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import com.atakmap.android.dropdown.DropDown
import com.atakmap.android.dropdown.DropDownReceiver
import com.atakmap.android.maps.MapView
import com.atakmap.coremap.log.Log
import ktak.core.TakContexts
import ktak.plugin.HasDocumentedIntentFilter

@Stable
public abstract class TakComposeDropDownReceiver(
  contexts: TakContexts,
  mapView: MapView,
  protected val viewModelFactory: ViewModelProvider.Factory,
) : DropDownReceiver(mapView),
  ViewModelStoreOwner,
  HasDocumentedIntentFilter {
  override val viewModelStore: ViewModelStore = ViewModelStore()

  protected val composeContext: TakComposeContext = TakComposeContext(contexts)

  protected lateinit var fragment: TakComposeFragment

  abstract override fun getAssociationKey(): String

  @CallSuper
  override fun disposeImpl() {
    Log.v(TAG, "disposeImpl")
    viewModelStore.clear()
  }

  @CallSuper
  protected open fun showDropDown(
    dimensions: TakDimensions = TakDimensions.HalfScreen,
    ignoreBackButton: Boolean = false,
    switchable: Boolean = false,
    stateListener: DropDown.OnStateListener? = null,
    content: @Composable () -> Unit,
  ) {
    Log.v(TAG, "showDropDown $dimensions $ignoreBackButton $switchable $stateListener")
    fragment = TakComposeFragment(mapView, composeContext) {
      ContentWithViewModels(
        viewModelStoreOwner = this,
        viewModelFactory = viewModelFactory,
        content = content,
      )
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

  protected fun composeContent(content: @Composable () -> Unit) {
    Log.v(TAG, "composeContent $content")
    fragment.applyTakContent {
      ContentWithViewModels(
        viewModelStoreOwner = this,
        viewModelFactory = viewModelFactory,
        content = content,
      )
    }
  }

  @Composable
  protected fun ContentWithViewModels(
    viewModelStoreOwner: ViewModelStoreOwner = this,
    viewModelFactory: ViewModelProvider.Factory = this.viewModelFactory,
    content: @Composable () -> Unit,
  ) {
    CompositionLocalProvider(
      LocalViewModelStoreOwner provides viewModelStoreOwner,
      LocalViewModelFactory provides viewModelFactory,
      content = content,
    )
  }

  private companion object {
    private const val TAG = "TakComposeDropDownReceiver"
  }
}
