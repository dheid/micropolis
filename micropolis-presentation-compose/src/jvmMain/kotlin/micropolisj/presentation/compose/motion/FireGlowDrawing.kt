package micropolisj.presentation.compose.motion

import micropolisj.presentation.client.maplook.motion.FireLight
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
private val fireGlowEffect: RuntimeEffect = RuntimeEffect.makeForShader(FIRE_GLOW_SHADER)

private val nearest = FilterMipmap(FilterMode.NEAREST, MipmapMode.NONE)

/**
 * The glow of the fires of [fires] on the map, where a tile is [tileSize] pixels large and [millis]
 * is the time of the flicker. It is light to add to the map.
 */
internal fun fireGlowShader(fires: Image, tileSize: Int, millis: Int): Shader {
  val s = tileSize / UNITS_PER_TILE.toFloat()
  val builder = RuntimeShaderBuilder(fireGlowEffect)
  builder.child(
    "fires",
    fires.makeShader(FilterTileMode.DECAL, FilterTileMode.DECAL, nearest, null),
  )
  builder.uniform("time", millis.toFloat())
  builder.uniform("radius", FireLight.GLOW_TILES)
  builder.uniform("strength", FireLight.STRENGTH)
  builder.uniform("low", FireLight.LOW)
  builder.uniform("high", FireLight.HIGH)
  builder.uniform("slowPeriod", FireLight.SLOW_PERIOD_MILLIS.toFloat())
  builder.uniform("fastPeriod", FireLight.FAST_PERIOD_MILLIS.toFloat())
  builder.uniform("phasePerColumn", FireLight.PHASE_PER_COLUMN.toFloat())
  builder.uniform("phasePerRow", FireLight.PHASE_PER_ROW.toFloat())
  builder.uniform("phases", FireLight.PHASES.toFloat())
  return builder.makeShader(Matrix33(s, 0f, 0f, 0f, s, 0f, 0f, 0f, 1f))
}
