package micropolisj.presentation.compose.map

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import micropolisj.foundation.map.TileFrames
import micropolisj.foundation.view.MapListener
import micropolisj.foundation.view.MapSource
import micropolisj.foundation.view.SpriteView
import micropolisj.presentation.client.map.AnimatedTiles
import micropolisj.presentation.client.map.MapMotion
import micropolisj.presentation.compose.TileSheets
import micropolisj.presentation.compose.drawTile

/** The edge of a tile in the tile sheets and in the picture of the map, in pixels. */
internal const val SHEET_TILE: Int = 16

/**
 * The tiles of [city] in one picture, a tile [SHEET_TILE] pixels large, as [motion] shows them. It
 * draws a tile again only when the city reports that it changed, so the map is not drawn tile by
 * tile for every frame, and the tiles that loop when their next image is due; scrolling and zooming
 * only draw this picture elsewhere.
 */
internal class MapLayer(
  val city: MapSource,
  private val motion: MapMotion,
  private val frames: TileFrames,
  private val sheets: TileSheets,
) : MapListener {
  private val tiles = AnimatedTiles(city.tiles())
  private val columns = tiles.width
  private val rows = tiles.height
  private val scope = CanvasDrawScope()

  /** The picture of all tiles. */
  val image: ImageBitmap = ImageBitmap(columns * SHEET_TILE, rows * SHEET_TILE)
  private val canvas = Canvas(image)

  /** Counts the changes of [image], so that the map draws again when it changed. */
  var tilesVersion: Int by mutableIntStateOf(0)
    private set

  /** Counts the moves of the sprites, so that the map draws them again. */
  var spritesVersion: Int by mutableIntStateOf(0)
    private set

  init {
    drawAll()
  }

  /** Draws every tile anew. */
  fun drawAll() {
    paint {
      for (y in 0 until rows) {
        for (x in 0 until columns) {
          drawTile(motion.shownTile(tiles, x, y), frames, sheets, SHEET_TILE, x, y)
        }
      }
    }
  }

  /** Draws the tile at [x] and [y] anew. */
  fun draw(x: Int, y: Int) {
    if (x in 0 until columns && y in 0 until rows) {
      paint { drawTile(motion.shownTile(tiles, x, y), frames, sheets, SHEET_TILE, x, y) }
    }
  }

  override fun tileChanged(xpos: Int, ypos: Int) {
    tiles.restart(xpos, ypos)
    draw(xpos, ypos)
  }

  override fun tilesAnimated() {
    tiles.showNextFrame()
    paint {
      for (y in 0 until rows) {
        for (x in 0 until columns) {
          if (tiles.isLooping(x, y)) {
            drawTile(tiles.getTile(x, y).code, frames, sheets, SHEET_TILE, x, y)
          }
        }
      }
    }
  }

  override fun wholeMapChanged() {
    tiles.restartAll()
    drawAll()
  }

  override fun spriteMoved(sprite: SpriteView) {
    spritesVersion++
  }

  override fun mapOverlayDataChanged() {
    // the large map shows no overlay
  }

  private fun paint(block: androidx.compose.ui.graphics.drawscope.DrawScope.() -> Unit) {
    scope.draw(
      Density(1f),
      LayoutDirection.Ltr,
      canvas,
      Size(image.width.toFloat(), image.height.toFloat()),
      block,
    )
    tilesVersion++
  }
}
