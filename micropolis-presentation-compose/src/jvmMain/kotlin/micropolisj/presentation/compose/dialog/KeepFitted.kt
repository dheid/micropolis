package micropolisj.presentation.compose.dialog

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.IntSize
import kotlin.math.ceil

// a system that insists on its own size, as a tiling window manager does, is not fought for ever
private const val MOST_REFITS = 8

/**
 * Calls [fit] for every new size [content] of the content of a dialog at [density], and again
 * whenever the [room] its window gives it is another one. The system reports its title bar at some
 * time after the window is shown and may set the size once more then, which would leave the window
 * that much too short for its buttons; so the room itself is watched and not the title bar.
 */
@Composable
internal fun KeepFitted(content: IntSize, room: IntSize, density: Float, fit: () -> Unit) {
  val again by rememberUpdatedState(fit)
  var refits by remember(content, density) { mutableIntStateOf(0) }
  LaunchedEffect(content, density) { again() }
  LaunchedEffect(content, density, room) {
    if (room != IntSize.Zero && !fits(content, room, density) && refits < MOST_REFITS) {
      refits++
      again()
    }
  }
}

/** Whether [room] is that of [content], up to the rounding of a window to whole units. */
private fun fits(content: IntSize, room: IntSize, density: Float): Boolean {
  val rounding = ceil(density).toInt()
  return room.width - content.width in 0..rounding && room.height - content.height in 0..rounding
}
