package micropolisj.presentation.compose

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize

/**
 * Draws [image] [scale] times as large, with nearest neighbor sampling, so that the pixels of the
 * art stay sharp; one image pixel covers [scale] screen pixels.
 */
@Composable
public fun PixelImage(image: ImageBitmap, scale: Int, modifier: Modifier = Modifier) {
  require(scale >= 1) { "scale must be at least 1: $scale" }
  val target = IntSize(image.width * scale, image.height * scale)
  val size = with(LocalDensity.current) { target.width.toDp() to target.height.toDp() }
  Canvas(modifier.size(size.first, size.second)) {
    drawImage(
      image,
      dstOffset = IntOffset.Zero,
      dstSize = target,
      filterQuality = FilterQuality.None,
    )
  }
}
