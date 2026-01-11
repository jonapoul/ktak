package ktak.core

import android.content.Context
import android.content.ContextWrapper
import com.atak.plugins.impl.PluginContextProvider
import gov.tak.api.plugin.IServiceController

public class PluginContext : ContextWrapper {
  public constructor(context: Context) : super(context)

  public constructor(serviceController: IServiceController) : super(
    serviceController
      .getService(PluginContextProvider::class.java)
      .pluginContext,
  )
}
