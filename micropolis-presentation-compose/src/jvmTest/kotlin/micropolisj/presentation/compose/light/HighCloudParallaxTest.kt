package micropolisj.presentation.compose.light

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import java.awt.image.BufferedImage
import micropolisj.presentation.client.maplook.light.Altitude
import micropolisj.presentation.compose.map.picture
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val COLUMNS = 120
private const val ROWS = 100
private const val TILE = 16
private const val ZOOM = 0.25f
private const val WIDTH = 480
private const val HEIGHT = 400
private const val SCROLLED_TILES = 10
private const val MAP_PIXELS_PER_SCREEN_PIXEL = 4
private const val ALPHA_SHIFT = 24
private const val ALL_BITS = 0xff
private const val COMPARED_WIDTH = 360
private const val HAZE_ALPHA = (ALL_BITS * Altitude.MAX_HAZE).toInt() + 2

/** The layer over an empty picture, so that only its own alpha is seen. */
class HighCloudParallaxTest {
  private fun alphas(originTiles: Int, pointer: Offset? = null): IntArray {
    val sky = CloudSky(COLUMNS, ROWS, TILE, Offset.Zero, 1f, 1f, originTiles.toFloat(), 0f, pointer)
    val image: BufferedImage =
      picture(WIDTH, HEIGHT) {
        scale(ZOOM, pivot = Offset.Zero) {
          translate(-originTiles.toFloat() * TILE, 0f) { drawHighClouds(sky) }
        }
      }
    return image
      .getRGB(0, 0, WIDTH, HEIGHT, null, 0, WIDTH)
      .map { it ushr ALPHA_SHIFT and ALL_BITS }
      .toIntArray()
  }

  private fun columnsOf(alphas: IntArray, first: Int, count: Int): IntArray =
    alphas.filterIndexed { index, _ -> index % WIDTH in first until first + count }.toIntArray()

  @Test
  fun `moves a cloud by thirteen tiles when the map moves by ten`() {
    val tilePixels = (TILE * ZOOM).toInt()
    val cloudMoves =
      ((SCROLLED_TILES + Altitude.parallaxShiftTiles(SCROLLED_TILES.toFloat())) * tilePixels)
        .toInt()
    val still = alphas(0)
    val scrolled = alphas(SCROLLED_TILES)

    assertThat(columnsOf(scrolled, 0, COMPARED_WIDTH))
      .isEqualTo(columnsOf(shifted(still, cloudMoves), 0, COMPARED_WIDTH))
  }

  @Test
  fun `draws some clouds above the haze`() {
    assertThat(alphas(0).count { it > HAZE_ALPHA }).isPositive()
  }

  @Test
  fun `covers at most a fifth of the view with clouds`() {
    val covered = alphas(0).count { it > HAZE_ALPHA }

    assertThat(covered).isLessThanOrEqualTo(WIDTH * HEIGHT / 5)
  }

  @Test
  fun `draws some haze`() {
    assertThat(alphas(0).count { it > 0 }).isPositive()
  }

  @Test
  fun `leaves the pointer clear of haze and clouds`() {
    val pointer = Offset(60f, 50f)
    val near = alphas(0, pointer)
    val x = (pointer.x * TILE * ZOOM).toInt()
    val y = (pointer.y * TILE * ZOOM).toInt()

    assertThat(near[y * WIDTH + x]).isZero()
  }

  // the picture as if it lay [by] pixels further to the left, the rest filled with zeros
  private fun shifted(alphas: IntArray, by: Int): IntArray =
    IntArray(alphas.size) { index ->
      if (index % WIDTH + by < WIDTH) alphas[index + by] else 0
    }
}
