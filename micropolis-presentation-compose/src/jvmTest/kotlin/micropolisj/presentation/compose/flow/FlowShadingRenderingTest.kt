package micropolisj.presentation.compose.flow

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import java.awt.image.BufferedImage
import java.io.ByteArrayInputStream
import javax.imageio.ImageIO
import org.assertj.core.api.Assertions.assertThat
import org.jetbrains.skia.EncodedImageFormat
import org.junit.jupiter.api.Test

private const val TILE_PIXELS = 6
private const val WIDTH = FLOW_COLUMNS * TILE_PIXELS
private const val HEIGHT = FLOW_ROWS * TILE_PIXELS
private const val BUSY = 130
private const val EARLY = 0f
private const val LATER = 0.01f
private const val PERIOD_END = 1f

/** The dashes of the flow lines run along a busy road and move with the time. */
class FlowShadingRenderingTest {
  private val roadY = ROAD_ROW * TILE_PIXELS + TILE_PIXELS / 2
  private val roadX = ROAD_COLUMN * TILE_PIXELS + TILE_PIXELS / 2

  @Test
  fun movesTheDashesAlongAHorizontalRoad() {
    assertThat(alongRoad(LATER)).isNotEqualTo(alongRoad(EARLY))
  }

  @Test
  fun movesTheDashesAlongAVerticalRoad() {
    assertThat(downRoad(LATER)).isNotEqualTo(downRoad(EARLY))
  }

  @Test
  fun startsAgainWithoutAJumpAtTheEndOfThePeriod() {
    assertThat(alongRoad(PERIOD_END)).isEqualTo(alongRoad(EARLY))
  }

  @Test
  fun drawsDashesOnTheRoad() {
    assertThat(alongRoad(EARLY).map { it ushr ALPHA_SHIFT }).anyMatch { it > 0 }
  }

  @Test
  fun leavesTheGroundBesideTheRoadAlone() {
    assertThat(image(LATER).getRGB(WIDTH / 4, TILE_PIXELS))
      .isEqualTo(image(EARLY).getRGB(WIDTH / 4, TILE_PIXELS))
  }

  @Test
  fun drawsNothingOffTheRoads() {
    assertThat(image(LATER).getRGB(WIDTH / 4, TILE_PIXELS) ushr ALPHA_SHIFT).isZero()
  }

  private fun alongRoad(phase: Float): List<Int> =
    image(phase).let { picture -> (0 until WIDTH).map { picture.getRGB(it, roadY) } }

  private fun downRoad(phase: Float): List<Int> =
    image(phase).let { picture -> (0 until HEIGHT).map { picture.getRGB(roadX, it) } }

  private fun image(phase: Float): BufferedImage {
    val picture = checkNotNull(flowPicture(Crossroads(), SameDensity(BUSY))) { "No dash to draw" }
    val shading = FlowShading()
    val scene =
      ImageComposeScene(width = WIDTH, height = HEIGHT) {
        Canvas(Modifier.fillMaxSize()) {
          shading.draw(this, picture, TILE_PIXELS.toFloat(), phase)
        }
      }
    val png =
      try {
        checkNotNull(scene.render().encodeToData(EncodedImageFormat.PNG)) { "Skia wrote no PNG" }
      } finally {
        scene.close()
      }
    return ImageIO.read(ByteArrayInputStream(png.bytes))
  }
}

private const val ALPHA_SHIFT = 24
