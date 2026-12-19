package micropolisj.presentation.compose.map

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.asComposeShader
import androidx.compose.ui.graphics.asSkiaBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.skiaCanvas
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import kotlin.math.hypot
import org.jetbrains.skia.FilterMipmap
import org.jetbrains.skia.FilterMode
import org.jetbrains.skia.FilterTileMode
import org.jetbrains.skia.Matrix33
import org.jetbrains.skia.MipmapMode
import org.jetbrains.skia.RuntimeEffect
import org.jetbrains.skia.RuntimeShaderBuilder

/** How the map scales its pictures of 16 pixel tiles to the size of its tiles on the screen. */
internal enum class MapScaling {
  /** Every pixel of the picture becomes a block of whole pixels of the screen. */
  PIXELATED,

  /** As crisp as [PIXELATED], but the borders between two pixels are smoothed. */
  SMOOTH,
}

/**
 * "Sharp bilinear": a pixel of the screen inside a pixel of the picture takes its color unmixed,
 * only one on the border between two mixes them, as much as it covers of each. This is the same as
 * scaling by the next whole factor without smoothing and then down with it, but needs no larger
 * picture; at whole factors it is the nearest neighbor. [scale] is the size of a pixel of the
 * picture in pixels of the screen; below 1 it smooths as plain bilinear scaling does.
 */
private const val SHARP_BILINEAR =
  """
  uniform shader image;
  uniform float2 scale;

  half4 main(float2 position) {
    float2 factor = max(scale, float2(1.0));
    float2 inside = 0.5 - 0.5 / factor;
    float2 pixel = floor(position);
    float2 fromMiddle = position - pixel - 0.5;
    float2 blend = (fromMiddle - clamp(fromMiddle, -inside, inside)) * factor + 0.5;
    return image.eval(pixel + blend);
  }
  """

// compiled once; the effect holds no state of a drawing
private val sharpBilinear: RuntimeEffect = RuntimeEffect.makeForShader(SHARP_BILINEAR)

private val linear = FilterMipmap(FilterMode.LINEAR, MipmapMode.NONE)

/** Draws the part [srcOffset], [srcSize] of [image] into [dstOffset], [dstSize] by [scaling]. */
internal fun DrawScope.drawPixels(
  image: ImageBitmap,
  scaling: MapScaling,
  srcOffset: IntOffset = IntOffset.Zero,
  srcSize: IntSize = IntSize(image.width, image.height),
  dstOffset: IntOffset = IntOffset.Zero,
  dstSize: IntSize = srcSize,
  colorFilter: ColorFilter? = null,
) {
  if (scaling == MapScaling.PIXELATED) {
    drawImage(
      image,
      srcOffset,
      srcSize,
      dstOffset,
      dstSize,
      colorFilter = colorFilter,
      filterQuality = FilterQuality.None,
    )
    return
  }
  drawRect(
    ShaderBrush(sharpShader(image, srcOffset, srcSize, dstOffset, dstSize).asComposeShader()),
    topLeft = Offset(dstOffset.x.toFloat(), dstOffset.y.toFloat()),
    size = Size(dstSize.width.toFloat(), dstSize.height.toFloat()),
    colorFilter = colorFilter,
  )
}

// the picture in its own pixels, placed so that its part fills the target
private fun DrawScope.sharpShader(
  image: ImageBitmap,
  srcOffset: IntOffset,
  srcSize: IntSize,
  dstOffset: IntOffset,
  dstSize: IntSize,
): org.jetbrains.skia.Shader {
  val scaleX = dstSize.width.toFloat() / srcSize.width
  val scaleY = dstSize.height.toFloat() / srcSize.height
  // the display and the zoom of the map scale the canvas before it reaches the screen
  val device = drawContext.canvas.skiaCanvas.localToDeviceAsMatrix33.mat
  val builder = RuntimeShaderBuilder(sharpBilinear)
  builder.child(
    "image",
    image.asSkiaBitmap().makeShader(FilterTileMode.CLAMP, FilterTileMode.CLAMP, linear, null),
  )
  builder.uniform(
    "scale",
    scaleX * hypot(device[0], device[3]),
    scaleY * hypot(device[1], device[4]),
  )
  val placed =
    Matrix33(
      scaleX,
      0f,
      dstOffset.x - srcOffset.x * scaleX,
      0f,
      scaleY,
      dstOffset.y - srcOffset.y * scaleY,
      0f,
      0f,
      1f,
    )
  return builder.makeShader(placed)
}
