package micropolisj.presentation.compose.motion

import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.asComposeShader
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import micropolisj.foundation.map.CityLocation
import micropolisj.presentation.client.maplook.StageLights
import micropolisj.presentation.compose.map.MapScene
import micropolisj.presentation.compose.map.STAGE_LIGHT_SHADER
import org.jetbrains.skia.RuntimeEffect
import org.jetbrains.skia.RuntimeShaderBuilder

private const val CHANNEL = 0xff
private const val RED_SHIFT = 16
private const val GREEN_SHIFT = 8

// compiled once; the effect holds no state of a drawing
private val beamEffect: RuntimeEffect = RuntimeEffect.makeForShader(STAGE_LIGHT_SHADER)

/**
 * The stage lights of one drawing of the map: the [stages] with power in view and the time of their
 * sweep, [millis].
 */
internal class StageLightSweep(val stages: () -> List<CityLocation>, val millis: () -> Int)

/** Adds the beams to the map over the stages, under the sprites. */
internal fun DrawScope.drawStageLights(scene: MapScene) {
  val sweep = scene.stageLights ?: return
  val millis = sweep.millis()
  for (stage in sweep.stages()) {
    drawBeams(scene, stage, millis)
  }
}

private fun DrawScope.drawBeams(scene: MapScene, stage: CityLocation, millis: Int) {
  val size = scene.tileSize.toFloat()
  val x = stage.x * size + size / 2 + scene.rowOffset(stage.y)
  val y = stage.y * size + size / 2 - (StageLights.ORIGIN_RISE_TILES * size).toFloat()
  val reach = StageLights.BEAM_TILES * size
  val builder = RuntimeShaderBuilder(beamEffect)
  builder.uniform("origin", x, y)
  builder.uniform("reach", reach)
  builder.uniform("strength", StageLights.MAX_BEAM)
  for (beam in 0 until StageLights.beams(scene.night)) {
    val color = StageLights.color(beam)
    builder.uniform("angle$beam", StageLights.angle(beam, millis).toFloat())
    builder.uniform(
      "color$beam",
      (color shr RED_SHIFT and CHANNEL) / CHANNEL.toFloat(),
      (color shr GREEN_SHIFT and CHANNEL) / CHANNEL.toFloat(),
      (color and CHANNEL) / CHANNEL.toFloat(),
    )
  }
  val paint =
    Paint().apply {
      isAntiAlias = false
      blendMode = BlendMode.Plus
      shader = builder.makeShader().asComposeShader()
    }
  drawIntoCanvas { canvas ->
    canvas.drawRect(x - reach, y - reach, x + reach, y + size / 2, paint)
  }
}
