package micropolisj.presentation.compose.notification

import androidx.compose.ui.ImageComposeScene
import java.util.Random
import micropolisj.foundation.map.CityLocation
import micropolisj.foundation.map.TileConstants.ROADS
import micropolisj.foundation.map.TileConstants.WOODS
import micropolisj.gameplay.City
import micropolisj.presentation.client.maplook.GraphicsSet
import org.assertj.core.api.Assertions.assertThat
import org.jetbrains.skia.Bitmap
import org.junit.jupiter.api.Test

private const val EDGE = 160
private const val TILE_PIXELS = 16

/** The first column of pixels beside the road, which lies in the middle. */
private const val BESIDE_THE_ROAD = (EDGE + TILE_PIXELS) / 2
private const val MEADOW_GREEN = 0xC0

/** The excerpt of a notice shows the same edges of the woods as the map. */
class MapExcerptWoodsTest {
  @Test
  fun `a wood cut by a road shows the meadow at its edge`() {
    val city = City(Random(7))
    for (y in 10 until 30) {
      for (x in 10 until 30) {
        city.cityMap.setTile(x, y, if (x == 20) ROADS else WOODS)
      }
    }

    val greens = greensAt(city, BESIDE_THE_ROAD)

    assertThat(greens.count { it > MEADOW_GREEN }).isGreaterThan(EDGE / 2)
  }

  /** The green of every pixel of the column [x] of the excerpt around the road. */
  private fun greensAt(city: City, x: Int): List<Int> {
    val scene =
      ImageComposeScene(width = EDGE, height = EDGE) {
        MapExcerpt(city.mapSource, CityLocation(20, 20), GraphicsSet.modern())
      }
    val picture =
      try {
        Bitmap.makeFromImage(scene.render())
      } finally {
        scene.close()
      }
    return (0 until EDGE).map { y -> picture.getColor(x, y) shr 8 and 0xff }
  }
}
