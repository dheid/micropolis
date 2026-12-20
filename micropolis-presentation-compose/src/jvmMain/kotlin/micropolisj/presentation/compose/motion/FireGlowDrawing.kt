package micropolisj.presentation.compose.motion

import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.asComposeShader
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import micropolisj.presentation.client.maplook.motion.FireLight
import micropolisj.presentation.compose.map.SHEET_TILE
import org.jetbrains.skia.FilterMipmap
import org.jetbrains.skia.FilterMode
import org.jetbrains.skia.FilterTileMode
import org.jetbrains.skia.Image
import org.jetbrains.skia.Matrix33
import org.jetbrains.skia.MipmapMode
import org.jetbrains.skia.RuntimeEffect
import org.jetbrains.skia.RuntimeShaderBuilder

// compiled once; the effect holds no state of a drawing
private val fireGlowEffect: RuntimeEffect = RuntimeEffect.makeForShader(FIRE_GLOW_SHADER)

private val nearest = FilterMipmap(FilterMode.NEAREST, MipmapMode.NONE)

/**
 * Adds the glow of the fires of [fires] to the map, where a tile is [tileSize] pixels large and
 * [millis] is the time of the flicker. The light is added, so it never darkens a pixel. It runs for
 * the pixels on the screen only, so the map must clip to its box.
 */
internal fun DrawScope.drawFireGlow(fires: Image, tileSize: Int, millis: Int) {
  val s = tileSize / SHEET_TILE.toFloat()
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
      (fires.width * tileSize).toFloat(),
      (fires.height * tileSize).toFloat(),
      paint,
    )
  }
}
