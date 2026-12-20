package micropolisj.presentation.compose.motion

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
import micropolisj.presentation.client.maplook.motion.FireLight

private const val MILLIS_PER_SECOND = 1000
private const val NANOS_PER_MILLI = 1_000_000L

/**
 * The time of the flicker of the glow in milliseconds, which comes round at
 * `FireLight.CYCLE_MILLIS`. It advances at `FireLight.GLOW_FRAMES_PER_SECOND` frames a second, and
 * only while [isOn] and [burning] is true, so a city without fire in view asks for no frame
 * (AGENTS.md 6.8); [burning] may read state, and the clock follows it. With [isReduced] it stays at
 * 0, so that the glow is steady. While it is off the time stands, so that the glow does not jump
 * when it goes on.
 */
@Composable
internal fun rememberFireClock(
  burning: () -> Boolean,
  isOn: Boolean,
  isReduced: Boolean,
): State<Int> =
  rememberCycleClock(
    burning,
    isOn,
    isReduced,
    FireLight.GLOW_FRAMES_PER_SECOND,
    FireLight.CYCLE_MILLIS,
  )

/**
 * The time of an effect that moves while [active] is true, in milliseconds, which comes round at
 * [cycleMillis]. The rules are those of [rememberFireClock]: it advances at [framesPerSecond]
 * frames a second and only while [isOn] and [active] are true; with [isReduced] it stays at 0.
 */
@Composable
internal fun rememberCycleClock(
  active: () -> Boolean,
  isOn: Boolean,
  isReduced: Boolean,
  framesPerSecond: Int,
  cycleMillis: Int,
): State<Int> {
  val millis = remember { mutableIntStateOf(0) }
  // the effect outlives a change of city, which must not stay alive in an old lambda
  val current by rememberUpdatedState(active)
  LaunchedEffect(isOn, isReduced) {
    if (isReduced) {
      millis.intValue = 0
      return@LaunchedEffect
    }
    if (!isOn) return@LaunchedEffect
    snapshotFlow { current() }
      .distinctUntilChanged()
      .collectLatest { lit ->
        if (!lit) return@collectLatest
        var previous = withFrameNanos { it }
        while (true) {
          delay((MILLIS_PER_SECOND / framesPerSecond).toLong())
          withFrameNanos { now ->
            val passed = (now - previous) / NANOS_PER_MILLI
            millis.intValue = ((millis.intValue + passed) % cycleMillis).toInt()
            previous = now
          }
        }
      }
  }
  return millis
}
