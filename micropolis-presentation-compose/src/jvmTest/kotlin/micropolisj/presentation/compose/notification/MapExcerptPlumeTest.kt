package micropolisj.presentation.compose.notification

import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.graphics.toPixelMap
import micropolisj.foundation.map.CityLocation
import micropolisj.presentation.client.maplook.GraphicsSet
import micropolisj.presentation.client.maplook.motion.ChimneyTiles
import micropolisj.presentation.client.notification.Excerpt
import micropolisj.presentation.compose.map.TILE
import micropolisj.presentation.compose.map.builtCity
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val EDGE = 160

/** The picture in a message shows the still plume in the modern mode, as it draws no smoke. */
class MapExcerptPlumeTest {
  private val city = builtCity().mapSource

  /** Whether the tile above a chimney, which only a plume reaches, looks other than bare dirt. */
  private fun plumeShows(graphics: GraphicsSet): Boolean {
    val tiles = city.tiles()
    val chimney =
      (0 until tiles.height)
        .asSequence()
        .flatMap { y -> (0 until tiles.width).asSequence().map { CityLocation(it, y) } }
        .first { ChimneyTiles.smokes(tiles, it.x, it.y) }
    val scene =
      ImageComposeScene(width = EDGE, height = EDGE) { MapExcerpt(city, chimney, graphics) }
    val pixels =
      try {
        scene.render().toComposeImageBitmap().toPixelMap()
      } finally {
        scene.close()
      }
    val left = chimney.x * TILE - Excerpt.origin(chimney.x, TILE, EDGE, tiles.width * TILE)
    val top = (chimney.y - 1) * TILE - Excerpt.origin(chimney.y, TILE, EDGE, tiles.height * TILE)
    // four tiles to the left of that one is bare dirt
    return (0 until TILE * TILE).any {
      pixels[left + it % TILE, top + it / TILE] !=
        pixels[left - 4 * TILE + it % TILE, top + it / TILE]
    }
  }

  @Test
  fun `shows a plume over a working chimney of a modern city`() {
    assertThat(plumeShows(GraphicsSet.modern())).isTrue
  }

  @Test
  fun `shows none in the picture of a classic city`() {
    assertThat(plumeShows(GraphicsSet.classic())).isFalse
  }
}
