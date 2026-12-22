package micropolisj.presentation.compose.light

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.asComposeShader
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import micropolisj.presentation.client.maplook.light.Altitude
import micropolisj.presentation.client.maplook.light.CloudDrift
import micropolisj.presentation.compose.map.UNITS_PER_TILE
import org.jetbrains.skia.Matrix33
import org.jetbrains.skia.RuntimeEffect
import org.jetbrains.skia.RuntimeShaderBuilder

// compiled once; the effect holds no state of a drawing
private val highCloudEffect: RuntimeEffect = RuntimeEffect.makeForShader(HIGH_CLOUD_SHADER)

/**
 * What the layer of haze and clouds needs to know: the map of [columns] by [rows] tiles [tileSize]
 * pixels large, the clouds drifted for [millis] milliseconds, the sun at [sunLevel] (0 to 1), the
 * [strength] of the layer for the zoom (0 to 1, `Altitude.strengthOf`), the scroll position
 * [originX], [originY] in tiles and the [pointer] in tiles, or null where there is none.
 */
internal class CloudSky(
  val columns: Int,
  val rows: Int,
  val tileSize: Int,
  val millis: Int,
  val sunLevel: Float,
  val strength: Float,
  val originX: Float,
  val originY: Float,
  val pointer: Offset?,
)

/**
 * Lays the haze and the clouds of [sky] over the map in the pixels of the map. The field of clouds
 * is the one of the cloud shadows, moved on by the wind and by the parallax of the scroll, so the
 * clouds pass faster than the map. It runs for the pixels on the screen only, so the map must clip
 * to its box.
 */
internal fun DrawScope.drawHighClouds(sky: CloudSky) {
  val s = sky.tileSize / UNITS_PER_TILE.toFloat()
  val builder = RuntimeShaderBuilder(highCloudEffect)
  builder.uniform(
    "offset",
    CloudDrift.offsetX(sky.millis) - Altitude.parallaxShiftTiles(sky.originX),
    CloudDrift.offsetY(sky.millis) - Altitude.parallaxShiftTiles(sky.originY),
  )
  builder.uniform("cell", CloudDrift.CELL_TILES.toFloat())
  builder.uniform("cells", CloudDrift.CELLS_PER_PATTERN.toFloat())
  builder.uniform("coverFrom", Altitude.COVER_FROM)
  builder.uniform("coverTo", Altitude.COVER_TO)
  builder.uniform("haze", Altitude.MAX_HAZE)
  builder.uniform("cloudOpacity", Altitude.MAX_CLOUD_OPACITY)
  builder.uniform("shade", Altitude.brightnessOf(sky.sunLevel))
  builder.uniform("opacity", Altitude.opacityOf(sky.sunLevel))
  builder.uniform("strength", sky.strength)
  builder.uniform("pointer", sky.pointer?.x ?: 0f, sky.pointer?.y ?: 0f)
  builder.uniform("hasPointer", if (sky.pointer == null) 0f else 1f)
  builder.uniform("core", Altitude.CLEAR_CORE_TILES)
  builder.uniform("radius", Altitude.CLEAR_RADIUS_TILES)
  val paint =
    Paint().apply {
      isAntiAlias = false
      shader = builder.makeShader(Matrix33(s, 0f, 0f, 0f, s, 0f, 0f, 0f, 1f)).asComposeShader()
    }
  drawIntoCanvas {
    it.drawRect(
      0f,
      0f,
      (sky.columns * sky.tileSize).toFloat(),
      (sky.rows * sky.tileSize).toFloat(),
      paint,
    )
  }
}
