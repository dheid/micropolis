package micropolisj.presentation.compose.effect

import micropolisj.foundation.map.TileConstants.DIRT
import micropolisj.foundation.map.TileConstants.ROADS
import micropolisj.presentation.compose.map.builtCity
import micropolisj.presentation.compose.map.layerOf
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val SPOT = 5

/** The ground shader reads from a picture of one pixel per tile where the ground is natural. */
class GroundMaskTest {
  private val city = builtCity()
  private val layer = layerOf(city)

  private fun pixelAlpha(x: Int, y: Int): Float {
    val pixels = layer.groundMask().peekPixels() ?: error("no pixels")
    val bytes = pixels.buffer.bytes
    return (bytes[(y * layer.groundMask().width + x) * 4 + 3].toInt() and 0xff) / 255f
  }

  @Test
  fun `the picture stays the same object while no tile changed`() {
    val first = layer.groundMask()

    assertThat(layer.groundMask()).isSameAs(first)
  }

  @Test
  fun `a changed tile makes another picture`() {
    val before = layer.groundMask()

    city.cityMap.setTile(SPOT, SPOT, ROADS)
    layer.tileChanged(SPOT, SPOT)

    assertThat(layer.groundMask()).isNotSameAs(before)
  }

  @Test
  fun `bare land is natural ground`() {
    city.cityMap.setTile(SPOT, SPOT, DIRT)
    layer.tileChanged(SPOT, SPOT)

    assertThat(pixelAlpha(SPOT, SPOT)).isEqualTo(1f)
  }

  @Test
  fun `a road is not`() {
    city.cityMap.setTile(SPOT, SPOT, ROADS)
    layer.tileChanged(SPOT, SPOT)

    assertThat(pixelAlpha(SPOT, SPOT)).isZero()
  }
}
