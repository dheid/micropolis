package micropolisj.presentation.compose.map

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import micropolisj.foundation.map.TileFrames
import micropolisj.foundation.view.MapListener
import micropolisj.foundation.view.MapSource
import micropolisj.foundation.view.SpriteView
import micropolisj.presentation.client.map.AnimatedTiles
import micropolisj.presentation.client.map.MapMotion
import micropolisj.presentation.client.maplook.RotorSpin
import micropolisj.presentation.client.maplook.TileTint
import micropolisj.presentation.client.maplook.UpscaleChoice
import micropolisj.presentation.client.maplook.WaterShimmer
import micropolisj.presentation.client.maplook.light.DayPhase
import micropolisj.presentation.client.maplook.light.WaterMirror
import micropolisj.presentation.client.maplook.motion.curve.SpriteMotion
import micropolisj.presentation.client.maplook.terrain.StepClock
import micropolisj.presentation.client.maplook.terrain.WaterDepth
import micropolisj.presentation.compose.TileSheets
import micropolisj.presentation.compose.effect.GroundMask
import micropolisj.presentation.compose.effect.MapExplosions
import micropolisj.presentation.compose.light.LightAtlases
import micropolisj.presentation.compose.light.LightPicture
import micropolisj.presentation.compose.light.WindowPicture
import micropolisj.presentation.compose.light.heightPicture
import micropolisj.presentation.compose.motion.FirePicture
import micropolisj.presentation.compose.motion.HeatPicture
import micropolisj.presentation.compose.motion.RadiationPicture
import org.jetbrains.skia.Bitmap
import org.jetbrains.skia.Image

/** The edge of a tile in the tile sheets and in the picture of the map, in pixels. */
internal const val SHEET_TILE: Int = 16

/** The edge of a chunk in the picture of the map, in pixels. */
private const val CHUNK_PIXELS = CHUNK_TILES * SHEET_TILE

private const val NANOS_PER_MILLI = 1_000_000L

/**
 * The tiles of [city], drawn from the [atlas], in one picture, a tile [SHEET_TILE] pixels large, as
 * [motion] shows them. It draws a tile again only when the city reports that it changed, so the map
 * is not drawn tile by tile for every frame; scrolling and zooming only draw this picture
 * elsewhere. The map draws the picture in [chunks], so that a change renews only the chunks it
 * touches. A changed tile and the tiles that loop are drawn when the map draws their chunk, not
 * when the city reports them: a fast city reports several changes and next images for one frame,
 * and most of them outside the view.
 */
internal class MapLayer(
  val city: MapSource,
  private val motion: MapMotion,
  private val frames: TileFrames,
  private val sheets: TileSheets,
  tint: TileTint,
  private val withoutCars: Boolean = false,
  private val onTileChanged: (Int, Int) -> Unit = { _, _ -> },
  private val onTilesReplaced: () -> Unit = {},
  private val nowMillis: () -> Long = { System.nanoTime() / NANOS_PER_MILLI },
  /**
   * The recent course of each sprite, recorded with and without curves, so that they show at once
   * when they are switched on. Moves are reported on the UI thread, which draws them too.
   */
  val spriteMotion: SpriteMotion = SpriteMotion(),
) : MapListener {
  /** Every tile of the game, which the map draws from and the tile shader reads. */
  val atlas = TileAtlas(frames, sheets, tint, withoutCars)

  /** The atlases of the light of the day, which the map has built ahead of time. */
  val lightAtlases = LightAtlases(frames, sheets, withoutCars)

  /** Every tile in the light of [phase], which the shader mixes with another one. */
  fun lightAtlas(phase: DayPhase): TileAtlas = lightAtlases.of(phase)

  private val tiles = AnimatedTiles(city.tiles())

  /** Whether the powered wind power plants show their tower alone, for the turning rotors. */
  var showsTowers: Boolean by mutableStateOf(false)
    private set

  private val columns = tiles.width
  private val rows = tiles.height
  private val scope = CanvasDrawScope()
  /**
   * The picture of all tiles, which the chunks copy. A tile shows what it showed when
   * [forEachChunkIn] last reached its chunk.
   */
  val image: ImageBitmap = ImageBitmap(columns * SHEET_TILE, rows * SHEET_TILE)
  private val canvas = Canvas(image)
  private val chunkColumns = (columns + CHUNK_TILES - 1) / CHUNK_TILES
  private val chunkRows = (rows + CHUNK_TILES - 1) / CHUNK_TILES

  /** The parts of the picture, row by row. */
  val chunks: List<MapChunk> =
    (0 until chunkRows).flatMap { row ->
      (0 until chunkColumns).map { column ->
        MapChunk(
          IntRect(
            column * CHUNK_PIXELS,
            row * CHUNK_PIXELS,
            minOf((column + 1) * CHUNK_PIXELS, image.width),
            minOf((row + 1) * CHUNK_PIXELS, image.height),
          ),
          image.width,
          image.height,
        )
      }
    }

  /** Counts the changes of the picture, so that the map draws again when it changed. */
  var tilesVersion: Int by mutableIntStateOf(0)
    private set

  private val tileNumbers = TileNumbers(tiles, motion, frames)
  private val steps = StepClock()
  private val groundMask = GroundMask(tiles, motion)
  private val waterMask = GroundMask(tiles, motion, WaterMirror::maskOf)
  private val depthMask = GroundMask(tiles, motion, WaterDepth::maskOf)
  private val upscaleMask = GroundMask(tiles, motion, UpscaleChoice::maskOf)

  /** Which place burns, as the picture the glow shader reads. */
  val fires = FirePicture(city.tiles())

  /** Which place gives light at night, as the picture the light shader reads. */
  val lights = LightPicture(city.tiles())

  /** Which windows are dark for want of power, as the picture the tile shader reads. */
  val windows = WindowPicture(city.tiles(), nowMillis) { !motion.isReducedMotion }

  /** How high each place stands, as the picture the shadow shader reads. */
  val heights = heightPicture(city.tiles())
  /** Which place is radioactive, as the picture the radiation shader reads. */
  val radiation = RadiationPicture(city.tiles())

  /** How hot each place is, as the picture the heat haze reads (#1221). */
  val heat = HeatPicture(city.tiles())

  /** Counts the changes after which a zone may have gained or lost a road. */
  var zonesVersion: Int by mutableIntStateOf(0)
    private set

  /** Counts the moves of the sprites, so that the map draws them again. */
  var spritesVersion: Int by mutableIntStateOf(0)
    private set

  /** Where the map exploded. */
  val explosions = MapExplosions()

  /** Counts the changes of the overlays, so that the map makes its haze anew. */
  var overlaysVersion: Int by mutableIntStateOf(0)
    private set

  /** Counts the next images of the loops. */
  private var loopFrame = 0

  /** The [loopFrame] whose images the loops of each chunk show in the picture, row by row. */
  private val shownLoopFrames = IntArray(chunks.size)

  /** Whether the tile at each place shows another image than the picture, row by row. */
  private val stale = BooleanArray(columns * rows)

  /** Whether a tile of each chunk is [stale], row by row. */
  private val staleChunks = BooleanArray(chunks.size)

  /** Whether the picture holds the tiles of each chunk, row by row; the shader needs none. */
  private val drawnChunks = BooleanArray(chunks.size)

  init {
    drawAll()
  }

  private fun DrawScope.drawFromAtlas(cell: Int, x: Int, y: Int) {
    val shown = if (showsTowers) RotorSpin.shownTile(cell, tiles.isTilePowered(x, y)) else cell
    drawImage(
      atlas.image,
      srcOffset = atlas.origin(frames.tileNumber(shown)),
      srcSize = IntSize(SHEET_TILE, SHEET_TILE),
      dstOffset = IntOffset(x * SHEET_TILE, y * SHEET_TILE),
      dstSize = IntSize(SHEET_TILE, SHEET_TILE),
      filterQuality = FilterQuality.None,
    )
  }

  /** Shows the towers in place of the painted wind power plants, or the plants again. */
  fun showTowers(shows: Boolean) {
    if (shows != showsTowers) {
      showsTowers = shows
      tileNumbers.showsTowers = shows
      drawAll()
    }
  }

  /** Draws every tile anew, each when the map next draws its chunk. */
  fun drawAll() {
    drawnChunks.fill(false)
    tilesVersion++
    chunks.forEach(MapChunk::changed)
    tileNumbers.markAll()
    groundMask.markAll()
    waterMask.markAll()
    depthMask.markAll()
    upscaleMask.markAll()
    fires.markAll()
    lights.markAll()
    windows.restart()
    heights.markAll()
    radiation.markAll()
    heat.markAll()
    shownLoopFrames.fill(loopFrame)
    stale.fill(false)
    staleChunks.fill(false)
  }

  /** Draws the tile at [x] and [y] anew when the map next draws its chunk. */
  fun redraw(x: Int, y: Int) {
    if (x in 0 until columns && y in 0 until rows) {
      stale[y * columns + x] = true
      tileNumbers.mark(x, y)
      groundMask.mark(x, y)
      waterMask.mark(x, y)
      depthMask.mark(x, y)
      upscaleMask.mark(x, y)
      fires.mark(x, y)
      lights.mark(x, y)
      windows.mark(x, y)
      heights.mark(x, y)
      radiation.mark(x, y)
      heat.mark(x, y)
      staleChunks[y / CHUNK_TILES * chunkColumns + x / CHUNK_TILES] = true
      tilesVersion++
    }
  }

  /** Calls [action] with the picture of each chunk that has pixels in [area] of the picture. */
  fun forEachChunkIn(area: IntRect, action: (MapChunk, ImageBitmap) -> Unit) {
    // all of them before the first picture is made, because a tile also changes its neighbor chunk
    renewAround(area)
    val first = chunkColumnOf(area.left)
    val last = chunkColumnOf(area.right - 1)
    for (row in chunkRowOf(area.top)..chunkRowOf(area.bottom - 1)) {
      for (column in first..last) {
        val chunk = chunks[row * chunkColumns + column]
        action(chunk, chunk.pictureOf(image))
      }
    }
  }

  private fun chunkColumnOf(pixel: Int): Int = (pixel / CHUNK_PIXELS).coerceIn(0, chunkColumns - 1)

  private fun chunkRowOf(pixel: Int): Int = (pixel / CHUNK_PIXELS).coerceIn(0, chunkRows - 1)

  /** The number of the tile at each place, as the picture the tile shader reads. */
  fun numbers(): Bitmap = tileNumbers.picture(tilesVersion)

  /** The frame of the loops, within their period, which the tile shader counts from. */
  val loopFrameInPeriod: Int
    get() = tiles.frameInPeriod()

  /**
   * How far the loops that blend are into the step they are in, 0 to 1, from the time since the
   * last next image and the length of the one before.
   */
  fun blendShare(): Float = steps.share(nowMillis()).toFloat()

  /** Which place is natural ground, as the picture the ground shader reads. */
  fun groundMask(): Image = groundMask.picture()

  /** Which place holds water, as the picture the mirror shader reads. */
  fun waterMask(): Image = waterMask.picture()

  /** Which place holds water and how much, as the picture the depth shader reads. */
  fun depthMask(): Image = depthMask.picture()

  /** Which place the tile shader upscales (`UpscaleChoice`), as the picture it reads. */
  fun upscaleMask(): Image = upscaleMask.picture()

  /** Frees the pictures of the chunks and of the tile numbers. */
  fun release() {
    chunks.forEach(MapChunk::release)
    tileNumbers.release()
    groundMask.release()
    waterMask.release()
    depthMask.release()
    upscaleMask.release()
    fires.release()
    lights.release()
    windows.release()
    heights.release()
    radiation.release()
    heat.release()
  }

  override fun tileChanged(xpos: Int, ypos: Int) {
    zonesVersion++
    tiles.restart(xpos, ypos)
    redraw(xpos, ypos)
    onTileChanged(xpos, ypos)
  }

  /** How far the water has moved; it stands still with reduced motion. */
  val waterPhase: Float
    get() = WaterShimmer.phaseOf(if (motion.isReducedMotion) 0 else loopFrame)

  /** Whether the player asked for less motion, so that moving effects stand still. */
  val isReducedMotion: Boolean
    get() = motion.isReducedMotion

  override fun tilesAnimated() {
    tiles.showNextFrame()
    steps.markStep(nowMillis())
    loopFrame++
    tilesVersion++
  }

  // the chunks with pixels in the area, and those beside it, of which a chunk copies a pixel
  private fun renewAround(area: IntRect) {
    val first = chunkColumnOf(area.left - 1)
    val last = chunkColumnOf(area.right)
    for (row in chunkRowOf(area.top - 1)..chunkRowOf(area.bottom)) {
      for (column in first..last) {
        renew(row * chunkColumns + column)
      }
    }
  }

  // called while the map is drawn, so it must not count a change that would draw the map again
  private fun renew(chunk: Int) {
    val showsNextImages = shownLoopFrames[chunk] != loopFrame
    val isDrawn = drawnChunks[chunk]
    if (isDrawn && !showsNextImages && !staleChunks[chunk]) {
      return
    }
    drawnChunks[chunk] = true
    shownLoopFrames[chunk] = loopFrame
    staleChunks[chunk] = false
    val area = chunks[chunk].area
    onPicture {
      for (y in area.top / SHEET_TILE until area.bottom / SHEET_TILE) {
        for (x in area.left / SHEET_TILE until area.right / SHEET_TILE) {
          val place = y * columns + x
          if (stale[place]) {
            stale[place] = false
            drawFromAtlas(motion.shownTile(tiles, x, y), x, y)
            changedTile(x, y)
          } else if (showsNextImages && tiles.isLooping(x, y)) {
            drawFromAtlas(tiles.getTile(x, y).code, x, y)
            changedTile(x, y)
          } else if (!isDrawn) {
            // no chunk has copied it yet, so none has to be told
            drawFromAtlas(motion.shownTile(tiles, x, y), x, y)
          }
        }
      }
    }
  }

  override fun wholeMapChanged() {
    zonesVersion++
    tiles.restartAll()
    steps.reset()
    drawAll()
    // the sprites of the new tiles need not have moved yet
    spritesVersion++
    onTilesReplaced()
  }

  override fun spriteMoved(sprite: SpriteView) {
    spriteMotion.moved(sprite)
    spritesVersion++
    explosions.moved(sprite)
  }

  override fun mapOverlayDataChanged() {
    zonesVersion++
    overlaysVersion++
  }

  // the chunks that hold the tile, or the pixel beside it that smooth scaling mixes with it
  private fun changedTile(x: Int, y: Int) {
    val left = x * SHEET_TILE
    val top = y * SHEET_TILE
    for (row in chunkRowOf(top - 1)..chunkRowOf(top + SHEET_TILE)) {
      for (column in chunkColumnOf(left - 1)..chunkColumnOf(left + SHEET_TILE)) {
        chunks[row * chunkColumns + column].changed()
      }
    }
  }

  private fun onPicture(block: DrawScope.() -> Unit) {
    scope.draw(
      Density(1f),
      LayoutDirection.Ltr,
      canvas,
      Size(image.width.toFloat(), image.height.toFloat()),
      block,
    )
  }
}
