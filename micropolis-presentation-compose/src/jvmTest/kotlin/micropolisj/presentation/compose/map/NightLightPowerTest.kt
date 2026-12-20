package micropolisj.presentation.compose.map

import androidx.compose.ui.ImageComposeScene
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val ZONE_X = 30
private const val ZONE_Y = 24
private const val ANY_WEEK = 1

/** A zone glows once it has power, though power comes without a new tile of the zone. */
class NightLightPowerTest {
  private val city = builtCity()

  /** The state with a layer that saw the zone without power. */
  private fun stateWithUnpoweredZone(): Pair<CityMapState, MapLayer> {
    city.cityMap.setTilePower(ZONE_X, ZONE_Y, false)
    // Compose registers its graphics with the first scene; a picture made before fails
    ImageComposeScene(1, 1) {}.close()
    val state = CityMapState(city.mapSource, TILE, StoppedTimer)
    return state to state.layerOf(city.mapSource)
  }

  @Test
  fun `a zone that gets power glows with the next date`() {
    val (state, layer) = stateWithUnpoweredZone()
    val before = layer.lights.lit
    state.nightLights = true

    city.cityMap.setTilePower(ZONE_X, ZONE_Y, true)
    state.showCityTime(ANY_WEEK)

    assertThat(layer.lights.lit).isEqualTo(before + 1)
  }

  @Test
  fun `the dates change nothing while the lights are off`() {
    val (state, layer) = stateWithUnpoweredZone()
    val before = layer.lights.lit

    city.cityMap.setTilePower(ZONE_X, ZONE_Y, true)
    state.showCityTime(ANY_WEEK)

    assertThat(layer.lights.lit).isEqualTo(before)
  }
}
