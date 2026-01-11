package ktak.compose.preview

import android.content.res.Configuration
import androidx.compose.ui.tooling.preview.Preview

@Preview(
  name = "Landscape",
  showBackground = true,
  uiMode = Configuration.UI_MODE_NIGHT_YES,
  device = "spec:width=411dp,height=841dp,dpi=420,isRound=false,chinSize=0dp,orientation=landscape",
)
public annotation class TakLandscapePreview
