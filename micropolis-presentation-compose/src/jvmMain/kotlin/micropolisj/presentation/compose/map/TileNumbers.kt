package micropolisj.presentation.compose.map

import micropolisj.foundation.map.TileConstants.isZoneCenter
import micropolisj.foundation.map.TileFrames
import micropolisj.presentation.client.map.AnimatedTiles
import micropolisj.presentation.client.map.MapMotion
import micropolisj.presentation.client.map.PlaceSet
import micropolisj.presentation.client.maplook.RotorSpin
import micropolisj.presentation.client.maplook.WaterShimmer
import micropolisj.presentation.client.maplook.terrain.Surf
import micropolisj.presentation.client.maplook.terrain.TreeSway
import org.jetbrains.skia.Bitmap
import org.jetbrains.skia.ColorAlphaType
import org.jetbrains.skia.ColorType
import org.jetbrains.skia.ImageInfo

/**
 * The number of the tile the map shows at each place, as a picture of one pixel per tile for the
 * tile shader: the low byte of the number in red, the high one in green, the kind of its surface
 * (`WaterShimmer`) in blue. A place with a loop holds the tile the city placed there and, above the
 * kind of surface in blue, its phase plus one (`AnimatedTiles.phaseAt`): the shader finds the image
 * itself in the table of the loops (`MapScaling.kt`), so that the next image of the loops changes
 * no pixel.
 *
 * A changed tile writes its own pixel only ([mark]). Without a mark a place can change only if it
 * holds the center of a zone, which shows the bolt while it has no power: the next picture reads
 * those places again. The picture is made anew when the shader next asks for it and a pixel
 * differs, and not before.
 */
internal class TileNumbers(
  private val tiles: AnimatedTiles,
  private val motion: MapMotion,
  private val frames: TileFrames,
) {
  private val width = tiles.width
  private val height = tiles.height
  private val bytes = ByteArray(width * height * BYTES_PER_PIXEL)

  /** The places that may change without a mark: the centers of the zones. */
  private val changing = PlaceSet(width * height)
  private var picture: Bitmap? = null
  private var pictureVersion = 0
  private var isFilled = false
  private var isStale = true

  /** Whether powered wind power plants show their tower; [markAll] after a change. */
  var showsTowers = false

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
    if (isFilled) {
      changing.forEach(::read)
    } else {
      isFilled = true
      markAll()
    }
    if (current != null && !isStale) {
      return current
    }
    current?.close()
    val info = ImageInfo(width, height, ColorType.BGRA_8888, ColorAlphaType.PREMUL)
    val rowBytes = width * BYTES_PER_PIXEL
    val made =
      Bitmap().apply {
        // copies the bytes, so that they may change under the picture afterwards
        installPixels(info, bytes, rowBytes)
        setImmutable()
      }
    picture = made
    isStale = false
    return made
  }

  /** Reads the tile at [x] and [y] anew; before the first picture there is nothing to keep. */
  fun mark(x: Int, y: Int) {
    if (!isFilled) {
      return
    }
    val place = y * width + x
    changing.set(place, isZoneCenter(tiles.getPlacedTile(x, y).code))
    read(place)
  }

  /** Reads every tile anew. */
  fun markAll() {
    for (y in 0 until height) {
      for (x in 0 until width) {
        mark(x, y)
      }
    }
  }

  private fun read(place: Int) {
    val x = place % width
    val y = place / width
    val cell = motion.shownTile(tiles, x, y)
    // the bolt of a zone without power takes the place of a loop
    val loops = tiles.isLooping(x, y) && cell == tiles.getTile(x, y).code
    val shown =
      when {
        loops -> tiles.getPlacedTile(x, y).code
        showsTowers -> RotorSpin.shownTile(cell, tiles.isTilePowered(x, y))
        else -> cell
      }
    val number = frames.tileNumber(shown)
    val phase = if (loops) tiles.phaseAt(x, y) + 1 else 0
    val at = place * BYTES_PER_PIXEL
    write(at, surfaceOf(cell) + phase * PHASE_STEP)
    write(at + 1, number shr BYTE_BITS)
    write(at + 2, number and BYTE_MASK)
    write(at + 3, BYTE_MASK)
  }

  private fun write(at: Int, value: Int) {
    val byte = value.toByte()
    if (bytes[at] != byte) {
      bytes[at] = byte
      isStale = true
    }
  }

  // the kind of surface the shader moves: water, woods or a shore
  private fun surfaceOf(cell: Int): Int =
    WaterShimmer.surfaceOf(cell).takeIf { it != WaterShimmer.NONE }
      ?: TreeSway.surfaceOf(cell).takeIf { it != WaterShimmer.NONE }
      ?: Surf.surfaceOf(cell)

  /** Frees the picture. */
  fun release() {
    picture?.close()
    picture = null
  }

  private companion object {
    const val BYTES_PER_PIXEL = 4
    const val BYTE_MASK = 0xff
    const val BYTE_BITS = 8
  }
}
