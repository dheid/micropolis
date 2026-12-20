package micropolisj.presentation.compose.map

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asSkiaBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import micropolisj.foundation.map.TileFrames
import micropolisj.presentation.compose.TileSheets
import micropolisj.presentation.compose.drawTile

/**
 * All tiles of the game in one unchangeable picture: the tile with the number n at column n % 32
 * and row n / 32, [SHEET_TILE] pixels each.
 */
internal class TileAtlas(frames: TileFrames, sheets: TileSheets) {
  val image: ImageBitmap

  init {
    val rows = (frames.tileCount + COLUMNS - 1) / COLUMNS
    val bitmap = ImageBitmap(COLUMNS * SHEET_TILE, rows * SHEET_TILE)
    CanvasDrawScope().draw(
      Density(1f),
      LayoutDirection.Ltr,
      Canvas(bitmap),
      Size(bitmap.width.toFloat(), bitmap.height.toFloat()),
    ) {
      for (number in 0 until frames.tileCount) {
        drawTile(number, frames, sheets, SHEET_TILE, number % COLUMNS, number / COLUMNS)
      }
    }
    // an unchangeable picture keeps its texture on the GPU instead of being uploaded every frame
    bitmap.asSkiaBitmap().setImmutable()
    image = bitmap
  }

  /** The top left pixel of the tile with [number] in [image]. */
  fun origin(number: Int): IntOffset =
    IntOffset(number % COLUMNS * SHEET_TILE, number / COLUMNS * SHEET_TILE)

  companion object {
    /** The number of tiles in a row of the picture. */
    const val COLUMNS = 32
  }
}
