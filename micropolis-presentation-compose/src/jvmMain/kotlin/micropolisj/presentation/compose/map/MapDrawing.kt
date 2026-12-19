package micropolisj.presentation.compose.map

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import micropolisj.foundation.map.CityLocation
import micropolisj.foundation.map.PlannedTilesView
import micropolisj.foundation.map.TileConstants
import micropolisj.foundation.view.SpriteView
import micropolisj.presentation.client.map.ToolMark

/** The planned tile where nothing is planned. */
private val CLEAR = TileConstants.CLEAR.toInt()

/** A sprite moves in sixteenths of a tile. */
private const val SPRITE_UNITS_PER_TILE = 16
private const val OUTER_LINE = 4f
private const val INNER_LINE = 2f

/** The pictures the map draws besides its tiles. */
internal class MapPictures(val sprites: SpriteImages, val ghosts: GhostTiles)

/**
 * Draws [scene] as the Swing map did, a pixel of the map [pixelScale] pixels of the screen large:
 * the tiles, the planned tiles over them, the sprites, the chalk and the cursor of the tool on top.
 */
internal fun DrawScope.drawMap(scene: MapScene, pictures: MapPictures, pixelScale: Float) {
  scale(pixelScale, pivot = Offset.Zero) {
    translate(-scene.originX.toFloat(), -scene.originY.toFloat()) {
      drawTiles(scene)
      scene.preview?.let { drawPlanned(it, scene, pictures) }
      drawSprites(scene.sprites, pictures.sprites, scene.tileSize, scene.filter)
      drawChalk(scene.chalk, scene.tileSize)
      scene.cursor?.let { drawCursor(it, scene.tileSize) }
    }
  }
}

private fun DrawScope.drawTiles(scene: MapScene) {
  val image = scene.layer.image
  val tile = scene.tileSize
  val columns = image.width / SHEET_TILE
  if (scene.rowOffset(0) == 0 && scene.rowOffset(1) == 0) {
    drawImage(
      image,
      dstSize = IntSize(columns * tile, image.height / SHEET_TILE * tile),
      filterQuality = scene.filter,
    )
    return
  }
  for (row in 0 until image.height / SHEET_TILE) {
    drawImage(
      image,
      srcOffset = IntOffset(0, row * SHEET_TILE),
      srcSize = IntSize(image.width, SHEET_TILE),
      dstOffset = IntOffset(scene.rowOffset(row), row * tile),
      dstSize = IntSize(columns * tile, tile),
      filterQuality = scene.filter,
    )
  }
}

private fun DrawScope.drawPlanned(
  preview: PlannedTilesView,
  scene: MapScene,
  pictures: MapPictures,
) {
  val bounds = preview.bounds
  val tile = scene.tileSize
  for (y in bounds.y until bounds.y + bounds.height) {
    for (x in bounds.x until bounds.x + bounds.width) {
      val planned = preview.getTile(x, y)
      if (planned != CLEAR) {
        val left = x * tile + scene.rowOffset(y)
        val top = y * tile
        drawGhost(pictures.ghosts.of(planned), left, top, tile, scene)
        drawOpenSides(preview, x, y, left, top, tile, Color.Black)
        drawOpenSides(preview, x, y, left + 1, top + 1, tile - 2, Color.White)
      }
    }
  }
}

private fun DrawScope.drawGhost(
  image: ImageBitmap,
  left: Int,
  top: Int,
  tile: Int,
  scene: MapScene,
) {
  drawImage(
    image,
    dstOffset = IntOffset(left, top),
    dstSize = IntSize(tile, tile),
    filterQuality = scene.filter,
    colorFilter = GHOST,
  )
}

// a frame around the planned area, but none between two planned tiles
private fun DrawScope.drawOpenSides(
  preview: PlannedTilesView,
  x: Int,
  y: Int,
  left: Int,
  top: Int,
  size: Int,
  color: Color,
) {
  if (preview.getTile(x, y - 1) == CLEAR) fill(color, left, top, size, 1)
  if (preview.getTile(x, y + 1) == CLEAR) fill(color, left, top + size - 1, size, 1)
  if (preview.getTile(x - 1, y) == CLEAR) fill(color, left, top, 1, size)
  if (preview.getTile(x + 1, y) == CLEAR) fill(color, left + size - 1, top, 1, size)
}

/** Draws the visible [sprites] on a map of tiles [tile] pixels large. */
internal fun DrawScope.drawSprites(
  sprites: Array<SpriteView>,
  images: SpriteImages,
  tile: Int,
  filter: FilterQuality,
) {
  for (sprite in sprites) {
    if (!sprite.isVisible) continue
    val image = images.frame(sprite.kind, sprite.frame - 1) ?: continue
    drawImage(
      image,
      dstOffset =
        IntOffset(
          (sprite.x + sprite.offx) * tile / SPRITE_UNITS_PER_TILE,
          (sprite.y + sprite.offy) * tile / SPRITE_UNITS_PER_TILE,
        ),
      dstSize =
        IntSize(
          image.width * tile / SPRITE_UNITS_PER_TILE,
          image.height * tile / SPRITE_UNITS_PER_TILE,
        ),
      filterQuality = filter,
    )
  }
}

/**
 * The frame of the cursor, black, white and in the color of the tool, as the original game drew it,
 * the fill of the tool over its tiles and a cross on each tile the tool cannot build on.
 */
private fun DrawScope.drawCursor(cursor: ToolMark, tile: Int) {
  val area = cursor.area
  val x0 = area.x * tile
  val x1 = (area.x + area.width) * tile
  val y0 = area.y * tile
  val y1 = (area.y + area.height) * tile
  fill(Color.Black, x0 - 1, y0 - 1, x1 - (x0 - 1), 1)
  fill(Color.Black, x0 - 1, y0, 1, y1 - y0)
  fill(Color.Black, x0 - 3, y1 + 3, x1 + 4 - (x0 - 3), 1)
  fill(Color.Black, x1 + 3, y0 - 3, 1, y1 + 3 - (y0 - 3))
  fill(Color.White, x0 - 4, y0 - 4, x1 + 4 - (x0 - 4), 1)
  fill(Color.White, x0 - 4, y0 - 3, 1, y1 + 4 - (y0 - 3))
  fill(Color.White, x0 - 1, y1, x1 + 1 - (x0 - 1), 1)
  fill(Color.White, x1, y0 - 1, 1, y1 - (y0 - 1))
  val border = Color(cursor.colors.border)
  fill(border, x0 - 3, y0 - 3, x1 + 1 - (x0 - 3), 2)
  fill(border, x1 + 1, y0 - 3, 2, y1 + 1 - (y0 - 3))
  fill(border, x0 - 1, y1 + 1, x1 + 3 - (x0 - 1), 2)
  fill(border, x0 - 3, y0 - 1, 2, y1 + 3 - (y0 - 1))
  fill(Color(cursor.colors.fill), x0, y0, x1 - x0, y1 - y0)
  for (blocked in cursor.blocked) {
    cross(blocked, tile)
  }
}

// a cross that says "not here" by its shape, not by its color alone
private fun DrawScope.cross(at: CityLocation, tile: Int) {
  val left = (at.x * tile + 2).toFloat()
  val top = (at.y * tile + 2).toFloat()
  val right = (at.x * tile + tile - 3).toFloat()
  val bottom = (at.y * tile + tile - 3).toFloat()
  for ((color, width) in listOf(Color.Black to OUTER_LINE, Color.White to INNER_LINE)) {
    val paint =
      Paint().apply {
        this.color = color
        strokeWidth = width
        strokeCap = StrokeCap.Square
        isAntiAlias = false
      }
    drawIntoCanvas {
      it.drawLine(Offset(left, top), Offset(right, bottom), paint)
      it.drawLine(Offset(left, bottom), Offset(right, top), paint)
    }
  }
}

private fun DrawScope.fill(color: Color, left: Int, top: Int, width: Int, height: Int) {
  drawRect(
    color,
    topLeft = Offset(left.toFloat(), top.toFloat()),
    size = Size(width.toFloat(), height.toFloat()),
  )
}
