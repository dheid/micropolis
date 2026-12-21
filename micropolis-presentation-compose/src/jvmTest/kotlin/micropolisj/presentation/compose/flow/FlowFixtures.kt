package micropolisj.presentation.compose.flow

import micropolisj.foundation.map.TileConstants
import micropolisj.foundation.map.TileView
import micropolisj.foundation.view.OverlayView

internal const val FLOW_COLUMNS = 24
internal const val FLOW_ROWS = 16
internal const val ROAD_ROW = 8
internal const val ROAD_COLUMN = 12

/** A horizontal road along [ROAD_ROW] and a vertical one along [ROAD_COLUMN], on bare ground. */
internal class Crossroads : TileView {
  override fun getWidth(): Int = FLOW_COLUMNS

  override fun getHeight(): Int = FLOW_ROWS

  override fun getTile(xpos: Int, ypos: Int): Char =
    when {
      xpos == ROAD_COLUMN && ypos == ROAD_ROW -> TileConstants.INTERSECTION
      ypos == ROAD_ROW -> TileConstants.ROADS
      xpos == ROAD_COLUMN -> (TileConstants.ROADS + 1)
      else -> TileConstants.DIRT
    }

  override fun isTilePowered(xpos: Int, ypos: Int): Boolean = false

  override fun testBounds(xpos: Int, ypos: Int): Boolean =
    xpos in 0 until FLOW_COLUMNS && ypos in 0 until FLOW_ROWS
}

/** A traffic density that is [value] everywhere. */
internal class SameDensity(private val value: Int) : OverlayView {
  override fun getCellSize(): Int = 1

  override fun getColumns(): Int = FLOW_COLUMNS

  override fun getRows(): Int = FLOW_ROWS

  override fun cellAt(column: Int, row: Int): Int = value

  override fun valueAt(xpos: Int, ypos: Int): Int = value
}
