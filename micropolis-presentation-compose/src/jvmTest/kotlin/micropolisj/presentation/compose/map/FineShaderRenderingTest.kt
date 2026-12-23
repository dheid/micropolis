package micropolisj.presentation.compose.map

import androidx.compose.ui.unit.IntOffset
import java.util.Random
import micropolisj.foundation.map.TileConstants.ROADS
import micropolisj.gameplay.City
import micropolisj.presentation.compose.TileSheets
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val VIEW = 400

/** The tile shader draws fine tiles as the chunks do, and makes no picture of the map for it. */
class FineShaderRenderingTest {
  private val city = City(Random(7)).also { it.cityMap.setTile(1, 0, ROADS) }
  private val layer = layerOf(city, sheets = TileSheets(fineSet))

  private fun pixels(
    byShader: Boolean,
    tile: Int,
    scale: Float = 1f,
    scaling: MapScaling = MapScaling.PIXELATED,
    smoothPixelArt: Boolean = false,
  ): IntArray {
    val scene =
      sceneOf(
        layer,
        IntOffset(3, 5),
        tile,
        scaling,
        sprites = emptyArray(),
        tilesByShader = byShader,
        smoothPixelArt = smoothPixelArt,
      )
    return rendered(scene, VIEW, VIEW, scale).square(0, 0, VIEW)
  }

  @Test
  fun `the shader draws what the chunks draw at the size of the picture`() {
    assertThat(pixels(true, FINE_TILE)).isEqualTo(pixels(false, FINE_TILE))
  }

  @Test
  fun `the shader draws what the chunks draw on a display with a fractional scale`() {
    assertThat(pixels(true, FINE_TILE, 1.25f)).isEqualTo(pixels(false, FINE_TILE, 1.25f))
  }

  // both average the light, one in the shader and one ahead of time
  @Test
  fun `the shader averages at half the size as the chunks do`() {
    assertThat(largestDifference(pixels(true, 16), pixels(false, 16))).isLessThanOrEqualTo(1)
  }

  @Test
  fun `smooth scaling differs from the chunks by one at most`() {
    assertThat(
        largestDifference(
          pixels(true, FINE_TILE, 1.25f, MapScaling.SMOOTH),
          pixels(false, FINE_TILE, 1.25f, MapScaling.SMOOTH),
        )
      )
      .isLessThanOrEqualTo(1)
  }

  @Test
  fun `the smooth pixel art waits until a tile is larger than its picture`() {
    assertThat(pixels(true, FINE_TILE, scaling = MapScaling.SMOOTH, smoothPixelArt = true))
      .isEqualTo(pixels(true, FINE_TILE, scaling = MapScaling.SMOOTH))
  }

  @Test
  fun `the shader needs no picture of a chunk`() {
    pixels(true, FINE_TILE)

    assertThat(layer.chunks).noneMatch { it.hasPicture }
  }

  // so that a zoom that glides averages no atlas for every size it passes
  @Test
  fun `the shader averages no atlas ahead of time`() {
    pixels(true, 8)

    assertThat(layer.pictureTile).isEqualTo(FINE_TILE)
  }
}
