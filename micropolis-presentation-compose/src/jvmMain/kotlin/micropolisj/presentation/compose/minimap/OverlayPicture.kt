package micropolisj.presentation.compose.minimap

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import micropolisj.presentation.client.minimap.MiniMapShade
import org.jetbrains.skia.ColorAlphaType
import org.jetbrains.skia.ColorType
import org.jetbrains.skia.Image
import org.jetbrains.skia.ImageInfo

private const val BYTES_PER_PIXEL = 4
private const val OPAQUE = 255
private const val ALPHA_SHIFT = 24
private const val RED_SHIFT = 16
private const val GREEN_SHIFT = 8
private const val BYTE_MASK = 0xff

/**
 * The sections of an overlay as one picture with a pixel per section, or `null` without sections.
 * It is made when the overlay changes and drawn scaled up, so the renderer keeps its texture. All
 * [shades] have the size of the first and an opaque color.
 */
internal fun overlayPicture(shades: List<MiniMapShade>): ImageBitmap? {
  if (shades.isEmpty()) {
    return null
  }
  val size = shades.first().size()
  require(shades.all { it.size() == size }) { "The sections of an overlay have one size" }
  require(shades.all { it.argb() ushr ALPHA_SHIFT == OPAQUE }) { "A section color must be opaque" }
  val width = shades.maxOf { it.x() / size } + 1
  val height = shades.maxOf { it.y() / size } + 1
  val bytes = ByteArray(width * height * BYTES_PER_PIXEL)
  for (shade in shades) {
    val offset = (shade.y() / size * width + shade.x() / size) * BYTES_PER_PIXEL
    val argb = shade.argb()
    // the order of the bytes of BGRA
    bytes[offset] = argb.toByte()
    bytes[offset + 1] = (argb shr GREEN_SHIFT and BYTE_MASK).toByte()
    bytes[offset + 2] = (argb shr RED_SHIFT and BYTE_MASK).toByte()
    bytes[offset + 3] = OPAQUE.toByte()
  }
  val info = ImageInfo(width, height, ColorType.BGRA_8888, ColorAlphaType.PREMUL)
  return Image.makeRaster(info, bytes, width * BYTES_PER_PIXEL).toComposeImageBitmap()
}
