package micropolisj.presentation.compose.motion

import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.asComposeShader
import androidx.compose.ui.graphics.asSkiaBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import micropolisj.foundation.map.CityLocation
import micropolisj.presentation.client.maplook.PanelGlint
import micropolisj.presentation.compose.loadGameImage
import micropolisj.presentation.compose.map.MapScene
import micropolisj.presentation.compose.map.PANEL_GLINT_SHADER
import micropolisj.presentation.compose.map.SHEET_TILE
import org.jetbrains.skia.FilterTileMode
import org.jetbrains.skia.Image
import org.jetbrains.skia.Matrix33
import org.jetbrains.skia.RuntimeEffect
import org.jetbrains.skia.RuntimeShaderBuilder

// compiled once; the effect holds no state of a drawing
private val glintEffect: RuntimeEffect = RuntimeEffect.makeForShader(PANEL_GLINT_SHADER)

/** The picture of the plant, which says in the shader where its panels are. */
private val plantPicture by lazy {
  Image.makeFromBitmap(loadGameImage("/game-images/tiles/solar.png").asSkiaBitmap())
    .makeShader(FilterTileMode.CLAMP, FilterTileMode.CLAMP)
}

/**
 * The glints of one drawing of the map: the [plants] with power in view and the time of their
 * cycle, [millis], which is negative before the clock started.
 */
internal class PanelGlints(val plants: () -> List<CityLocation>, val millis: () -> Int)

/** Adds the running glints to the panels of the solar power plants, under the sprites. */
internal fun DrawScope.drawPanelGlints(scene: MapScene) {
  val glints = scene.panelGlints ?: return
  val millis = glints.millis()
  if (millis < 0) return
  for (center in glints.plants()) {
    val progress = PanelGlint.progress(center.x, center.y, millis, scene.night)
    if (progress >= 0) {
      drawGlint(scene, center, PanelGlint.bandCenter(progress).toFloat())
    }
  }
}

private fun DrawScope.drawGlint(scene: MapScene, center: CityLocation, band: Float) {
  val size = scene.tileSize
  val scale = size / SHEET_TILE.toFloat()
  val left = (center.x - 1) * size
  val top = (center.y - 1) * size
  val builder = RuntimeShaderBuilder(glintEffect)
  builder.child("picture", plantPicture)
  builder.uniform("center", band)
  builder.uniform("band", PanelGlint.BAND_PIXELS.toFloat())
  builder.uniform("strength", PanelGlint.MAX_GLINT)
  val tiles = scene.layer.city.tiles()
  val paint =
    Paint().apply {
      isAntiAlias = false
      blendMode = BlendMode.Plus
    }
  drawIntoCanvas { canvas ->
    for (row in 0 until PanelGlint.PLANT_TILES) {
      // an earthquake shakes each row on its own
      val y = top + row * size
      val x = left + scene.rowOffset(center.y - 1 + row)
      paint.shader =
        builder
          .makeShader(Matrix33(scale, 0f, x.toFloat(), 0f, scale, top.toFloat(), 0f, 0f, 1f))
          .asComposeShader()
      for (column in 0 until PanelGlint.PLANT_TILES) {
        val cell = tiles.getTile(center.x - 1 + column, center.y - 1 + row).code
        if (PanelGlint.isPlantTile(cell, column, row)) {
          val from = x + column * size
          canvas.drawRect(
            from.toFloat(),
            y.toFloat(),
            (from + size).toFloat(),
            (y + size).toFloat(),
            paint,
          )
        }
      }
    }
  }
}
