package micropolisj.presentation.compose

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asSkiaBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.graphics.toPixelMap
import java.nio.ByteBuffer
import java.nio.ByteOrder
import micropolisj.presentation.client.maplook.terrain.PixelAverage
import micropolisj.presentation.client.maplook.terrain.ZoomOutSampling
import org.jetbrains.skia.ColorAlphaType
import org.jetbrains.skia.ColorType
import org.jetbrains.skia.Image
import org.jetbrains.skia.ImageInfo

private const val BYTES_PER_PIXEL = 4

/** The smaller copies a picture keeps: those of the zoom levels a player goes back and forth in. */
private const val KEPT_COPIES = 4
private const val LOAD_FACTOR = 0.75f

/**
 * A picture of the game with its resolution: [tileSize] of its pixels are the edge of a tile. What
 * [isAveraged] is drawn from a smaller, averaged copy where the screen shows fewer pixels than it
 * has, so that no line of it breaks; another one leaves pixels out, as the original look.
 */
internal class GamePicture(
  val image: ImageBitmap,
  val tileSize: Int,
  val isAveraged: Boolean = false,
) {
  private val copies =
    object : LinkedHashMap<Int, GamePicture>(KEPT_COPIES, LOAD_FACTOR, true) {
      override fun removeEldestEntry(eldest: Map.Entry<Int, GamePicture>): Boolean =
        size > KEPT_COPIES
    }

  /**
   * The picture to draw for tiles [tileOnScreen] pixels of the screen large: this one, or the copy
   * with as many pixels as the screen shows, which is averaged once when it is first needed.
   */
  fun shownAt(tileOnScreen: Double): GamePicture {
    if (!isAveraged || tileOnScreen >= tileSize) return this
    val size = ZoomOutSampling.copyTile(tileOnScreen, tileSize)
    if (size == tileSize) return this
    // the sheets may be asked from any thread
    return synchronized(copies) { copies.getOrPut(size) { GamePicture(averaged(size), size) } }
  }

  /** This picture with the colors of [image], which has its size. */
  fun with(image: ImageBitmap): GamePicture = GamePicture(image, tileSize, isAveraged)

  private fun averaged(size: Int): ImageBitmap {
    val width = maxOf(1, image.width * size / tileSize)
    val height = maxOf(1, image.height * size / tileSize)
    val pixels =
      PixelAverage.scaledDown(
        image.toPixelMap().buffer,
        image.width,
        image.height,
        width,
        height,
      )
    val bytes = ByteArray(pixels.size * BYTES_PER_PIXEL)
    // a little-endian ARGB int is the four bytes in the order BGRA
    ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN).asIntBuffer().put(pixels)
    val info = ImageInfo(width, height, ColorType.BGRA_8888, ColorAlphaType.UNPREMUL)
    val raster = Image.makeRaster(info, bytes, width * BYTES_PER_PIXEL)
    // an unchangeable picture keeps its texture on the GPU instead of being uploaded every frame
    return raster.use { it.toComposeImageBitmap() }.also { it.asSkiaBitmap().setImmutable() }
  }
}
