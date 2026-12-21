package micropolisj.presentation.compose.minimap

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import java.awt.image.BufferedImage
import java.io.ByteArrayInputStream
import javax.imageio.ImageIO
import micropolisj.foundation.map.MapState
import micropolisj.foundation.view.SpriteKind
import micropolisj.foundation.view.SpriteView
import micropolisj.presentation.client.maplook.effect.MiniMapLook
import micropolisj.presentation.client.minimap.MiniMapPulse
import micropolisj.presentation.client.minimap.MiniMapScene
import micropolisj.presentation.compose.map.LocalGpuRendering
import org.assertj.core.api.Assertions.assertThat
import org.jetbrains.skia.EncodedImageFormat
import org.junit.jupiter.api.Test

private const val SCALE = 4
private const val WIDTH = GOLDEN_WIDTH * MiniMapScene.TILE_SIZE * SCALE
private const val HEIGHT = GOLDEN_HEIGHT * MiniMapScene.TILE_SIZE * SCALE
private const val UNITS = 16
private const val CENTER_X = 12 * MiniMapScene.TILE_SIZE * SCALE
private const val CENTER_Y = 8 * MiniMapScene.TILE_SIZE * SCALE
private const val RING_RADIUS_TILES = 3f

/**
 * A disaster on the small map pulses as a ring while the map moves, and stands steady otherwise.
 */
class DisasterPulseRenderingTest {
  @Test
  fun drawsTheRingAtItsRadius() {
    val scene = ring(MiniMapPulse(RING_RADIUS_TILES, 1f))
    val onRing = CENTER_X + (RING_RADIUS_TILES * MiniMapScene.TILE_SIZE * SCALE).toInt()

    assertThat(scene.getRGB(onRing, CENTER_Y))
      .isNotEqualTo(ring(MiniMapPulse(0f, 0f)).getRGB(onRing, CENTER_Y))
  }

  @Test
  fun drawsNothingInsideTheRing() {
    val inside = CENTER_X + MiniMapScene.TILE_SIZE * SCALE

    assertThat(ring(MiniMapPulse(RING_RADIUS_TILES, 1f)).getRGB(inside, CENTER_Y))
      .isEqualTo(ring(MiniMapPulse(0f, 0f)).getRGB(inside, CENTER_Y))
  }

  @Test
  fun drawsNothingOnceTheRingHasFaded() {
    val onRing = CENTER_X + (RING_RADIUS_TILES * MiniMapScene.TILE_SIZE * SCALE).toInt()

    assertThat(ring(MiniMapPulse(RING_RADIUS_TILES, 0f)).getRGB(onRing, CENTER_Y))
      .isEqualTo(ring(MiniMapPulse(0f, 0f)).getRGB(onRing, CENTER_Y))
  }

  @Test
  fun drawsNoRingAroundAMonsterWhileTheMapStandsStill() {
    val steady = layer(MiniMapLook.neutral().withMoving(false))

    assertThat(steady).isEqualTo(layer(look = null))
  }

  private fun layer(look: MiniMapLook?): List<Int> {
    val monster = PlacedSprite(SpriteKind.GOD, 12 * UNITS, 8 * UNITS)
    val sprites: Array<SpriteView> = arrayOf(monster)
    val city = goldenMap { sprites }
    val scene =
      ImageComposeScene(width = WIDTH, height = HEIGHT) {
        CompositionLocalProvider(LocalGpuRendering provides true) {
          Box {
            MiniMapPicture(city, MapState.ALL, frame = null, modifier = Modifier.fillMaxSize())
            VehicleLayer(city, Modifier.fillMaxSize(), look)
          }
        }
      }
    return pixelsOf(scene).toList()
  }

  private fun ring(pulse: MiniMapPulse): BufferedImage {
    val scene =
      ImageComposeScene(width = WIDTH, height = HEIGHT) {
        Canvas(Modifier.fillMaxSize()) {
          drawPulse(CENTER_X.toFloat(), CENTER_Y.toFloat(), SCALE.toFloat(), pulse)
        }
      }
    return imageOf(scene)
  }

  private fun pixelsOf(scene: ImageComposeScene): IntArray {
    val image = imageOf(scene)
    return image.getRGB(0, 0, WIDTH, HEIGHT, null, 0, WIDTH)
  }

  private fun imageOf(scene: ImageComposeScene): BufferedImage {
    val png =
      try {
        checkNotNull(scene.render().encodeToData(EncodedImageFormat.PNG)) { "Skia wrote no PNG" }
      } finally {
        scene.close()
      }
    return ImageIO.read(ByteArrayInputStream(png.bytes))
  }
}
