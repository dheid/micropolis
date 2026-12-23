package micropolisj.presentation.compose.light

import micropolisj.presentation.client.maplook.light.NightLights
import micropolisj.presentation.client.maplook.light.WaterMirror
import micropolisj.presentation.compose.map.UNITS_PER_TILE
import org.jetbrains.skia.FilterMipmap
import org.jetbrains.skia.FilterMode
import org.jetbrains.skia.FilterTileMode
import org.jetbrains.skia.Image
import org.jetbrains.skia.Matrix33
import org.jetbrains.skia.MipmapMode
import org.jetbrains.skia.RuntimeEffect
import org.jetbrains.skia.RuntimeShaderBuilder
import org.jetbrains.skia.Shader

// compiled once; the effect holds no state of a drawing
private val waterMirrorEffect: RuntimeEffect = RuntimeEffect.makeForShader(WATER_MIRROR_SHADER)

// blended between the tiles, so that the reflection fades toward a shore
private val linear = FilterMipmap(FilterMode.LINEAR, MipmapMode.NONE)

// the weights never change, so no array is made per frame
private val weights: FloatArray = WaterMirror.weights()

/**
 * The reflection of the lights of [lights] on the water of [water] (one pixel per tile), where a
 * tile is [tileSize] pixels large, the lights burn [level] of the full (0 to 1) and the waves have
 * moved [millis] milliseconds. It is light to add to the map.
 */
internal fun waterMirrorShader(
  lights: LightPicture,
  water: Image,
  tileSize: Int,
  level: Float,
  millis: Int,
): Shader {
  val s = tileSize / UNITS_PER_TILE.toFloat()
  val builder = RuntimeShaderBuilder(waterMirrorEffect)
  builder.child("lights", lights.shader())
  builder.child(
    "water",
    water.makeShader(FilterTileMode.DECAL, FilterTileMode.DECAL, linear, null),
  )
  builder.uniform("weights", weights)
  builder.uniform("reach", WaterMirror.REACH_TILES)
  builder.uniform("waver", WaterMirror.WAVER)
  builder.uniform("phase", WaterMirror.phaseOf(millis))
  builder.uniform("level", level)
  builder.uniform("intensity", NightLights.INTENSITY)
  return builder.makeShader(Matrix33(s, 0f, 0f, 0f, s, 0f, 0f, 0f, 1f))
}
