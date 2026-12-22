package micropolisj.presentation.compose.map

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** When the large map draws flow lines along its busy roads. */
class FlowLinesStateTest {
  private val city = builtCity()
  private val state = CityMapState(city.mapSource, TILE, StoppedTimer)

  @Test
  fun showsNoFlowLinesWhileTheSwitchIsOff() {
    state.trafficMapShown = true

    assertThat(state.showsFlowLines(gpu = true)).isFalse()
  }

  @Test
  fun showsNoFlowLinesWithoutTheTrafficMap() {
    state.flowLines = true

    assertThat(state.showsFlowLines(gpu = true)).isFalse()
  }

  @Test
  fun showsNoFlowLinesWithoutAGpu() {
    state.flowLines = true
    state.trafficMapShown = true

    assertThat(state.showsFlowLines(gpu = false)).isFalse()
  }

  @Test
  fun showsFlowLinesOnTheTrafficMapWithAGpu() {
    state.flowLines = true
    state.trafficMapShown = true

    assertThat(state.showsFlowLines(gpu = true)).isTrue()
  }

  @Test
  fun showsFlowLinesWithReducedMotion() {
    state.flowLines = true
    state.trafficMapShown = true
    state.setReducedMotion(true)

    assertThat(state.showsFlowLines(gpu = true)).isTrue()
  }
}
