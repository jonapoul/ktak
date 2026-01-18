package ktak.di

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import javax.inject.Provider

public interface TakViewModelFactory : ViewModelProvider.Factory {
  public val providers: Map<Class<out ViewModel>, Provider<out ViewModel>>

  @Suppress("UNCHECKED_CAST")
  override fun <T : ViewModel> create(modelClass: Class<T>): T = providers[modelClass]
    ?.get() as? T?
    ?: error("Failed getting ${modelClass.canonicalName} from map: $providers")
}
