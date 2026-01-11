package ktak.core

import android.widget.Toast
import androidx.annotation.StringRes
import kotlinx.coroutines.withContext
import kotlin.coroutines.CoroutineContext

public class TakToaster(
  private val contexts: TakContexts,
  private val main: CoroutineContext,
) {
  public fun toast(message: String, length: Int = Toast.LENGTH_LONG) {
    Toast.makeText(contexts.app, message, length).show()
  }

  public fun toast(@StringRes message: Int, length: Int = Toast.LENGTH_LONG) {
    toast(contexts.plugin.getString(message), length)
  }

  public suspend fun coToast(message: String, length: Int = Toast.LENGTH_LONG) {
    withContext(main) { Toast.makeText(contexts.app, message, length).show() }
  }

  public suspend fun coToast(@StringRes message: Int, length: Int = Toast.LENGTH_LONG) {
    coToast(contexts.plugin.getString(message), length)
  }
}
