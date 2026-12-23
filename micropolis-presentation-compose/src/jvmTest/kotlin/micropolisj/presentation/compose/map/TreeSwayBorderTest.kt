package micropolisj.presentation.compose.map

import java.util.Random
import micropolisj.foundation.map.TileConstants.ROADS
import micropolisj.gameplay.City
import micropolisj.presentation.compose.TileSheets
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** A tile of the woods whose last column is light in [lineSet], and one whose first is dark. */
private const val LIGHT_AT_THE_RIGHT = 31
private const val DARK_AT_THE_LEFT = 21
private const val MIDDLE_ROW = FINE_TILE / 2
private const val CYCLE_LOOPS = 32
private const val GREEN_SHIFT = 8

/** A crown that reaches over the side of a tile sways as a whole. */
class TreeSwayBorderTest {
  private val city = City(Random(7))

  // the brightest the first pixel behind the tile with the light column gets in a cycle
  private fun brightestBeside(neighbor: Int): Int {
    city.cityMap.setTile(0, 0, LIGHT_AT_THE_RIGHT.toChar())
    city.cityMap.setTile(1, 0, neighbor.toChar())
    val layer = layerOf(city, reducedMotion = false, sheets = TileSheets(lineSet))
    return (0 until CYCLE_LOOPS).maxOf {
      layer.tilesAnimated()
      val scene = sceneOf(layer, tileSize = FINE_TILE, tilesByShader = true, swayingTrees = true)
      rendered(scene, 2 * FINE_TILE, FINE_TILE).getRGB(FINE_TILE, MIDDLE_ROW) shr
        GREEN_SHIFT and
        0xFF
    }
  }

  private fun stillBeside(neighbor: Int): Int {
    city.cityMap.setTile(0, 0, LIGHT_AT_THE_RIGHT.toChar())
    city.cityMap.setTile(1, 0, neighbor.toChar())
    val layer = layerOf(city, sheets = TileSheets(lineSet))
    val scene = sceneOf(layer, tileSize = FINE_TILE, tilesByShader = true)
    return rendered(scene, 2 * FINE_TILE, FINE_TILE).getRGB(FINE_TILE, MIDDLE_ROW) shr
      GREEN_SHIFT and
      0xFF
  }

  @Test
  fun `a crown sways over the side into the wood beside it`() {
    assertThat(brightestBeside(DARK_AT_THE_LEFT)).isGreaterThan(stillBeside(DARK_AT_THE_LEFT))
  }

  @Test
  fun `a crown does not sway over a road`() {
    assertThat(brightestBeside(ROADS.code)).isEqualTo(stillBeside(ROADS.code))
  }
}
