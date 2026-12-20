package micropolisj.presentation.compose.minimap

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import java.awt.image.BufferedImage
import java.io.ByteArrayInputStream
import javax.imageio.ImageIO
import micropolisj.foundation.map.MapState
import micropolisj.foundation.view.SpriteKind
import micropolisj.foundation.view.SpriteView
import micropolisj.presentation.client.minimap.MiniMapScene
import micropolisj.testing.GoldenImage
import org.assertj.core.api.Assertions.assertThat
import org.jetbrains.skia.EncodedImageFormat
import org.junit.jupiter.api.Test

// large enough that the six marks stand apart
private const val SCALE = 4
private const val WIDTH = GOLDEN_WIDTH * MiniMapScene.TILE_SIZE * SCALE
private const val HEIGHT = GOLDEN_HEIGHT * MiniMapScene.TILE_SIZE * SCALE
private const val UNITS = 16
private const val FRAME = 16_000_000L

/** The marks of the vehicles and moving disasters lie over the small map and follow them. */
class VehicleLayerRenderingTest {
  private val events = Listeners()

  private fun sprite(kind: SpriteKind, column: Int, row: Int) =
    PlacedSprite(kind, column * UNITS, row * UNITS)

  @Test
  fun drawsAMarkOfItsOwnShapeForEveryKind() {
    val sprites: Array<SpriteView> =
      arrayOf(
        sprite(SpriteKind.TRA, 4, 4),
        sprite(SpriteKind.SHI, 12, 4),
        sprite(SpriteKind.AIR, 20, 4),
        sprite(SpriteKind.COP, 4, 12),
        sprite(SpriteKind.GOD, 12, 12),
        sprite(SpriteKind.TOR, 20, 12),
      )

    val drawn = render(sprites) {}

    assertThat(GoldenImage("minimap-vehicles").mismatch(drawn)).isEmpty()
  }

  @Test
  fun followsASpriteThatMoved() {
    val train = sprite(SpriteKind.TRA, 4, 8)

    val drawn =
      render(arrayOf(train)) {
        train.column = 20 * UNITS
        events.all.forEach { it.spriteMoved(train) }
      }

    assertThat(drawn.getRGB(pixel(20), pixel(8))).isEqualTo(java.awt.Color.WHITE.rgb)
  }

  private fun pixel(tile: Int) = tile * MiniMapScene.TILE_SIZE * SCALE

  private fun render(sprites: Array<SpriteView>, change: () -> Unit): BufferedImage {
    val city = goldenMap(events) { sprites }
    val scene =
      ImageComposeScene(width = WIDTH, height = HEIGHT) {
        Box {
          MiniMapPicture(city, MapState.ALL, frame = null, modifier = Modifier.fillMaxSize())
          VehicleLayer(city, Modifier.fillMaxSize())
        }
      }
    val png =
      try {
        scene.render()
        change()
        checkNotNull(scene.render(FRAME).encodeToData(EncodedImageFormat.PNG)) {
          "Skia wrote no PNG"
        }
      } finally {
        scene.close()
      }
    return ImageIO.read(ByteArrayInputStream(png.bytes))
  }
}
