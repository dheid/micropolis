package micropolisj.presentation.compose

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import micropolisj.foundation.map.TileFrames
import micropolisj.foundation.map.TileView
import micropolisj.presentation.client.maplook.GraphicsSet

/** The edge of a tile in the overview of a map, in pixels, as in the small map of the game. */
internal const val OVERVIEW_TILE = 3

/**
 * The map [tiles] as one picture from the sheets of [graphics], every tile scaled down to
 * [OVERVIEW_TILE] pixels.
 */
internal fun mapOverview(
  tiles: TileView,
  graphics: GraphicsSet = GraphicsSet.classic(),
): PixelGrid {
  val frames = TileFrames.load()
  val sheets = TileSheets(graphics)
  val small = mutableMapOf<Int, PixelGrid>()
  val width = tiles.width * OVERVIEW_TILE
  val height = tiles.height * OVERVIEW_TILE
  val pixels = IntArray(width * height)
  for (row in 0 until tiles.height) {
    for (column in 0 until tiles.width) {
      val picture =
        small.getOrPut(tiles.getTile(column, row).code) {
          tilePicture(tiles.getTile(column, row).code, frames, sheets)
            .scaledTo(OVERVIEW_TILE, OVERVIEW_TILE)
        }
      picture.copyInto(pixels, width, (row * width + column) * OVERVIEW_TILE)
    }
  }
  return PixelGrid(width, height, pixels)
}

/** The [tile] at its full size. */
private fun tilePicture(tile: Int, frames: TileFrames, sheets: TileSheets): PixelGrid {
  val edge = sheets.tileSize
  val picture = ImageBitmap(edge, edge)
  val size = Size(edge.toFloat(), edge.toFloat())
  CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, Canvas(picture), size) {
    drawTile(tile, frames, sheets, edge, 0, 0)
  }
  return PixelGrid(edge, edge, picture.toPixelMap().buffer)
}
