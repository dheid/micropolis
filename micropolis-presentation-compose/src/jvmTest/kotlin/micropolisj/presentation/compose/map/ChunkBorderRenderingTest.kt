package micropolisj.presentation.compose.map

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import java.awt.image.BufferedImage
import micropolisj.testing.GoldenImage
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val VIEW = 400
private const val ZOOMED_TILE = 24
private const val DISPLAY_SCALE = 1.25f

// the borders of the chunks at tile 16 fall inside pixels of the screen at this scale
private val ACROSS_A_BORDER = IntOffset(12 * ZOOMED_TILE + 1, 12 * ZOOMED_TILE + 1)

/**
 * The map draws its picture in chunks, but must look as it did when it drew one picture. Scaled
 * pictures differ in their last bit between processors, so the chunks are compared with the whole
 * picture drawn on the same machine, and only the shake with a stored image.
 */
class ChunkBorderRenderingTest {
  private val city = builtCity()
  private val layer = layerOf(city)

  private fun inChunks(scaling: MapScaling): BufferedImage =
    rendered(
      sceneOf(layer, ACROSS_A_BORDER, ZOOMED_TILE, scaling, sprites = emptyArray()),
      VIEW,
      VIEW,
      DISPLAY_SCALE,
    )

  // the whole picture of the map, drawn as the map drew it before it was split into chunks
  private fun asOnePicture(scaling: MapScaling): BufferedImage =
    picture(VIEW, VIEW) {
      layer.drawEveryChunk()
      val image = layer.image
      scale(DISPLAY_SCALE, pivot = Offset.Zero) {
        translate(-ACROSS_A_BORDER.x.toFloat(), -ACROSS_A_BORDER.y.toFloat()) {
          drawPixels(
            image,
            scaling,
            dstSize =
              IntSize(
                image.width / SHEET_TILE * ZOOMED_TILE,
                image.height / SHEET_TILE * ZOOMED_TILE,
              ),
          )
        }
      }
    }

  private fun pixels(image: BufferedImage): IntArray =
    image.getRGB(0, 0, image.width, image.height, null, 0, image.width)

  @Test
  fun smoothScalingMixesThePixelsAcrossTheBorderOfTwoChunks() {
    val drawn = inChunks(MapScaling.SMOOTH)

    assertThat(pixels(drawn)).isEqualTo(pixels(asOnePicture(MapScaling.SMOOTH)))
  }

  @Test
  fun pixelatedScalingKeepsThePixelsAcrossTheBorderOfTwoChunks() {
    val drawn = inChunks(MapScaling.PIXELATED)

    assertThat(pixels(drawn)).isEqualTo(pixels(asOnePicture(MapScaling.PIXELATED)))
  }

  @Test
  fun anEarthquakeMovesTheRowsOfEveryChunkSideways() {
    val scene =
      sceneOf(layer, origin = IntOffset(10 * TILE, 10 * TILE), rowOffset = { it % 3 * 2 - 2 })

    val drawn = rendered(scene, VIEW, VIEW)

    assertThat(GoldenImage("city-map-shaken").mismatch(drawn)).isEmpty()
  }
}
