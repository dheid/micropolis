package micropolisj.presentation.compose.light

import micropolisj.presentation.client.maplook.light.NightLights
import micropolisj.presentation.compose.map.UNITS_PER_TILE
import org.jetbrains.skia.Matrix33
import org.jetbrains.skia.RuntimeEffect
import org.jetbrains.skia.RuntimeShaderBuilder
import org.jetbrains.skia.Shader

// compiled once; the effect holds no state of a drawing
private val nightLightEffect: RuntimeEffect = RuntimeEffect.makeForShader(NIGHT_LIGHT_SHADER)

/**
 * The light of the lamps and floodlights of [lights] on the map, where a tile is [tileSize] pixels
 * large and the lights burn [level] of the full (0 to 1). It is light to add to the map.
 */
internal fun nightLightShader(lights: LightPicture, tileSize: Int, level: Float): Shader {
  val s = tileSize / UNITS_PER_TILE.toFloat()
  val builder = RuntimeShaderBuilder(nightLightEffect)
  builder.child("lights", lights.shader())
  builder.uniform("spread", NightLights.SPREAD_TILES)
  builder.uniform("centerShare", NightLights.CENTER_SHARE)
  builder.uniform("level", level)
  builder.uniform("intensity", NightLights.INTENSITY)
  return builder.makeShader(Matrix33(s, 0f, 0f, 0f, s, 0f, 0f, 0f, 1f))
}
