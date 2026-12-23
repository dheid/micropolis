package micropolisj.presentation.compose.notification

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.dp
import micropolisj.foundation.map.CityLocation
import micropolisj.foundation.map.TileFrames
import micropolisj.foundation.view.MapSource
import micropolisj.presentation.client.map.AnimatedTiles
import micropolisj.presentation.client.maplook.GraphicsSet
import micropolisj.presentation.client.maplook.StillPlume
import micropolisj.presentation.client.maplook.terrain.WoodEdges
import micropolisj.presentation.client.notification.Excerpt
import micropolisj.presentation.compose.TileSheets
import micropolisj.presentation.compose.drawTiles
import micropolisj.presentation.compose.map.MapScaling
import micropolisj.presentation.compose.map.NO_MOVING_SMOKE
import micropolisj.presentation.compose.map.SpriteImages
import micropolisj.presentation.compose.map.drawSprites
import micropolisj.presentation.compose.map.drawStillPlumes

/** The edge of a tile in the excerpt, as large as in the main map at 100 %. */
private val TILE_EDGE = 16.dp

/**
 * The part of the map of [city] around [place], as large as the box it is in, with the tile of the
 * place in the middle, or as near to it as the edge of the map allows, with the sprites of [city]
 * on top, with the pictures of [graphics]. It follows the changes of the city while it is in the
 * composition.
 */
@Composable
public fun MapExcerpt(city: MapSource, place: CityLocation, graphics: GraphicsSet) {
  val tiles =
    remember(city, graphics) { AnimatedTiles(WoodEdges.shownWith(graphics, city.tiles())) }
  val frames = remember { TileFrames.load() }
  val sheets = remember(graphics) { TileSheets(graphics) }
  val sprites = remember(graphics) { SpriteImages(graphics) }
  val changes = remember(tiles) { CityChanges(tiles) }
  DisposableEffect(city, changes) {
    city.events().subscribe(changes)
    onDispose { city.events().unsubscribe(changes) }
  }
  Canvas(Modifier.fillMaxSize().clipToBounds()) {
    val tileSize = TILE_EDGE.toPx().toInt().coerceAtLeast(1)
    val width = size.width.toInt()
    val height = size.height.toInt()
    val left = Excerpt.origin(place.x, tileSize, width, tiles.width * tileSize)
    val top = Excerpt.origin(place.y, tileSize, height, tiles.height * tileSize)
    // read here, so that a change draws the excerpt again without composing it again
    changes.count
    translate(-left.toFloat(), -top.toFloat()) {
      val columns = left / tileSize..(left + width) / tileSize
      val rows = top / tileSize..(top + height) / tileSize
      drawTiles(tiles, frames, sheets, tileSize, columns, rows)
      // no smoke moves here
      if (StillPlume.belongsTo(graphics)) {
        drawStillPlumes(city.tiles(), tileSize, columns, rows, { 0 }, NO_MOVING_SMOKE)
      }
      drawSprites(city.sprites().get(), sprites, tileSize, MapScaling.PIXELATED)
    }
  }
}
