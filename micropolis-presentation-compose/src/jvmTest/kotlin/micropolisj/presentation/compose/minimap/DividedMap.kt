package micropolisj.presentation.compose.minimap

import micropolisj.foundation.map.TileConstants
import micropolisj.foundation.map.TileView
import micropolisj.foundation.view.MapSource

private const val RIVER = 11
private const val RAIL = 8

/** Bare land that a river and a rail line divide into four districts. */
private class DividedTiles : TileView {
  override fun getWidth(): Int = GOLDEN_WIDTH

  override fun getHeight(): Int = GOLDEN_HEIGHT

  override fun getTile(xpos: Int, ypos: Int): Char =
    when {
      xpos == RIVER -> TileConstants.RIVER
      ypos == RAIL -> TileConstants.LVRAIL
      else -> TileConstants.DIRT
    }

  override fun isTilePowered(xpos: Int, ypos: Int): Boolean = false

  override fun testBounds(xpos: Int, ypos: Int): Boolean = true
}

internal fun dividedMap(events: Listeners = Listeners()): MapSource {
  val base = goldenMap(events = events)
  return MapSource(DividedTiles(), base.overlays(), base.sprites(), base.events(), base.wind())
}
