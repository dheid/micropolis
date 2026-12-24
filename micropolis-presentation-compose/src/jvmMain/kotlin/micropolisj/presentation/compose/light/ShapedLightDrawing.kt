package micropolisj.presentation.compose.light

import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.asComposeShader
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import kotlin.math.cos
import kotlin.math.sin
import micropolisj.presentation.client.maplook.light.BuildingShadow
import micropolisj.presentation.client.maplook.light.ShapedLight
import micropolisj.presentation.client.maplook.light.SunLight
import micropolisj.presentation.compose.effect.bindSoftBorders
import micropolisj.presentation.compose.map.MapLayer
import micropolisj.presentation.compose.map.atlasShader
import micropolisj.presentation.compose.map.bindAtlasSize
import micropolisj.presentation.compose.map.bindNumbers
import org.jetbrains.skia.Matrix33
import org.jetbrains.skia.RuntimeEffect
import org.jetbrains.skia.RuntimeShaderBuilder

// compiled once; the effect holds no state of a drawing
private val shapedLightEffect: RuntimeEffect = RuntimeEffect.makeForShader(SHAPED_LIGHT_SHADER)

/**
 * Lights the shapes that the height pictures of the [layer] tell by the [sun] and throws their
 * shadows, where a tile is [tileSize] pixels large; a layer without height pictures stays as it is.
 * It lies over the tiles and runs for the pixels on the screen only, so the map must clip to its
 * box.
 */
internal fun DrawScope.drawShapedLight(layer: MapLayer, tileSize: Int, sun: SunLight) {
  val shapes = layer.shapes ?: return
  // the shader counts in the pixels of the atlas
  val s = tileSize / layer.atlas.tileSize.toFloat()
  val builder = RuntimeShaderBuilder(shapedLightEffect)
  val numbers = bindNumbers(builder, layer)
  builder.child("atlas", atlasShader(layer.atlas))
  builder.child("shapes", atlasShader(shapes))
  builder.child("ground", layer.heights.steppedShader())
  bindAtlasSize(builder, layer)
  bindSoftBorders(builder, layer, bent = false, unused = numbers)
  bindSun(builder, sun)
  val paint =
    Paint().apply {
      isAntiAlias = false
      shader = builder.makeShader(Matrix33(s, 0f, 0f, 0f, s, 0f, 0f, 0f, 1f)).asComposeShader()
    }
  drawIntoCanvas {
    it.drawRect(
      0f,
      0f,
      (layer.columns * tileSize).toFloat(),
      (layer.rows * tileSize).toFloat(),
      paint,
    )
  }
}

private fun bindSun(builder: RuntimeShaderBuilder, sun: SunLight) {
  builder.uniform("sun", BuildingShadow.SUN_X, BuildingShadow.SUN_Y)
  builder.uniform("slope", sun.slope)
  builder.uniform("stepTiles", ShapedLight.STEP_TILES)
  builder.uniform("shade", ShapedLight.MAX_SHADE * sun.shade)
  builder.uniform("light", sun.light)
  builder.uniform("maxLight", ShapedLight.MAX_LIGHT)
  bindDirection(builder, "lowSun", ShapedLight.LOW_DEGREES)
  builder.uniform("lowGain", ShapedLight.LOW_GAIN)
  bindDirection(builder, "noonSun", ShapedLight.NOON_DEGREES)
  builder.uniform("paintedGain", ShapedLight.PAINTED_GAIN)
  builder.uniform("lampLuma", ShapedLight.LAMP_LUMA)
}

// the unit vector toward a sun that stands at the height of [degrees]; the third axis points up
private fun bindDirection(builder: RuntimeShaderBuilder, name: String, degrees: Float) {
  val height = Math.toRadians(degrees.toDouble())
  val level = cos(height).toFloat()
  builder.uniform(
    name,
    BuildingShadow.SUN_X * level,
    BuildingShadow.SUN_Y * level,
    sin(height).toFloat(),
  )
}
