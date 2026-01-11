package ktak.di

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

public interface TakGraph {
  public val vmFactory: ViewModelProvider.Factory
}

public inline fun <reified VM : ViewModel> TakGraph.viewModels(): Lazy<VM> =
  lazy { vmFactory.create(VM::class.java) }
