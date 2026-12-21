package micropolisj.presentation.compose.flow

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.asComposeShader
import androidx.compose.ui.graphics.asSkiaBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.skiaCanvas
import kotlin.math.hypot
import micropolisj.presentation.client.maplook.FlowLines
import micropolisj.presentation.client.maplook.FlowMap
import micropolisj.presentation.compose.map.FLOW_LINE_SHADER
import org.jetbrains.skia.FilterMipmap
import org.jetbrains.skia.FilterMode
import org.jetbrains.skia.FilterTileMode
import org.jetbrains.skia.MipmapMode
import org.jetbrains.skia.RuntimeEffect
import org.jetbrains.skia.RuntimeShaderBuilder

// compiled once; the effect holds no state of a drawing
private val flowLines: RuntimeEffect = RuntimeEffect.makeForShader(FLOW_LINE_SHADER)

// the picture holds codes, not colors, so no pixel may blend into another
private val nearest = FilterMipmap(FilterMode.NEAREST, MipmapMode.NONE)

/**
 * Draws the flow lines of a [flowPicture] over the large map while it shows the traffic map
 * (#1230): bright dashes that run along the busy roads. It keeps the shader of the last picture, so
 * that a frame of the movement makes no copy of the picture.
 */
internal class FlowShading {
  private val builder = RuntimeShaderBuilder(flowLines)
  private var image: ImageBitmap? = null

  /**
   * Draws the dashes at [phase] of their period (0 to 1, `FlowLines.PERIOD_SECONDS` long) over the
   * tiles of [picture], [tilePixels] large, from the origin of the scope. The dashes of phase 1 are
   * where those of phase 0 are.
   */
  fun draw(scope: DrawScope, picture: ImageBitmap, tilePixels: Float, phase: Float) {
    if (picture !== image) {
      builder.child(
        "flow",
        picture
          .asSkiaBitmap()
          .makeShader(FilterTileMode.CLAMP, FilterTileMode.CLAMP, nearest, null),
      )
      image = picture
    }
    with(scope) {
      // the display and the zoom of the map scale the canvas before it reaches the screen
      val device = drawContext.canvas.skiaCanvas.localToDeviceAsMatrix33.mat
      builder.uniform("tilePixels", tilePixels)
      builder.uniform("edge", 1f / (tilePixels * hypot(device[0], device[3])))
      builder.uniform("phase", phase)
      builder.uniform("maxSpacing", FlowLines.MAX_SPACING)
      drawRect(
        ShaderBrush(builder.makeShader().asComposeShader()),
        topLeft = Offset.Zero,
        size =
          Size(
            picture.width / FlowMap.PIXELS_PER_TILE * tilePixels,
            picture.height * tilePixels,
          ),
      )
    }
  }
}
