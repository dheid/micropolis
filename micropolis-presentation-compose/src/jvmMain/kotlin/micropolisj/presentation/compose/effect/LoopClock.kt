package micropolisj.presentation.compose.effect

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.withFrameNanos
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import micropolisj.presentation.client.maplook.effect.EffectBeat
import micropolisj.presentation.client.maplook.terrain.FrameBlend
import micropolisj.presentation.client.maplook.terrain.WaterDepth

private const val NANOS_PER_MILLI = 1_000_000L
// a minute, long enough that two frames never show the same time
private const val BLEND_CLOCK_PERIOD_MILLIS = 60_000

/**
 * How many times faster than real time the effects of the map run: the looping clocks and the
 * particles. The game keeps the default; a drawing test sets more to reach a later state in few
 * frames.
 */
internal val LocalEffectSpeed: ProvidableCompositionLocal<Int> = staticCompositionLocalOf { 1 }

/**
 * The time of a looping effect in milliseconds, which comes round at [periodMillis]. It advances at
 * [framesPerSecond] frames a second on the beat that the effects share (`EffectBeat`), sleeps in
 * between without asking for a frame, and runs only while [isOn] and [lit] is true, so an effect
 * that has nothing to show asks for no frame (AGENTS.md 6.8); [lit] may read state, and the clock
 * follows it. With [isReduced] it stays at 0, so that the effect stands still. While it is off the
 * time stands, so that the effect does not jump when it goes on.
 */
@Composable
internal fun rememberLoopClock(
  lit: () -> Boolean,
  isOn: Boolean,
  isReduced: Boolean,
  framesPerSecond: Int,
  periodMillis: Int,
): State<Int> {
  val millis = remember { mutableIntStateOf(0) }
  // the effect outlives a change of city, which must not stay alive in an old lambda
  val current by rememberUpdatedState(lit)
  val speed = LocalEffectSpeed.current
  LaunchedEffect(isOn, isReduced, speed) {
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
          delay(EffectBeat.delayMillis(previous, framesPerSecond))
          withFrameNanos { now ->
            val passed = (now - previous) / NANOS_PER_MILLI
            millis.intValue = ((millis.intValue + passed * speed) % periodMillis).toInt()
            previous = now
          }
        }
      }
  }
  return millis
}

/**
 * The time of the glitter of the sun on the water: it runs while the effect is on, [lit] (it is day
 * and water is in view) and the game runs, and asks for no frame otherwise; with reduced motion it
 * stays at 0.
 */
@Composable
internal fun rememberGlitterClock(
  lit: () -> Boolean,
  isOn: Boolean,
  isReduced: Boolean,
): State<Int> =
  rememberLoopClock(
    lit,
    isOn,
    isReduced,
    WaterDepth.GLITTER_FRAMES_PER_SECOND,
    WaterDepth.GLITTER_MILLIS,
  )

/**
 * The frames between two steps of the loops, while the blend of the animations is on: a time that
 * only exists to draw the map again at `FrameBlend.BLEND_FRAMES_PER_SECOND` frames a second, while
 * [lit] (a tile that blends is in view) and [isOn] (the game runs) are true; with reduced motion
 * the loops jump and it stays at 0. The share of the blend is not read from it but from the time
 * since the last step.
 */
@Composable
internal fun rememberBlendClock(
  lit: () -> Boolean,
  isOn: Boolean,
  isReduced: Boolean,
): State<Int> =
  rememberLoopClock(
    lit,
    isOn,
    isReduced,
    FrameBlend.BLEND_FRAMES_PER_SECOND,
    BLEND_CLOCK_PERIOD_MILLIS,
  )
