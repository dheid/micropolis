package micropolisj.presentation.compose.minimap

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import java.awt.image.BufferedImage
import java.io.ByteArrayInputStream
import javax.imageio.ImageIO
import micropolisj.foundation.map.MapState
import micropolisj.foundation.view.MapSource
import micropolisj.presentation.client.maplook.effect.MiniMapLook
import micropolisj.presentation.client.minimap.MiniMapScene
import micropolisj.presentation.compose.map.LocalGpuRendering
import org.assertj.core.api.Assertions.assertThat
import org.jetbrains.skia.EncodedImageFormat
import org.junit.jupiter.api.Test

private const val SCALE = 1.5f
private const val WIDTH = (GOLDEN_WIDTH * MiniMapScene.TILE_SIZE * SCALE).toInt()
private const val HEIGHT = (GOLDEN_HEIGHT * MiniMapScene.TILE_SIZE * SCALE).toInt()
private const val LONGEST_STRIPE = 7
private const val RGB = 0xffffff

/**
 * The modern mode draws the small map through a shader; the pictures are compared on one machine.
 */
class MiniMapShaderRenderingTest {
  private val middle = WIDTH / 2 to HEIGHT / 2

  @Test
  fun keepsTheColorInTheMiddleOfAOneColoredAreaAtScaleOnePointFive() {
    val flat = stripedMap(evenColumn = POWER_LINE_TILE, oddColumn = POWER_LINE_TILE)
    val image = render(flat, MapState.POWER_OVERLAY, MiniMapLook.neutral())

    assertThat(image.getRGB(middle.first, middle.second)).isEqualTo(CONDUCTIVE_GRAY)
  }

  @Test
  fun drawsNoColumnTwiceAsWideAsItsNeighborAtScaleOnePointFive() {
    val image = render(stripedMap(), MapState.POWER_OVERLAY, MiniMapLook.neutral())
    val row = image.getRGB(0, middle.second, WIDTH, 1, null, 0, WIDTH).toList()

    assertThat(row.windowed(LONGEST_STRIPE).none { stripe -> stripe.all { it == stripe[0] } })
      .isTrue()
  }

  @Test
  fun drawsTheColumnsAsStripesAtAll() {
    val image = render(stripedMap(), MapState.POWER_OVERLAY, MiniMapLook.neutral())
    val row = image.getRGB(0, middle.second, WIDTH, 1, null, 0, WIDTH).toList()

    assertThat(row.windowed(4).any { stripe -> stripe.all { it == CONDUCTIVE_GRAY } }).isTrue()
  }

  @Test
  fun makesTheLandDarkerByNight() {
    val day = brightness(render(goldenMap(), MapState.ALL, MiniMapLook.neutral()))
    val night = brightness(render(goldenMap(), MapState.ALL, MiniMapLook.night()))

    assertThat(night).isLessThan(day)
  }

  @Test
  fun keepsTheColorOfAnOverlayByNight() {
    val flat = stripedMap(evenColumn = POWER_LINE_TILE, oddColumn = POWER_LINE_TILE)
    val image = render(flat, MapState.POWER_OVERLAY, MiniMapLook.night())

    assertThat(image.getRGB(middle.first, middle.second)).isEqualTo(CONDUCTIVE_GRAY)
  }

  @Test
  fun drawsAsBeforeWithoutAGpu() {
    val withLook = render(goldenMap(), MapState.ALL, MiniMapLook.night(), gpu = false)
    val without = render(goldenMap(), MapState.ALL, look = null, gpu = false)

    assertThat(pixels(withLook)).isEqualTo(pixels(without))
  }

  @Test
  fun drawsAsBeforeWithoutALookEvenWithAGpu() {
    val withGpu = render(goldenMap(), MapState.ALL, look = null, gpu = true)
    val without = render(goldenMap(), MapState.ALL, look = null, gpu = false)

    assertThat(pixels(withGpu)).isEqualTo(pixels(without))
  }

  private fun brightness(image: BufferedImage): Long = pixels(image).sumOf { (it and RGB).toLong() }

  private fun pixels(image: BufferedImage): List<Int> =
    image.getRGB(0, 0, WIDTH, HEIGHT, null, 0, WIDTH).toList()

  private fun render(
    city: MapSource,
    state: MapState,
    look: MiniMapLook?,
    gpu: Boolean = true,
  ): BufferedImage {
    val scene =
      ImageComposeScene(width = WIDTH, height = HEIGHT) {
        CompositionLocalProvider(LocalGpuRendering provides gpu) {
          MiniMapPicture(city, state, frame = null, modifier = Modifier.fillMaxSize(), look = look)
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
