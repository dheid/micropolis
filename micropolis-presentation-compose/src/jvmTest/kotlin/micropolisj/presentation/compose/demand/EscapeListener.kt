package micropolisj.presentation.compose.demand

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type

/** Notes in [unused] each Escape that [content] leaves to the window around it. */
@Composable
internal fun EscapeListener(unused: MutableList<Key>, content: @Composable () -> Unit) {
  Box(
    Modifier.onKeyEvent {
      if (it.type == KeyEventType.KeyDown && it.key == Key.Escape) {
        unused.add(it.key)
      }
      false
    }
  ) {
    content()
  }
}
