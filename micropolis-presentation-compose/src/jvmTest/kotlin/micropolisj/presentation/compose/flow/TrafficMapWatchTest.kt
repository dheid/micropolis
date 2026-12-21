package micropolisj.presentation.compose.flow

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import micropolisj.foundation.map.MapState
import micropolisj.presentation.client.minimap.MiniMapModel
import micropolisj.presentation.compose.map.CityMapState
import micropolisj.presentation.compose.map.StoppedTimer
import micropolisj.presentation.compose.map.TILE
import micropolisj.presentation.compose.map.builtCity
import micropolisj.presentation.compose.minimap.FakeViewport
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** The large map learns from the small map that it shows the traffic map. */
@OptIn(ExperimentalTestApi::class)
class TrafficMapWatchTest {
  private val city = builtCity()
  private val state = CityMapState(city.mapSource, TILE, StoppedTimer)
  private val model = MiniMapModel(city.mapSource, FakeViewport())

  @Test
  fun `knows the traffic map is not shown at first`() = runComposeUiTest {
    setContent { TrafficMapWatch(model, state) }
    waitForIdle()

    assertThat(state.trafficMapShown).isFalse()
  }

  @Test
  fun `learns that the small map shows the traffic map`() = runComposeUiTest {
    setContent { TrafficMapWatch(model, state) }
    model.select(MapState.TRAFFIC_OVERLAY)
    waitForIdle()

    assertThat(state.trafficMapShown).isTrue()
  }

  @Test
  fun `learns that the small map shows another map again`() = runComposeUiTest {
    setContent { TrafficMapWatch(model, state) }
    model.select(MapState.TRAFFIC_OVERLAY)
    waitForIdle()
    model.select(MapState.POWER_OVERLAY)
    waitForIdle()

    assertThat(state.trafficMapShown).isFalse()
  }
}
