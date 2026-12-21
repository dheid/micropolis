package micropolisj.presentation.compose.light

import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import micropolisj.presentation.client.maplook.light.CloudDrift
import micropolisj.presentation.compose.effect.rememberLoopClock

/**
 * The time of the drift of the clouds in milliseconds, which comes round at
 * `CloudDrift.PERIOD_MILLIS`, when the field has moved by whole patterns. It advances at
 * `CloudDrift.CLOUD_FRAMES_PER_SECOND` frames a second, and only while [isOn] and [lit] is true, so
 * a night or a paused game asks for no frame (AGENTS.md 6.8); [lit] may read state, and the clock
 * follows it. With [isReduced] it stays at 0, so that the shadows stand still. While it is off the
 * time stands, so that the clouds do not jump when it goes on.
 */
@Composable
internal fun rememberCloudClock(
  lit: () -> Boolean,
  isOn: Boolean,
  isReduced: Boolean,
): State<Int> =
  rememberLoopClock(
    lit,
    isOn,
    isReduced,
    CloudDrift.CLOUD_FRAMES_PER_SECOND,
    CloudDrift.PERIOD_MILLIS,
  )
