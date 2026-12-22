package micropolisj.presentation.compose.map.tile

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asSkiaBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection

/**
 * One picture of a map of [columns] by [rows] tiles, each as large as in the [atlas] it is drawn
 * from, and its [chunks]. The picture takes memory only once something is drawn into it, because
 * the tile shader needs none.
 */
internal class MapPicture(
  private val columns: Int,
  private val rows: Int,
  private val atlas: TileAtlas,
) {
  /** The edge of a tile, in pixels. */
  val tileSize: Int = atlas.tileSize

  private val width = columns * tileSize
  private val height = rows * tileSize
  private val chunkPixels = CHUNK_TILES * tileSize

  /** How many chunks lie side by side. */
  val chunkColumns: Int = (columns + CHUNK_TILES - 1) / CHUNK_TILES
  private val chunkRows = (rows + CHUNK_TILES - 1) / CHUNK_TILES

  private val pixels = lazy(LazyThreadSafetyMode.NONE) { ImageBitmap(width, height) }
  private val canvas by lazy(LazyThreadSafetyMode.NONE) { Canvas(image) }
  private val scope = CanvasDrawScope()

  /** The picture of all tiles, which the chunks copy. */
  val image: ImageBitmap by pixels

  /** The parts of the picture, row by row. */
  val chunks: List<MapChunk> =
    (0 until chunkRows).flatMap { row ->
      (0 until chunkColumns).map { column ->
        MapChunk(
          IntRect(
            column * chunkPixels,
            row * chunkPixels,
            minOf((column + 1) * chunkPixels, width),
            minOf((row + 1) * chunkPixels, height),
          ),
          width,
          height,
        )
      }
    }

  fun chunkColumnOf(pixel: Int): Int = (pixel / chunkPixels).coerceIn(0, chunkColumns - 1)

  fun chunkRowOf(pixel: Int): Int = (pixel / chunkPixels).coerceIn(0, chunkRows - 1)

  /** Calls [draw] with a scope that draws into the picture. */
  fun change(draw: DrawScope.() -> Unit) {
    scope.draw(
      Density(1f),
      LayoutDirection.Ltr,
      canvas,
      Size(width.toFloat(), height.toFloat()),
      draw,
    )
  }

  /** Draws the cell [number] of the atlas at the place [x] and [y] of the map. */
  fun DrawScope.drawCell(number: Int, x: Int, y: Int) {
    drawImage(
      atlas.image,
      srcOffset = atlas.origin(number),
      srcSize = IntSize(tileSize, tileSize),
      dstOffset = IntOffset(x * tileSize, y * tileSize),
      dstSize = IntSize(tileSize, tileSize),
      filterQuality = FilterQuality.None,
    )
  }

  /**
   * The tile at [x] and [y] changed: so did the chunks that hold it, or the pixel beside it that
   * smooth scaling mixes with it.
   */
  fun changedTile(x: Int, y: Int) {
    val left = x * tileSize
    val top = y * tileSize
    for (row in chunkRowOf(top - 1)..chunkRowOf(top + tileSize)) {
      for (column in chunkColumnOf(left - 1)..chunkColumnOf(left + tileSize)) {
        chunks[row * chunkColumns + column].changed()
      }
    }
  }

  /** Frees the copies of the chunks; the next frame that needs one makes it again. */
  fun release() {
    chunks.forEach(MapChunk::release)
  }

  /** Frees all pictures at once instead of when the collector finds them; this one is done. */
  fun close() {
    release()
    if (pixels.isInitialized()) {
      image.asSkiaBitmap().close()
    }
  }
}
