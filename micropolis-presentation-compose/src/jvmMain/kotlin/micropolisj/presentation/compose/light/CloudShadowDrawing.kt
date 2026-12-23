package micropolisj.presentation.compose.light

import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.asComposeShader
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import micropolisj.presentation.client.maplook.light.CloudDrift
import micropolisj.presentation.compose.map.UNITS_PER_TILE
import org.jetbrains.skia.Matrix33
import org.jetbrains.skia.RuntimeEffect
import org.jetbrains.skia.RuntimeShaderBuilder

// compiled once; the effect holds no state of a drawing
private val cloudShadowEffect: RuntimeEffect = RuntimeEffect.makeForShader(CLOUD_SHADOW_SHADER)

/**
 * Lays the shadows of the clouds over a map of [columns] by [rows] tiles, where a tile is
 * [tileSize] pixels large, the field of clouds has drifted for [millis] milliseconds and the sun
 * shines at [level] of its strength (0 to 1). The shadow is black over the tiles, so it only
 * darkens; it runs for the pixels on the screen only, so the map must clip to its box.
 */
internal fun DrawScope.drawCloudShadows(
  columns: Int,
  rows: Int,
  tileSize: Int,
  millis: Int,
  level: Float,
) {
  val s = tileSize / UNITS_PER_TILE.toFloat()
  val builder = RuntimeShaderBuilder(cloudShadowEffect)
  builder.uniform("offset", CloudDrift.offsetX(millis), CloudDrift.offsetY(millis))
  builder.uniform("cell", CloudDrift.CELL_TILES.toFloat())
  builder.uniform("cells", CloudDrift.CELLS_PER_PATTERN.toFloat())
  builder.uniform("coverFrom", CloudDrift.COVER_FROM)
  builder.uniform("coverTo", CloudDrift.COVER_TO)
  builder.uniform("maxShade", CloudDrift.MAX_SHADE)
  builder.uniform("level", level)
  val paint =
    Paint().apply {
      isAntiAlias = false
      shader = builder.makeShader(Matrix33(s, 0f, 0f, 0f, s, 0f, 0f, 0f, 1f)).asComposeShader()
    }
  drawIntoCanvas {
    it.drawRect(0f, 0f, (columns * tileSize).toFloat(), (rows * tileSize).toFloat(), paint)
  }
}
