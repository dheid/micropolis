package micropolisj.presentation.compose.effect

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import micropolisj.foundation.view.OverlayView
import micropolisj.presentation.client.maplook.SmogShades
import org.jetbrains.skia.ColorAlphaType
import org.jetbrains.skia.ColorType
import org.jetbrains.skia.Image
import org.jetbrains.skia.ImageInfo

private const val BYTES_PER_PIXEL = 4
private const val SMOG_RED = 0x6B
private const val SMOG_GREEN = 0x6B
private const val SMOG_BLUE = 0x5A
private const val MAX_CHANNEL = 255

/**
 * The haze of [pollution] as a picture with a pixel per cell, or `null` over clean air. It is made
 * when the overlay changes and drawn scaled up, so the renderer keeps its texture.
 */
internal fun smogPicture(pollution: OverlayView): ImageBitmap? {
  val width = pollution.columns
  val height = pollution.rows
  val bytes = ByteArray(width * height * BYTES_PER_PIXEL)
  var visible = false
  for (row in 0 until height) {
    for (column in 0 until width) {
      val alpha = SmogShades.alphaOf(pollution.cellAt(column, row))
      if (alpha == 0) continue
      visible = true
      val offset = (row * width + column) * BYTES_PER_PIXEL
      // the order of the bytes of BGRA, premultiplied
      bytes[offset] = (SMOG_BLUE * alpha / MAX_CHANNEL).toByte()
      bytes[offset + 1] = (SMOG_GREEN * alpha / MAX_CHANNEL).toByte()
      bytes[offset + 2] = (SMOG_RED * alpha / MAX_CHANNEL).toByte()
      bytes[offset + 3] = alpha.toByte()
    }
  }
  if (!visible) return null
  val info = ImageInfo(width, height, ColorType.BGRA_8888, ColorAlphaType.PREMUL)
  return Image.makeRaster(info, bytes, width * BYTES_PER_PIXEL).toComposeImageBitmap()
}
