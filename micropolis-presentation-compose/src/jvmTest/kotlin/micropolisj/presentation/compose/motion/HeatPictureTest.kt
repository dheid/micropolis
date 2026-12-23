package micropolisj.presentation.compose.motion

import micropolisj.foundation.map.TileConstants.FIRE
import micropolisj.foundation.map.TileConstants.ROADS
import micropolisj.foundation.map.TileConstants.RUBBLE
import micropolisj.presentation.client.maplook.effect.HeatHaze
import micropolisj.presentation.compose.map.builtCity
import micropolisj.presentation.compose.map.layerOf
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val SPOT = 5

/** The haze shader reads from a picture of one pixel per tile that holds the heat of the tile. */
class HeatPictureTest {
  private val city = builtCity()
  private val layer = layerOf(city)

  private fun heatAt(x: Int, y: Int): Int {
    val image = layer.heat.picture()
    val bytes = checkNotNull(image.peekPixels()).buffer.bytes
    return bytes[y * image.width + x].toInt() and 0xff
  }

  private fun put(x: Int, y: Int, tile: Char) {
    city.cityMap.setTile(x, y, tile)
    layer.tileChanged(x, y)
  }

  @Test
  fun `has a pixel for every tile`() {
    assertThat(layer.heat.picture().width).isEqualTo(city.cityMap.width)
  }

  @Test
  fun `counts the hot tiles of the city at the start`() {
    // the top row of the coal power plant of the city
    assertThat(layer.heat.hot).isEqualTo(PLANT_TILES)
  }

  @Test
  fun `sets the pixel of a tile that catches fire to the heat of a fire`() {
    put(SPOT, SPOT, FIRE)

    assertThat(heatAt(SPOT, SPOT)).isEqualTo(HeatHaze.MAX_HEAT)
  }

  @Test
  fun `sets the pixel of the top row of a power plant to its heat`() {
    assertThat(heatAt(PLANT_X, PLANT_Y)).isEqualTo(HeatHaze.PLANT_HEAT)
  }

  @Test
  fun `leaves the pixel beside a fire clear`() {
    put(SPOT, SPOT, FIRE)

    assertThat(heatAt(SPOT + 1, SPOT)).isZero()
  }

  @Test
  fun `clears the pixel of a fire that is put out`() {
    put(SPOT, SPOT, FIRE)
    put(SPOT, SPOT, RUBBLE)

    assertThat(heatAt(SPOT, SPOT)).isZero()
  }

  @Test
  fun `counts a fire once however often its tile changes`() {
    put(SPOT, SPOT, FIRE)
    put(SPOT, SPOT, FIRE)

    assertThat(layer.heat.hot).isEqualTo(PLANT_TILES + 1)
  }

  @Test
  fun `stays the same picture while no tile turns hot or cold`() {
    val first = layer.heat.picture()

    put(SPOT, SPOT, ROADS)

    assertThat(layer.heat.picture()).isSameAs(first)
  }

  @Test
  fun `makes another picture when a fire starts`() {
    val first = layer.heat.picture()

    put(SPOT, SPOT, FIRE)

    assertThat(layer.heat.picture()).isNotSameAs(first)
  }

  @Test
  fun `counts the changes of the heat, so that a loop can follow them`() {
    val before = layer.heat.version

    put(SPOT, SPOT, FIRE)

    assertThat(layer.heat.version).isGreaterThan(before)
  }

  @Test
  fun `reads every tile anew when the whole map changes`() {
    city.cityMap.setTile(SPOT, SPOT, FIRE)
    layer.wholeMapChanged()

    assertThat(layer.heat.hot).isEqualTo(PLANT_TILES + 1)
  }

  private companion object {
    const val PLANT_TILES = 4

    // the plant was built with its center at 20, 24, a row below its top row
    const val PLANT_X = 20
    const val PLANT_Y = 23
  }
}
