package micropolisj.presentation.compose.motion

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import micropolisj.foundation.map.TileView
import micropolisj.presentation.client.maplook.motion.RadiationGlow
import org.jetbrains.skia.ColorAlphaType
import org.jetbrains.skia.ColorType
import org.jetbrains.skia.Image
import org.jetbrains.skia.ImageInfo

private const val RADIOACTIVE: Byte = -1

/**
 * Which place of the map is radioactive, as a picture of one pixel per tile for the radiation
 * shader: alpha 255 on waste (`RadiationGlow.isRadioactive`), 0 elsewhere. A changed tile writes
 * its own byte only; the picture is made anew when the shader next asks for it and a tile has
 * turned radioactive or clean since, and not before.
 */
internal class RadiationPicture(private val tiles: TileView) {
  val width: Int = tiles.width
  val height: Int = tiles.height
  private val bytes = ByteArray(width * height)
  private var picture: Image? = null
  private var isStale = true

  /** How many tiles are radioactive. */
  var glowing: Int = 0
    private set

  /** Counts the tiles that turned radioactive or clean, so that a loop can follow them. */
  var version: Int by mutableIntStateOf(0)
    private set

  init {
    markAll()
  }

  /** Reads the tile at [x] and [y] anew. */
  fun mark(x: Int, y: Int) {
    if (x !in 0 until width || y !in 0 until height) return
    val shown = if (RadiationGlow.isRadioactive(tiles.getTile(x, y).code)) RADIOACTIVE else 0
    val at = y * width + x
    if (bytes[at] == shown) return
    bytes[at] = shown
    glowing += if (shown == RADIOACTIVE) 1 else -1
    isStale = true
    version++
  }

  /** Reads every tile anew. */
  fun markAll() {
    for (y in 0 until height) {
      for (x in 0 until width) {
        mark(x, y)
      }
    }
  }

  /** The picture; the same object as long as no tile turned radioactive or clean. */
  fun picture(): Image {
    val current = picture
    if (current != null && !isStale) return current
    current?.close()
    // the picture keeps the array it is given, which the next change must not write to
    val info = ImageInfo(width, height, ColorType.ALPHA_8, ColorAlphaType.PREMUL)
    val made = Image.makeRaster(info, bytes.copyOf(), width)
    picture = made
    isStale = false
    return made
  }

  /** Frees the picture. */
  fun release() {
    picture?.close()
    picture = null
    isStale = true
  }
}
