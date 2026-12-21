package micropolisj.presentation.compose.map

import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.unit.IntOffset
import java.awt.image.BufferedImage
import kotlin.math.ceil
import micropolisj.foundation.map.TileConstants.DIRT
import micropolisj.foundation.map.TileConstants.RIVER
import micropolisj.foundation.map.TileConstants.ROADS
import micropolisj.foundation.map.TileFrames
import micropolisj.presentation.client.map.MapMotion
import micropolisj.presentation.client.maplook.TileTints
import micropolisj.presentation.client.maplook.terrain.SoftBorders
import micropolisj.presentation.compose.TileSheets
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val VIEW_WIDTH = 400
private const val ROWS = 4
private const val COLUMNS = 25
private const val SHORE_COLUMN = 10
private const val SHORE = SHORE_COLUMN * TILE
private const val ROAD_COLUMN = 3
private const val ROAD_ROW = 2
private const val REACH_PIXELS = 5

/** The border of meadow and water bends in the modern mode, and nothing else moves. */
class SoftBordersRenderingTest {
  private val city = builtCity()

  private fun shoreLayer(): MapLayer {
    ImageComposeScene(1, 1) {}.close()
    for (y in 0 until ROWS) {
      for (x in 0 until COLUMNS) {
        city.cityMap.setTile(x, y, if (x < SHORE_COLUMN) DIRT else RIVER)
      }
    }
    city.cityMap.setTile(ROAD_COLUMN, ROAD_ROW, ROADS)
    val motion = MapMotion(StoppedTimer) {}
    motion.setReducedMotion(true)
    return MapLayer(city.mapSource, motion, TileFrames.load(), TileSheets(), TileTints.none())
  }

  private fun view(layer: MapLayer, bent: Boolean, origin: IntOffset = IntOffset.Zero) =
    rendered(
      sceneOf(layer, origin = origin, tilesByShader = true, softBorders = bent),
      VIEW_WIDTH,
      ROWS * TILE,
    )

  // how far from the nearest edge of a tile the pixel lies, in pixels
  private fun edgeDistance(x: Int, y: Int): Int =
    minOf(x % TILE, TILE - 1 - x % TILE, y % TILE, TILE - 1 - y % TILE)

  private fun changed(plain: BufferedImage, bent: BufferedImage, where: (Int, Int) -> Boolean) =
    (0 until plain.height).flatMap { y ->
      (0 until plain.width)
        .filter { x -> where(x, y) && plain.getRGB(x, y) != bent.getRGB(x, y) }
        .map { x -> IntOffset(x, y) }
    }

  private fun isMiddleOfRow(y: Int) = y % TILE in REACH_PIXELS until TILE - REACH_PIXELS

  @Test
  fun `shows water on the meadow side of a straight shore`() {
    val layer = shoreLayer()

    assertThat(
        changed(view(layer, false), view(layer, true)) { x, y ->
          x < SHORE && x >= SHORE - REACH_PIXELS && isMiddleOfRow(y)
        }
      )
      .isNotEmpty()
  }

  @Test
  fun `shows meadow on the water side of a straight shore`() {
    val layer = shoreLayer()

    assertThat(
        changed(view(layer, false), view(layer, true)) { x, y ->
          x >= SHORE && x < SHORE + REACH_PIXELS && isMiddleOfRow(y)
        }
      )
      .isNotEmpty()
  }

  // the colors that only the water of the plain picture has, and only the meadow
  private fun colorsOf(plain: BufferedImage, columns: IntRange): Set<Int> =
    columns.flatMap { x -> (0 until plain.height).map { y -> plain.getRGB(x, y) } }.toSet()

  @Test
  fun `shows no water on the meadow farther than the reach from the shore`() {
    val layer = shoreLayer()
    val plain = view(layer, false)
    val water = colorsOf(plain, SHORE until VIEW_WIDTH) - colorsOf(plain, 0 until SHORE)
    val reach = ceil(SoftBorders.REACH * TILE).toInt()
    val bent = view(layer, true)

    assertThat(changed(plain, bent) { x, y -> x < SHORE - reach && bent.getRGB(x, y) in water })
      .isEmpty()
  }

  @Test
  fun `leaves every pixel of natural ground in the middle of its tile as it is`() {
    val layer = shoreLayer()

    assertThat(
        changed(view(layer, false), view(layer, true)) { x, y ->
          edgeDistance(x, y) >= REACH_PIXELS
        }
      )
      .isEmpty()
  }

  @Test
  fun `leaves every pixel of a road tile as it is`() {
    val layer = shoreLayer()
    val tile = ROAD_COLUMN * TILE until (ROAD_COLUMN + 1) * TILE
    val rows = ROAD_ROW * TILE until (ROAD_ROW + 1) * TILE

    assertThat(changed(view(layer, false), view(layer, true)) { x, y -> x in tile && y in rows })
      .isEmpty()
  }

  @Test
  fun `leaves the middle of a block of buildings as it is`() {
    val layer = layerOf(city)
    val bent = rendered(sceneOf(layer, tilesByShader = true, softBorders = true), 800, 600)
    val plain = rendered(sceneOf(layer, tilesByShader = true), 800, 600)
    val from = 20 * TILE + TILE / 2
    val to = 24 * TILE + TILE / 2

    assertThat(changed(plain, bent) { x, y -> x in from..from + TILE && y in to..to + TILE })
      .isEmpty()
  }

  @Test
  fun `draws a tile the same wherever it lies on the screen`() {
    val layer = shoreLayer()
    val here = view(layer, true)
    val scrolled = view(layer, true, IntOffset(5, 0))

    val shifted = (0 until 64).flatMap { y -> (0 until 300).map { x -> IntOffset(x, y) } }

    assertThat(shifted.filter { here.getRGB(it.x + 5, it.y) != scrolled.getRGB(it.x, it.y) })
      .isEmpty()
  }

  @Test
  fun `draws the same picture twice`() {
    val layer = shoreLayer()

    assertThat(view(layer, true).getRGB(0, 0, VIEW_WIDTH, 64, null, 0, VIEW_WIDTH))
      .isEqualTo(view(layer, true).getRGB(0, 0, VIEW_WIDTH, 64, null, 0, VIEW_WIDTH))
  }
}
