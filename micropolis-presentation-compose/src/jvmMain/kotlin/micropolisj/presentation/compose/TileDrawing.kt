package micropolisj.presentation.compose

import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import micropolisj.foundation.map.TileFrame
import micropolisj.foundation.map.TileFrames
import micropolisj.foundation.map.TileView
import micropolisj.presentation.client.maplook.GraphicsSet

/**
 * Draws the tiles of the [columns] and [rows] of [tiles] [tileSize] pixels wide, the tile at column
 * 0 and row 0 at the origin of the scope. Each tile is its layers one over the other, as [frames]
 * names them; nearest neighbor sampling keeps the pixels sharp, like the Swing renderer at the same
 * size, and a sheet with more pixels than [tileSize] is averaged. No animation, no sprites.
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
  for (layer in frames.layersOf(tile)) {
    val sheet = sheets.sheet(layer.image()).shownAt(tileSize.toDouble())
    drawCell(sheet, layer, tileSize, column, row)
  }
}

/** Draws the cell of [layer] in [sheet] at [column] and [row] of tiles [tileSize] pixels large. */
internal fun DrawScope.drawCell(
  sheet: GamePicture,
  layer: TileFrame,
  tileSize: Int,
  column: Int,
  row: Int,
) {
  drawImage(
    sheet.image,
    srcOffset = sheet.cellAt(layer),
    srcSize = IntSize(sheet.tileSize, sheet.tileSize),
    dstOffset = IntOffset(column * tileSize, row * tileSize),
    dstSize = IntSize(tileSize, tileSize),
    filterQuality = FilterQuality.None,
  )
}

/** Where the cell of [layer], which the recipe counts in classic pixels, starts in this sheet. */
internal fun GamePicture.cellAt(layer: TileFrame): IntOffset =
  IntOffset(
    layer.offsetX() * tileSize / GraphicsSet.CLASSIC_TILE,
    layer.offsetY() * tileSize / GraphicsSet.CLASSIC_TILE,
  )
