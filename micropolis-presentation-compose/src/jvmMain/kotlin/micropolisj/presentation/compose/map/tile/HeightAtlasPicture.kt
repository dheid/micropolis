package micropolisj.presentation.compose.map.tile

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asSkiaBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import micropolisj.foundation.map.TileFrame
import micropolisj.foundation.map.TileFrames
import micropolisj.presentation.client.maplook.light.ShapedLight
import micropolisj.presentation.client.maplook.light.TileHeights
import micropolisj.presentation.compose.TileSheets
import micropolisj.presentation.compose.drawCell

/**
 * Draws the heights of all tiles from the height pictures of the [sheets]. A sheet without one has
 * the height of its tile everywhere, as the shadows of the classic mode do.
 */
internal class HeightAtlasPicture(
  private val frames: TileFrames,
  private val sheets: TileSheets,
) {
  private val edge = sheets.tileSize
  private val pictures =
    (0 until frames.tileCount)
      .flatMap { number -> frames.layersOf(number).map(TileFrame::image) }
      .distinct()
      .mapNotNull { name -> sheets.heights(name)?.let { name to it } }
      .toMap()

  /** The unchangeable picture of the heights of every tile in its cell, or none without heights. */
  fun drawn(): ImageBitmap? {
    if (pictures.isEmpty()) return null
    val bitmap =
      drawnCells(frames.tileCount, edge) { number, column, row ->
        for (layer in frames.layersOf(number)) {
          val heights = pictures[layer.image()]
          if (heights == null) {
            drawLevel(number, column, row)
          } else {
            drawCell(heights, layer, edge, column, row)
          }
        }
      }
    bitmap.asSkiaBitmap().setImmutable()
    return bitmap
  }

  // a block as high and as deep as the tile says
  private fun DrawScope.drawLevel(number: Int, column: Int, row: Int) {
    val height = ShapedLight.pixelsOf(TileHeights.heightOf(number), edge)
    drawRect(
      Color(red = height, green = height, blue = 0),
      topLeft = Offset((column * edge).toFloat(), (row * edge).toFloat()),
      size = Size(edge.toFloat(), edge.toFloat()),
    )
  }
}
