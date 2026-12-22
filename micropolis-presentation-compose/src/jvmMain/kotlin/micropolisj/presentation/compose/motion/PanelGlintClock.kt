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
import micropolisj.presentation.client.maplook.PanelGlint
import micropolisj.presentation.client.maplook.effect.EffectBeat
import micropolisj.presentation.compose.effect.LocalEffectSpeed

private const val NANOS_PER_MILLI = 1_000_000L

/** Before the clock ran: no plant glints. */
private const val UNSET = -1

/**
 * The time of the glints in milliseconds of their cycle. While [isOn] is true it sleeps until one
 * of the [plants] glints and asks for frames only while the glint runs; with no plant it asks for
 * none (AGENTS.md 6.8). The time is that of the frame clock, so a change of the plants does not
 * delay a glint.
 */
@Composable
internal fun rememberPanelGlintClock(
  plants: () -> List<CityLocation>,
  isOn: Boolean,
): State<Int> {
  val millis = remember { mutableIntStateOf(UNSET) }
  val current by rememberUpdatedState(plants)
  val speed = LocalEffectSpeed.current
  LaunchedEffect(isOn, speed) {
    millis.intValue = UNSET
    if (!isOn) return@LaunchedEffect
    snapshotFlow { current() }
      .distinctUntilChanged()
      .collectLatest { shown ->
        if (shown.isEmpty()) {
          millis.intValue = UNSET
          return@collectLatest
        }
        var now = withFrameNanos { it }
        while (true) {
          val time = ((now / NANOS_PER_MILLI * speed) % PanelGlint.CYCLE_MILLIS).toInt()
          millis.intValue = time
          val wait = shown.minOf { PanelGlint.millisUntilGlint(it.x, it.y, time) }
          delay(
            if (wait == 0) EffectBeat.delayMillis(now, PanelGlint.FRAMES_PER_SECOND)
            else ((wait + speed - 1) / speed).toLong()
          )
          now = withFrameNanos { it }
        }
      }
  }
  return millis
}
