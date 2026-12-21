package micropolisj.presentation.compose.minimap

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.asComposeShader
import androidx.compose.ui.graphics.asSkiaBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.skiaCanvas
import kotlin.math.hypot
import micropolisj.presentation.client.maplook.effect.MiniMapLook
import micropolisj.presentation.compose.map.MINI_MAP_SHADER
import org.jetbrains.skia.FilterMipmap
import org.jetbrains.skia.FilterMode
import org.jetbrains.skia.FilterTileMode
import org.jetbrains.skia.Matrix33
import org.jetbrains.skia.MipmapMode
import org.jetbrains.skia.RuntimeEffect
import org.jetbrains.skia.RuntimeShaderBuilder
import org.jetbrains.skia.Shader

// compiled once; the effect holds no state of a drawing
private val miniMap: RuntimeEffect = RuntimeEffect.makeForShader(MINI_MAP_SHADER)

private val linear = FilterMipmap(FilterMode.LINEAR, MipmapMode.NONE)

/**
 * Draws the picture of the small map through the shader (#1235): sharp at every scale, its colors
 * multiplied by the tint of a [MiniMapLook] and, with a [phase], the water shimmering. It keeps the
 * shader of the last picture, so that a frame of the shimmer makes no copy of the picture.
 */
internal class MiniMapShading {
  private val builder = RuntimeShaderBuilder(miniMap)
  private var image: ImageBitmap? = null

  /**
   * Fills the size of the scope with [picture]. The colors keep their light with [look] null; the
   * water shimmers by [MiniMapLook.SHIMMER] when [phase] (in radians) is given.
   */
  fun draw(scope: DrawScope, picture: ImageBitmap, look: MiniMapLook?, phase: Float?) {
    if (picture !== image) {
      builder.child(
        "content",
        picture.asSkiaBitmap().makeShader(FilterTileMode.CLAMP, FilterTileMode.CLAMP, linear, null),
      )
      image = picture
    }
    with(scope) {
      val scaleX = size.width / picture.width
      val scaleY = size.height / picture.height
      // the display and the zoom of the map scale the canvas before it reaches the screen
      val device = drawContext.canvas.skiaCanvas.localToDeviceAsMatrix33.mat
      builder.uniform(
        "scale",
        scaleX * hypot(device[0], device[3]),
        scaleY * hypot(device[1], device[4]),
      )
      builder.uniform("tint", look?.red() ?: 1f, look?.green() ?: 1f, look?.blue() ?: 1f)
      builder.uniform("shimmer", if (phase == null) 0f else MiniMapLook.SHIMMER)
      builder.uniform("phase", phase ?: 0f)
      drawRect(
        ShaderBrush(placed(scaleX, scaleY).asComposeShader()),
        topLeft = Offset.Zero,
        size = Size(size.width, size.height),
      )
    }
  }

  // the picture placed so that its pixels cover the target; the shader reads picture coordinates
  private fun placed(scaleX: Float, scaleY: Float): Shader =
    builder.makeShader(Matrix33(scaleX, 0f, 0f, 0f, scaleY, 0f, 0f, 0f, 1f))
}
