package micropolisj.presentation.compose.minimap

import micropolisj.foundation.map.TileConstants
import micropolisj.foundation.map.TileView
import micropolisj.foundation.view.MapSource

/**
 * A ring of roads with one bridge to an island of three zones, as in the client tests: the road on
 * the bridge is weak, its middle at the tile (12, 6). With [rail], a rail line reaches the ring.
 */
private class RoadTiles(rail: Boolean) : TileView {
  private val tiles = CharArray(GOLDEN_WIDTH * GOLDEN_HEIGHT) { TileConstants.DIRT }

  init {
    lay(TileConstants.ROADS, 1, 2, 5, 2)
    lay(TileConstants.ROADS, 1, 10, 5, 10)
    lay(TileConstants.ROADS, 1, 2, 1, 10)
    lay(TileConstants.ROADS, 5, 2, 5, 10)
    lay(TileConstants.ROADS, 1, 6, 5, 6)
    lay(TileConstants.HBRIDGE, 6, 6, 8, 6)
    lay(TileConstants.ROADS, 9, 6, 18, 6)
    lay(TileConstants.ROADS, 9, 8, 18, 8)
    lay(TileConstants.ROADS, 18, 7, 18, 7)
    if (rail) lay(TileConstants.LHRAIL, 6, 8, 8, 8)
    for (centerX in listOf(11, 14, 17)) zone(centerX, 4)
  }

  private fun lay(tile: Char, fromX: Int, fromY: Int, toX: Int, toY: Int) {
    for (y in fromY..toY) for (x in fromX..toX) tiles[y * GOLDEN_WIDTH + x] = tile
  }

  private fun zone(centerX: Int, centerY: Int) {
    val corner = TileConstants.RESCLR - 3 - 1
    for (index in 0 until 9) {
      tiles[(centerY - 1 + index / 3) * GOLDEN_WIDTH + centerX - 1 + index % 3] = corner + index
    }
  }

  override fun getWidth(): Int = GOLDEN_WIDTH

  override fun getHeight(): Int = GOLDEN_HEIGHT

  override fun getTile(xpos: Int, ypos: Int): Char = tiles[ypos * GOLDEN_WIDTH + xpos]

  override fun isTilePowered(xpos: Int, ypos: Int): Boolean = false

  override fun testBounds(xpos: Int, ypos: Int): Boolean =
    xpos in 0 until GOLDEN_WIDTH && ypos in 0 until GOLDEN_HEIGHT
}

internal fun roadMap(rail: Boolean = false, events: Listeners = Listeners()): MapSource {
  val base = goldenMap(events = events)
  return MapSource(RoadTiles(rail), base.overlays(), base.sprites(), base.events(), base.wind())
}
