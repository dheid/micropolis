package micropolisj.presentation.compose.effect

import micropolisj.presentation.client.map.AnimatedTiles
import micropolisj.presentation.client.map.MapMotion
import micropolisj.presentation.client.maplook.terrain.GroundVariation
import org.jetbrains.skia.ColorAlphaType
import org.jetbrains.skia.ColorType
import org.jetbrains.skia.Image
import org.jetbrains.skia.ImageInfo

/**
 * Which place of the map is natural ground (`GroundVariation`) or, with another [maskOf], water
 * (`WaterMirror`), as a picture of one pixel per tile for a shader: 255 where [maskOf] says so, 0
 * elsewhere, in the alpha of the pixel (white, premultiplied). The tiles are read when the shader
 * asks for the first picture, so that a mask whose effect is off costs nothing. From then on a
 * changed tile writes its own byte only; the picture is made anew when the shader next asks for it,
 * and not before.
 */
internal class GroundMask(
  private val tiles: AnimatedTiles,
  private val motion: MapMotion,
  private val maskOf: (Int) -> Int = GroundVariation::maskOf,
) {
  private val width = tiles.width
  private val height = tiles.height
  private val bytes = ByteArray(width * height)
  private var picture: Image? = null
  private var shown = ByteArray(bytes.size * Int.SIZE_BYTES)
  private var spare = ByteArray(bytes.size * Int.SIZE_BYTES)
  private var isStale = true

  /** Whether [bytes] holds the tiles, which it does from the first picture on. */
  private var isFilled = false

  /** Reads the tile at [x] and [y] anew; before the first picture there is nothing to keep. */
  fun mark(x: Int, y: Int) {
    if (!isFilled || x !in 0 until width || y !in 0 until height) return
    val mask = maskOf(motion.shownTile(tiles, x, y)).toByte()
    val at = y * width + x
    if (bytes[at] != mask) {
      bytes[at] = mask
      isStale = true
    }
  }

  /** Reads every tile anew; before the first picture there is nothing to keep. */
  fun markAll() {
    if (!isFilled) return
    for (y in 0 until height) {
      for (x in 0 until width) {
        mark(x, y)
      }
    }
    isStale = true
  }

  /** The picture; the same object as long as no tile changed its kind of ground. */
  fun picture(): Image {
    if (!isFilled) {
      isFilled = true
      markAll()
    }
    val current = picture
    if (current != null && !isStale) {
      return current
    }
    current?.close()
    val info = ImageInfo(width, height, ColorType.BGRA_8888, ColorAlphaType.PREMUL)
    val made = Image.makeRaster(info, pixels(), width * Int.SIZE_BYTES)
    picture = made

    isStale = false
    return made
  }

  // a premultiplied pixel of the same value in every byte: white with the alpha of the mask
  private fun pixels(): ByteArray {
    // the bitmap reads this array, which the next picture must not overwrite: it swaps with spare
    val pixels = spare
    spare = shown
    shown = pixels
    for (at in bytes.indices) {
      pixels[at * Int.SIZE_BYTES + 3] = bytes[at]
    }
    return pixels
  }

  /** Frees the picture. */
  fun release() {
    picture?.close()
    picture = null
    isStale = true
  }
}
