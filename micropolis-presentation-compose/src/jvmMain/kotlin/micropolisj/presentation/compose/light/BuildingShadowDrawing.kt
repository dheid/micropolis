package micropolisj.presentation.compose.light

import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.asComposeShader
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import micropolisj.presentation.client.maplook.light.BuildingShadow
import micropolisj.presentation.compose.map.UNITS_PER_TILE
import org.jetbrains.skia.Matrix33
import org.jetbrains.skia.RuntimeEffect
import org.jetbrains.skia.RuntimeShaderBuilder
import org.jetbrains.skia.Shader

// compiled once; the effect holds no state of a drawing
private val buildingShadowEffect: RuntimeEffect =
  RuntimeEffect.makeForShader(BUILDING_SHADOW_SHADER)

/**
 * The shadows of the tall buildings of [heights] as a shader, [level] of their full strength (0 to
 * 1), placed by [matrix] (the identity gives the pixels of 16 to a tile).
 */
internal fun buildingShadowShader(heights: HeightPicture, level: Float, matrix: Matrix33): Shader {
  val builder = RuntimeShaderBuilder(buildingShadowEffect)
  builder.child("ground", heights.steppedShader())
  builder.child("raised", heights.blendedShader())
  builder.uniform("sun", BuildingShadow.SUN_X, BuildingShadow.SUN_Y)
  builder.uniform("stepTiles", BuildingShadow.STEP_TILES)
  builder.uniform("fullLength", BuildingShadow.FULL_HEIGHT_LENGTH_TILES)
  builder.uniform("soft", BuildingShadow.SOFT_TILES)
  builder.uniform("shade", BuildingShadow.MAX_SHADE * level)
  return builder.makeShader(matrix)
}

/**
 * Throws the shadows of the tall buildings of [heights] onto their neighbors, where a tile is
 * [tileSize] pixels large and the shadows are [level] of their full strength (0 to 1). The shadow
 * is black over the tiles, so it only darkens; it runs for the pixels on the screen only, so the
 * map must clip to its box.
 */
internal fun DrawScope.drawBuildingShadows(heights: HeightPicture, tileSize: Int, level: Float) {
  val s = tileSize / UNITS_PER_TILE.toFloat()
  val paint =
    Paint().apply {
      isAntiAlias = false
      shader =
        buildingShadowShader(heights, level, Matrix33(s, 0f, 0f, 0f, s, 0f, 0f, 0f, 1f))
          .asComposeShader()
    }
  drawIntoCanvas {
    it.drawRect(
      0f,
      0f,
      (heights.width * tileSize).toFloat(),
      (heights.height * tileSize).toFloat(),
      paint,
    )
  }
}
