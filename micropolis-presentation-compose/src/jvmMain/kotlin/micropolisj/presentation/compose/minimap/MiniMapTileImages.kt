package micropolisj.presentation.compose.minimap

import androidx.compose.ui.graphics.asSkiaBitmap
import micropolisj.foundation.map.TileConstants
import micropolisj.foundation.map.TileFrames
import micropolisj.presentation.client.maplook.GraphicsSet
import micropolisj.presentation.client.minimap.MiniMapScene
import micropolisj.presentation.compose.GamePicture
import micropolisj.presentation.compose.PixelGrid
import micropolisj.presentation.compose.cellAt
import micropolisj.presentation.compose.loadGamePicture
import org.jetbrains.skia.Bitmap
import org.jetbrains.skia.Canvas
import org.jetbrains.skia.ColorAlphaType
import org.jetbrains.skia.ColorType
import org.jetbrains.skia.FilterMipmap
import org.jetbrains.skia.FilterMode
import org.jetbrains.skia.Image
import org.jetbrains.skia.ImageInfo
import org.jetbrains.skia.MipmapMode
import org.jetbrains.skia.Rect

private const val TILE = MiniMapScene.TILE_SIZE
private const val BYTES_PER_PIXEL = 4
private val NEAREST = FilterMipmap(FilterMode.NEAREST, MipmapMode.NONE)

/**
 * The tiles at the size of the small map, each made once from the sheets of the [set]. Unless the
 * colors are mixed ([isMixed], in the modern mode), it scales the layers of a tile to three pixels
 * with Skia's nearest neighbor sampling, as the original look. Mixed, it takes the mean color of
 * what each pixel covers ([PixelGrid]), so that woods, roofs and roads stay readable.
 */
internal class MiniMapTileImages(
  private val frames: TileFrames,
  private val set: GraphicsSet = GraphicsSet.classic(),
  private val isMixed: Boolean = set == GraphicsSet.modern(),
) {
  private val images = arrayOfNulls<IntArray>(frames.tileCount)
  private val sheets = mutableMapOf<String, Sheet>()

  /** The pixels of the tile with the number [tile], row by row, as ARGB. */
  fun of(tile: Int): IntArray {
    val number = frames.tileNumber(tile)
    if (number >= images.size) {
      return of(TileConstants.DIRT.code)
    }
    return images[number] ?: make(tile).also { images[number] = it }
  }

  private fun make(tile: Int): IntArray {
    if (!isMixed) return draw(tile, TILE)
    val edge = set.tileSize
    val small = PixelGrid(edge, edge, draw(tile, edge)).scaledTo(TILE, TILE)
    return IntArray(TILE * TILE).also { small.copyInto(it, TILE, 0) }
  }

  /** The layers of the [tile] one over the other, [size] pixels wide. */
  private fun draw(tile: Int, size: Int): IntArray {
    // unpremultiplied BGRA keeps the transparency of the layers and reads as ARGB
    val info = ImageInfo(size, size, ColorType.BGRA_8888, ColorAlphaType.UNPREMUL)
    val bitmap = Bitmap()
    bitmap.allocPixels(info)
    Canvas(bitmap).use { canvas ->
      for (layer in frames.layersOf(tile)) {
        val sheet = sheet(layer.image())
        val cell = sheet.picture.cellAt(layer)
        val edge = sheet.picture.tileSize.toFloat()
        canvas.drawImageRect(
          sheet.image,
          Rect.makeXYWH(cell.x.toFloat(), cell.y.toFloat(), edge, edge),
          Rect.makeWH(size.toFloat(), size.toFloat()),
          NEAREST,
          null,
          true,
        )
      }
    }
    val bytes = checkNotNull(bitmap.readPixels(info, size * BYTES_PER_PIXEL)) { "tile $tile" }
    bitmap.close()
    return IntArray(size * size) { argb(bytes, it * BYTES_PER_PIXEL) }
  }

  private fun sheet(name: String): Sheet =
    sheets.getOrPut(name) { Sheet(loadGamePicture(set, "tiles", "$name.png")) }

  /** A sheet as Skia draws it, made once. */
  private class Sheet(val picture: GamePicture) {
    val image: Image = Image.makeFromBitmap(picture.image.asSkiaBitmap())
  }
}

private fun argb(bgra: ByteArray, at: Int): Int =
  (bgra[at + 3].toInt() and 0xFF shl 24) or
    (bgra[at + 2].toInt() and 0xFF shl 16) or
    (bgra[at + 1].toInt() and 0xFF shl 8) or
    (bgra[at].toInt() and 0xFF)
