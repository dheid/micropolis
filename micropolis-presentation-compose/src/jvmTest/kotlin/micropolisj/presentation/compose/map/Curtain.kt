package micropolisj.presentation.compose.map

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.MainTestClock

/** A frame of the virtual clock takes 16 ms. */
private const val FRAME_MILLIS = 16L

/**
 * Hides a map from the renderer while nobody looks. The test clock draws every frame, and the
 * software renderer takes about 9 ms for each one of the map shader, so a test that looks at the
 * last frame only would spend its time on the ones before. Behind the closed curtain the map is
 * composed and its clocks run as always; only its drawing is left out. It is closed at first, and a
 * test that looks at no pixel never opens it.
 */
internal class Curtain {
  private var isOpen by mutableStateOf(false)

  val modifier: Modifier = Modifier.drawWithContent { if (isOpen) drawContent() }

  /** Lets [millis] pass on [clock] and draws the last frame, or none if no time passes. */
  @OptIn(ExperimentalTestApi::class)
  fun pass(clock: MainTestClock, millis: Long) {
    if (millis <= 0) return
    isOpen = false
    if (millis > FRAME_MILLIS) {
      clock.advanceTimeBy(millis - FRAME_MILLIS)
    }
    isOpen = true
    clock.advanceTimeByFrame()
  }
}
