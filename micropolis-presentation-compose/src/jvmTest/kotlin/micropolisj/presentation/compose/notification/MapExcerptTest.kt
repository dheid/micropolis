package micropolisj.presentation.compose.notification

import androidx.compose.ui.ImageComposeScene
import java.awt.image.BufferedImage
import java.io.ByteArrayInputStream
import java.util.Random
import javax.imageio.ImageIO
import micropolisj.foundation.map.CityLocation
import micropolisj.foundation.map.TileView
import micropolisj.foundation.setting.InterpolationMode
import micropolisj.subsystem.render.TileImages
import org.assertj.core.api.Assertions.assertThat
import org.jetbrains.skia.EncodedImageFormat
import org.junit.jupiter.api.Test

private const val SIZE = 30
private const val TILE = 16
private const val EDGE = 160
private const val SEED = 827L
private const val TILE_NUMBERS = 1024

/** A seeded map of tiles that tests read, without a city. */
private class SeededTiles : TileView {
  private val random = Random(SEED)
  private val tiles = Array(SIZE) { CharArray(SIZE) { random.nextInt(TILE_NUMBERS).toChar() } }

  override fun getWidth(): Int = SIZE

  override fun getHeight(): Int = SIZE

  override fun getTile(xpos: Int, ypos: Int): Char = tiles[ypos][xpos]

  override fun isTilePowered(xpos: Int, ypos: Int): Boolean = true

  override fun testBounds(xpos: Int, ypos: Int): Boolean =
    xpos in 0 until SIZE && ypos in 0 until SIZE
}

/** The excerpt of the map equals what the Swing renderer draws of the same part. */
class MapExcerptTest {
  private val tiles = SeededTiles()

  @Test
  fun drawsTheTilesAroundThePlaceLikeTheSwingRenderer() {
    val place = CityLocation(15, 12)

    assertThat(differingPixels(composed(place), swing(place))).isEmpty()
  }

  @Test
  fun stopsAtTheTopLeftCornerOfTheMap() {
    val place = CityLocation(0, 0)

    assertThat(differingPixels(composed(place), swing(place))).isEmpty()
  }

  @Test
  fun stopsAtTheBottomRightCornerOfTheMap() {
    val place = CityLocation(SIZE - 1, SIZE - 1)

    assertThat(differingPixels(composed(place), swing(place))).isEmpty()
  }

  private fun composed(place: CityLocation): BufferedImage {
    val scene = ImageComposeScene(width = EDGE, height = EDGE) { MapExcerpt(tiles, place) }
    val png =
      try {
        checkNotNull(scene.render().encodeToData(EncodedImageFormat.PNG)) { "Skia wrote no PNG" }
      } finally {
        scene.close()
      }
    return ImageIO.read(ByteArrayInputStream(png.bytes))
  }

  private fun swing(place: CityLocation): BufferedImage {
    val images = TileImages.getInstance(TILE, InterpolationMode.NEAREST_NEIGHBOR)
    val originX = origin(place.x)
    val originY = origin(place.y)
    val excerpt = BufferedImage(EDGE, EDGE, BufferedImage.TYPE_INT_ARGB)
    val graphics = excerpt.createGraphics()
    for (y in 0 until SIZE) {
      for (x in 0 until SIZE) {
        graphics.drawImage(
          images.getTileImage(tiles.getTile(x, y).code),
          x * TILE - originX,
          y * TILE - originY,
          null,
        )
      }
    }
    graphics.dispose()
    return excerpt
  }

  private fun origin(tile: Int): Int =
    (tile * TILE + TILE / 2 - EDGE / 2).coerceIn(0, SIZE * TILE - EDGE)

  private fun differingPixels(actual: BufferedImage, expected: BufferedImage): List<String> =
    (0 until expected.height).flatMap { y ->
      (0 until expected.width)
        .filter { x -> actual.getRGB(x, y) != expected.getRGB(x, y) }
        .map { x -> "$x,$y" }
    }
}
