package micropolisj.presentation.compose.light

import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.asComposeShader
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import micropolisj.presentation.client.maplook.light.NightLights
import micropolisj.presentation.client.maplook.light.WaterMirror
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
private val waterMirrorEffect: RuntimeEffect = RuntimeEffect.makeForShader(WATER_MIRROR_SHADER)

// a tile is water or it is not, so the mask is not blended
private val nearest = FilterMipmap(FilterMode.NEAREST, MipmapMode.NONE)

// the weights never change, so no array is made per frame
private val weights: FloatArray = WaterMirror.weights()

/**
 * Adds the reflection of the lights of [lights] to the water of [water] (one pixel per tile), where
 * a tile is [tileSize] pixels large, the lights burn [level] of the full (0 to 1) and the waves
 * have moved [millis] milliseconds. The light is added, so it never darkens a pixel; it runs for
 * the pixels on the screen only, so the map must clip to its box.
 */
internal fun DrawScope.drawWaterMirror(
  lights: LightPicture,
  water: Image,
  tileSize: Int,
  level: Float,
  millis: Int,
) {
  val s = tileSize / SHEET_TILE.toFloat()
  val builder = RuntimeShaderBuilder(waterMirrorEffect)
  builder.child("lights", lights.shader())
  builder.child(
    "water",
    water.makeShader(FilterTileMode.DECAL, FilterTileMode.DECAL, nearest, null),
  )
  builder.uniform("weights", weights)
  builder.uniform("reach", WaterMirror.REACH_TILES)
  builder.uniform("waver", WaterMirror.WAVER)
  builder.uniform("phase", WaterMirror.phaseOf(millis))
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
