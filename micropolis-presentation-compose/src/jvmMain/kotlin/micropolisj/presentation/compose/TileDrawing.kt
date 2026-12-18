package micropolisj.presentation.compose

import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import micropolisj.foundation.map.TileFrames
import micropolisj.foundation.map.TileView

/** The edge of a tile in the tile sheets, in pixels. */
private const val SHEET_TILE = 16

/**
 * Draws the tiles of the [columns] and [rows] of [tiles] [tileSize] pixels wide, the tile at column
 * 0 and row 0 at the origin of the scope. Each tile is its layers one over the other, as [frames]
 * names them; nearest neighbor sampling keeps the pixels sharp, like the Swing renderer at the same
 * size. No animation, no sprites.
 */
public fun DrawScope.drawTiles(
  tiles: TileView,
  frames: TileFrames,
  sheets: TileSheets,
  tileSize: Int,
  columns: IntRange,
  rows: IntRange,
) {
  require(tileSize >= 1) { "tileSize must be at least 1: $tileSize" }
  for (row in rows.first.coerceAtLeast(0)..rows.last.coerceAtMost(tiles.height - 1)) {
    for (column in columns.first.coerceAtLeast(0)..columns.last.coerceAtMost(tiles.width - 1)) {
      drawTile(tiles.getTile(column, row).code, frames, sheets, tileSize, column, row)
    }
  }
}

/**
 * Draws the tile with the number [tile] [tileSize] pixels wide at [column] and [row], its layers
 * one over the other, as [frames] names them.
 */
public fun DrawScope.drawTile(
  tile: Int,
  frames: TileFrames,
  sheets: TileSheets,
  tileSize: Int,
  column: Int,
  row: Int,
) {
  val target = IntSize(tileSize, tileSize)
  val source = IntSize(SHEET_TILE, SHEET_TILE)
  for (layer in frames.layersOf(tile)) {
    drawImage(
      sheets.sheet(layer.image()),
      srcOffset = IntOffset(layer.offsetX(), layer.offsetY()),
      srcSize = source,
      dstOffset = IntOffset(column * tileSize, row * tileSize),
      dstSize = target,
      filterQuality = FilterQuality.None,
    )
  }
}
