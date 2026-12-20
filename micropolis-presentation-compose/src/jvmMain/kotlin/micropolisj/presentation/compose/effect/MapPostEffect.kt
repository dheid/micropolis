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
 * it declares, for a map of the given size. [finish] makes further steps out of what the shader
 * returned and what it read (null: the picture of the map).
 */
internal class MapPostEffect(
  val sksl: String,
  val uniforms: (RuntimeShaderBuilder, Size) -> Unit = { _, _ -> },
  val finish: (shaded: ImageFilter, input: ImageFilter?) -> ImageFilter = { shaded, _ -> shaded },
) {
  // compiled once, not for every frame
  private val effect by lazy { RuntimeEffect.makeForShader(sksl) }

  /**
   * The effect for a map of [size] pixels on the picture of [input], or on the picture of the map
   * without one.
   */
  fun filter(size: Size, input: ImageFilter?): ImageFilter {
    val builder = RuntimeShaderBuilder(effect)
    uniforms(builder, size)
    return finish(ImageFilter.makeRuntimeShader(builder, "content", input), input)
  }
}

/**
 * The [effects] one after the other for a map of [size] pixels, the first one on the picture of the
 * map. The renderer runs the whole chain in one pass over the layer. There must be an effect.
 */
internal fun renderEffectOf(effects: List<MapPostEffect>, size: Size): RenderEffect =
  effects
    .drop(1)
    .fold(effects.first().filter(size, null)) { input, effect -> effect.filter(size, input) }
    .asComposeRenderEffect()
