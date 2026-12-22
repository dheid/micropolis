package micropolisj.presentation.compose.effect

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import java.util.Random
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import micropolisj.foundation.view.MapSource
import micropolisj.presentation.client.map.MapView
import micropolisj.presentation.client.maplook.TrafficFlow
import micropolisj.presentation.client.maplook.effect.EffectBeat

/** The cars on the map and the counter of their moves, which draws the map again. */
internal class Traffic(val flow: TrafficFlow, val moves: MutableIntState)

/**
 * The cars that drive on the roads of [city] in [view], or null unless [shown]. They move and ask
 * for frames only while they are shown, `TrafficFlow.TRAFFIC_FRAMES_PER_SECOND` times a second on
 * the beat of the effects (`EffectBeat`), and the map is drawn again only while there is a car.
 * With no car and no road with traffic in view they rest without a frame or a delay until [changes]
 * gives another value, which reads the state of the view, the traffic overlay and the tiles.
 * [onFrame] is called in each frame they ask for.
 */
@Composable
internal fun rememberTraffic(
  city: MapSource,
  view: MapView,
  shown: Boolean,
  changes: () -> Any,
  onFrame: () -> Unit = {},
): Traffic? {
  val traffic =
    remember(city, shown) {
      if (shown) {
        val flow =
          TrafficFlow(Random(TrafficFlow.SEED), city.tiles(), city.overlays().trafficDensity())
        Traffic(flow, mutableIntStateOf(0))
      } else {
        null
      }
    }
  val current by rememberUpdatedState(changes)
  val reportFrame by rememberUpdatedState(onFrame)
  LaunchedEffect(traffic) {
    if (traffic == null) return@LaunchedEffect
    val clock = ParticleClock()
    var had = 0
    while (true) {
      val seen = current()
      if (traffic.flow.isRestingIn(view)) {
        // no frame and no delay until the view, the traffic or the tiles change
        snapshotFlow { current() }.first { it != seen }
        clock.reset()
        continue
      }
      val frame = withFrameNanos { now ->
        reportFrame()
        val millis = clock.millisDue(now)
        if (millis > 0) {
          traffic.flow.advanceIn(view, millis)
          if (had > 0 || traffic.flow.count > 0) traffic.moves.intValue++
          had = traffic.flow.count
        }
        now
      }
      delay(EffectBeat.delayMillis(frame, TrafficFlow.TRAFFIC_FRAMES_PER_SECOND))
    }
  }
  return traffic
}

private fun TrafficFlow.advanceIn(view: MapView, millis: Int) {
  val tile = view.tileSize
  advance(
    millis,
    view.originX / tile,
    view.originY / tile,
    (view.originX + view.width + tile - 1) / tile,
    (view.originY + view.height + tile - 1) / tile,
  )
}

private fun TrafficFlow.isRestingIn(view: MapView): Boolean {
  val tile = view.tileSize
  return isRestingIn(
    view.originX / tile,
    view.originY / tile,
    (view.originX + view.width + tile - 1) / tile,
    (view.originY + view.height + tile - 1) / tile,
  )
}
