package micropolisj.presentation.compose.minimap

import micropolisj.foundation.map.TileConstants
import micropolisj.foundation.map.TileView
import micropolisj.foundation.view.MapSource

internal const val WIRE_ROW = 5
private const val PLANT_SIZE = 4
private const val ZONE_SIZE = 3
private const val PLANT = 2
private const val FIRST_ZONE = 10
private const val ZONES = 3

/** A coal power plant, one line to three zones side by side and bare land around them. */
private class PoweredTiles : TileView {
  private val tiles = CharArray(GOLDEN_WIDTH * GOLDEN_HEIGHT) { TileConstants.DIRT }

  init {
    building(PLANT, TileConstants.POWERPLANT, PLANT_SIZE)
    for (x in PLANT + PLANT_SIZE - 1 until FIRST_ZONE - 1) {
      tiles[WIRE_ROW * GOLDEN_WIDTH + x] = TileConstants.LHPOWER
    }
    repeat(ZONES) { building(FIRST_ZONE + it * ZONE_SIZE, TileConstants.RESCLR, ZONE_SIZE) }
  }

  private fun building(centerX: Int, center: Char, size: Int) {
    for (index in 0 until size * size) {
      val x = centerX - 1 + index % size
      val y = WIRE_ROW - 1 + index / size
      tiles[y * GOLDEN_WIDTH + x] = (center.code - size - 1 + index).toChar()
    }
  }

  override fun getWidth(): Int = GOLDEN_WIDTH

  override fun getHeight(): Int = GOLDEN_HEIGHT

  override fun getTile(xpos: Int, ypos: Int): Char = tiles[ypos * GOLDEN_WIDTH + xpos]

  override fun isTilePowered(xpos: Int, ypos: Int): Boolean = true

  override fun testBounds(xpos: Int, ypos: Int): Boolean =
    xpos in 0 until GOLDEN_WIDTH && ypos in 0 until GOLDEN_HEIGHT
}

internal fun poweredMap(events: Listeners = Listeners()): MapSource {
  val base = goldenMap(events = events)
  return MapSource(PoweredTiles(), base.overlays(), base.sprites(), base.events(), base.wind())
}
