package micropolisj.presentation.compose.minimap

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import java.awt.image.BufferedImage
import java.io.ByteArrayInputStream
import javax.imageio.ImageIO
import micropolisj.foundation.map.MapState
import micropolisj.presentation.client.maplook.effect.MiniMapLook
import micropolisj.presentation.client.minimap.MiniMapScene
import micropolisj.presentation.client.minimap.ViewFrame
import micropolisj.presentation.compose.map.LocalGpuRendering
import org.assertj.core.api.Assertions.assertThat
import org.jetbrains.skia.EncodedImageFormat
import org.junit.jupiter.api.Test

private const val SCALE = 1.5f
private const val WIDTH = (GOLDEN_WIDTH * MiniMapScene.TILE_SIZE * SCALE).toInt()
private const val HEIGHT = (GOLDEN_HEIGHT * MiniMapScene.TILE_SIZE * SCALE).toInt()
private const val MILLI = 1_000_000L

// a pixel row through the middle of the frames, and the columns of the frame lines at scale 1.5
private const val ROW = 27
private const val GLOW_COLUMN = 14
private const val OLD_YELLOW_COLUMN = 17
private const val NEW_YELLOW_COLUMN = 62

private val OLD = ViewFrame(4.0, 3.0, 8.0, 6.0)
private val NEW = ViewFrame(14.0, 3.0, 8.0, 6.0)
private val YELLOW = Color.Yellow.toArgb()

/** The frame of the view on the small map glows and glides in the modern mode. */
class MiniMapFrameRenderingTest {
  private val lit = MiniMapLook.neutral()

  @Test
  fun glowsAroundTheFrameWithALook() {
    val without = pixel(draw(OLD, lit).first, GLOW_COLUMN)
    val frameless = pixel(draw(null, lit).first, GLOW_COLUMN)

    assertThat(without).isNotEqualTo(frameless)
  }

  @Test
  fun glowsNotWithoutALook() {
    val framed = pixel(draw(OLD, null).first, GLOW_COLUMN)
    val frameless = pixel(draw(null, null).first, GLOW_COLUMN)

    assertThat(framed).isEqualTo(frameless)
  }

  @Test
  fun glowsFainterThanTheLineOfTheFrame() {
    assertThat(pixel(draw(OLD, lit).first, GLOW_COLUMN)).isNotEqualTo(YELLOW)
  }

  @Test
  fun drawsTheLineOfTheFrameAsBefore() {
    assertThat(pixel(draw(OLD, lit).first, OLD_YELLOW_COLUMN)).isEqualTo(YELLOW)
  }

  @Test
  fun letsTheFrameJumpWithReducedMotion() {
    assertThat(pixel(moveFrame(lit.withMoving(false)), NEW_YELLOW_COLUMN)).isEqualTo(YELLOW)
  }

  @Test
  fun letsTheFrameGlideWhileTheMapMoves() {
    assertThat(pixel(moveFrame(lit.withMoving(true)), NEW_YELLOW_COLUMN)).isNotEqualTo(YELLOW)
  }

  private fun pixel(image: BufferedImage, column: Int): Int = image.getRGB(column, ROW)

  private fun draw(frame: ViewFrame?, look: MiniMapLook?): Pair<BufferedImage, Unit> =
    moveFrameImage(frame, frame, look) to Unit

  private fun moveFrame(look: MiniMapLook): BufferedImage = moveFrameImage(OLD, NEW, look)

  /** Draws [first], then shows [second] and lets two frames pass. */
  private fun moveFrameImage(
    first: ViewFrame?,
    second: ViewFrame?,
    look: MiniMapLook?,
  ): BufferedImage {
    val city = goldenMap()
    var frame by mutableStateOf(first)
    val scene =
      ImageComposeScene(width = WIDTH, height = HEIGHT) {
        CompositionLocalProvider(LocalGpuRendering provides true) {
          MiniMapPicture(
            city,
            MapState.ALL,
            frame = frame,
            modifier = Modifier.fillMaxSize(),
            look = look,
          )
        }
      }
    val png =
      try {
        scene.render(0L)
        frame = second
        scene.render(MILLI)
        scene.render(2 * MILLI)
        checkNotNull(scene.render(3 * MILLI).encodeToData(EncodedImageFormat.PNG)) { "no PNG" }
      } finally {
        scene.close()
      }
    return ImageIO.read(ByteArrayInputStream(png.bytes))
  }
}
