package micropolisj.presentation.compose.notification

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.graphics.toPixelMap
import java.util.Random
import micropolisj.foundation.map.CityLocation
import micropolisj.gameplay.City
import micropolisj.presentation.client.maplook.GraphicsSet
import micropolisj.presentation.compose.map.TEST_TERRAIN
import micropolisj.presentation.compose.map.fineSet
import micropolisj.presentation.compose.map.quarters
import micropolisj.presentation.compose.map.testSet
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val EDGE = 160
private const val TILE_PIXELS = 16
private const val FRAME = 16_000_000L

/** The excerpt of the map shows the pictures of the set it is given. */
class MapExcerptSetTest {
  private val city = City(Random(7)).mapSource
  private val set = mutableStateOf(GraphicsSet.classic())

  private fun <R> inScene(use: (ImageComposeScene) -> R): R {
    val scene =
      ImageComposeScene(width = EDGE, height = EDGE) {
        MapExcerpt(city, CityLocation(0, 0), set.value)
      }
    return try {
      use(scene)
    } finally {
      scene.close()
    }
  }

  /** The tile in the top left corner of the next picture of [scene]. */
  private fun corner(scene: ImageComposeScene, time: Long = 0): IntArray =
    scene.render(time).toComposeImageBitmap().toPixelMap(0, 0, TILE_PIXELS, TILE_PIXELS).buffer

  @Test
  fun `draws the tile of the set`() {
    set.value = testSet

    assertThat(inScene { corner(it) }).containsOnly(TEST_TERRAIN)
  }

  @Test
  fun `draws a tile of 32 pixels as large as a classic one`() {
    set.value = fineSet

    assertThat(inScene { corner(it) }).isEqualTo(quarters(TILE_PIXELS))
  }

  @Test
  fun `draws the new set when it changes while it is open`() {
    inScene { scene ->
      corner(scene)
      set.value = testSet

      assertThat(corner(scene, FRAME)).containsOnly(TEST_TERRAIN)
    }
  }
}
