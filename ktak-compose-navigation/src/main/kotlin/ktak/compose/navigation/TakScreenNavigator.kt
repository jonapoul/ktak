package ktak.compose.navigation

import androidx.compose.runtime.Immutable
import java.io.Closeable

@Immutable
public interface TakScreenNavigator : Closeable {
  public fun navigateForward(screen: TakScreen)
  public fun navigateReplace(screen: TakScreen)
  public fun navigateBack(forceNavBack: Boolean = false)
}
