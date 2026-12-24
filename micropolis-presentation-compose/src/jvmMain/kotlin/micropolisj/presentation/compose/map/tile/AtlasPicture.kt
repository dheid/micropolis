package micropolisj.presentation.compose.map.tile

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asSkiaBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.IntBuffer
import micropolisj.foundation.map.TileFrames
import micropolisj.presentation.client.maplook.RoadLanes
import micropolisj.presentation.client.maplook.TileTint
import micropolisj.presentation.client.maplook.TileTints
import micropolisj.presentation.compose.TileSheets
import micropolisj.presentation.compose.drawTile
import micropolisj.presentation.compose.map.tile.TileAtlas.Companion.COLUMNS

private const val COLOR_MASK = 0x00FFFFFF

/**
 * A picture with [count] cells of [edge] pixels, as a [TileAtlas] places them, each drawn by
 * [drawCell] from its number, its column and its row.
 */
internal fun drawnCells(
  count: Int,
  edge: Int,
  drawCell: DrawScope.(Int, Int, Int) -> Unit,
): ImageBitmap {
  val rows = (count + COLUMNS - 1) / COLUMNS
  val bitmap = ImageBitmap(COLUMNS * edge, rows * edge)
  CanvasDrawScope().draw(
    Density(1f),
    LayoutDirection.Ltr,
    Canvas(bitmap),
    Size(bitmap.width.toFloat(), bitmap.height.toFloat()),
  ) {
    for (number in 0 until count) {
      drawCell(number, number % COLUMNS, number / COLUMNS)
    }
  }
  return bitmap
}

/** Draws the picture of a [TileAtlas] from the [sheets], with or without the cars on the roads. */
internal class AtlasPicture(
  private val frames: TileFrames,
  private val sheets: TileSheets,
  private val withoutCars: Boolean,
) {
  private val edge = sheets.tileSize

  /** The unchangeable picture of every tile in its cell, recolored by [tint]. */
  fun drawn(tint: TileTint): ImageBitmap {
    val bitmap =
      drawnCells(frames.tileCount, edge) { number, column, row ->
        drawTile(pictureOf(number), frames, sheets, edge, column, row)
      }
    if (tint !== TileTints.none()) {
      recolor(bitmap, tint)
    }
    // an unchangeable picture keeps its texture on the GPU instead of being uploaded every frame
    bitmap.asSkiaBitmap().setImmutable()
    return bitmap
  }

  private fun recolor(bitmap: ImageBitmap, tint: TileTint) {
    val skia = bitmap.asSkiaBitmap()
    val bytes = checkNotNull(skia.readPixels()) { "The atlas has no pixels" }
    // a pixel is four bytes in the order BGRA, so a little-endian int is its ARGB value
    val pixels = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN).asIntBuffer()
    for (number in 0 until frames.tileCount) {
      val origin = IntOffset(number % COLUMNS * edge, number / COLUMNS * edge)
      recolorTile(pixels, bitmap.width, origin, number, tint)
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
    for (y in origin.y until origin.y + edge) {
      for (x in origin.x until origin.x + edge) {
        val argb = pixels[y * width + x]
        val color = tint.colorOf(cell, argb) and COLOR_MASK
        pixels.put(y * width + x, argb and COLOR_MASK.inv() or color)
      }
    }
  }

  // the tile whose picture a cell shows: a road with traffic shows its plain road without cars
  private fun pictureOf(number: Int): Int =
    if (withoutCars) RoadLanes.withoutCars(number) else number
}
