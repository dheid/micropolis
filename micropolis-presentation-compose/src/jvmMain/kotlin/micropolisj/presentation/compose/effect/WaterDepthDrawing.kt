package micropolisj.presentation.compose.effect

import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.asComposeShader
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import micropolisj.presentation.client.maplook.terrain.WaterDepth
import micropolisj.presentation.compose.map.UNITS_PER_TILE
import org.jetbrains.skia.FilterMipmap
import org.jetbrains.skia.FilterMode
import org.jetbrains.skia.FilterTileMode
import org.jetbrains.skia.Image
import org.jetbrains.skia.Matrix33
import org.jetbrains.skia.MipmapMode
import org.jetbrains.skia.RuntimeEffect
import org.jetbrains.skia.RuntimeShaderBuilder

// compiled once; the effect holds no state of a drawing
private val depthEffect: RuntimeEffect = RuntimeEffect.makeForShader(WATER_DEPTH_SHADER)

// linear, so that the depth falls smoothly toward a shore; clamped, so that the sea goes on past
// the edge of the map
private val linear = FilterMipmap(FilterMode.LINEAR, MipmapMode.NONE)

// the tints never change, so no array is made per frame
private val deepTint: FloatArray = WaterDepth.deepTint()
private val shallowTint: FloatArray = WaterDepth.shallowTint()

/**
 * Darkens the water of [water] (one pixel per tile) by its depth, tints the shallows and lets
 * sunlight glitter on it, [glitterLevel] strong (0 to 1) at [millis] of its cycle, where the map
 * has [columns] by [rows] tiles of [tileSize] pixels. It runs for the pixels on the screen only, so
 * the map must clip to its box.
 */
internal fun DrawScope.drawWaterDepth(
  water: Image,
  columns: Int,
  rows: Int,
  tileSize: Int,
  glitterLevel: Float,
  millis: Int,
) {
  val s = tileSize / UNITS_PER_TILE.toFloat()
  val builder = RuntimeShaderBuilder(depthEffect)
  builder.child(
    "water",
    water.makeShader(FilterTileMode.CLAMP, FilterTileMode.CLAMP, linear, null),
  )
  builder.uniform("deepTiles", WaterDepth.DEEP_TILES.toFloat())
  builder.uniform("maxDepth", WaterDepth.MAX_DEPTH)
  builder.uniform("shallowStrength", WaterDepth.SHALLOW_STRENGTH)
  builder.uniform("deepTint", deepTint)
  builder.uniform("shallowTint", shallowTint)
  builder.uniform("glitterShare", WaterDepth.GLITTER_SHARE)
  builder.uniform("glitterLit", WaterDepth.GLITTER_LIT)
  builder.uniform("maxGlitter", WaterDepth.MAX_GLITTER)
  builder.uniform("glitterPhase", WaterDepth.glitterPhaseOf(millis))
  builder.uniform("glitterLevel", glitterLevel)
  val paint =
    Paint().apply {
      isAntiAlias = false
      shader = builder.makeShader(Matrix33(s, 0f, 0f, 0f, s, 0f, 0f, 0f, 1f)).asComposeShader()
    }
  drawIntoCanvas {
    it.drawRect(0f, 0f, (columns * tileSize).toFloat(), (rows * tileSize).toFloat(), paint)
  }
}
