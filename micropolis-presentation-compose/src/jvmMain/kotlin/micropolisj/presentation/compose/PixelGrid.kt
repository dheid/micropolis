package micropolisj.presentation.compose

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import java.nio.ByteBuffer
import java.nio.ByteOrder
import org.jetbrains.skia.ColorAlphaType
import org.jetbrains.skia.ColorType
import org.jetbrains.skia.Image
import org.jetbrains.skia.ImageInfo

private const val BYTES_PER_PIXEL = 4
private const val OPAQUE = 0xFF shl 24
private const val BYTE = 0xFF
private const val RED_SHIFT = 16
private const val GREEN_SHIFT = 8

/** An opaque picture [width] pixels wide and [height] high, its [argb] colors row by row. */
internal class PixelGrid(val width: Int, val height: Int, private val argb: IntArray) {
  init {
    require(width > 0 && height > 0) { "Empty picture: $width x $height" }
    require(argb.size == width * height) { "${argb.size} pixels for $width x $height" }
  }

  /** Copies this picture into the pixels [target] of a picture [targetWidth] wide, from [start]. */
  fun copyInto(target: IntArray, targetWidth: Int, start: Int) {
    for (row in 0 until height) {
      argb.copyInto(target, start + row * targetWidth, row * width, (row + 1) * width)
    }
  }

  /**
   * This picture in another size. Every pixel is the mean color of the area it covers, because a
   * single sampled pixel turns the patterns of the pixel art (woods, roofs, roads) into noise.
   */
  fun scaledTo(newWidth: Int, newHeight: Int): PixelGrid {
    require(newWidth > 0 && newHeight > 0) { "Empty size: $newWidth x $newHeight" }
    val colors = IntArray(newWidth * newHeight)
    for (row in 0 until newHeight) {
      for (column in 0 until newWidth) {
        colors[row * newWidth + column] = meanColor(column, row, newWidth, newHeight)
      }
    }
    return PixelGrid(newWidth, newHeight, colors)
  }

  /** The picture for drawing. */
  fun toImageBitmap(): ImageBitmap {
    val bytes = ByteArray(argb.size * BYTES_PER_PIXEL)
    // a little-endian ARGB int is the four bytes in the order BGRA
    ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN).asIntBuffer().put(argb)
    val info = ImageInfo(width, height, ColorType.BGRA_8888, ColorAlphaType.OPAQUE)
    return Image.makeRaster(info, bytes, width * BYTES_PER_PIXEL).toComposeImageBitmap()
  }

  private fun meanColor(column: Int, row: Int, newWidth: Int, newHeight: Int): Int {
    var red = 0L
    var green = 0L
    var blue = 0L
    for (y in sources(row, height, newHeight)) {
      val rowShare = shared(y, row, height, newHeight)
      for (x in sources(column, width, newWidth)) {
        val share = rowShare * shared(x, column, width, newWidth)
        val color = argb[y * width + x]
        red += share * (color shr RED_SHIFT and BYTE)
        green += share * (color shr GREEN_SHIFT and BYTE)
        blue += share * (color and BYTE)
      }
    }
    val area = width.toLong() * height
    return OPAQUE or
      ((red / area).toInt() shl RED_SHIFT) or
      ((green / area).toInt() shl GREEN_SHIFT) or
      (blue / area).toInt()
  }
}

/** The pixels of a side of [old] pixels that the pixel [index] of the same side in [new] covers. */
private fun sources(index: Int, old: Int, new: Int): IntRange =
  index * old / new..((index + 1) * old - 1) / new

/**
 * How much of the pixel [source] of a side of [old] pixels lies in the pixel [index] of the same
 * side in [new] pixels, in units of 1/[new] of a source pixel, so that whole numbers suffice.
 */
private fun shared(source: Int, index: Int, old: Int, new: Int): Long =
  (minOf((source + 1) * new, (index + 1) * old) - maxOf(source * new, index * old)).toLong()
