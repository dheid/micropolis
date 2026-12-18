package micropolisj.presentation.compose.map

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import micropolisj.foundation.map.TileFrames
import micropolisj.presentation.compose.TileSheets
import micropolisj.presentation.compose.drawTile

/** How opaque a planned tile is drawn, of 255. */
private const val GHOST_OPACITY = 0xA0
private const val MAX_CHANNEL = 255f

// luma of ITU-R BT.601, the brightness the eye sees
private const val RED_LUMA = 0.299f
private const val GREEN_LUMA = 0.587f
private const val BLUE_LUMA = 0.114f

/** Draws a tile gray and partly transparent, so that the tile built there shows through. */
internal val GHOST: ColorFilter =
  ColorFilter.colorMatrix(
    ColorMatrix(
      floatArrayOf(
        RED_LUMA,
        GREEN_LUMA,
        BLUE_LUMA,
        0f,
        0f,
        RED_LUMA,
        GREEN_LUMA,
        BLUE_LUMA,
        0f,
        0f,
        RED_LUMA,
        GREEN_LUMA,
        BLUE_LUMA,
        0f,
        0f,
        0f,
        0f,
        0f,
        GHOST_OPACITY / MAX_CHANNEL,
        0f,
      )
    )
  )

/**
 * The tiles of the tile sheets, each with all its layers in one picture, so that a planned tile is
 * grayed as a whole and not layer by layer. Each is made once, when it is first planned.
 */
internal class GhostTiles(private val frames: TileFrames, private val sheets: TileSheets) {
  private val tiles = mutableMapOf<Int, ImageBitmap>()

  /** The picture of the tile [cell], [SHEET_TILE] pixels large. */
  fun of(cell: Int): ImageBitmap =
    tiles.getOrPut(frames.tileNumber(cell)) {
      val image = ImageBitmap(SHEET_TILE, SHEET_TILE)
      CanvasDrawScope().draw(
        Density(1f),
        LayoutDirection.Ltr,
        Canvas(image),
        Size(SHEET_TILE.toFloat(), SHEET_TILE.toFloat()),
      ) {
        drawTile(cell, frames, sheets, SHEET_TILE, 0, 0)
      }
      image
    }
}
