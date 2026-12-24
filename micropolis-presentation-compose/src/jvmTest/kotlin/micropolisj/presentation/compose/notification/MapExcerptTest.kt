package micropolisj.presentation.compose.notification

import androidx.compose.ui.ImageComposeScene
import java.awt.image.BufferedImage
import java.io.ByteArrayInputStream
import java.util.Random
import javax.imageio.ImageIO
import micropolisj.foundation.map.CityLocation
import micropolisj.foundation.map.TileView
import micropolisj.foundation.view.MapSource
import micropolisj.gameplay.City
import micropolisj.presentation.client.maplook.GraphicsSet
import micropolisj.testing.GoldenImage
import org.assertj.core.api.Assertions.assertThat
import org.jetbrains.skia.EncodedImageFormat
import org.junit.jupiter.api.Test

private const val SIZE = 30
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

/** The excerpt of the map equals what the classic renderer draws of the same part. */
class MapExcerptTest {
  private val tiles = SeededTiles()

  @Test
  fun drawsTheTilesAroundThePlaceLikeTheClassicRenderer() {
    val place = CityLocation(15, 12)

    assertThat(GoldenImage("excerpt-${place.x}-${place.y}").mismatch(composed(place))).isEmpty()
  }

  @Test
  fun stopsAtTheTopLeftCornerOfTheMap() {
    val place = CityLocation(0, 0)

    assertThat(GoldenImage("excerpt-${place.x}-${place.y}").mismatch(composed(place))).isEmpty()
  }

  @Test
  fun stopsAtTheBottomRightCornerOfTheMap() {
    val place = CityLocation(SIZE - 1, SIZE - 1)

    assertThat(GoldenImage("excerpt-${place.x}-${place.y}").mismatch(composed(place))).isEmpty()
  }

  private fun composed(place: CityLocation): BufferedImage {
    val scene =
      ImageComposeScene(width = EDGE, height = EDGE) {
        MapExcerpt(mapOf(tiles), place, GraphicsSet.classic())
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

/** A city that has only these tiles, with no sprites and no changes. */
private fun mapOf(shown: TileView): MapSource =
  City(Random(SEED)).mapSource.let {
    MapSource(shown, it.overlays(), { emptyArray() }, it.events(), it.wind())
  }
