package ktak.compose.core

import android.widget.Toast
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect

@Composable
public fun TakToast(text: String, length: Int = Toast.LENGTH_LONG) {
  val takContexts = LocalTakContexts.current
  LaunchedEffect(text, length) {
    Toast.makeText(takContexts.app, text, length).show()
  }
}

@Composable
public fun TakToast(@StringRes id: Int, length: Int = Toast.LENGTH_LONG) {
  TakToast(takStringResource(id), length)
}
