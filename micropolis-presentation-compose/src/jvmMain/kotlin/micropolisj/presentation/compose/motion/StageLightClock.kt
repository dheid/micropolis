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
import micropolisj.foundation.map.CityLocation
import micropolisj.presentation.client.maplook.StageLights
import micropolisj.presentation.client.maplook.effect.EffectBeat
import micropolisj.presentation.compose.effect.LocalEffectSpeed

private const val NANOS_PER_MILLI = 1_000_000L

/**
 * The time of the sweep of the stage lights in milliseconds of their cycle. It asks for frames only
 * while [isSweeping] and there is a stage in [stages] (AGENTS.md 6.8). A stopped sweep, as of a
 * paused game, keeps its beams where they are; [isStill], reduced motion, puts them back to their
 * first pose.
 */
@Composable
internal fun rememberStageLightClock(
  stages: () -> List<CityLocation>,
  isSweeping: Boolean,
  isStill: Boolean,
): State<Int> {
  val millis = remember { mutableIntStateOf(0) }
  val current by rememberUpdatedState(stages)
  val speed = LocalEffectSpeed.current
  LaunchedEffect(isSweeping, isStill, speed) {
    if (isStill) millis.intValue = 0
    if (!isSweeping) return@LaunchedEffect
    snapshotFlow { current().isNotEmpty() }
      .distinctUntilChanged()
      .collectLatest { isShown ->
        while (isShown) {
          val now = withFrameNanos { it }
          millis.intValue = ((now / NANOS_PER_MILLI * speed) % StageLights.CYCLE_MILLIS).toInt()
          delay(EffectBeat.delayMillis(now, StageLights.STAGE_FRAMES_PER_SECOND))
        }
      }
  }
  return millis
}
