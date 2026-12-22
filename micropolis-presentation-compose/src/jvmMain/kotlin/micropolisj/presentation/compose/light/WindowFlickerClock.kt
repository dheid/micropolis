package micropolisj.presentation.compose.light

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import micropolisj.presentation.client.maplook.effect.EffectBeat
import micropolisj.presentation.client.maplook.light.PowerOnFlicker

/**
 * Writes the windows of the buildings that blink after their power came (`PowerOnFlicker`), at
 * `PowerOnFlicker.FRAMES_PER_SECOND` frames a second on the beat of the effects (`EffectBeat`) and
 * only while [isOn] and a building blinks, so a city without a new power line asks for no frame
 * (AGENTS.md 6.8). With [isReduced] the windows are lit at once; while [isOn] is false (the game is
 * paused, the window hidden) the blink stands and goes on when it is on again.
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
          // the frame that draws what was just written tells where on the beat the clock is
          val frame = withFrameNanos { it }
          delay(EffectBeat.delayMillis(frame, PowerOnFlicker.FRAMES_PER_SECOND))
        }
      }
  }
}
