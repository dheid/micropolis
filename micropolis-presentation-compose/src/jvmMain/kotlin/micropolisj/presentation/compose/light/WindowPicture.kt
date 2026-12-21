package micropolisj.presentation.compose.light

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import micropolisj.foundation.map.TileView
import micropolisj.presentation.client.maplook.light.PowerOnFlicker
import micropolisj.presentation.client.maplook.light.WindowLights
import org.jetbrains.skia.ColorAlphaType
import org.jetbrains.skia.ColorType
import org.jetbrains.skia.FilterMipmap
import org.jetbrains.skia.FilterMode
import org.jetbrains.skia.FilterTileMode
import org.jetbrains.skia.Image
import org.jetbrains.skia.ImageInfo
import org.jetbrains.skia.MipmapMode
import org.jetbrains.skia.Shader

private const val DARK = 255.toByte()
private const val LIT = 0.toByte()

// a building is at most 6 tiles wide, so its power source is within 3 of each of its tiles
private const val BUILDING_REACH = 3

private val nearest = FilterMipmap(FilterMode.NEAREST, MipmapMode.NONE)

/**
 * Which windows are dark, as a picture of one pixel per tile for the tile shader: the alpha is 255
 * where the tile has windows and its building has no power (`WindowLights`), and 0 elsewhere. A
 * building that gets power blinks (`PowerOnFlicker`) while [flickers] is true: [advance] writes the
 * windows of the buildings that blink for the time of [nowMillis], and tells whether more frames
 * are needed.
 *
 * A changed tile writes its own byte only; the picture is made anew when the shader next asks for
 * it and a byte has changed since, and not before.
 */
internal class WindowPicture(
  private val tiles: TileView,
  private val nowMillis: () -> Long,
  private val flickers: () -> Boolean,
) {
  val width: Int = tiles.width
  val height: Int = tiles.height
  private val bytes = ByteArray(width * height)
  private val flicker = PowerOnFlicker(width * height)
  private var picture: Image? = null
  private var isStale = true

  /** Counts the changes of the pixels, so that the map draws again when one changed. */
  var version: Int by mutableIntStateOf(0)
    private set

  /** Counts the buildings that started to blink, so that the clock of the blink wakes up. */
  var blinks: Int by mutableIntStateOf(0)
    private set

  init {
    markAll()
  }

  /** Reads the tile at [x] and [y] anew. */
  fun mark(x: Int, y: Int) {
    mark(x, y, nowMillis())
  }

  /**
   * Reads every tile anew, which a building needs when its power came or went without a new tile.
   */
  fun markAll() {
    val now = nowMillis()
    for (y in 0 until height) {
      for (x in 0 until width) {
        mark(x, y, now)
      }
    }
  }

  /** Reads every tile of a city that was just shown, which starts no blink. */
  fun restart() {
    flicker.forget()
    markAll()
  }

  /**
   * Writes the windows of the buildings that blink as they are now, and tells whether any still
   * does, so that the map needs another frame.
   */
  fun advance(): Boolean {
    val now = nowMillis()
    for (index in flicker.runningCount - 1 downTo 0) {
      if (index < flicker.runningCount) {
        markAround(flicker.runningPlace(index), now)
      }
    }
    flicker.advance(now)
    return flicker.runningCount > 0
  }

  /** Ends every blink, so that the windows are lit at once. */
  fun settle() {
    val places = IntArray(flicker.runningCount) { flicker.runningPlace(it) }
    flicker.settle()
    val now = nowMillis()
    places.forEach { markAround(it, now) }
  }

  /** The picture; the same object as long as no window changed. */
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

  /** The picture as a shader in tiles that gives each tile its own byte, to be a child. */
  fun shader(): Shader =
    picture().makeShader(FilterTileMode.CLAMP, FilterTileMode.CLAMP, nearest, null)

  /** Frees the picture. */
  fun release() {
    picture?.close()
    picture = null
    isStale = true
  }

  private fun markAround(place: Int, now: Long) {
    val centerX = place % width
    val centerY = place / width
    for (y in centerY - BUILDING_REACH..centerY + BUILDING_REACH) {
      for (x in centerX - BUILDING_REACH..centerX + BUILDING_REACH) {
        mark(x, y, now)
      }
    }
  }

  private fun mark(x: Int, y: Int, now: Long) {
    if (x !in 0 until width || y !in 0 until height) return
    val shown = if (areLit(x, y, now)) LIT else DARK
    val at = y * width + x
    if (bytes[at] == shown) return
    bytes[at] = shown
    isStale = true
    version++
  }

  private fun areLit(x: Int, y: Int, now: Long): Boolean {
    val source = WindowLights.powerSourceOf(tiles, x, y)
    if (source == WindowLights.NO_SOURCE) return true
    val powered = tiles.isTilePowered(source % width, source / width)
    if (flickers()) {
      val blinking = flicker.runningCount
      flicker.observe(source, powered, now)
      if (flicker.runningCount > blinking) blinks++
    } else {
      flicker.record(source, powered)
    }
    return flicker.areLit(source, powered, now)
  }
}
