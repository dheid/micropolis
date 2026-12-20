package micropolisj.presentation.compose.map

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import java.util.Random
import micropolisj.foundation.view.MapSource
import micropolisj.presentation.client.map.MapView
import micropolisj.presentation.client.maplook.TrafficFlow
import micropolisj.presentation.compose.effect.ParticleClock

private const val MILLIS_PER_SECOND = 1000

/** The cars on the map and the counter of their moves, which draws the map again. */
internal class Traffic(val flow: TrafficFlow, val moves: MutableIntState)

/**
 * The cars that drive on the roads of [city] in [view], or null unless [shown]. They move and ask
 * for frames only while they are shown, and the map is drawn again only while there is a car.
 */
@Composable
internal fun rememberTraffic(city: MapSource, view: MapView, shown: Boolean): Traffic? {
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
  LaunchedEffect(traffic) {
    if (traffic == null) return@LaunchedEffect
    val clock = ParticleClock(MILLIS_PER_SECOND / TrafficFlow.TRAFFIC_FRAMES_PER_SECOND)
    var had = 0
    while (true) {
      val millis = withFrameNanos(clock::millisDue)
      if (millis > 0) {
        traffic.flow.advanceIn(view, millis)
        if (had > 0 || traffic.flow.count > 0) traffic.moves.intValue++
        had = traffic.flow.count
      }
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
