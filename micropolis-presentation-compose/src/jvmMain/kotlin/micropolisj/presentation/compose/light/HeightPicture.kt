package micropolisj.presentation.compose.light

import micropolisj.foundation.map.TileView
import micropolisj.presentation.client.maplook.light.TileHeights
import org.jetbrains.skia.ColorAlphaType
import org.jetbrains.skia.ColorType
import org.jetbrains.skia.FilterMipmap
import org.jetbrains.skia.FilterMode
import org.jetbrains.skia.FilterTileMode
import org.jetbrains.skia.Image
import org.jetbrains.skia.ImageInfo
import org.jetbrains.skia.MipmapMode
import org.jetbrains.skia.Shader

private val nearest = FilterMipmap(FilterMode.NEAREST, MipmapMode.NONE)
private val linear = FilterMipmap(FilterMode.LINEAR, MipmapMode.NONE)

/**
 * How high each place of the map stands, as a picture of one pixel per tile for the shadow shaders:
 * the alpha is the height of the tile (`TileHeights`, 0 to 255). A changed tile writes its own byte
 * only; the picture is made anew when a shader next asks for it and a height has changed since, and
 * not before.
 */
internal class HeightPicture(private val tiles: TileView) {
  val width: Int = tiles.width
  val height: Int = tiles.height
  private val bytes = ByteArray(width * height)
  private var picture: Image? = null
  private var isStale = true

  /** How many tiles stand over the ground. */
  var raised: Int = 0
    private set

  init {
    markAll()
  }

  /** Reads the tile at [x] and [y] anew. */
  fun mark(x: Int, y: Int) {
    if (x !in 0 until width || y !in 0 until height) return
    val shown = TileHeights.heightOf(tiles.getTile(x, y).code).toByte()
    val at = y * width + x
    if (bytes[at] == shown) return
    raised += (if (shown.toInt() != 0) 1 else 0) - (if (bytes[at].toInt() != 0) 1 else 0)
    bytes[at] = shown
    isStale = true
  }

  /** Reads every tile anew. */
  fun markAll() {
    for (y in 0 until height) {
      for (x in 0 until width) {
        mark(x, y)
      }
    }
  }

  /** The picture; the same object as long as no height changed. */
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

  /**
   * The picture as a shader in tiles that gives each tile its own height, and 0 outside the map, to
   * be given to a shader as a child.
   */
  fun steppedShader(): Shader =
    picture().makeShader(FilterTileMode.DECAL, FilterTileMode.DECAL, nearest, null)

  /**
   * The picture as a shader in tiles that blends the heights of neighboring tiles, so that the edge
   * of a building is not a step, and 0 outside the map.
   */
  fun blendedShader(): Shader =
    picture().makeShader(FilterTileMode.DECAL, FilterTileMode.DECAL, linear, null)

  /** Frees the picture. */
  fun release() {
    picture?.close()
    picture = null
    isStale = true
  }
}

/** The heights of the tiles of [tiles] as a picture that follows their changes. */
internal fun heightPicture(tiles: TileView): HeightPicture = HeightPicture(tiles)
