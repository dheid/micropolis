package micropolisj.presentation.compose.minimap

import androidx.compose.ui.graphics.asSkiaBitmap
import micropolisj.foundation.map.TileFrames
import micropolisj.presentation.client.maplook.GraphicsSet
import micropolisj.presentation.client.minimap.MiniMapScene
import micropolisj.presentation.compose.loadGameImage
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
private const val SHEET_TILE = 16
private const val BYTES_PER_PIXEL = 4
private val NEAREST = FilterMipmap(FilterMode.NEAREST, MipmapMode.NONE)

/**
 * The tiles at the size of the small map, each made once: the layers of a tile are scaled to three
 * pixels with Skia's nearest neighbor sampling and drawn one over the other.
 */
internal class MiniMapTileImages(
  private val frames: TileFrames,
  private val set: GraphicsSet = GraphicsSet.classic(),
) {
  private val images = arrayOfNulls<IntArray>(frames.tileCount)
  private val sheets = mutableMapOf<String, Image>()

  /** The pixels of the tile with the number [tile], row by row, as ARGB. */
  fun of(tile: Int): IntArray {
    val number = frames.tileNumber(tile)
    return images[number] ?: make(tile).also { images[number] = it }
  }

  private fun make(tile: Int): IntArray {
    // unpremultiplied BGRA keeps the transparency of the layers and reads as ARGB
    val info = ImageInfo(TILE, TILE, ColorType.BGRA_8888, ColorAlphaType.UNPREMUL)
    val bitmap = Bitmap()
    bitmap.allocPixels(info)
    Canvas(bitmap).use { canvas ->
      for (layer in frames.layersOf(tile)) {
        val x = layer.offsetX().toFloat()
        val y = layer.offsetY().toFloat()
        canvas.drawImageRect(
          sheet(layer.image()),
          Rect.makeXYWH(x, y, SHEET_TILE.toFloat(), SHEET_TILE.toFloat()),
          Rect.makeWH(TILE.toFloat(), TILE.toFloat()),
          NEAREST,
          null,
          true,
        )
      }
    }
    val bytes = checkNotNull(bitmap.readPixels(info, TILE * BYTES_PER_PIXEL)) { "tile $tile" }
    bitmap.close()
    return IntArray(TILE * TILE) { argb(bytes, it * BYTES_PER_PIXEL) }
  }

  private fun sheet(name: String): Image =
    sheets.getOrPut(name) {
      Image.makeFromBitmap(loadGameImage(set, "tiles", "$name.png").asSkiaBitmap())
    }
}

private fun argb(bgra: ByteArray, at: Int): Int =
  (bgra[at + 3].toInt() and 0xFF shl 24) or
    (bgra[at + 2].toInt() and 0xFF shl 16) or
    (bgra[at + 1].toInt() and 0xFF shl 8) or
    (bgra[at].toInt() and 0xFF)
