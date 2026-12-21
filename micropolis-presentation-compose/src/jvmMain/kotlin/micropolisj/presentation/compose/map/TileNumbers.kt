package micropolisj.presentation.compose.map

import micropolisj.foundation.map.TileFrames
import micropolisj.presentation.client.map.AnimatedTiles
import micropolisj.presentation.client.map.MapMotion
import micropolisj.presentation.client.maplook.WaterShimmer
import micropolisj.presentation.client.maplook.terrain.FrameBlend
import micropolisj.presentation.client.maplook.terrain.Surf
import micropolisj.presentation.client.maplook.terrain.TreeSway
import org.jetbrains.skia.Bitmap
import org.jetbrains.skia.ColorAlphaType
import org.jetbrains.skia.ColorType
import org.jetbrains.skia.ImageInfo

/**
 * The number of the tile the map shows at each place, as a picture of one pixel per tile for the
 * tile shader: the low byte of the number in red, the high byte in green, the kind of its surface
 * (`WaterShimmer`) in blue. With [followers] the picture holds, instead of the tile, the image that
 * follows it in its loop if it blends (`FrameBlend`), else the tile itself, and no surface.
 */
internal class TileNumbers(
  private val tiles: AnimatedTiles,
  private val motion: MapMotion,
  private val frames: TileFrames,
  private val followers: Boolean = false,
) {
  private val width = tiles.width
  private val height = tiles.height
  private var shown = ByteArray(width * height * BYTES_PER_PIXEL)
  private var next = ByteArray(width * height * BYTES_PER_PIXEL)
  private var picture: Bitmap? = null
  private var pictureVersion = 0

  /**
   * The picture of the tiles as they are at [version]; the same object as long as no number
   * changed.
   */
  fun picture(version: Int): Bitmap {
    val current = picture
    if (current != null && version == pictureVersion) {
      return current
    }
    pictureVersion = version
    fillNext()
    if (current != null && next.contentEquals(shown)) {
      return current
    }
    val swapped = shown
    shown = next
    next = swapped
    current?.close()
    val info = ImageInfo(width, height, ColorType.BGRA_8888, ColorAlphaType.PREMUL)
    val bytes = shown
    val rowBytes = width * BYTES_PER_PIXEL
    val made =
      Bitmap().apply {
        installPixels(info, bytes, rowBytes)
        setImmutable()
      }
    picture = made
    return made
  }

  // the kind of surface the shader moves: water, woods or a shore
  private fun surfaceOf(cell: Int): Int =
    WaterShimmer.surfaceOf(cell).takeIf { it != WaterShimmer.NONE }
      ?: TreeSway.surfaceOf(cell).takeIf { it != WaterShimmer.NONE }
      ?: Surf.surfaceOf(cell)

  private companion object {
    const val BYTES_PER_PIXEL = 4
    const val BYTE_MASK = 0xff
    const val BYTE_BITS = 8
  }

  /** Frees the picture. */
  fun release() {
    picture?.close()
    picture = null
  }

  // a plain loop, because it runs for every place of the map after each change
  private fun fillNext() {
    var at = 0
    for (y in 0 until height) {
      for (x in 0 until width) {
        val cell = motion.shownTile(tiles, x, y)
        val number = frames.tileNumber(if (followers) FrameBlend.follower(cell) else cell)
        next[at] = (if (followers) WaterShimmer.NONE else surfaceOf(cell)).toByte()
        next[at + 1] = (number shr BYTE_BITS).toByte()
        next[at + 2] = (number and BYTE_MASK).toByte()
        next[at + 3] = BYTE_MASK.toByte()
        at += BYTES_PER_PIXEL
      }
    }
  }
}
