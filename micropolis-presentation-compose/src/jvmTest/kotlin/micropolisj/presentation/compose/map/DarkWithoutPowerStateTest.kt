package micropolisj.presentation.compose.map

import androidx.compose.ui.ImageComposeScene
import micropolisj.foundation.map.TileConstants.CZB
import micropolisj.presentation.client.setting.MapEffect
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val CENTER_X = 10
private const val CENTER_Y = 10
private const val ZONE_TILES = 3

/** A zone lights its windows once it has power, though power comes without a new tile of it. */
class DarkWithoutPowerStateTest {
  private val city = builtCity()

  /** The state with a layer that saw a zone without power. */
  private fun stateWithUnpoweredZone(): Pair<CityMapState, MapLayer> {
    for (row in 0 until ZONE_TILES) {
      for (column in 0 until ZONE_TILES) {
        city.cityMap.setTile(
          CENTER_X - 1 + column,
          CENTER_Y - 1 + row,
          CZB - ZONE_TILES - 1 + row * ZONE_TILES + column,
        )
      }
    }
    // Compose registers its graphics with the first scene; a picture made before fails
    ImageComposeScene(1, 1) {}.close()
    val state = CityMapState(city.mapSource, TILE, StoppedTimer)
    return state to state.layerOf(city.mapSource)
  }

  private fun cornerIsDark(layer: MapLayer): Boolean =
    checkNotNull(layer.windows.picture().peekPixels())
      .buffer
      .bytes[(CENTER_Y - 1) * layer.windows.width + CENTER_X - 1]
      .toInt() != 0

  @Test
  fun `a zone that gets power lights its windows with the next date`() {
    val (state, layer) = stateWithUnpoweredZone()
    state.show(MapEffect.DARK_WITHOUT_POWER, true)

    city.cityMap.setTilePower(CENTER_X, CENTER_Y, true)
    state.showDate()

    assertThat(cornerIsDark(layer)).isFalse()
  }

  @Test
  fun `the dates change nothing while the effect is off`() {
    val (state, layer) = stateWithUnpoweredZone()

    city.cityMap.setTilePower(CENTER_X, CENTER_Y, true)
    state.showDate()

    assertThat(cornerIsDark(layer)).isTrue()
  }

  @Test
  fun `switching the effect on reads the power of every zone anew`() {
    val (state, layer) = stateWithUnpoweredZone()

    city.cityMap.setTilePower(CENTER_X, CENTER_Y, true)
    state.show(MapEffect.DARK_WITHOUT_POWER, true)

    assertThat(cornerIsDark(layer)).isFalse()
  }
}
