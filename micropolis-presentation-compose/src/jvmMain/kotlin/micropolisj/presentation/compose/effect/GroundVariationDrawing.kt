package micropolisj.presentation.compose.effect

import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.asComposeShader
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import micropolisj.presentation.client.maplook.terrain.GroundVariation
import micropolisj.presentation.compose.map.MapLayer
import micropolisj.presentation.compose.map.SHEET_TILE
import org.jetbrains.skia.FilterMipmap
import org.jetbrains.skia.FilterMode
import org.jetbrains.skia.FilterTileMode
import org.jetbrains.skia.Matrix33
import org.jetbrains.skia.MipmapMode
import org.jetbrains.skia.RuntimeEffect
import org.jetbrains.skia.RuntimeShaderBuilder

// compiled once; the effect holds no state of a drawing
private val groundEffect: RuntimeEffect = RuntimeEffect.makeForShader(GROUND_VARIATION_SHADER)

private val linear = FilterMipmap(FilterMode.LINEAR, MipmapMode.NONE)

/**
 * Lets the ground of [layer] drift in brightness and hue over patches of
 * `GroundVariation.PATCH_TILES` tiles, fixed to the map, where [tileSize] is the size of a tile on
 * the screen. It runs for the pixels on the screen only, so the map must clip to its box.
 */
internal fun DrawScope.drawGroundVariation(layer: MapLayer, tileSize: Int) {
  val columns = layer.image.width / SHEET_TILE
  val rows = layer.image.height / SHEET_TILE
  val s = tileSize / SHEET_TILE.toFloat()
  val builder = RuntimeShaderBuilder(groundEffect)
  builder.child(
    "mask",
    layer.groundMask().makeShader(FilterTileMode.CLAMP, FilterTileMode.CLAMP, linear, null),
  )
  builder.uniform("patch", (GroundVariation.PATCH_TILES * SHEET_TILE).toFloat())
  builder.uniform("light", GroundVariation.MAX_LIGHT)
  builder.uniform("hue", GroundVariation.MAX_HUE)
  val paint =
    Paint().apply {
      isAntiAlias = false
      blendMode = BlendMode.Softlight
      shader = builder.makeShader(Matrix33(s, 0f, 0f, 0f, s, 0f, 0f, 0f, 1f)).asComposeShader()
    }
  drawIntoCanvas {
    it.drawRect(0f, 0f, (columns * tileSize).toFloat(), (rows * tileSize).toFloat(), paint)
  }
}
