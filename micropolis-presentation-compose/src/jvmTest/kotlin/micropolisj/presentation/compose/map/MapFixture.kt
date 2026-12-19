package micropolisj.presentation.compose.map

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.FilterQuality
import java.awt.image.BufferedImage
import java.io.ByteArrayInputStream
import java.util.Random
import javax.imageio.ImageIO
import micropolisj.foundation.map.TileFrames
import micropolisj.foundation.timing.ScheduledTask
import micropolisj.foundation.timing.Scheduler
import micropolisj.gameplay.City
import micropolisj.gameplay.tool.MicropolisTool
import micropolisj.presentation.client.chalk.ChalkLine
import micropolisj.presentation.client.map.MapMotion
import micropolisj.presentation.client.map.ToolMark
import micropolisj.presentation.compose.TileSheets
import org.jetbrains.skia.EncodedImageFormat

internal const val TILE: Int = 16

/** A timer that never fires, so that no zone blinks while a test draws. */
internal object StoppedTimer : Scheduler {
  override fun repeat(delayMillis: Int, action: Runnable): ScheduledTask = ScheduledTask {}
}

/**
 * A city with a power plant and a zone without power, the same on every run; [watch] gets it before
 * anything is built, so that a map can follow it from the start.
 */
internal fun builtCity(watch: (City) -> Unit = {}): City {
  val city = City(Random(7))
  watch(city)
  city.budget.totalFunds = 1_000_000
  MicropolisTool.POWERPLANT.beginStroke(city.toolTarget, 20, 24).apply()
  MicropolisTool.RESIDENTIAL.beginStroke(city.toolTarget, 30, 24).apply()
  repeat(300) { city.simulation.step().animate() }
  return city
}

/** The tiles of [city] as the large map keeps them, zones without power showing their bolt. */
internal fun layerOf(city: City): MapLayer {
  // Compose registers its graphics with the first scene; a picture made before fails
  ImageComposeScene(1, 1) {}.close()
  val motion = MapMotion(StoppedTimer) {}
  motion.setReducedMotion(true)
  return MapLayer(city.mapSource, motion, TileFrames.load(), TileSheets())
}

/** The part of [layer] that a view of [width] by [height] pixels at its origin shows. */
internal fun drawn(
  layer: MapLayer,
  width: Int,
  height: Int,
  cursor: ToolMark? = null,
  chalk: List<ChalkLine> = emptyList(),
): BufferedImage {
  val pictures = MapPictures(SpriteImages(), GhostTiles(TileFrames.load(), TileSheets()))
  val scene =
    MapScene(
      layer = layer,
      sprites = layer.city.sprites().get(),
      originX = 0,
      originY = 0,
      tileSize = TILE,
      rowOffset = { 0 },
      cursor = cursor,
      preview = null,
      chalk = chalk,
      filter = FilterQuality.None,
    )
  val composed =
    ImageComposeScene(width = width, height = height) {
      Canvas(Modifier.fillMaxSize()) { drawMap(scene, pictures, 1f) }
    }
  val png =
    try {
      checkNotNull(composed.render().encodeToData(EncodedImageFormat.PNG)) { "Skia wrote no PNG" }
    } finally {
      composed.close()
    }
  return ImageIO.read(ByteArrayInputStream(png.bytes))
}
