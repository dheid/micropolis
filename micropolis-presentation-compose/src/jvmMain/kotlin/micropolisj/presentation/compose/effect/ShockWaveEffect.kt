package micropolisj.presentation.compose.effect

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import micropolisj.presentation.compose.map.SHOCK_WAVE_EFFECT

/**
 * The ring of a shock wave at one moment, in pixels of the screen: its [center] and [radius], half
 * its [width], how far it moves a pixel at full strength ([reach]), and its [strength] from 1 to 0.
 */
internal data class WaveShape(
  val center: Offset,
  val radius: Float,
  val width: Float,
  val reach: Float,
  val strength: Float,
)

/**
 * The effect that bends the map along the ring of [shape]. A change of the shape draws the layer of
 * the effect again without composing it again; without a shape it keeps the picture.
 */
internal class ShockWaveEffect {
  var shape: WaveShape? by mutableStateOf(null)

  val effect: MapPostEffect =
    MapPostEffect(
      SHOCK_WAVE_EFFECT,
      uniforms = { builder, size ->
        val ring = shape
        builder.uniform("size", size.width, size.height)
        builder.uniform("center", ring?.center?.x ?: 0f, ring?.center?.y ?: 0f)
        builder.uniform("radius", ring?.radius ?: 0f)
        // the shader divides by the width
        builder.uniform("width", ring?.width ?: 1f)
        builder.uniform("reach", ring?.reach ?: 0f)
        builder.uniform("strength", ring?.strength ?: 0f)
      },
    )
}
