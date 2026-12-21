package micropolisj.presentation.compose.map

import androidx.compose.ui.graphics.Color
import micropolisj.foundation.map.CityLocation
import micropolisj.presentation.client.maplook.RouteLine
import micropolisj.presentation.compose.route.RoutePath
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val VIEW = 40 * TILE
private val ROUTE_COLOR = Color(0xFFFF8800)
private const val ORANGE = 0xFFFF8800.toInt()

/** The line of a route runs through the centers of its tiles and ends in an arrow head. */
class RouteDrawingTest {
  private val layer = layerOf(builtCity())
  private val tiles = (3..12).map { CityLocation(it, 6) } + (7..10).map { CityLocation(12, it) }

  private fun drawn(route: RoutePath?) =
    rendered(sceneOf(layer, route = route, routeColor = ROUTE_COLOR), VIEW, VIEW)

  private val path = RoutePath(RouteLine.through(tiles))

  @Test
  fun `draws the line in the color of the accent`() {
    assertThat(drawn(path).getRGB(8 * TILE, 6 * TILE + TILE / 2)).isEqualTo(ORANGE)
  }

  @Test
  fun `outlines the line dark so that it reads on every ground`() {
    val outline = drawn(path).getRGB(8 * TILE, 6 * TILE + TILE / 2 - 3)

    assertThat(outline and 0xFF).isLessThan(0x40)
  }

  @Test
  fun `turns the line at the corner`() {
    assertThat(drawn(path).getRGB(12 * TILE + TILE / 2, 9 * TILE)).isEqualTo(ORANGE)
  }

  @Test
  fun `draws the arrow head wider than the line at the end`() {
    val picture = drawn(path)
    // 4 pixels beside the line: the head reaches it, the line alone does not
    val atHead = picture.getRGB(12 * TILE + TILE / 2 - 4, 10 * TILE)
    val atLine = picture.getRGB(12 * TILE + TILE / 2 - 4, 8 * TILE)

    assertThat(atHead).isNotEqualTo(atLine)
  }

  @Test
  fun `draws nothing without a route`() {
    assertThat(drawn(null).getRGB(8 * TILE, 6 * TILE + TILE / 2)).isNotEqualTo(ORANGE)
  }
}
