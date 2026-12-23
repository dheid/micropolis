package micropolisj.presentation.compose.motion

import micropolisj.presentation.client.maplook.motion.RadiationGlow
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
private val radiationEffect: RuntimeEffect = RuntimeEffect.makeForShader(RADIATION_SHADER)

private val nearest = FilterMipmap(FilterMode.NEAREST, MipmapMode.NONE)

/**
 * The green glow of the radioactive tiles of [tiles] on the map, where a tile is [tileSize] pixels
 * large and [millis] is the time of the pulse. It is light to add to the map.
 */
internal fun radiationGlowShader(tiles: Image, tileSize: Int, millis: Int): Shader {
  val s = tileSize / UNITS_PER_TILE.toFloat()
  val builder = RuntimeShaderBuilder(radiationEffect)
  builder.child(
    "tiles",
    tiles.makeShader(FilterTileMode.DECAL, FilterTileMode.DECAL, nearest, null),
  )
  builder.uniform("time", millis.toFloat())
  builder.uniform("radius", RadiationGlow.GLOW_TILES)
  builder.uniform("strength", RadiationGlow.STRENGTH)
  builder.uniform("low", RadiationGlow.LOW)
  builder.uniform("high", RadiationGlow.HIGH)
  builder.uniform("period", RadiationGlow.PULSE_MILLIS.toFloat())
  return builder.makeShader(Matrix33(s, 0f, 0f, 0f, s, 0f, 0f, 0f, 1f))
}
