package micropolisj.presentation.compose.roadsign

import micropolisj.foundation.map.CityLocation
import micropolisj.presentation.compose.map.builtCity
import micropolisj.presentation.compose.map.layerOf
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** The map asks for the zones without a road only when the city may have changed them. */
class RoadlessZonesTest {
  private val layer = layerOf(builtCity())
  private val zones = RoadlessZones(layer::zonesVersion)
  private var calls = 0
  private val source: () -> List<CityLocation> = {
    calls++
    listOf(CityLocation(calls, 0))
  }

  private fun callsAfter(change: () -> Unit): Int {
    zones.of(source)
    change()
    zones.of(source)
    return calls
  }

  @Test
  fun `answers what the source says`() {
    assertThat(zones.of(source)).containsExactly(CityLocation(1, 0))
  }

  @Test
  fun `answers nothing without a source`() {
    assertThat(zones.of(null)).isEmpty()
  }

  @Test
  fun `does not ask again for a picture of the same city`() {
    assertThat(callsAfter {}).isEqualTo(1)
  }

  @Test
  fun `does not ask again for the next frame of the looping tiles`() {
    assertThat(callsAfter { layer.tilesAnimated() }).isEqualTo(1)
  }

  @Test
  fun `asks again after a tile changed`() {
    assertThat(callsAfter { layer.tileChanged(1, 1) }).isEqualTo(2)
  }

  @Test
  fun `asks again after the power was distributed`() {
    assertThat(callsAfter { layer.mapOverlayDataChanged() }).isEqualTo(2)
  }

  @Test
  fun `asks again after the whole map changed`() {
    assertThat(callsAfter { layer.wholeMapChanged() }).isEqualTo(2)
  }
}
