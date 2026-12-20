package micropolisj.presentation.compose.window

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput

/**
 * The [map] with the [notice] on top of it. While a pointer button is held on the map, as for
 * drawing with a tool, the notice is not painted, so that it never covers what is being built.
 */
@Composable
internal fun MapWithNotice(map: @Composable () -> Unit, notice: @Composable () -> Unit) {
  var pressed by remember { mutableStateOf(false) }
  Box(propagateMinConstraints = true) {
    Box(
      Modifier.pointerInput(Unit) {
        awaitPointerEventScope {
          while (true) {
            val event = awaitPointerEvent(PointerEventPass.Initial)
            pressed = event.changes.any { it.pressed }
          }
        }
      },
      propagateMinConstraints = true,
    ) {
      map()
    }
    Box(Modifier.matchParentSize().alpha(if (pressed) 0f else 1f)) { notice() }
  }
}
