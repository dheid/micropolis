package micropolisj.presentation.compose.minimap

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import micropolisj.foundation.map.MapState
import micropolisj.foundation.map.TileView
import micropolisj.foundation.timing.WindDirection
import micropolisj.foundation.view.MapSource
import micropolisj.presentation.client.minimap.MiniMapScene
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val WIDTH = GOLDEN_WIDTH * MiniMapScene.TILE_SIZE
private const val HEIGHT = GOLDEN_HEIGHT * MiniMapScene.TILE_SIZE
private const val FRAME = 16_000_000L

/** Counts how often the tiles of a city are read. */
private class CountedTiles(private val tiles: TileView) : TileView by tiles {
  var reads = 0
    private set

  override fun getTile(xpos: Int, ypos: Int): Char {
    reads++
    return tiles.getTile(xpos, ypos)
  }
}

/**
 * The small map leaves the next images of the loops to the frame that shows them, because a fast
 * city reports several of them for one frame.
 */
class MiniMapStepTest {
  private val events = Listeners()
  private val tiles = CountedTiles(goldenMap().tiles())

  private fun city(): MapSource {
    val golden = goldenMap(events)
    return MapSource(
      tiles,
      golden.overlays(),
      golden.sprites(),
      golden.events(),
      { WindDirection.EAST },
    )
  }

  // how often the tiles are read from the steps until the map was shown
  private fun readsAfter(steps: Int, show: (ImageComposeScene) -> Unit): Int {
    val city = city()
    val scene =
      ImageComposeScene(width = WIDTH, height = HEIGHT) {
        MiniMapPicture(city, MapState.ALL, frame = null, modifier = Modifier.fillMaxSize())
      }
    return try {
      scene.render()
      val before = tiles.reads
      repeat(steps) { events.all.forEach { it.tilesAnimated() } }
      show(scene)
      tiles.reads - before
    } finally {
      scene.close()
    }
  }

  @Test
  fun `a next image reads no tile before a frame shows it`() {
    assertThat(readsAfter(steps = 1) {}).isEqualTo(0)
  }

  @Test
  fun `a frame reads the tiles to draw the next image`() {
    assertThat(readsAfter(steps = 1) { it.render(FRAME) }).isPositive()
  }

  @Test
  fun `several next images are drawn once for their frame`() {
    val once = readsAfter(steps = 1) { it.render(FRAME) }

    assertThat(readsAfter(steps = 5) { it.render(FRAME) }).isEqualTo(once)
  }

  @Test
  fun `several next images are not drawn again in the frame after`() {
    val once = readsAfter(steps = 1) { it.render(FRAME) }

    assertThat(
        readsAfter(steps = 5) {
          it.render(FRAME)
          it.render(2 * FRAME)
        }
      )
      .isEqualTo(once)
  }
}
