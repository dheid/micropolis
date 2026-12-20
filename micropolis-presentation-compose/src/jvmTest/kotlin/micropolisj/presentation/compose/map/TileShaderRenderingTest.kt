package micropolisj.presentation.compose.map

import androidx.compose.ui.unit.IntOffset
import java.awt.image.BufferedImage
import kotlin.math.abs
import micropolisj.foundation.map.TileConstants.FOUNTAIN
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val VIEW = 400
private const val CHANNEL_MASK = 0xff
private const val CHANNEL_BITS = 8
private const val CHANNELS = 4

/**
 * The tile shader must draw what the chunks draw. Scaled pictures differ in their last bit between
 * processors, so both are drawn on the same machine and compared with each other.
 */
class TileShaderRenderingTest {
  private val city = builtCity()
  private val layer = layerOf(city)

  private fun pixels(
    byShader: Boolean,
    origin: IntOffset,
    tile: Int,
    scale: Float,
    scaling: MapScaling = MapScaling.PIXELATED,
    rowOffset: (Int) -> Int = { 0 },
  ): IntArray {
    val scene =
      sceneOf(
        layer,
        origin,
        tile,
        scaling,
        rowOffset,
        sprites = emptyArray(),
        tilesByShader = byShader,
      )
    val image: BufferedImage = rendered(scene, VIEW, VIEW, scale)
    return image.getRGB(0, 0, VIEW, VIEW, null, 0, VIEW)
  }

  private fun largestDifference(a: IntArray, b: IntArray): Int =
    a.indices.maxOf { place ->
      (0 until CHANNELS).maxOf { channel ->
        val shift = channel * CHANNEL_BITS
        abs((a[place] shr shift and CHANNEL_MASK) - (b[place] shr shift and CHANNEL_MASK))
      }
    }

  private fun samePixelated(origin: IntOffset, tile: Int, scale: Float) {
    assertThat(pixels(true, origin, tile, scale)).isEqualTo(pixels(false, origin, tile, scale))
  }

  private fun smoothDifference(origin: IntOffset, tile: Int, scale: Float): Int =
    largestDifference(
      pixels(true, origin, tile, scale, MapScaling.SMOOTH),
      pixels(false, origin, tile, scale, MapScaling.SMOOTH),
    )

  @Test fun `pixelated at the origin`() = samePixelated(IntOffset(0, 0), 16, 1f)

  @Test
  fun `pixelated at a doubled scale off the tile borders`() =
    samePixelated(IntOffset(37, 53), 16, 2f)

  @Test
  fun `pixelated at a large tile and a fractional display scale`() =
    samePixelated(IntOffset(289, 289), 24, 1.25f)

  @Test fun `pixelated at a small tile`() = samePixelated(IntOffset(5, 9), 8, 1.5f)

  @Test
  fun `pixelated in the lower right corner of the map`() =
    samePixelated(IntOffset(120 * 16 - 300, 100 * 16 - 300), 16, 1f)

  @Test
  fun `smooth across the borders of the chunks differs by one at most`() {
    assertThat(smoothDifference(IntOffset(289, 289), 24, 1.25f)).isLessThanOrEqualTo(1)
  }

  @Test
  fun `smooth at a small tile differs by one at most`() {
    assertThat(smoothDifference(IntOffset(5, 9), 8, 1f)).isLessThanOrEqualTo(1)
  }

  @Test
  fun `an earthquake draws the chunks and so the same picture`() {
    val shake = { row: Int -> row % 3 * 2 - 2 }

    assertThat(pixels(true, IntOffset.Zero, 16, 1f, rowOffset = shake))
      .isEqualTo(pixels(false, IntOffset.Zero, 16, 1f, rowOffset = shake))
  }

  @Test
  fun `a changed tile looks the same`() {
    city.cityMap.setTile(5, 5, FOUNTAIN)
    layer.tileChanged(5, 5)

    samePixelated(IntOffset.Zero, 16, 1f)
  }

  @Test
  fun `an animation step looks the same`() {
    layer.tilesAnimated()

    samePixelated(IntOffset.Zero, 16, 1f)
  }

  @Test
  fun `the shader makes no chunk pictures`() {
    pixels(true, IntOffset.Zero, 16, 1f)

    assertThat(layer.chunks).noneMatch { it.hasPicture }
  }
}
