package micropolisj.presentation.compose.flow

import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import micropolisj.foundation.map.MapState
import micropolisj.presentation.client.minimap.MiniMapModel
import micropolisj.presentation.compose.map.CityMapState
import micropolisj.presentation.compose.rememberModelState

/**
 * Tells the large map of [state] whether the small map of [miniMap] shows the traffic map, so that
 * the flow lines along the busy roads run only then.
 */
@Composable
internal fun TrafficMapWatch(miniMap: MiniMapModel, state: CityMapState) {
  val shown by
    rememberModelState(
      miniMap,
      read = { it.state == MapState.TRAFFIC_OVERLAY },
      attach = { model, changed ->
        val stop = model.subscribe(changed)
        val detach: () -> Unit = { stop.run() }
        detach
      },
    )
  // read here, not in the lambda, so that a change composes this again
  val isTraffic = shown
  SideEffect { state.trafficMapShown = isTraffic }
}
