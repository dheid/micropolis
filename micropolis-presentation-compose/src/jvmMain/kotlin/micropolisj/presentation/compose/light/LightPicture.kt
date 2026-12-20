package micropolisj.presentation.compose.light

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import micropolisj.foundation.map.TileView
import micropolisj.presentation.client.maplook.light.NightLights
import org.jetbrains.skia.ColorAlphaType
import org.jetbrains.skia.ColorType
import org.jetbrains.skia.FilterMipmap
import org.jetbrains.skia.FilterMode
import org.jetbrains.skia.FilterTileMode
import org.jetbrains.skia.Image
import org.jetbrains.skia.ImageInfo
import org.jetbrains.skia.MipmapMode
import org.jetbrains.skia.Shader

private const val BYTES_PER_PIXEL = 4
private const val ALPHA = 3
private const val FULL = 255
private const val RED_SHIFT = 16
private const val GREEN_SHIFT = 8

// the light spills over the neighbors by the linear filter
private val linear = FilterMipmap(FilterMode.LINEAR, MipmapMode.NONE)

/**
 * The light of the night as a picture of one pixel per tile: the premultiplied color of the lamp,
 * the floodlight or the glow of the tile (`NightLights.kindOf`), so that the alpha is the strength
 * of the light and the color grows with it. The light shaders of the map read it, the light of this
 * issue now, the reflection in the water next ([shader] is for them, with `LIGHT_SAMPLING`).
 *
 * A changed tile writes its own pixel only; the picture is made anew when a shader next asks for it
 * and a pixel has changed since, and not before.
 */
internal class LightPicture(private val tiles: TileView) {
  val width: Int = tiles.width
  val height: Int = tiles.height
  private val bytes = ByteArray(width * height * BYTES_PER_PIXEL)
  private var picture: Image? = null
  private var isStale = true

  /** How many tiles give light. */
  var lit: Int = 0
    private set

  /** Counts the changes of the pixels, so that the map draws again when one changed. */
  var version: Int by mutableIntStateOf(0)
    private set

  init {
    markAll()
  }

  /** Reads the tile at [x] and [y] anew. */
  fun mark(x: Int, y: Int) {
    if (x !in 0 until width || y !in 0 until height) return
    val kind = NightLights.kindOf(tiles.getTile(x, y).code, tiles.isTilePowered(x, y))
    val strength = kind.strength
    val at = (y * width + x) * BYTES_PER_PIXEL
    val red = channel(kind.rgb shr RED_SHIFT, strength)
    val green = channel(kind.rgb shr GREEN_SHIFT, strength)
    val blue = channel(kind.rgb, strength)
    if (
      bytes[at] == red &&
        bytes[at + 1] == green &&
        bytes[at + 2] == blue &&
        bytes[at + ALPHA] == strength.toByte()
    ) {
      return
    }
    lit += (if (strength > 0) 1 else 0) - (if (bytes[at + ALPHA].toInt() != 0) 1 else 0)
    bytes[at] = red
    bytes[at + 1] = green
    bytes[at + 2] = blue
    bytes[at + ALPHA] = strength.toByte()
    isStale = true
    version++
  }

  /** Reads every tile anew, which a zone needs when its power came or went without a new tile. */
  fun markAll() {
    for (y in 0 until height) {
      for (x in 0 until width) {
        mark(x, y)
      }
    }
  }

  /** The picture; the same object as long as no light changed. */
  fun picture(): Image {
    val current = picture
    if (current != null && !isStale) return current
    current?.close()
    // the picture keeps the array it is given, which the next change must not write to
    val info = ImageInfo(width, height, ColorType.RGBA_8888, ColorAlphaType.PREMUL)
    val made = Image.makeRaster(info, bytes.copyOf(), width * BYTES_PER_PIXEL)
    picture = made
    isStale = false
    return made
  }

  /**
   * The picture as a shader in tiles, filtered linearly and clear outside the map, to be given to a
   * light shader as its child `lights`.
   */
  fun shader(): Shader =
    picture().makeShader(FilterTileMode.DECAL, FilterTileMode.DECAL, linear, null)

  /** Frees the picture. */
  fun release() {
    picture?.close()
    picture = null
    isStale = true
  }

  private fun channel(color: Int, strength: Int): Byte =
    ((color and FULL) * strength / FULL).toByte()
}
