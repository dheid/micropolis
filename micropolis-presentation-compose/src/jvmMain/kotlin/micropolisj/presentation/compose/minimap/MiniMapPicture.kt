package micropolisj.presentation.compose.minimap

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import kotlin.math.PI
import kotlinx.coroutines.channels.Channel
import micropolisj.foundation.map.CityLocation
import micropolisj.foundation.map.MapState
import micropolisj.foundation.map.TileFrames
import micropolisj.foundation.view.MapListener
import micropolisj.foundation.view.MapSource
import micropolisj.foundation.view.SpriteView
import micropolisj.foundation.view.ZoneFilter
import micropolisj.presentation.client.map.AnimatedTiles
import micropolisj.presentation.client.maplook.GraphicsSet
import micropolisj.presentation.client.maplook.effect.MiniMapLook
import micropolisj.presentation.client.maplook.effect.MiniMapWater
import micropolisj.presentation.client.minimap.FrameGlide
import micropolisj.presentation.client.minimap.MiniMapScene
import micropolisj.presentation.client.minimap.MiniMapSections
import micropolisj.presentation.client.minimap.MiniMapShade
import micropolisj.presentation.client.minimap.ViewFrame
import micropolisj.presentation.client.minimap.YearStartOverlays
import micropolisj.presentation.compose.effect.rememberLoopClock
import micropolisj.presentation.compose.map.LocalGpuRendering

private const val TILE = MiniMapScene.TILE_SIZE
private val WHITE = Color.White
private val BLACK = Color.Black
private val YELLOW = Color.Yellow

// the map states whose tiles depend on the overlays, which change without a changed tile
private val FOLLOWING_OVERLAYS =
  setOf(MapState.TRAFFIC_OVERLAY, MapState.LANDVALUE_OVERLAY, MapState.FILTER_OVERLAY)

/**
 * The whole [city] in the map [state], as large as the box it is in, with the [frame] of the main
 * map outlined; the zone filter map shows what [filter] lets through. A changed tile is drawn again
 * alone; the overlay sections are drawn over it slightly transparent, as hard squares or, with
 * [smoothOverlay], blended into each other. The tiles come from the [graphics] set.
 *
 * The maps of change compare with [yearStart]; their falls are crossed by diagonal lines. The map
 * of the districts shows the [districts] shades, always as hard squares, so that the borders stay
 * sharp.
 *
 * The [weakPoints] of a network are crossed out, on top of everything.
 *
 * With a [look] and a GPU a shader draws the picture sharply at every scale, lit by the look on the
 * map of the zones (the overlays keep their colors), with shimmering water and a glowing frame that
 * glides to its new place; all of it stands still while the look does not move.
 */
@Composable
internal fun MiniMapPicture(
  city: MapSource,
  state: MapState,
  frame: ViewFrame?,
  modifier: Modifier = Modifier,
  filter: ZoneFilter = ZoneFilter.open(),
  graphics: GraphicsSet = GraphicsSet.classic(),
  smoothOverlay: Boolean = false,
  look: MiniMapLook? = null,
  yearStart: YearStartOverlays = YearStartOverlays(),
  // a parameter of its own, so that the picture follows when the start of the year becomes known
  yearKnown: Boolean = yearStart.isKnown,
  districts: List<MiniMapShade> = emptyList(),
  weakPoints: List<CityLocation> = emptyList(),
) {
  // the look needs a GPU; without one the picture stays as it was
  val shaded = look != null && LocalGpuRendering.current
  val frames = remember { TileFrames.load() }
  val images = remember(graphics) { MiniMapTileImages(frames, graphics) }
  val tiles = remember(city) { AnimatedTiles(city.tiles()) }
  val map = remember(city, filter, images) { MiniMapBitmap(city, tiles, images, filter) }
  var hasWater by remember(city) { mutableStateOf(MiniMapWater.isIn(city.tiles())) }
  val shimmering = shaded && look.isMoving() && state == MapState.ALL
  val phase by
    rememberLoopClock(
      lit = { hasWater },
      isOn = shimmering,
      isReduced = false,
      framesPerSecond = MiniMapLook.SHIMMER_FRAMES_PER_SECOND,
      periodMillis = SHIMMER_PERIOD_MILLIS,
    )
  val shading = remember { MiniMapShading() }
  val shownFrame by rememberGlidingFrame(frame, shaded && look.isMoving())
  val sections = remember(yearStart) { MiniMapSections(yearStart) }
  // the districts are computed by the model, which keeps them until the next month
  val shadesNow = {
    if (state == MapState.DISTRICT_OVERLAY) districts else sections.shades(city, state)
  }
  var shades by remember(map, state, yearKnown, districts) { mutableStateOf(shadesNow()) }
  val lines = remember(shades) { hatchLines(shades) }
  val overlay = remember(shades) { overlayPicture(shades) }
  val section = shades.firstOrNull()?.size() ?: 1
  // read by the canvas, so that it draws again when the bitmap changed
  var version by remember(map, state) { mutableIntStateOf(0) }
  remember(map, state) { map.draw(state) }
  // tells the next frame that the loops show another image; a fast city reports several for one
  val nextImages = remember(map, state) { Channel<Unit>(Channel.CONFLATED) }

  LaunchedEffect(map, state) {
    while (true) {
      nextImages.receive()
      withFrameNanos {
        // this frame also shows what was reported while it was awaited, so those ask for no frame
        nextImages.tryReceive()
        if (map.drawLoops(state)) {
          version++
        }
      }
    }
  }

  DisposableEffect(map, state, yearKnown, districts) {
    val listener =
      object : MapListener {
        override fun tileChanged(xpos: Int, ypos: Int) {
          tiles.restart(xpos, ypos)
          if (map.draw(state, xpos, ypos)) {
            version++
          }
        }

        override fun tilesAnimated() {
          tiles.showNextFrame()
          nextImages.trySend(Unit)
        }

        override fun mapOverlayDataChanged() {
          if (state in FOLLOWING_OVERLAYS) {
            map.draw(state)
          }
          shades = shadesNow()
          version++
        }

        override fun wholeMapChanged() {
          hasWater = MiniMapWater.isIn(city.tiles())
          tiles.restartAll()
          map.draw(state)
          shades = shadesNow()
          version++
        }

        override fun spriteMoved(sprite: SpriteView) {
          // VehicleLayer marks them
        }
      }
    city.events().subscribe(listener)
    onDispose { city.events().unsubscribe(listener) }
  }

  Canvas(modifier) {
    version.let {}
    val scale = size.width / map.image().width
    if (shaded) {
      val shimmerPhase = if (shimmering && hasWater) phase * PHASE_PER_MILLI else null
      // the overlays and their legends keep their colors, so only the map of the zones is tinted
      shading.draw(this, map.image(), look.takeIf { state == MapState.ALL }, shimmerPhase)
    } else {
      drawImage(
        map.image(),
        dstOffset = IntOffset.Zero,
        dstSize = IntSize(size.width.toInt(), size.height.toInt()),
        filterQuality = FilterQuality.None,
      )
    }
    if (overlay != null) {
      drawImage(
        overlay,
        dstOffset = IntOffset.Zero,
        dstSize =
          IntSize(
            (overlay.width * section * TILE * scale).toInt(),
            (overlay.height * section * TILE * scale).toInt(),
          ),
        alpha = OVERLAY_OPACITY,
        // high samples bicubically, so the sections blend into each other
        filterQuality =
          if (smoothOverlay && state != MapState.DISTRICT_OVERLAY) FilterQuality.High
          else FilterQuality.None,
      )
    }
    hatch(lines, scale)
    shownFrame?.let { outline(it, scale, glow = shaded) }
    for (place in weakPoints) {
      weakPointCross(Offset((place.x + 0.5f) * TILE * scale, (place.y + 0.5f) * TILE * scale))
    }
  }
}

// the shimmer wave comes round twelve times in a period, so that the loop of the clock is seamless
private const val SHIMMER_PERIOD_MILLIS = 60_000
private const val SHIMMER_WAVES = 12
private const val PHASE_PER_MILLI = (2 * PI * SHIMMER_WAVES / SHIMMER_PERIOD_MILLIS).toFloat()

// the opacity of the two lines of the glow, which fall off with the distance from the frame
private const val INNER_GLOW = 0.35f
private const val OUTER_GLOW = 0.15f

// the sections are slightly transparent, so that the map under them still shows
private const val OVERLAY_OPACITY = 0.85f

// three one-pixel frames, one pixel apart, so that the frame shows on light and dark tiles
private fun DrawScope.outline(frame: ViewFrame, scale: Float, glow: Boolean) {
  val x = (frame.x * TILE).toInt()
  val y = (frame.y * TILE).toInt()
  val width = (frame.width * TILE).toInt()
  val height = (frame.height * TILE).toInt()
  if (glow) {
    // two more lines of falling opacity make a soft glow, without a blur pass
    frameLine(YELLOW.copy(alpha = OUTER_GLOW), x - 4, y - 4, width + 8, height + 8, scale)
    frameLine(YELLOW.copy(alpha = INNER_GLOW), x - 3, y - 3, width + 6, height + 6, scale)
  }
  frameLine(WHITE, x - 2, y - 2, width + 2, height + 2, scale)
  frameLine(BLACK, x, y, width + 2, height + 2, scale)
  frameLine(YELLOW, x - 1, y - 1, width + 2, height + 2, scale)
}

// the pixels of the frame run from x to x + width, like those of drawRect in Java2D
private fun DrawScope.frameLine(
  color: Color,
  x: Int,
  y: Int,
  width: Int,
  height: Int,
  scale: Float,
) {
  drawRect(
    color,
    Offset((x + 0.5f) * scale, (y + 0.5f) * scale),
    Size(width * scale, height * scale),
    style = Stroke(width = scale),
  )
}

/**
 * The frame to draw: [frame] itself, or with [glides] the frame on its way from the one shown to
 * [frame], quickly at first and then more slowly, for `FrameGlide.GLIDE_MILLIS`; it asks for frames
 * only during the glide.
 */
@Composable
private fun rememberGlidingFrame(frame: ViewFrame?, glides: Boolean): State<ViewFrame?> {
  val shown = remember { mutableStateOf(frame) }
  LaunchedEffect(frame, glides) {
    val from = shown.value
    if (!glides || from == null || frame == null || from == frame) {
      shown.value = frame
      return@LaunchedEffect
    }
    val start = withFrameNanos { it }
    var passed = 0L
    while (passed < FrameGlide.GLIDE_MILLIS) {
      withFrameNanos { now ->
        passed = (now - start) / NANOS_PER_MILLI
        shown.value = FrameGlide.between(from, frame, passed)
      }
    }
  }
  return if (glides) shown else rememberUpdatedState(frame)
}

private const val NANOS_PER_MILLI = 1_000_000L
