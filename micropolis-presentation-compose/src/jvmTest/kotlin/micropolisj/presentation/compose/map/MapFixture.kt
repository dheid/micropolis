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
import micropolisj.foundation.setting.InterpolationMode
import micropolisj.foundation.timing.ScheduledTask
import micropolisj.foundation.timing.Scheduler
import micropolisj.gameplay.City
import micropolisj.gameplay.tool.MicropolisTool
import micropolisj.presentation.client.map.MapMotion
import micropolisj.presentation.client.map.ToolMark
import micropolisj.presentation.compose.TileSheets
import micropolisj.subsystem.render.MapPainter
import micropolisj.subsystem.render.TileImages
import org.jetbrains.skia.EncodedImageFormat

internal const val TILE: Int = 16

/** A timer that never fires, so that no zone blinks while a test draws. */
internal object StoppedTimer : Scheduler {
  override fun repeat(delayMillis: Int, action: Runnable): ScheduledTask = ScheduledTask {}
}

/** A city with a power plant and a zone without power, the same on every run. */
internal fun builtCity(): City {
  val city = City(Random(7))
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

/** The still of [city] that the Swing painter draws. */
internal fun painted(city: City, width: Int, height: Int): BufferedImage {
  val image = BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB)
  val graphics = image.createGraphics()
  graphics.setClip(0, 0, width, height)
  MapPainter.paint(
    graphics,
    city.mapSource,
    TileImages.getInstance(TILE, InterpolationMode.BILINEAR),
  )
  graphics.dispose()
  return image
}

/** How many pixels of the two pictures differ. */
internal fun differing(actual: BufferedImage, expected: BufferedImage): Int =
  (0 until expected.height).sumOf { y ->
    (0 until expected.width).count { x -> actual.getRGB(x, y) != expected.getRGB(x, y) }
  }
