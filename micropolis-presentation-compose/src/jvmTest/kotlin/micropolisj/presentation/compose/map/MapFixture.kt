package micropolisj.presentation.compose.map

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asComposeCanvas
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import java.awt.image.BufferedImage
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.time.Clock
import java.time.LocalDate
import java.time.ZoneOffset
import java.util.Locale
import java.util.Random
import micropolisj.foundation.map.CityLocation
import micropolisj.foundation.map.PlannedTilesView
import micropolisj.foundation.map.TileFrames
import micropolisj.foundation.timing.ScheduledTask
import micropolisj.foundation.timing.Scheduler
import micropolisj.foundation.view.SpriteView
import micropolisj.gameplay.City
import micropolisj.gameplay.checkpoint.CityCheckpoint
import micropolisj.gameplay.tool.MicropolisTool
import micropolisj.presentation.client.chalk.ChalkLine
import micropolisj.presentation.client.map.MapMotion
import micropolisj.presentation.client.map.ToolMark
import micropolisj.presentation.client.maplook.TileTint
import micropolisj.presentation.client.maplook.TileTints
import micropolisj.presentation.client.maplook.light.LightMix
import micropolisj.presentation.client.maplook.light.SunLight
import micropolisj.presentation.client.maplook.motion.BuildFeedback
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.TileSheets
import micropolisj.presentation.compose.effect.LocalEffectSpeed
import micropolisj.presentation.compose.registerGraphics
import micropolisj.presentation.compose.route.RoutePath
import org.jetbrains.skia.Bitmap
import org.jetbrains.skia.ColorAlphaType
import org.jetbrains.skia.ColorType
import org.jetbrains.skia.Image
import org.jetbrains.skia.ImageInfo
import org.jetbrains.skia.Surface

internal const val TILE: Int = 16

/** The sheets of the classic tiles, read once for all tests of a JVM. */
internal val CLASSIC_SHEETS: TileSheets = TileSheets()

private val CLASSIC_PICTURES =
  MapPictures(SpriteImages(), GhostTiles(TileFrames.load(), CLASSIC_SHEETS))

/** A timer that never fires, so that no zone blinks while a test draws. */
internal object StoppedTimer : Scheduler {
  override fun repeat(delayMillis: Int, action: Runnable): ScheduledTask = ScheduledTask {}
}

/** The city of [builtCity], simulated once for all tests of a JVM, because about 90 of them ask. */
private val BUILT_CITY: CityCheckpoint by lazy { builtCity {}.storage.checkpoints.capture() }

/** A city with a power plant and a zone without power, the same on every run. */
internal fun builtCity(): City {
  val city = City(Random(7))
  city.settings.toggleDisasters()
  city.storage.checkpoints.restore(BUILT_CITY)
  return city
}

/**
 * The same city; [watch] gets it before anything is built, so that a map can follow it from the
 * start.
 */
internal fun builtCity(watch: (City) -> Unit): City {
  val city = City(Random(7))
  city.settings.toggleDisasters()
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
  sheets: TileSheets = CLASSIC_SHEETS,
): MapLayer {
  registerGraphics()
  val motion = MapMotion(StoppedTimer) {}
  motion.setReducedMotion(reducedMotion)
  return MapLayer(
    city.mapSource,
    motion,
    TileFrames.load(),
    sheets,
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

/** Draws the tiles of the whole map into [MapLayer.image], as if all of it came into view. */
internal fun MapLayer.drawEveryChunk() {
  forEachChunkIn(IntRect(0, 0, image.width, image.height)) { _, _ -> }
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
  preview: PlannedTilesView? = null,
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
  sunLight: SunLight? = null,
  radiation: Boolean = false,
  radiationMillis: Int = 0,
  contactShadows: Boolean = false,
  previewGlow: Boolean = false,
  previewMillis: Int = 0,
  waterDepth: Boolean = false,
  glitterLevel: Float = 0f,
  glitterMillis: Int = 0,
  cloudShadows: Boolean = false,
  cloudShift: Offset = Offset.Zero,
  treeLean: Int = 0,
  calmZoomOut: Boolean = false,
  blendedAnimations: Boolean = false,
  blendShare: Float = 0f,
  darkWindows: Boolean = false,
  highClouds: Boolean = false,
  smoothPixelArt: Boolean = false,
  flow: ImageBitmap? = null,
  flowPhase: Float = 0f,
  route: RoutePath? = null,
  markColor: Color = Color.Unspecified,
  reach: Set<CityLocation> = emptySet(),
  roadlessZones: List<CityLocation> = emptyList(),
): MapScene =
  MapScene(
    layer = layer,
    spriteSource = { sprites },
    originX = origin.x,
    originY = origin.y,
    tileSize = tileSize,
    rowOffset = rowOffset,
    cursorOf = { cursor },
    previewOf = { preview },
    chalkOf = { chalk },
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
    fireClock = { fireMillis },
    light = light,
    nightLights = nightLights,
    lightLevel = lightLevel,
    waterMirror = waterMirror,
    mirrorClock = { mirrorMillis },
    surf = surf,
    bounces = bounces,
    buildingShadows = buildingShadows,
    shadowLevel = shadowLevel,
    sunLight = sunLight,
    radiation = radiation,
    radiationClock = { radiationMillis },
    contactShadows = contactShadows,
    previewGlow = previewGlow,
    previewClock = { previewMillis },
    waterDepth = waterDepth,
    glitterLevel = glitterLevel,
    glitterClock = { glitterMillis },
    cloudShadows = cloudShadows,
    cloudShiftOf = { cloudShift },
    treeLeanOf = { treeLean },
    calmZoomOut = calmZoomOut,
    blendedAnimations = blendedAnimations,
    blendShareOf = { blendShare },
    darkWindows = darkWindows,
    highClouds = highClouds,
    smoothPixelArt = smoothPixelArt,
    flow = flow,
    flowPhaseOf = { flowPhase },
    route = route,
    markColor = markColor,
    reachOf = { reach },
    roadlessZonesOf = { roadlessZones },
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
): BufferedImage = picture(width, height) { drawMap(scene, CLASSIC_PICTURES, pixelScale) }

/**
 * What [draw] draws on a canvas of [width] by [height] pixels, on the kind of surface a scene draws
 * on, but without the cost of a scene.
 */
internal fun picture(width: Int, height: Int, draw: DrawScope.() -> Unit): BufferedImage {
  registerGraphics()
  return Surface.makeRasterN32Premul(width, height).use { surface ->
    CanvasDrawScope()
      .draw(
        Density(1f),
        LayoutDirection.Ltr,
        surface.canvas.asComposeCanvas(),
        Size(width.toFloat(), height.toFloat()),
        draw,
      )
    surface.makeImageSnapshot().use(::bufferedImageOf)
  }
}

// a pixel is four bytes in the order BGRA, so a little-endian int is its ARGB value
private fun bufferedImageOf(image: Image): BufferedImage {
  val info = ImageInfo(image.width, image.height, ColorType.BGRA_8888, ColorAlphaType.UNPREMUL)
  val bytes =
    Bitmap().use { bitmap ->
      bitmap.allocPixels(info)
      check(image.readPixels(bitmap)) { "The picture has no pixels" }
      checkNotNull(bitmap.readPixels()) { "The picture has no pixels" }
    }
  val pixels = IntArray(image.width * image.height)
  ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN).asIntBuffer().get(pixels)
  return BufferedImage(image.width, image.height, BufferedImage.TYPE_INT_ARGB).apply {
    setRGB(0, 0, width, height, pixels, 0, width)
  }
}

/** A clock that stands at [hour] o'clock local time, whatever the real time is. */
internal fun clockAt(hour: Int): Clock =
  Clock.fixed(LocalDate.EPOCH.atTime(hour, 0).toInstant(ZoneOffset.UTC), ZoneOffset.UTC)

/** The side of the box of a map that shows an effect near its origin, in pixels. */
internal const val SMALL_MAP: Int = 96

/**
 * The large map of [state] in a box of [width] by [height] pixels, which stays as small as the test
 * allows, because the software renderer of the tests runs the map shader for every pixel of every
 * frame. The effects run [speed] times faster, so that a test reaches a later state in few frames,
 * and a [curtain] hides the frames the test does not look at.
 */
@Composable
internal fun SmallMap(
  state: CityMapState,
  gpu: Boolean = true,
  width: Int = SMALL_MAP,
  height: Int = width,
  speed: Int = 1,
  curtain: Curtain? = null,
) {
  CompositionLocalProvider(
    LocalGuiLocale provides Locale.ENGLISH,
    LocalGpuRendering provides gpu,
    LocalEffectSpeed provides speed,
  ) {
    val behind = curtain?.modifier ?: Modifier
    Box(Modifier.size(width.dp, height.dp).then(behind)) { CityMap(state) }
  }
}
