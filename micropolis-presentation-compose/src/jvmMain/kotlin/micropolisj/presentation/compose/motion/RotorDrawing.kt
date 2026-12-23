package micropolisj.presentation.compose.motion

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import micropolisj.presentation.client.maplook.GraphicsSet
import micropolisj.presentation.client.maplook.RotorSpin
import micropolisj.presentation.client.maplook.TileTint
import micropolisj.presentation.client.maplook.TileTints
import micropolisj.presentation.client.maplook.light.DayLight
import micropolisj.presentation.compose.GamePicture
import micropolisj.presentation.compose.loadGamePicture
import micropolisj.presentation.compose.map.MapScaling
import micropolisj.presentation.compose.map.MapScene
import micropolisj.presentation.compose.map.SpriteImages
import micropolisj.presentation.compose.map.UNITS_PER_TILE
import micropolisj.presentation.compose.map.onScreen

/**
 * The picture of the blades of the wind power plant in the graphics [set], recolored once for each
 * light.
 */
internal class RotorImages(set: GraphicsSet = GraphicsSet.classic()) {
  private val blades by lazy { loadGamePicture(set, "sprites", "rotor.png") }
  private val tinted = mutableMapOf<TileTint, GamePicture>()

  /** The blades in the light of [tint], recolored as [sprites] are. */
  fun blades(tint: TileTint, sprites: SpriteImages): GamePicture =
    if (tint === TileTints.none()) blades
    else tinted.getOrPut(tint) { sprites.recolored(blades, tint) }
}

private const val PERMILLE = 1000f

/**
 * Draws the blades of every turning rotor of the tiles in [shown] (in sixteenths of a tile) over
 * its tower, turned around the hub, in the light of the sprites.
 */
internal fun DrawScope.drawRotors(
  scene: MapScene,
  images: RotorImages,
  sprites: SpriteImages,
  shown: IntRect,
) {
  val city = scene.layer.city.tiles()
  val millis = scene.rotorMillis
  val light = scene.light
  val from =
    images.blades(if (light == null) scene.tint else DayLight.tintOf(light.from()), sprites)
  val to =
    light?.takeIf { it.toPermille() > 0 }?.let { images.blades(DayLight.tintOf(it.to()), sprites) }
  val toShare = (light?.toPermille() ?: 0) / PERMILLE
  // the blades of the neighbors reach into the shown part
  val columns =
    (shown.left / UNITS_PER_TILE - 1).coerceAtLeast(0)..(shown.right / UNITS_PER_TILE + 1)
        .coerceAtMost(city.width - 1)
  val rows =
    (shown.top / UNITS_PER_TILE - 1).coerceAtLeast(0)..(shown.bottom / UNITS_PER_TILE + 1)
        .coerceAtMost(city.height - 1)
  for (y in rows) {
    for (x in columns) {
      if (RotorSpin.turns(city.getTile(x, y).code, city.isTilePowered(x, y))) {
        val degrees = RotorSpin.degrees(x, y, millis).toFloat()
        val corner = IntOffset(x * scene.tileSize + scene.rowOffset(y), y * scene.tileSize)
        drawBlades(from, corner, scene, degrees, 1f)
        to?.let { drawBlades(it, corner, scene, degrees, toShare) }
      }
    }
  }
}

private fun DrawScope.drawBlades(
  blades: GamePicture,
  corner: IntOffset,
  scene: MapScene,
  degrees: Float,
  alpha: Float,
) {
  val scale = scene.tileSize.toFloat() / RotorSpin.PICTURE_PIXELS
  val hub = Offset(corner.x + RotorSpin.HUB_X * scale, corner.y + RotorSpin.HUB_Y * scale)
  val shown = blades.shownAt(onScreen(scene.tileSize)).image
  rotate(degrees, hub) {
    drawImage(
      shown,
      dstOffset = corner,
      dstSize = IntSize(scene.tileSize, scene.tileSize),
      alpha = alpha,
      filterQuality =
        if (scene.scaling == MapScaling.SMOOTH) FilterQuality.Low else FilterQuality.None,
    )
  }
}
