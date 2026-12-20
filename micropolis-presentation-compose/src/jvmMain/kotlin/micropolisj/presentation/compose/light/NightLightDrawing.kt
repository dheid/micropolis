package micropolisj.presentation.compose.light

import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.asComposeShader
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import micropolisj.presentation.client.maplook.light.NightLights
import micropolisj.presentation.compose.map.SHEET_TILE
import org.jetbrains.skia.Matrix33
import org.jetbrains.skia.RuntimeEffect
import org.jetbrains.skia.RuntimeShaderBuilder

// compiled once; the effect holds no state of a drawing
private val nightLightEffect: RuntimeEffect = RuntimeEffect.makeForShader(NIGHT_LIGHT_SHADER)

/**
 * Adds the light of the lamps and floodlights of [lights] to the map, where a tile is [tileSize]
 * pixels large and the lights burn [level] of the full (0 to 1). The light is added, so it never
 * darkens a pixel; it runs for the pixels on the screen only, so the map must clip to its box.
 */
internal fun DrawScope.drawNightLights(lights: LightPicture, tileSize: Int, level: Float) {
  val s = tileSize / SHEET_TILE.toFloat()
  val builder = RuntimeShaderBuilder(nightLightEffect)
  builder.child("lights", lights.shader())
  builder.uniform("spread", NightLights.SPREAD_TILES)
  builder.uniform("centerShare", NightLights.CENTER_SHARE)
  builder.uniform("level", level)
  builder.uniform("intensity", NightLights.INTENSITY)
  val paint =
    Paint().apply {
      isAntiAlias = false
      blendMode = BlendMode.Plus
      shader = builder.makeShader(Matrix33(s, 0f, 0f, 0f, s, 0f, 0f, 0f, 1f)).asComposeShader()
    }
  drawIntoCanvas {
    it.drawRect(
      0f,
      0f,
      (lights.width * tileSize).toFloat(),
      (lights.height * tileSize).toFloat(),
      paint,
    )
  }
}
