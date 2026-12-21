package micropolisj.presentation.compose.map

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.IntOffset
import java.awt.image.BufferedImage
import java.io.ByteArrayInputStream
import java.time.Clock
import java.time.LocalDate
import java.time.ZoneOffset
import java.util.Random
import javax.imageio.ImageIO
import micropolisj.foundation.map.TileFrames
import micropolisj.foundation.timing.ScheduledTask
import micropolisj.foundation.timing.Scheduler
import micropolisj.foundation.view.SpriteView
import micropolisj.gameplay.City
import micropolisj.gameplay.tool.MicropolisTool
import micropolisj.presentation.client.chalk.ChalkLine
import micropolisj.presentation.client.map.MapMotion
import micropolisj.presentation.client.map.ToolMark
import micropolisj.presentation.client.maplook.TileTint
import micropolisj.presentation.client.maplook.TileTints
import micropolisj.presentation.client.maplook.light.LightMix
import micropolisj.presentation.client.maplook.motion.BuildFeedback
import micropolisj.presentation.compose.TileSheets
import micropolisj.presentation.compose.route.RoutePath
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
internal fun layerOf(
  city: City,
  tint: TileTint = TileTints.none(),
  nowMillis: () -> Long = { System.nanoTime() / NANOS_PER_MILLI },
  reducedMotion: Boolean = true,
): MapLayer {
  // Compose registers its graphics with the first scene; a picture made before fails
  ImageComposeScene(1, 1) {}.close()
  val motion = MapMotion(StoppedTimer) {}
  motion.setReducedMotion(reducedMotion)
  return MapLayer(
    city.mapSource,
    motion,
    TileFrames.load(),
    TileSheets(),
    tint,
    nowMillis = nowMillis,
  )
}

private const val NANOS_PER_MILLI = 1_000_000L

/** How many chunks of the layer hold other tiles after [change] than before. */
internal fun MapLayer.chunksChangedBy(change: () -> Unit): Int {
  val before = chunks.map { it.version }
  change()
  return chunks.map { it.version }.zip(before).count { (after, was) -> after != was }
}

/** The part of [layer] that a view of [width] by [height] pixels at its origin shows. */
internal fun drawn(
  layer: MapLayer,
  width: Int,
  height: Int,
  cursor: ToolMark? = null,
  chalk: List<ChalkLine> = emptyList(),
): BufferedImage = rendered(sceneOf(layer, cursor = cursor, chalk = chalk), width, height)

/** What the map shows of [layer] from [origin] in pixels of tiles [tileSize] large. */
internal fun sceneOf(
  layer: MapLayer,
  origin: IntOffset = IntOffset.Zero,
  tileSize: Int = TILE,
  scaling: MapScaling = MapScaling.PIXELATED,
  rowOffset: (Int) -> Int = { 0 },
  cursor: ToolMark? = null,
  chalk: List<ChalkLine> = emptyList(),
  sprites: Array<SpriteView> = layer.city.sprites().get(),
  tilesByShader: Boolean = false,
  spriteShadows: SpriteShadow = SpriteShadow.NONE,
  smog: ImageBitmap? = null,
  smogByShader: Boolean = false,
  waterShimmer: Boolean = false,
  floodAnimation: Boolean = false,
  groundVariation: Boolean = false,
  softBorders: Boolean = false,
  swayingTrees: Boolean = false,
  fireLight: Boolean = false,
  fireMillis: Int = 0,
  light: LightMix? = null,
  nightLights: Boolean = false,
  lightLevel: Float = 0f,
  waterMirror: Boolean = false,
  mirrorMillis: Int = 0,
  surf: Boolean = false,
  bounces: BuildFeedback? = null,
  buildingShadows: Boolean = false,
  shadowLevel: Float = 0f,
  radiation: Boolean = false,
  radiationMillis: Int = 0,
  contactShadows: Boolean = false,
  previewGlow: Boolean = false,
  previewMillis: Int = 0,
  waterDepth: Boolean = false,
  glitterLevel: Float = 0f,
  glitterMillis: Int = 0,
  cloudShadows: Boolean = false,
  cloudMillis: Int = 0,
  calmZoomOut: Boolean = false,
  blendedAnimations: Boolean = false,
  blendShare: Float = 0f,
  darkWindows: Boolean = false,
  highClouds: Boolean = false,
  smoothPixelArt: Boolean = false,
  flow: ImageBitmap? = null,
  flowPhase: Float = 0f,
  route: RoutePath? = null,
  routeColor: Color = Color.Unspecified,
): MapScene =
  MapScene(
    layer = layer,
    sprites = sprites,
    originX = origin.x,
    originY = origin.y,
    tileSize = tileSize,
    rowOffset = rowOffset,
    cursor = cursor,
    preview = null,
    chalk = chalk,
    scaling = scaling,
    tilesByShader = tilesByShader,
    spriteShadows = spriteShadows,
    smog = smog,
    smogByShader = smogByShader,
    waterShimmer = waterShimmer,
    floodAnimation = floodAnimation,
    groundVariation = groundVariation,
    softBorders = softBorders,
    swayingTrees = swayingTrees,
    fireLight = fireLight,
    fireMillis = fireMillis,
    light = light,
    nightLights = nightLights,
    lightLevel = lightLevel,
    waterMirror = waterMirror,
    mirrorMillis = mirrorMillis,
    surf = surf,
    bounces = bounces,
    buildingShadows = buildingShadows,
    shadowLevel = shadowLevel,
    radiation = radiation,
    radiationMillis = radiationMillis,
    contactShadows = contactShadows,
    previewGlow = previewGlow,
    previewMillis = previewMillis,
    waterDepth = waterDepth,
    glitterLevel = glitterLevel,
    glitterMillis = glitterMillis,
    cloudShadows = cloudShadows,
    cloudMillis = cloudMillis,
    calmZoomOut = calmZoomOut,
    blendedAnimations = blendedAnimations,
    blendShare = blendShare,
    darkWindows = darkWindows,
    highClouds = highClouds,
    smoothPixelArt = smoothPixelArt,
    flow = flow,
    flowPhase = flowPhase,
    route = route,
    routeColor = routeColor,
  )

/**
 * [scene] in a view of [width] by [height] pixels of the screen, a pixel of the map [pixelScale] of
 * them.
 */
internal fun rendered(
  scene: MapScene,
  width: Int,
  height: Int,
  pixelScale: Float = 1f,
): BufferedImage {
  val pictures = MapPictures(SpriteImages(), GhostTiles(TileFrames.load(), TileSheets()))
  return picture(width, height) { drawMap(scene, pictures, pixelScale) }
}

/** What [draw] draws on a canvas of [width] by [height] pixels. */
internal fun picture(width: Int, height: Int, draw: DrawScope.() -> Unit): BufferedImage {
  val composed =
    ImageComposeScene(width = width, height = height) { Canvas(Modifier.fillMaxSize(), draw) }
  val png =
    try {
      checkNotNull(composed.render().encodeToData(EncodedImageFormat.PNG)) { "Skia wrote no PNG" }
    } finally {
      composed.close()
    }
  return ImageIO.read(ByteArrayInputStream(png.bytes))
}

/** A clock that stands at [hour] o'clock local time, whatever the real time is. */
internal fun clockAt(hour: Int): Clock =
  Clock.fixed(LocalDate.EPOCH.atTime(hour, 0).toInstant(ZoneOffset.UTC), ZoneOffset.UTC)
