package micropolisj.presentation.compose.effect

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.RenderEffect
import androidx.compose.ui.graphics.asComposeRenderEffect
import org.jetbrains.skia.ImageFilter
import org.jetbrains.skia.RuntimeEffect
import org.jetbrains.skia.RuntimeShaderBuilder

/**
 * A shader that runs over the finished picture of tiles and sprites of the map, such as a blur or a
 * glow. [sksl] reads that picture from its `uniform shader content`; [uniforms] sets whatever else
 * it declares, for a map of the given size.
 */
internal class MapPostEffect(
  val sksl: String,
  val uniforms: (RuntimeShaderBuilder, Size) -> Unit = { _, _ -> },
) {
  // compiled once, not for every frame
  private val effect by lazy { RuntimeEffect.makeForShader(sksl) }

  /** The effect for a map of [size] pixels. */
  fun renderEffect(size: Size): RenderEffect {
    val builder = RuntimeShaderBuilder(effect)
    uniforms(builder, size)
    return ImageFilter.makeRuntimeShader(builder, "content", null).asComposeRenderEffect()
  }
}
