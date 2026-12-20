package micropolisj.presentation.compose.light

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import micropolisj.presentation.client.maplook.light.WaterMirror

private const val MILLIS_PER_SECOND = 1000
private const val NANOS_PER_MILLI = 1_000_000L

/**
 * The time of the waver of the reflection in the water in milliseconds, which comes round at
 * `WaterMirror.WAVER_MILLIS`. It advances at `WaterMirror.MIRROR_FRAMES_PER_SECOND` frames a
 * second, and only while [isOn] and [lit] is true, so a city without lit water in view asks for no
 * frame (AGENTS.md 6.8); [lit] may read state, and the clock follows it. With [isReduced] it stays
 * at 0, so that the reflection stands still. While it is off the time stands, so that the
 * reflection does not jump when it goes on.
 */
@Composable
internal fun rememberWaterMirrorClock(
  lit: () -> Boolean,
  isOn: Boolean,
  isReduced: Boolean,
): State<Int> {
  val millis = remember { mutableIntStateOf(0) }
  // the effect outlives a change of city, which must not stay alive in an old lambda
  val current by rememberUpdatedState(lit)
  LaunchedEffect(isOn, isReduced) {
    if (isReduced) {
      millis.intValue = 0
      return@LaunchedEffect
    }
    if (!isOn) return@LaunchedEffect
    snapshotFlow { current() }
      .distinctUntilChanged()
      .collectLatest { isLit ->
        if (!isLit) return@collectLatest
        var previous = withFrameNanos { it }
        while (true) {
          delay((MILLIS_PER_SECOND / WaterMirror.MIRROR_FRAMES_PER_SECOND).toLong())
          withFrameNanos { now ->
            val passed = (now - previous) / NANOS_PER_MILLI
            millis.intValue = ((millis.intValue + passed) % WaterMirror.WAVER_MILLIS).toInt()
            previous = now
          }
        }
      }
  }
  return millis
}
