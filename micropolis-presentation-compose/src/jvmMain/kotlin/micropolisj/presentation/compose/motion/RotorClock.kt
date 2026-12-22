package micropolisj.presentation.compose.motion

import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import micropolisj.presentation.client.maplook.RotorSpin
import micropolisj.presentation.compose.effect.rememberLoopClock

/**
 * The time of the turning rotors in milliseconds, which comes round at `RotorSpin.PERIOD_MILLIS`.
 * It advances at `RotorSpin.FRAMES_PER_SECOND` frames a second, and only while [isOn] and [turning]
 * (a rotor is in view) are true, so a city without a wind power plant in view asks for no frame
 * (AGENTS.md 6.8). With [isReduced] it stays at 0.
 */
@Composable
internal fun rememberRotorClock(
  turning: () -> Boolean,
  isOn: Boolean,
  isReduced: Boolean,
): State<Int> =
  rememberLoopClock(
    turning,
    isOn,
    isReduced,
    RotorSpin.FRAMES_PER_SECOND,
    RotorSpin.PERIOD_MILLIS,
  )
