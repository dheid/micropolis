package micropolisj.presentation.compose.flow

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import micropolisj.foundation.map.TileView
import micropolisj.foundation.view.OverlayView
import micropolisj.presentation.client.maplook.FlowMap
import org.jetbrains.skia.ColorAlphaType
import org.jetbrains.skia.ColorType
import org.jetbrains.skia.Image
import org.jetbrains.skia.ImageInfo

private const val BYTES_PER_PIXEL = 4
private const val ALPHA_SHIFT = 24
private const val RED_SHIFT = 16
private const val GREEN_SHIFT = 8
private const val BYTE = 0xFF

/**
 * The flow lines of the roads of [tiles] with the traffic [density] as a picture for [FlowShading],
 * or `null` where no road is busy enough for a dash. It is made when the overlay changes and drawn
 * scaled up, so the renderer keeps its texture.
 */
internal fun flowPicture(tiles: TileView, density: OverlayView): ImageBitmap? {
  val pixels = FlowMap.pixels(tiles, density)
  if (pixels.all { it == 0 }) return null
  val bytes = ByteArray(pixels.size * BYTES_PER_PIXEL)
  pixels.forEachIndexed { index, argb ->
    // the order of the bytes of BGRA; a pixel is either transparent black or opaque
    val offset = index * BYTES_PER_PIXEL
    bytes[offset] = argb.toByte()
    bytes[offset + 1] = (argb shr GREEN_SHIFT and BYTE).toByte()
    bytes[offset + 2] = (argb shr RED_SHIFT and BYTE).toByte()
    bytes[offset + 3] = (argb ushr ALPHA_SHIFT).toByte()
  }
  val width = tiles.width * FlowMap.PIXELS_PER_TILE
  val info = ImageInfo(width, tiles.height, ColorType.BGRA_8888, ColorAlphaType.PREMUL)
  return Image.makeRaster(info, bytes, width * BYTES_PER_PIXEL).toComposeImageBitmap()
}
