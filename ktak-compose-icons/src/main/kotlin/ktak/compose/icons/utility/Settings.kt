package ktak.compose.icons.utility

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import ktak.compose.core.takVectorResource
import ktak.compose.icons.PreviewIcon
import ktak.compose.icons.R
import ktak.compose.icons.UtilityTakIcons
import ktak.compose.preview.DarkPreview

public val UtilityTakIcons.Settings: ImageVector
  @Composable
  get() = privateSettings ?: takVectorResource(id = R.drawable.tak_settings).also { privateSettings = it }

private var privateSettings: ImageVector? = null

@Composable
@DarkPreview
private fun Preview() = PreviewIcon(icon = UtilityTakIcons.Settings)
