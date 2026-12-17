package micropolisj.presentation.compose

import androidx.compose.foundation.Canvas
import androidx.compose.ui.ImageComposeScene
import java.awt.image.BufferedImage
import java.io.ByteArrayInputStream
import java.util.Random
import javax.imageio.ImageIO
import micropolisj.foundation.map.TileFrames
import micropolisj.foundation.map.TileView
import micropolisj.foundation.setting.InterpolationMode
import micropolisj.subsystem.render.TileImages
import org.assertj.core.api.Assertions.assertThat
import org.jetbrains.skia.EncodedImageFormat
import org.junit.jupiter.api.Test

private const val SIZE = 8
private const val TILE = 16
private const val SEED = 815L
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

class TileMapRenderingTest {
  @Test
  fun drawsTheSameTilesAsTheSwingRenderer() {
    val differing = differingPixels(composeMap(SeededTiles()), swingMap(SeededTiles()))

    assertThat(differing).isEmpty()
  }

  @Test
  fun drawsOpaqueTilesOverTheWholeMap() {
    val image = composeMap(SeededTiles())

    val transparent =
      (0 until image.height).sumOf { y ->
        (0 until image.width).count { x -> image.getRGB(x, y) ushr 24 != 0xFF }
      }

    assertThat(transparent).isZero()
  }

  @Test
  fun drawsOnlyTheRequestedRectangle() {
    val tiles = SeededTiles()
    val image = composeMap(tiles, columns = 0 until 4, rows = 0 until 2)

    val outside = (0 until SIZE * TILE).count { x -> image.getRGB(x, SIZE * TILE - 1) != 0 }

    assertThat(outside).isZero()
  }

  private fun composeMap(
    tiles: TileView,
    columns: IntRange = 0 until SIZE,
    rows: IntRange = 0 until SIZE,
  ): BufferedImage {
    val frames = TileFrames.load()
    val sheets = TileSheets()
    val scene =
      ImageComposeScene(width = SIZE * TILE, height = SIZE * TILE) {
        Canvas(androidx.compose.ui.Modifier) {
          drawTiles(tiles, frames, sheets, TILE, columns, rows)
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

  private fun swingMap(tiles: TileView): BufferedImage {
    val images = TileImages.getInstance(TILE, InterpolationMode.NEAREST_NEIGHBOR)
    val map = BufferedImage(SIZE * TILE, SIZE * TILE, BufferedImage.TYPE_INT_ARGB)
    val graphics = map.createGraphics()
    for (y in 0 until SIZE) {
      for (x in 0 until SIZE) {
        graphics.drawImage(images.getTileImage(tiles.getTile(x, y).code), x * TILE, y * TILE, null)
      }
    }
    graphics.dispose()
    return map
  }

  private fun differingPixels(actual: BufferedImage, expected: BufferedImage): List<String> =
    (0 until expected.height).flatMap { y ->
      (0 until expected.width)
        .filter { x -> actual.getRGB(x, y) != expected.getRGB(x, y) }
        .map { x ->
          "$x,$y: ${actual.getRGB(x, y).toUInt().toString(16)} instead of ${expected.getRGB(x, y).toUInt().toString(16)}"
        }
    }
}
