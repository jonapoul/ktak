package ktak.core

import android.content.Context
import android.content.ContextWrapper
import com.atakmap.android.maps.MapView

public class AppContext : ContextWrapper {
  public constructor(context: Context) : super(context)
  public constructor(mapView: MapView) : super(mapView.context)
}
