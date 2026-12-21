package micropolisj.presentation.compose.motion

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import micropolisj.foundation.map.TileView
import micropolisj.presentation.client.maplook.effect.HeatHaze
import org.jetbrains.skia.ColorAlphaType
import org.jetbrains.skia.ColorType
import org.jetbrains.skia.Image
import org.jetbrains.skia.ImageInfo

/**
 * How hot each place of the map is, as a picture of one pixel per tile for the haze shader: the
 * alpha is the heat of the tile (`HeatHaze.heatOf`, 0 to 255). A changed tile writes its own byte
 * only; the picture is made anew when the shader next asks for it and a tile has turned hotter or
 * colder since, and not before.
 */
internal class HeatPicture(private val tiles: TileView) {
  val width: Int = tiles.width
  val height: Int = tiles.height
  private val bytes = ByteArray(width * height)
  private var picture: Image? = null
  private var isStale = true

  /** How many tiles are hot. */
  var hot: Int = 0
    private set

  /** Counts the changes of the heat, so that a loop can follow them. */
  var version: Int by mutableIntStateOf(0)
    private set

  init {
    markAll()
  }

  /** Reads the tile at [x] and [y] anew. */
  fun mark(x: Int, y: Int) {
    if (x !in 0 until width || y !in 0 until height) return
    val shown = HeatHaze.heatOf(tiles.getTile(x, y).code).toByte()
    val at = y * width + x
    val before = bytes[at]
    if (before == shown) return
    bytes[at] = shown
    hot += (if (shown.toInt() != 0) 1 else 0) - (if (before.toInt() != 0) 1 else 0)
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

  /** The picture; the same object as long as no tile turned hotter or colder. */
  fun picture(): Image {
    val current = picture
    if (current != null && !isStale) return current
    // the picture keeps the array it is given, which the next change must not write to; the
    // old one is not closed, because the effect may still draw with it until it gets the new one
    val info = ImageInfo(width, height, ColorType.ALPHA_8, ColorAlphaType.PREMUL)
    val made = Image.makeRaster(info, bytes.copyOf(), width)
    picture = made
    isStale = false
    return made
  }

  /** Lets go of the picture; the garbage collector frees it once no effect holds it. */
  fun release() {
    picture = null
    isStale = true
  }
}
