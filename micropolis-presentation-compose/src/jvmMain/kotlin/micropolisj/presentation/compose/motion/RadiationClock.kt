package micropolisj.presentation.compose.motion

import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import micropolisj.presentation.client.maplook.motion.RadiationGlow
import micropolisj.presentation.compose.effect.rememberLoopClock

/**
 * The time of the pulse of the radiation glow in milliseconds, which comes round at
 * `RadiationGlow.PULSE_MILLIS`. It advances at `RadiationGlow.GLOW_FRAMES_PER_SECOND` frames a
 * second, and only while [isOn] and [glowing] is true, so a city without radioactive tiles in view
 * asks for no frame (AGENTS.md 6.8). With [isReduced] it stays at 0, so that the glow is steady.
 */
@Composable
internal fun rememberRadiationClock(
  glowing: () -> Boolean,
  isOn: Boolean,
  isReduced: Boolean,
): State<Int> =
  rememberLoopClock(
    glowing,
    isOn,
    isReduced,
    RadiationGlow.GLOW_FRAMES_PER_SECOND,
    RadiationGlow.PULSE_MILLIS,
  )
