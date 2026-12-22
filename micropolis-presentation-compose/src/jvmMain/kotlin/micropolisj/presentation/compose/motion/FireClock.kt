package micropolisj.presentation.compose.motion

import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import micropolisj.presentation.client.maplook.motion.FireLight
import micropolisj.presentation.compose.effect.rememberLoopClock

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
  rememberLoopClock(
    burning,
    isOn,
    isReduced,
    FireLight.GLOW_FRAMES_PER_SECOND,
    FireLight.CYCLE_MILLIS,
  )
