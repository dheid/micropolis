package micropolisj.presentation.compose.map

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import micropolisj.foundation.map.TileView
import micropolisj.presentation.client.maplook.StillPlume
import micropolisj.presentation.client.maplook.motion.ChimneyTiles

private const val OPAQUE = 255f

/** The part of a puff that is drawn a second time, so that its rim is softer than its middle. */
private const val CORE = 0.65f

private val SMOKE = Color(0xFF000000L or StillPlume.RGB.toLong())

private val PUFF_COLORS =
  Array(StillPlume.size()) { SMOKE.copy(alpha = StillPlume.puff(it).alpha() / OPAQUE / 2) }

/**
 * Draws the [StillPlume] of each chimney that smokes, on a map with tiles [tileSize] large, for the
 * tiles [columns] by [rows] and those just outside whose plume reaches in. [rowOffset] moves a row
 * sideways in an earthquake. A chimney whose [hasMovingSmoke] shows keeps without a plume. It
 * allocates nothing for a tile.
 */
internal fun DrawScope.drawStillPlumes(
  tiles: TileView,
  tileSize: Int,
  columns: IntRange,
  rows: IntRange,
  rowOffset: (Int) -> Int,
  hasMovingSmoke: (Int, Int) -> Boolean,
) {
  // a plume rises two rows up and drifts one column to the right of its tile
  val lastRow = minOf(rows.last + 2, tiles.height - 1)
  val lastColumn = minOf(columns.last, tiles.width - 1)
  for (y in maxOf(rows.first, 0)..lastRow) {
    for (x in maxOf(columns.first - 1, 0)..lastColumn) {
      if (ChimneyTiles.smokes(tiles, x, y) && !hasMovingSmoke(x, y)) {
        drawPlume((x * tileSize + rowOffset(y)).toFloat(), (y * tileSize).toFloat(), tileSize)
      }
    }
  }
}

private fun DrawScope.drawPlume(left: Float, top: Float, tileSize: Int) {
  for (index in PUFF_COLORS.indices) {
    val puff = StillPlume.puff(index)
    val center = Offset(left + puff.centerX() * tileSize, top + puff.centerY() * tileSize)
    val radius = puff.diameter() * tileSize / 2
    drawCircle(PUFF_COLORS[index], radius, center)
    drawCircle(PUFF_COLORS[index], radius * CORE, center)
  }
}
