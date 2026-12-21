package micropolisj.presentation.compose.light

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import micropolisj.presentation.client.maplook.light.PowerOnFlicker

private const val MILLIS_PER_SECOND = 1000

/**
 * Writes the windows of the buildings that blink after their power came (`PowerOnFlicker`), at
 * `PowerOnFlicker.FRAMES_PER_SECOND` frames a second and only while [isOn] and a building blinks,
 * so a city without a new power line asks for no frame (AGENTS.md 6.8). With [isReduced] the
 * windows are lit at once; while [isOn] is false (the game is paused, the window hidden) the blink
 * stands and goes on when it is on again.
 */
@Composable
internal fun rememberWindowFlicker(windows: WindowPicture, isOn: Boolean, isReduced: Boolean) {
  LaunchedEffect(windows, isOn, isReduced) {
    if (isReduced) {
      windows.settle()
      return@LaunchedEffect
    }
    if (!isOn) return@LaunchedEffect
    snapshotFlow { windows.blinks }
      .collectLatest {
        while (windows.advance()) {
          delay((MILLIS_PER_SECOND / PowerOnFlicker.FRAMES_PER_SECOND).toLong())
        }
      }
  }
}
