package micropolisj.presentation.compose.minimap

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import micropolisj.foundation.map.MapState
import micropolisj.foundation.view.MapSource
import micropolisj.foundation.view.ZoneFilter
import micropolisj.presentation.client.map.AnimatedTiles
import micropolisj.presentation.client.minimap.MiniMapScene
import org.jetbrains.skia.ColorAlphaType
import org.jetbrains.skia.ColorType
import org.jetbrains.skia.Image
import org.jetbrains.skia.ImageInfo

private const val TILE = MiniMapScene.TILE_SIZE
private const val BYTES_PER_PIXEL = 4
private const val ALPHA_SHIFT = 24
private const val RED_SHIFT = 16
private const val GREEN_SHIFT = 8
private const val BYTE = 0xFF

/**
 * The tiles of [city], as [tiles] animates them, on the small map, three pixels each, with those
 * the zone filter map rejects under [filter] as bare ground, kept as pixels so that a changed tile
 * is drawn again alone instead of the whole map. [image] makes the picture of them, once for all
 * that changed since the last one.
 */
internal class MiniMapBitmap(
  city: MapSource,
  private val tiles: AnimatedTiles,
  private val images: MiniMapTileImages,
  private val filter: ZoneFilter,
) {
  private val shown = MapSource(tiles, city.overlays(), city.sprites(), city.events())
  private val width = tiles.width
  private val height = tiles.height
  private val pixels = IntArray(width * TILE * height * TILE)
  private var cached: ImageBitmap? = null

  /** Draws every tile as the map [state] shows it. */
  fun draw(state: MapState) {
    for (y in 0 until height) {
      for (x in 0 until width) {
        drawCell(state, x, y)
      }
    }
    cached = null
  }

  /** Draws the tile at [x] and [y] again. */
  fun draw(state: MapState, x: Int, y: Int) {
    if (x in 0 until width && y in 0 until height) {
      drawCell(state, x, y)
      cached = null
    }
  }

  /** Draws the tiles that loop again, with the image of the current frame. */
  fun drawLoops(state: MapState) {
    for (y in 0 until height) {
      for (x in 0 until width) {
        if (tiles.isLooping(x, y)) {
          drawCell(state, x, y)
        }
      }
    }
    cached = null
  }

  /** The picture of the map as it is drawn now. */
  fun image(): ImageBitmap = cached ?: makeImage().also { cached = it }

  private fun drawCell(state: MapState, x: Int, y: Int) {
    val cell = MiniMapScene.cellAt(shown, state, filter, x, y)
    val tilePixels = if (cell.isColor) null else images.of(cell.tile())
    for (row in 0 until TILE) {
      for (column in 0 until TILE) {
        pixels[(y * TILE + row) * width * TILE + x * TILE + column] =
          tilePixels?.get(row * TILE + column) ?: cell.argb()
      }
    }
  }

  private fun makeImage(): ImageBitmap {
    val rowBytes = width * TILE * BYTES_PER_PIXEL
    val bytes = ByteArray(pixels.size * BYTES_PER_PIXEL)
    for ((index, pixel) in pixels.withIndex()) {
      // the order of the bytes of N32, which Skia premultiplies
      val alpha = pixel ushr ALPHA_SHIFT
      bytes[index * BYTES_PER_PIXEL] = premultiplied(pixel, 0, alpha)
      bytes[index * BYTES_PER_PIXEL + 1] = premultiplied(pixel, GREEN_SHIFT, alpha)
      bytes[index * BYTES_PER_PIXEL + 2] = premultiplied(pixel, RED_SHIFT, alpha)
      bytes[index * BYTES_PER_PIXEL + BYTES_PER_PIXEL - 1] = alpha.toByte()
    }
    val info = ImageInfo(width * TILE, height * TILE, ColorType.BGRA_8888, ColorAlphaType.PREMUL)
    return Image.makeRaster(info, bytes, rowBytes).toComposeImageBitmap()
  }

  private fun premultiplied(pixel: Int, shift: Int, alpha: Int): Byte =
    ((pixel ushr shift and BYTE) * alpha / BYTE).toByte()
}
