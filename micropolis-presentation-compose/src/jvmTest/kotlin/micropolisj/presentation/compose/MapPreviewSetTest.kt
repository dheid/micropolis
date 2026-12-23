package micropolisj.presentation.compose

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.unit.dp
import java.util.Random
import micropolisj.gameplay.City
import micropolisj.presentation.client.maplook.GraphicsSet
import micropolisj.presentation.compose.map.TEST_TERRAIN
import micropolisj.presentation.compose.map.testSet
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val EDGE = 100
private const val CORNER = 16
private const val FRAME = 16_000_000L

/** The previews of a map show the pictures of the set they are given. */
class MapPreviewSetTest {
  private val tiles = City(Random(7)).mapSource.tiles()
  private val set = mutableStateOf(GraphicsSet.classic())

  private fun <R> inScene(content: @Composable () -> Unit, use: (ImageComposeScene) -> R): R {
    val scene = ImageComposeScene(width = EDGE, height = EDGE) { content() }
    return try {
      use(scene)
    } finally {
      scene.close()
    }
  }

  private fun corner(scene: ImageComposeScene, time: Long = 0): IntArray =
    scene.render(time).toComposeImageBitmap().toPixelMap(0, 0, CORNER, CORNER).buffer

  @Test
  fun `draws the preview from the set`() {
    set.value = testSet

    assertThat(inScene({ MapPreview(tiles, set.value) }) { corner(it) }).containsOnly(TEST_TERRAIN)
  }

  @Test
  fun `draws the thumbnail from the set`() {
    set.value = testSet

    val picture =
      inScene({ Box(Modifier.size(EDGE.dp)) { MapThumbnail(tiles, set.value) } }) { corner(it) }

    assertThat(picture).containsOnly(TEST_TERRAIN)
  }

  @Test
  fun `draws the preview again when the set changes`() {
    inScene({ MapPreview(tiles, set.value) }) { scene ->
      corner(scene)
      set.value = testSet

      assertThat(corner(scene, FRAME)).containsOnly(TEST_TERRAIN)
    }
  }
}
