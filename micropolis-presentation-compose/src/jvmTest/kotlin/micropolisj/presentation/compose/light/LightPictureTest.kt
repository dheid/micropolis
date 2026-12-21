package micropolisj.presentation.compose.light

import micropolisj.foundation.map.TileConstants.HOUSE
import micropolisj.foundation.map.TileConstants.ROADS
import micropolisj.foundation.map.TileConstants.STADIUM
import micropolisj.presentation.compose.map.builtCity
import micropolisj.presentation.compose.map.layerOf
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val SPOT = 5
private const val BYTES_PER_PIXEL = 4
private const val ALPHA = 3

/** The light shader reads from a picture of one pixel per tile, made from what the tiles give. */
class LightPictureTest {
  private val city = builtCity()
  private val layer = layerOf(city)

  /** The powered zones of the built city glow already, so tests count from there. */
  private val litInBuiltCity = layer.lights.lit

  private fun bytes(): ByteArray = checkNotNull(layer.lights.picture().peekPixels()).buffer.bytes

  private fun alphaAt(x: Int, y: Int): Int =
    bytes()[(y * layer.lights.width + x) * BYTES_PER_PIXEL + ALPHA].toInt() and 0xff

  private fun build(x: Int, y: Int, tile: Char) {
    city.cityMap.setTile(x, y, tile)
    layer.tileChanged(x, y)
  }

  /** The bytes of the picture with those of the pixel at [x] and [y] cleared. */
  private fun bytesWithout(x: Int, y: Int): List<Byte> {
    val from = (y * layer.lights.width + x) * BYTES_PER_PIXEL
    return bytes().also { it.fill(0, from, from + BYTES_PER_PIXEL) }.toList()
  }

  @Test
  fun `has a pixel for every tile`() {
    assertThat(layer.lights.picture().width).isEqualTo(city.cityMap.width)
  }

  @Test
  fun `gives no light at the spot of an empty city`() {
    assertThat(alphaAt(SPOT, SPOT)).isZero()
  }

  @Test
  fun `lights the pixel of a new road`() {
    build(SPOT, SPOT, ROADS)

    assertThat(alphaAt(SPOT, SPOT)).isPositive()
  }

  @Test
  fun `lights a stadium more than a road`() {
    build(SPOT, SPOT, ROADS)
    build(SPOT + 1, SPOT, STADIUM)

    assertThat(alphaAt(SPOT + 1, SPOT)).isGreaterThan(alphaAt(SPOT, SPOT))
  }

  @Test
  fun `gives no light for a house`() {
    build(SPOT, SPOT, HOUSE)

    assertThat(alphaAt(SPOT, SPOT)).isZero()
  }

  @Test
  fun `puts out the light of a road that is bulldozed`() {
    build(SPOT, SPOT, ROADS)
    build(SPOT, SPOT, 0.toChar())

    assertThat(alphaAt(SPOT, SPOT)).isZero()
  }

  @Test
  fun `changes only the pixel of the tile that changed`() {
    val before = bytesWithout(SPOT, SPOT)

    build(SPOT, SPOT, ROADS)

    assertThat(bytesWithout(SPOT, SPOT)).isEqualTo(before)
  }

  @Test
  fun `stores the color premultiplied, so that it grows with the strength`() {
    build(SPOT, SPOT, ROADS)
    build(SPOT + 1, SPOT, STADIUM)

    assertThat(bytes()[(SPOT * layer.lights.width + SPOT + 1) * BYTES_PER_PIXEL].toInt() and 0xff)
      .isGreaterThan(bytes()[(SPOT * layer.lights.width + SPOT) * BYTES_PER_PIXEL].toInt() and 0xff)
  }

  @Test
  fun `counts the tiles that give light`() {
    build(SPOT, SPOT, ROADS)
    build(SPOT + 1, SPOT, ROADS)

    assertThat(layer.lights.lit).isEqualTo(2 + litInBuiltCity)
  }

  @Test
  fun `counts a tile once however often it changes`() {
    build(SPOT, SPOT, ROADS)
    build(SPOT, SPOT, ROADS)

    assertThat(layer.lights.lit).isEqualTo(1 + litInBuiltCity)
  }

  @Test
  fun `stays the same picture while no light changes`() {
    val first = layer.lights.picture()

    build(SPOT, SPOT, HOUSE)

    assertThat(layer.lights.picture()).isSameAs(first)
  }

  @Test
  fun `makes another picture when a light changes`() {
    val first = layer.lights.picture()

    build(SPOT, SPOT, ROADS)

    assertThat(layer.lights.picture()).isNotSameAs(first)
  }

  @Test
  fun `reads every tile anew when the whole map changes`() {
    city.cityMap.setTile(SPOT, SPOT, ROADS)
    layer.wholeMapChanged()

    assertThat(alphaAt(SPOT, SPOT)).isPositive()
  }
}
