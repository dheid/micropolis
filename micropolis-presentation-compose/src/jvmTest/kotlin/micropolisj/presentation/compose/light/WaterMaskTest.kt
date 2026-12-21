package micropolisj.presentation.compose.light

import micropolisj.foundation.map.TileConstants.DIRT
import micropolisj.foundation.map.TileConstants.RIVER
import micropolisj.presentation.compose.map.builtCity
import micropolisj.presentation.compose.map.layerOf
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val SPOT = 5

/** The mirror shader reads from a picture of one pixel per tile where the map holds water. */
class WaterMaskTest {
  private val city = builtCity()
  private val layer = layerOf(city)

  private fun pixelAlpha(x: Int, y: Int): Int {
    val pixels = layer.waterMask().peekPixels() ?: error("no pixels")
    return pixels.buffer.bytes[(y * layer.waterMask().width + x) * 4 + 3].toInt() and 0xff
  }

  @Test
  fun `water is marked`() {
    city.cityMap.setTile(SPOT, SPOT, RIVER)
    layer.tileChanged(SPOT, SPOT)

    assertThat(pixelAlpha(SPOT, SPOT)).isEqualTo(255)
  }

  @Test
  fun `land is not`() {
    city.cityMap.setTile(SPOT, SPOT, DIRT)
    layer.tileChanged(SPOT, SPOT)

    assertThat(pixelAlpha(SPOT, SPOT)).isZero()
  }

  @Test
  fun `a tile that turns to water makes another picture`() {
    val before = layer.waterMask()

    city.cityMap.setTile(SPOT, SPOT, RIVER)
    layer.tileChanged(SPOT, SPOT)

    assertThat(layer.waterMask()).isNotSameAs(before)
  }
}
