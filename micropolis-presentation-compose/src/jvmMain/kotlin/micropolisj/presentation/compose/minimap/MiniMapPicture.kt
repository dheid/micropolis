package micropolisj.presentation.compose.minimap

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import kotlinx.coroutines.channels.Channel
import micropolisj.foundation.map.MapState
import micropolisj.foundation.map.TileFrames
import micropolisj.foundation.view.MapListener
import micropolisj.foundation.view.MapSource
import micropolisj.foundation.view.SpriteView
import micropolisj.foundation.view.ZoneFilter
import micropolisj.presentation.client.map.AnimatedTiles
import micropolisj.presentation.client.maplook.GraphicsSet
import micropolisj.presentation.client.minimap.MiniMapScene
import micropolisj.presentation.client.minimap.ViewFrame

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
 * alone; the overlay sections are drawn over it, as hard squares or, with [smoothOverlay], blended
 * into each other. The tiles come from the [graphics] set.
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
) {
  val frames = remember { TileFrames.load() }
  val images = remember(graphics) { MiniMapTileImages(frames, graphics) }
  val tiles = remember(city) { AnimatedTiles(city.tiles()) }
  val map = remember(city, filter, images) { MiniMapBitmap(city, tiles, images, filter) }
  var shades by remember(map, state) { mutableStateOf(MiniMapScene.shades(city, state)) }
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

  DisposableEffect(map, state) {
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
          shades = MiniMapScene.shades(city, state)
          version++
        }

        override fun wholeMapChanged() {
          tiles.restartAll()
          map.draw(state)
          shades = MiniMapScene.shades(city, state)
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
    drawImage(
      map.image(),
      dstOffset = IntOffset.Zero,
      dstSize = IntSize(size.width.toInt(), size.height.toInt()),
      filterQuality = FilterQuality.None,
    )
    if (overlay != null) {
      drawImage(
        overlay,
        dstOffset = IntOffset.Zero,
        dstSize =
          IntSize(
            (overlay.width * section * TILE * scale).toInt(),
            (overlay.height * section * TILE * scale).toInt(),
          ),
        // high samples bicubically, so the sections blend into each other
        filterQuality = if (smoothOverlay) FilterQuality.High else FilterQuality.None,
      )
    }
    frame?.let { outline(it, scale) }
  }
}

// three one-pixel frames, one pixel apart, so that the frame shows on light and dark tiles
private fun DrawScope.outline(frame: ViewFrame, scale: Float) {
  val x = (frame.x * TILE).toInt()
  val y = (frame.y * TILE).toInt()
  val width = (frame.width * TILE).toInt()
  val height = (frame.height * TILE).toInt()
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
