package micropolisj.presentation.compose.minimap

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import java.awt.image.BufferedImage
import java.io.ByteArrayInputStream
import javax.imageio.ImageIO
import kotlin.math.abs
import micropolisj.foundation.map.MapState
import micropolisj.foundation.view.OverlayView
import micropolisj.presentation.client.minimap.MiniMapScene
import org.assertj.core.api.Assertions.assertThat
import org.jetbrains.skia.EncodedImageFormat
import org.junit.jupiter.api.Test

private const val WIDTH = GOLDEN_WIDTH * MiniMapScene.TILE_SIZE
private const val HEIGHT = GOLDEN_HEIGHT * MiniMapScene.TILE_SIZE
private const val SECTION = 2
private const val LOW_POLLUTION = 50
private const val HIGH_POLLUTION = 150

/** Pollution that is [left] in the western and [right] in the eastern half of the city. */
private class HalvesOverlay(private val left: Int, private val right: Int) : OverlayView {
  override fun getCellSize(): Int = SECTION

  override fun getColumns(): Int = GOLDEN_WIDTH / SECTION

  override fun getRows(): Int = GOLDEN_HEIGHT / SECTION

  override fun cellAt(column: Int, row: Int): Int = if (column < columns / 2) left else right

  override fun valueAt(xpos: Int, ypos: Int): Int = cellAt(xpos / SECTION, ypos / SECTION)
}

/**
 * The modern mode blends the sections of an overlay; the classic mode keeps the squares; both let
 * the map show through.
 */
class SmoothOverlayRenderingTest {
  @Test
  fun blendsTheColorsBetweenTwoSections() {
    val image = render(HalvesOverlay(LOW_POLLUTION, HIGH_POLLUTION), smooth = true)
    val y = HEIGHT / 2

    assertThat(image.getRGB(WIDTH / 2, y))
      .isNotIn(image.getRGB(WIDTH / 4, y), image.getRGB(WIDTH * 3 / 4, y))
  }

  @Test
  fun keepsTheColorOfALargeArea() {
    val overlay = HalvesOverlay(HIGH_POLLUTION, HIGH_POLLUTION)
    val x = WIDTH / 2
    val y = HEIGHT / 2
    val sharp = channels(render(overlay, smooth = false).getRGB(x, y))
    val smooth = channels(render(overlay, smooth = true).getRGB(x, y))

    assertThat(sharp.zip(smooth) { a, b -> abs(a - b) }).allMatch { it <= 1 }
  }

  @Test
  fun letsTheMapShowThroughTheSections() {
    val image = render(HalvesOverlay(HIGH_POLLUTION, HIGH_POLLUTION), smooth = false)
    val pixels = image.getRGB(0, 0, WIDTH, HEIGHT, null, 0, WIDTH)

    assertThat(pixels.distinct()).hasSizeGreaterThan(1)
  }

  private fun channels(argb: Int): List<Int> = List(4) { argb ushr (it * 8) and 0xff }

  private fun render(pollution: OverlayView, smooth: Boolean): BufferedImage {
    val city = goldenMap(pollution = pollution)
    val scene =
      ImageComposeScene(width = WIDTH, height = HEIGHT) {
        MiniMapPicture(
          city,
          MapState.POLLUTE_OVERLAY,
          frame = null,
          modifier = Modifier.fillMaxSize(),
          smoothOverlay = smooth,
        )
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
