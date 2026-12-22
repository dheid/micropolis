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
import micropolisj.presentation.compose.GamePicture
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
internal class GhostTiles(private val frames: TileFrames, val sheets: TileSheets) {
  private val tiles = mutableMapOf<Int, GamePicture>()

  /** The picture of the tile [cell]. */
  fun of(cell: Int): GamePicture =
    tiles.getOrPut(frames.tileNumber(cell)) {
      val edge = sheets.tileSize
      val image = ImageBitmap(edge, edge)
      CanvasDrawScope().draw(
        Density(1f),
        LayoutDirection.Ltr,
        Canvas(image),
        Size(edge.toFloat(), edge.toFloat()),
      ) {
        drawTile(cell, frames, sheets, edge, 0, 0)
      }
      GamePicture(image, edge, sheets.set.isAveraged)
    }
}
