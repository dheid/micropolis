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
 * the zone filter map rejects under [filter] as bare ground, kept as pixels, and as the bytes of
 * the picture, so that a changed tile is drawn again alone instead of the whole map. [image] makes
 * the picture of them, once for all that changed since the last one.
 */
internal class MiniMapBitmap(
  city: MapSource,
  private val tiles: AnimatedTiles,
  private val images: MiniMapTileImages,
  private val filter: ZoneFilter,
) {
  private val shown = MapSource(tiles, city.overlays(), city.sprites(), city.events(), city.wind())
  private val width = tiles.width
  private val height = tiles.height
  private val pixels = IntArray(width * TILE * height * TILE)
  private val bytes = ByteArray(pixels.size * BYTES_PER_PIXEL)
  private var cached: ImageBitmap? = null

  /** Draws every tile as the map [state] shows it; true if a pixel changed. */
  fun draw(state: MapState): Boolean {
    var changed = false
    for (y in 0 until height) {
      for (x in 0 until width) {
        changed = drawCell(state, x, y) || changed
      }
    }
    return remember(changed)
  }

  /** Draws the tile at [x] and [y] again; true if a pixel changed. */
  fun draw(state: MapState, x: Int, y: Int): Boolean =
    x in 0 until width && y in 0 until height && remember(drawCell(state, x, y))

  /**
   * Draws the tiles that loop again, with the image of the current frame; true if a pixel changed.
   */
  fun drawLoops(state: MapState): Boolean {
    var changed = false
    for (y in 0 until height) {
      for (x in 0 until width) {
        if (tiles.isLooping(x, y)) {
          changed = drawCell(state, x, y) || changed
        }
      }
    }
    return remember(changed)
  }

  /** The picture of the map as it is drawn now. */
  fun image(): ImageBitmap = cached ?: makeImage().also { cached = it }

  // a picture made before a changed pixel is outdated
  private fun remember(changed: Boolean): Boolean {
    if (changed) {
      cached = null
    }
    return changed
  }

  private fun drawCell(state: MapState, x: Int, y: Int): Boolean {
    val cell = MiniMapScene.cellAt(shown, state, filter, x, y)
    val tilePixels = if (cell.isColor) null else images.of(cell.tile())
    var changed = false
    for (row in 0 until TILE) {
      for (column in 0 until TILE) {
        val index = (y * TILE + row) * width * TILE + x * TILE + column
        val pixel = tilePixels?.get(row * TILE + column) ?: cell.argb()
        if (pixels[index] != pixel) {
          pixels[index] = pixel
          storeBytes(index, pixel)
          changed = true
        }
      }
    }
    return changed
  }

  private fun makeImage(): ImageBitmap {
    val rowBytes = width * TILE * BYTES_PER_PIXEL
    val info = ImageInfo(width * TILE, height * TILE, ColorType.BGRA_8888, ColorAlphaType.PREMUL)
    return Image.makeRaster(info, bytes, rowBytes).toComposeImageBitmap()
  }

  private fun storeBytes(index: Int, pixel: Int) {
    // the order of the bytes of N32, which Skia premultiplies
    val alpha = pixel ushr ALPHA_SHIFT
    val offset = index * BYTES_PER_PIXEL
    bytes[offset] = premultiplied(pixel, 0, alpha)
    bytes[offset + 1] = premultiplied(pixel, GREEN_SHIFT, alpha)
    bytes[offset + 2] = premultiplied(pixel, RED_SHIFT, alpha)
    bytes[offset + BYTES_PER_PIXEL - 1] = alpha.toByte()
  }

  private fun premultiplied(pixel: Int, shift: Int, alpha: Int): Byte =
    ((pixel ushr shift and BYTE) * alpha / BYTE).toByte()
}
