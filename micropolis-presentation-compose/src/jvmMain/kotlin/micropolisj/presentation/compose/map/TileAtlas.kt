package micropolisj.presentation.compose.map

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asSkiaBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.IntBuffer
import micropolisj.foundation.map.TileConstants
import micropolisj.foundation.map.TileFrames
import micropolisj.presentation.client.maplook.RoadLanes
import micropolisj.presentation.client.maplook.TileTint
import micropolisj.presentation.client.maplook.TileTints
import micropolisj.presentation.compose.TileSheets
import micropolisj.presentation.compose.drawTile

/**
 * All tiles of the game in one unchangeable picture: the tile with the number n at column n % 32
 * and row n / 32, [SHEET_TILE] pixels each, recolored by the tint.
 */
internal class TileAtlas(
  frames: TileFrames,
  sheets: TileSheets,
  tint: TileTint,
  withoutCars: Boolean = false,
) {
  val image: ImageBitmap

  init {
    val rows = (frames.tileCount + COLUMNS - 1) / COLUMNS
    val bitmap = ImageBitmap(COLUMNS * SHEET_TILE, rows * SHEET_TILE)
    val pictures = picturesByNumber(frames, withoutCars)
    CanvasDrawScope().draw(
      Density(1f),
      LayoutDirection.Ltr,
      Canvas(bitmap),
      Size(bitmap.width.toFloat(), bitmap.height.toFloat()),
    ) {
      for (number in 0 until frames.tileCount) {
        val column = number % COLUMNS
        drawTile(pictures[number], frames, sheets, SHEET_TILE, column, number / COLUMNS)
      }
    }
    if (tint !== TileTints.none()) {
      recolor(bitmap, frames, tint)
    }
    // an unchangeable picture keeps its texture on the GPU instead of being uploaded every frame
    bitmap.asSkiaBitmap().setImmutable()
    image = bitmap
  }

  private fun recolor(bitmap: ImageBitmap, frames: TileFrames, tint: TileTint) {
    val skia = bitmap.asSkiaBitmap()
    val bytes = checkNotNull(skia.readPixels()) { "The atlas has no pixels" }
    // a pixel is four bytes in the order BGRA, so a little-endian int is its ARGB value
    val pixels = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN).asIntBuffer()
    val cells = cellsByNumber(frames)
    for (number in cells.indices) {
      val cell = cells[number]
      if (cell != NO_CELL) {
        recolorTile(pixels, bitmap.width, origin(number), cell, tint)
      }
    }
    check(skia.installPixels(bytes)) { "The atlas takes no pixels" }
  }

  // the tiles are opaque, so their premultiplied colors are the colors themselves
  private fun recolorTile(
    pixels: IntBuffer,
    width: Int,
    origin: IntOffset,
    cell: Int,
    tint: TileTint,
  ) {
    for (y in origin.y until origin.y + SHEET_TILE) {
      for (x in origin.x until origin.x + SHEET_TILE) {
        val argb = pixels[y * width + x]
        val color = tint.colorOf(cell, argb) and COLOR_MASK
        pixels.put(y * width + x, argb and COLOR_MASK.inv() or color)
      }
    }
  }

  // the tile whose picture each slot shows: a road with traffic shows its plain road without cars
  private fun picturesByNumber(frames: TileFrames, withoutCars: Boolean): IntArray {
    val pictures = IntArray(frames.tileCount) { it }
    if (withoutCars) {
      for (cell in 0..TileConstants.LOMASK.code) {
        val number = frames.tileNumber(cell)
        if (number in pictures.indices) {
          pictures[number] = frames.tileNumber(RoadLanes.withoutCars(cell))
        }
      }
    }
    return pictures
  }

  // the lowest cell that shows each tile, or NO_CELL for a tile that no cell shows
  private fun cellsByNumber(frames: TileFrames): IntArray {
    val cells = IntArray(frames.tileCount) { NO_CELL }
    for (cell in 0..TileConstants.LOMASK.code) {
      val number = frames.tileNumber(cell)
      if (number in cells.indices && cells[number] == NO_CELL) {
        cells[number] = cell
      }
    }
    return cells
  }

  /** The top left pixel of the tile with [number] in [image]. */
  fun origin(number: Int): IntOffset =
    IntOffset(number % COLUMNS * SHEET_TILE, number / COLUMNS * SHEET_TILE)

  companion object {
    /** The number of tiles in a row of the picture. */
    const val COLUMNS = 32

    private const val NO_CELL = -1
    private const val COLOR_MASK = 0x00FFFFFF
  }
}
