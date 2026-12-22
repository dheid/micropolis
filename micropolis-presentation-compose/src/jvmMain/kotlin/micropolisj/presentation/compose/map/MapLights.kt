package micropolisj.presentation.compose.map

import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.asComposeShader
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import micropolisj.presentation.compose.light.nightLightShader
import micropolisj.presentation.compose.light.waterMirrorShader
import micropolisj.presentation.compose.motion.fireGlowShader
import micropolisj.presentation.compose.motion.radiationGlowShader
import org.jetbrains.skia.BlendMode as SkiaBlendMode
import org.jetbrains.skia.Shader

/**
 * Adds the lights of [scene] that are on to the map, over the smog and under the sprites. The light
 * is added, so it never darkens a pixel; it runs for the pixels on the screen only, so the map must
 * clip to its box.
 *
 * All lights are summed by one shader, so that each pixel of the map is blended once, however many
 * lights are on; without a light it costs nothing.
 */
internal fun DrawScope.drawAddedLights(scene: MapScene) {
  val glows = sum(fireLight(scene), radiationLight(scene))
  val light = sum(sum(glows, nightLight(scene)), waterMirrorLight(scene)) ?: return
  val paint =
    Paint().apply {
      isAntiAlias = false
      blendMode = BlendMode.Plus
      shader = light.asComposeShader()
    }
  val map = scene.layer.lights
  drawIntoCanvas {
    it.drawRect(
      0f,
      0f,
      (map.width * scene.tileSize).toFloat(),
      (map.height * scene.tileSize).toFloat(),
      paint,
    )
  }
}

private fun sum(first: Shader?, second: Shader?): Shader? =
  when {
    first == null -> second
    second == null -> first
    else -> Shader.makeBlend(SkiaBlendMode.PLUS, first, second)
  }

private fun fireLight(scene: MapScene): Shader? =
  if (scene.fireLight && scene.layer.fires.burning > 0) {
    fireGlowShader(scene.layer.fires.picture(), scene.tileSize, scene.fireMillis)
  } else {
    null
  }

private fun radiationLight(scene: MapScene): Shader? =
  if (scene.radiation && scene.layer.radiation.glowing > 0) {
    radiationGlowShader(scene.layer.radiation.picture(), scene.tileSize, scene.radiationMillis)
  } else {
    null
  }

// a city by day or without a lamp has no night light
private fun nightLight(scene: MapScene): Shader? =
  if (scene.nightLights && scene.lightLevel > 0f && scene.layer.lights.lit > 0) {
    nightLightShader(scene.layer.lights, scene.tileSize, scene.lightLevel)
  } else {
    null
  }

// a city by day or without a lamp has no reflection
private fun waterMirrorLight(scene: MapScene): Shader? =
  if (
    scene.waterMirror && scene.nightLights && scene.lightLevel > 0f && scene.layer.lights.lit > 0
  ) {
    waterMirrorShader(
      scene.layer.lights,
      scene.layer.waterMask(),
      scene.tileSize,
      scene.lightLevel,
      scene.mirrorMillis,
    )
  } else {
    null
  }
