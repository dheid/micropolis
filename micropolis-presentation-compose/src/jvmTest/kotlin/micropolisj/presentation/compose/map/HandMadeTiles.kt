package micropolisj.presentation.compose.map

import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.asComposeShader
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import java.awt.image.BufferedImage
import org.jetbrains.skia.Bitmap
import org.jetbrains.skia.ColorAlphaType
import org.jetbrains.skia.ColorType
import org.jetbrains.skia.FilterMipmap
import org.jetbrains.skia.FilterMode
import org.jetbrains.skia.FilterTileMode
import org.jetbrains.skia.ImageInfo
import org.jetbrains.skia.Matrix33
import org.jetbrains.skia.MipmapMode
import org.jetbrains.skia.RuntimeEffect
import org.jetbrains.skia.RuntimeShaderBuilder

internal const val CELL = 16
private const val BYTES_PER_PIXEL = 4
private const val BYTE = 255f

private val tileMapEffect: RuntimeEffect = RuntimeEffect.makeForShader(TILE_MAP_SHADER)
private val nearestSampling = FilterMipmap(FilterMode.NEAREST, MipmapMode.NONE)

/** A picture of [width] by [height] pixels whose pixel (x, y) is the opaque ARGB color [color]. */
internal fun bitmapOf(width: Int, height: Int, color: (Int, Int) -> Int): Bitmap {
  val bytes = ByteArray(width * height * BYTES_PER_PIXEL)
  for (y in 0 until height) {
    for (x in 0 until width) {
      val argb = color(x, y)
      val at = (y * width + x) * BYTES_PER_PIXEL
      bytes[at] = argb.toByte()
      bytes[at + 1] = (argb shr 8).toByte()
      bytes[at + 2] = (argb shr 16).toByte()
      bytes[at + 3] = (argb shr 24).toByte()
    }
  }
  val bitmap = Bitmap()
  bitmap.installPixels(
    ImageInfo(width, height, ColorType.BGRA_8888, ColorAlphaType.OPAQUE),
    bytes,
    width * BYTES_PER_PIXEL,
  )
  bitmap.setImmutable()
  return bitmap
}

/**
 * A mask of [width] by [height] pixels whose pixel (x, y) has the alpha [alpha] (0 to 255), as the
 * masks of the map are made: premultiplied, the color bytes 0.
 */
internal fun maskOf(width: Int, height: Int, alpha: (Int, Int) -> Int): Bitmap {
  val bytes = ByteArray(width * height * BYTES_PER_PIXEL)
  for (y in 0 until height) {
    for (x in 0 until width) {
      bytes[(y * width + x) * BYTES_PER_PIXEL + 3] = alpha(x, y).toByte()
    }
  }
  val bitmap = Bitmap()
  bitmap.installPixels(
    ImageInfo(width, height, ColorType.BGRA_8888, ColorAlphaType.PREMUL),
    bytes,
    width * BYTES_PER_PIXEL,
  )
  bitmap.setImmutable()
  return bitmap
}

/** The color of a tile number in the picture of numbers: low byte in red, high byte in green. */
internal fun numberColor(number: Int): Int =
  0xff000000.toInt() or ((number shr 8 and 0xff) shl 8) or ((number and 0xff) shl 16)

/**
 * Draws a map of [map] tile numbers (rows of [mapColumns] tiles) with the tile shader and the
 * [atlas] of cells in rows of [atlasColumns], the picture of the tiles shown scaled by [scale] and
 * moved by [shift] pixels of the tile pictures, in a view of [width] by [height] pixels. [sharp],
 * [area] and [smooth] are the uniforms of the shader of the same name; [upscale] marks the tiles
 * that are upscaled in its alpha, one pixel per tile, and is every tile without it.
 */
internal fun shadedMap(
  map: IntArray,
  mapColumns: Int,
  atlas: Bitmap,
  atlasColumns: Int,
  scale: Float,
  shift: Float,
  width: Int,
  height: Int,
  sharp: Float,
  area: Float,
  smooth: Float = 0f,
  upscale: Bitmap? = null,
): BufferedImage {
  val rows = map.size / mapColumns
  val numbers = bitmapOf(mapColumns, rows) { x, y -> numberColor(map[y * mapColumns + x]) }
  val builder = RuntimeShaderBuilder(tileMapEffect)
  val numbersShader =
    numbers.makeShader(FilterTileMode.CLAMP, FilterTileMode.CLAMP, nearestSampling, null)
  val atlasShader =
    atlas.makeShader(FilterTileMode.CLAMP, FilterTileMode.CLAMP, nearestSampling, null)
  builder.child("numbers", numbersShader)
  builder.child("atlas", atlasShader)
  builder.child("atlasTo", atlasShader)
  builder.child("soft", numbersShader)
  builder.uniform("scale", scale, scale)
  builder.uniform("tileSize", CELL.toFloat())
  builder.uniform("mapSize", (mapColumns * CELL).toFloat(), (rows * CELL).toFloat())
  builder.uniform("atlasColumns", atlasColumns.toFloat())
  builder.uniform("sharp", sharp)
  builder.uniform("area", area)
  builder.uniform("smooth", smooth)
  builder.child(
    "upscale",
    upscale?.makeShader(FilterTileMode.CLAMP, FilterTileMode.CLAMP, nearestSampling, null)
      ?: numbersShader,
  )
  val paint =
    Paint().apply {
      isAntiAlias = false
      shader =
        builder
          .makeShader(Matrix33(scale, 0f, shift * scale, 0f, scale, 0f, 0f, 0f, 1f))
          .asComposeShader()
    }
  return picture(width, height) {
    drawIntoCanvas { it.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint) }
  }
}

/** The red, green and blue bytes of the pixel (x, y) of [image]. */
internal fun BufferedImage.channels(x: Int, y: Int): List<Int> {
  val rgb = getRGB(x, y)
  return listOf(rgb shr 16 and 0xff, rgb shr 8 and 0xff, rgb and 0xff)
}

internal fun BufferedImage.allPixels(): List<List<Int>> =
  (0 until height).flatMap { y -> (0 until width).map { x -> channels(x, y) } }
