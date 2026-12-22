package micropolisj.presentation.compose.map.tile

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asComposeImageBitmap
import androidx.compose.ui.graphics.asSkiaBitmap
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import org.jetbrains.skia.Bitmap

/** The edge of a chunk of the map picture, in tiles. */
internal const val CHUNK_TILES: Int = 16

/**
 * A part of the map picture, [area] in its pixels, as an unchangeable copy. The renderer keeps the
 * texture of an unchangeable picture on the GPU, so a frame uploads only the chunks whose tiles
 * changed since, instead of the whole map. The copy holds a pixel of the neighbors around [area],
 * so that smooth scaling mixes the border pixels with the same neighbors as in one picture.
 */
internal class MapChunk(val area: IntRect, mapWidth: Int, mapHeight: Int) {
  /** Counts the changes of the tiles in [area]. */
  var version: Int = 0
    private set

  private var picture: ImageBitmap? = null

  // the area with its border of neighbor pixels, inside the map
  private val copied =
    IntRect(
      maxOf(area.left - 1, 0),
      maxOf(area.top - 1, 0),
      minOf(area.right + 1, mapWidth),
      minOf(area.bottom + 1, mapHeight),
    )

  /** Where [pictureOf] starts in the map picture. */
  val pictureOrigin: IntOffset = IntOffset(copied.left, copied.top)

  /** Whether the chunk holds a picture of its tiles as they are. */
  val hasPicture: Boolean
    get() = picture != null

  /** The tiles in [area] changed; the next frame copies them again. */
  fun changed() {
    version++
    release()
  }

  /** The copy of [area] in [map], made when it is drawn first after a change. */
  fun pictureOf(map: ImageBitmap): ImageBitmap {
    return picture ?: copyOf(map.asSkiaBitmap()).asComposeImageBitmap().also { picture = it }
  }

  /** Frees the copy at once instead of when the collector finds it. */
  fun release() {
    picture?.asSkiaBitmap()?.close()
    picture = null
  }

  private fun copyOf(map: Bitmap): Bitmap {
    val copy = Bitmap()
    copy.allocPixels(map.imageInfo.withWidthHeight(copied.width, copied.height))
    val source = checkNotNull(map.peekPixels()) { "The map picture has no pixels" }
    val target = checkNotNull(copy.peekPixels()) { "The chunk picture has no pixels" }
    source.use { target.use { source.readPixels(target, copied.left, copied.top) } }
    // an unchangeable picture keeps its texture on the GPU from frame to frame
    copy.setImmutable()
    return copy
  }
}
