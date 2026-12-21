package micropolisj.presentation.compose.motion

import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.asComposeShader
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import micropolisj.presentation.client.maplook.motion.RadiationGlow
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
private val radiationEffect: RuntimeEffect = RuntimeEffect.makeForShader(RADIATION_SHADER)

private val nearest = FilterMipmap(FilterMode.NEAREST, MipmapMode.NONE)

/**
 * Adds the green glow of the radioactive tiles of [tiles] to the map, where a tile is [tileSize]
 * pixels large and [millis] is the time of the pulse. The light is added, so it never darkens a
 * pixel. It runs for the pixels on the screen only, so the map must clip to its box.
 */
internal fun DrawScope.drawRadiationGlow(tiles: Image, tileSize: Int, millis: Int) {
  val s = tileSize / SHEET_TILE.toFloat()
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
      (tiles.width * tileSize).toFloat(),
      (tiles.height * tileSize).toFloat(),
      paint,
    )
  }
}
