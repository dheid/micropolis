package micropolisj.presentation.compose.light

import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import micropolisj.presentation.client.maplook.light.WaterMirror
import micropolisj.presentation.compose.effect.rememberLoopClock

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
): State<Int> =
  rememberLoopClock(
    lit,
    isOn,
    isReduced,
    WaterMirror.MIRROR_FRAMES_PER_SECOND,
    WaterMirror.WAVER_MILLIS,
  )
