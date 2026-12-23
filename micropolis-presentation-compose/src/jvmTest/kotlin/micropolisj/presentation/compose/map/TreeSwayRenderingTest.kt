package micropolisj.presentation.compose.map

import androidx.compose.ui.unit.IntOffset
import micropolisj.foundation.map.TileConstants.ROADS
import micropolisj.foundation.map.TileConstants.WOODS
import micropolisj.foundation.map.TileFrames
import micropolisj.presentation.client.map.MapMotion
import micropolisj.presentation.client.maplook.TileTints
import micropolisj.presentation.compose.registerGraphics
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val TILES = 4
private const val SIZE = TILES * TILE
private const val QUARTER_CYCLE_LOOPS = 8
private const val FOREST_COLUMN = 0
private const val ROAD_COLUMN = 1

/** The woods of the modern mode sway; the pictures are compared on the same machine. */
class TreeSwayRenderingTest {
  private val city = builtCity()

  // a forest in the first column of tiles, a road in the second, forest again beside it
  private fun layer(reducedMotion: Boolean = false): MapLayer {
    registerGraphics()
    for (y in 0 until TILES) {
      for (x in 0 until TILES) {
        val tile = if (x == ROAD_COLUMN) ROADS else WOODS
        city.cityMap.setTile(x, y, tile.code.toChar())
      }
    }
    val motion = MapMotion(StoppedTimer) {}
    motion.setReducedMotion(reducedMotion)
    return MapLayer(city.mapSource, motion, TileFrames.load(), CLASSIC_SHEETS, TileTints.none())
  }

  private fun pixels(layer: MapLayer, loops: Int = 0, sway: Boolean = true): IntArray {
    repeat(loops) { layer.tilesAnimated() }
    val scene = sceneOf(layer, IntOffset.Zero, tilesByShader = true, swayingTrees = sway)
    return rendered(scene, SIZE, SIZE).getRGB(0, 0, SIZE, SIZE, null, 0, SIZE)
  }

  private fun region(shown: IntArray, column: Int, rows: IntRange): List<Int> = rows.flatMap { y ->
    (0 until TILE).map { x -> shown[y * SIZE + column * TILE + x] }
  }

  @Test
  fun `the upper half of a forest tile differs a quarter cycle later`() {
    val layer = layer()
    val first = region(pixels(layer), FOREST_COLUMN, 0 until TILE / 2)

    assertThat(region(pixels(layer, QUARTER_CYCLE_LOOPS), FOREST_COLUMN, 0 until TILE / 2))
      .isNotEqualTo(first)
  }

  @Test
  fun `the bottom row of a forest tile stays`() {
    val layer = layer()
    val first = region(pixels(layer), FOREST_COLUMN, TILE - 1 until TILE)

    assertThat(region(pixels(layer, QUARTER_CYCLE_LOOPS), FOREST_COLUMN, TILE - 1 until TILE))
      .isEqualTo(first)
  }

  @Test
  fun `the top row of a forest tile stays, so that no crown tears at the border`() {
    val layer = layer()
    val first = region(pixels(layer), FOREST_COLUMN, 0 until 1)

    assertThat(region(pixels(layer, QUARTER_CYCLE_LOOPS), FOREST_COLUMN, 0 until 1))
      .isEqualTo(first)
  }

  @Test
  fun `a road beside the forest stays`() {
    val layer = layer()
    val first = region(pixels(layer), ROAD_COLUMN, 0 until TILE)

    assertThat(region(pixels(layer, QUARTER_CYCLE_LOOPS), ROAD_COLUMN, 0 until TILE))
      .isEqualTo(first)
  }

  @Test
  fun `the forest is the same after a whole cycle`() {
    val layer = layer()
    val first = pixels(layer)

    assertThat(pixels(layer, loops = 32)).isEqualTo(first)
  }

  @Test
  fun `with the switch off the map is drawn as before`() {
    val layer = layer()
    val plain = pixels(layer, sway = false)

    assertThat(pixels(layer, loops = QUARTER_CYCLE_LOOPS, sway = false)).isEqualTo(plain)
  }

  @Test
  fun `with reduced motion the forest draws as without the effect`() {
    val layer = layer(reducedMotion = true)

    assertThat(pixels(layer, loops = QUARTER_CYCLE_LOOPS))
      .isEqualTo(pixels(layer, loops = 0, sway = false))
  }
}
