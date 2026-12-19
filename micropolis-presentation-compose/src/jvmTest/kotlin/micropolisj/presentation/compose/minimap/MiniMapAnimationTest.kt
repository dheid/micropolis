package micropolisj.presentation.compose.minimap

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import micropolisj.foundation.map.MapState
import micropolisj.foundation.view.MapListener
import micropolisj.presentation.client.minimap.MiniMapScene
import org.assertj.core.api.Assertions.assertThat
import org.jetbrains.skia.Image
import org.junit.jupiter.api.Test

private const val WIDTH = GOLDEN_WIDTH * MiniMapScene.TILE_SIZE
private const val HEIGHT = GOLDEN_HEIGHT * MiniMapScene.TILE_SIZE
private const val FRAME = 16_000_000L

/** The small map shows the images of the loops, such as fire and cars. */
class MiniMapAnimationTest {
  private val events = Listeners()

  private fun picturesAround(event: (MapListener) -> Unit): Pair<List<Byte>, List<Byte>> {
    val city = goldenMap(events)
    val scene =
      ImageComposeScene(width = WIDTH, height = HEIGHT) {
        MiniMapPicture(city, MapState.ALL, frame = null, modifier = Modifier.fillMaxSize())
      }
    return try {
      val before = bytes(scene.render())
      events.all.forEach(event)
      before to bytes(scene.render(FRAME))
    } finally {
      scene.close()
    }
  }

  private fun bytes(image: Image): List<Byte> = checkNotNull(image.encodeToData()).bytes.toList()

  @Test
  fun `draws the next image of a loop`() {
    val (before, after) = picturesAround { it.tilesAnimated() }

    assertThat(after).isNotEqualTo(before)
  }

  @Test
  fun `starts every loop of a new map`() {
    val (before, after) =
      picturesAround {
        it.tilesAnimated()
        it.wholeMapChanged()
      }

    assertThat(after).isEqualTo(before)
  }
}
