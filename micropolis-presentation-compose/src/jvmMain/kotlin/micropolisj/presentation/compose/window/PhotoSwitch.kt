package micropolisj.presentation.compose.window

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import micropolisj.presentation.client.photo.PhotoMode
import micropolisj.presentation.compose.rememberModelState

/** What photo mode shows instead of the window: the map and below it the bar. */
internal class PhotoSlots(val map: @Composable () -> Unit, val bar: @Composable () -> Unit)

/**
 * The [window] while photo mode is off, otherwise only the [photo] slots. [onShown] hears whether
 * photo mode is on, before the map draws.
 */
@Composable
internal fun PhotoSwitch(
  mode: PhotoMode,
  photo: PhotoSlots,
  onShown: (Boolean) -> Unit,
  window: @Composable () -> Unit,
) {
  val active by
    rememberModelState(
      mode,
      read = { it.isActive },
      attach = { model, changed ->
        val stop = model.subscribe(changed)
        val detach: () -> Unit = { stop.run() }
        detach
      },
    )
  DisposableEffect(active) {
    onShown(active)
    onDispose {}
  }
  if (active) {
    Column(Modifier.fillMaxSize()) {
      Box(Modifier.weight(1f).fillMaxSize(), propagateMinConstraints = true) { photo.map() }
      photo.bar()
    }
  } else {
    window()
  }
}
