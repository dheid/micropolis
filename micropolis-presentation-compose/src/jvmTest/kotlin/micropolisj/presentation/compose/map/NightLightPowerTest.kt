package micropolisj.presentation.compose.map

import micropolisj.presentation.compose.registerGraphics
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val ZONE_X = 30
private const val ZONE_Y = 24

/** A zone glows once it has power, though power comes without a new tile of the zone. */
class NightLightPowerTest {
  private val city = builtCity()

  /** The state with a layer that saw the zone without power. */
  private fun stateWithUnpoweredZone(): Pair<CityMapState, MapLayer> {
    city.cityMap.setTilePower(ZONE_X, ZONE_Y, false)
    registerGraphics()
    val state = CityMapState(city.mapSource, TILE, StoppedTimer)
    return state to state.layerOf(city.mapSource)
  }

  @Test
  fun `a zone that gets power glows with the next date`() {
    val (state, layer) = stateWithUnpoweredZone()
    val before = layer.lights.lit
    state.nightLights = true

    city.cityMap.setTilePower(ZONE_X, ZONE_Y, true)
    state.showDate()

    assertThat(layer.lights.lit).isEqualTo(before + 1)
  }

  @Test
  fun `the dates change nothing while the lights are off`() {
    val (state, layer) = stateWithUnpoweredZone()
    val before = layer.lights.lit

    city.cityMap.setTilePower(ZONE_X, ZONE_Y, true)
    state.showDate()

    assertThat(layer.lights.lit).isEqualTo(before)
  }
}
