package micropolisj.presentation.compose.motion

import micropolisj.foundation.map.TileConstants.DIRT
import micropolisj.foundation.map.TileConstants.RADTILE
import micropolisj.presentation.compose.map.builtCity
import micropolisj.presentation.compose.map.layerOf
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val SPOT = 5

/** The radiation shader reads from a picture of one pixel per tile where waste lies. */
class RadiationPictureTest {
  private val city = builtCity()
  private val layer = layerOf(city)

  private fun alphaAt(x: Int, y: Int): Int {
    val image = layer.radiation.picture()
    val bytes = checkNotNull(image.peekPixels()).buffer.bytes
    return bytes[y * image.width + x].toInt() and 0xff
  }

  private fun contaminate(x: Int, y: Int) {
    city.cityMap.setTile(x, y, RADTILE)
    layer.tileChanged(x, y)
  }

  @Test
  fun `has a pixel for every tile`() {
    assertThat(layer.radiation.picture().width).isEqualTo(city.cityMap.width)
  }

  @Test
  fun `leaves every pixel clear in a city without radiation`() {
    assertThat(layer.radiation.glowing).isZero()
  }

  @Test
  fun `sets the pixel of a tile that turns radioactive`() {
    contaminate(SPOT, SPOT)

    assertThat(alphaAt(SPOT, SPOT)).isEqualTo(255)
  }

  @Test
  fun `leaves the pixel beside a radioactive tile clear`() {
    contaminate(SPOT, SPOT)

    assertThat(alphaAt(SPOT + 1, SPOT)).isZero()
  }

  @Test
  fun `clears the pixel of a tile that is cleaned`() {
    contaminate(SPOT, SPOT)
    city.cityMap.setTile(SPOT, SPOT, DIRT)
    layer.tileChanged(SPOT, SPOT)

    assertThat(alphaAt(SPOT, SPOT)).isZero()
  }

  @Test
  fun `counts the radioactive tiles`() {
    contaminate(SPOT, SPOT)
    contaminate(SPOT + 1, SPOT)

    assertThat(layer.radiation.glowing).isEqualTo(2)
  }

  @Test
  fun `counts a tile once however often it changes`() {
    contaminate(SPOT, SPOT)
    contaminate(SPOT, SPOT)

    assertThat(layer.radiation.glowing).isEqualTo(1)
  }

  @Test
  fun `stays the same picture while no tile turns radioactive or clean`() {
    val first = layer.radiation.picture()

    city.cityMap.setTile(SPOT, SPOT, DIRT)
    layer.tileChanged(SPOT, SPOT)

    assertThat(layer.radiation.picture()).isSameAs(first)
  }

  @Test
  fun `makes another picture when a tile turns radioactive`() {
    val first = layer.radiation.picture()

    contaminate(SPOT, SPOT)

    assertThat(layer.radiation.picture()).isNotSameAs(first)
  }

  @Test
  fun `counts the changes, so that a loop can follow them`() {
    val before = layer.radiation.version

    contaminate(SPOT, SPOT)

    assertThat(layer.radiation.version).isGreaterThan(before)
  }

  @Test
  fun `reads every tile anew when the whole map changes`() {
    city.cityMap.setTile(SPOT, SPOT, RADTILE)
    layer.wholeMapChanged()

    assertThat(layer.radiation.glowing).isEqualTo(1)
  }
}
