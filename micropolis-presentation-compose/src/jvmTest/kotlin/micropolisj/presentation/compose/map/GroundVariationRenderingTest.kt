package micropolisj.presentation.compose.map

import androidx.compose.ui.ImageComposeScene
import java.awt.image.BufferedImage
import micropolisj.foundation.map.TileConstants.DIRT
import micropolisj.foundation.map.TileFrames
import micropolisj.presentation.client.map.MapMotion
import micropolisj.presentation.client.maplook.TileTints
import micropolisj.presentation.client.maplook.terrain.GroundVariation
import micropolisj.presentation.compose.TileSheets
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val VIEW_WIDTH = 400
private const val LAND_ROWS = 4
private const val LAND_COLUMNS = 25
private const val FAR = 20 * TILE
private const val BUILDING_X = 20 * TILE + TILE / 2
private const val BUILDING_Y = 24 * TILE + TILE / 2
private const val CHANNEL_MAX = 255

/** The ground of the modern mode drifts in brightness and hue; the shader runs in Skia too. */
class GroundVariationRenderingTest {
  private val city = builtCity()

  private fun landLayer(): MapLayer {
    ImageComposeScene(1, 1) {}.close()
    for (y in 0 until LAND_ROWS) {
      for (x in 0 until LAND_COLUMNS) {
        city.cityMap.setTile(x, y, DIRT)
      }
    }
    val motion = MapMotion(StoppedTimer) {}
    motion.setReducedMotion(true)
    return MapLayer(city.mapSource, motion, TileFrames.load(), TileSheets(), TileTints.none())
  }

  private fun view(layer: MapLayer, varied: Boolean): BufferedImage =
    rendered(
      sceneOf(layer, tilesByShader = true, groundVariation = varied),
      VIEW_WIDTH,
      VIEW_WIDTH,
    )

  private fun channels(color: Int): List<Int> =
    listOf(color shr 16 and 0xff, color shr 8 and 0xff, color and 0xff)

  private fun change(plain: BufferedImage, varied: BufferedImage, x: Int, y: Int): List<Int> =
    channels(varied.getRGB(x, y)).zip(channels(plain.getRGB(x, y))) { on, off -> on - off }

  @Test
  fun `changes a channel of land by at most the largest light`() {
    val layer = landLayer()
    val plain = view(layer, false)
    val varied = view(layer, true)

    val largest =
      (0 until LAND_ROWS * TILE).maxOf { y ->
        (0 until LAND_COLUMNS * TILE).maxOf { x ->
          change(plain, varied, x, y).maxOf { kotlin.math.abs(it) }
        }
      }

    assertThat(largest).isLessThanOrEqualTo((GroundVariation.MAX_LIGHT * CHANNEL_MAX).toInt())
  }

  @Test
  fun `changes equal land pixels 20 tiles apart differently`() {
    val layer = landLayer()
    val plain = view(layer, false)
    val varied = view(layer, true)

    assertThat(change(plain, varied, TILE / 2, TILE / 2))
      .isNotEqualTo(change(plain, varied, TILE / 2 + FAR, TILE / 2))
  }

  @Test
  fun `changes the land at all`() {
    val layer = landLayer()
    val plain = view(layer, false)
    val varied = view(layer, true)

    val changed =
      (0 until LAND_ROWS * TILE).sumOf { y ->
        (0 until LAND_COLUMNS * TILE).count { x -> change(plain, varied, x, y).any { it != 0 } }
      }

    assertThat(changed).isPositive()
  }

  @Test
  fun `leaves the middle of a block of buildings as it is`() {
    val layer = layerOf(city)

    assertThat(change(view(layer, false), view(layer, true), BUILDING_X, BUILDING_Y))
      .containsOnly(0)
  }

  @Test
  fun `draws the same picture twice`() {
    val layer = landLayer()

    assertThat(view(layer, true).getRGB(0, 0, VIEW_WIDTH, VIEW_WIDTH, null, 0, VIEW_WIDTH))
      .isEqualTo(view(layer, true).getRGB(0, 0, VIEW_WIDTH, VIEW_WIDTH, null, 0, VIEW_WIDTH))
  }
}
