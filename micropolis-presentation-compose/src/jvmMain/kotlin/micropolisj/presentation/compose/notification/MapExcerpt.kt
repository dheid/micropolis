package micropolisj.presentation.compose.notification

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.dp
import micropolisj.foundation.map.CityLocation
import micropolisj.foundation.map.TileFrames
import micropolisj.foundation.map.TileView
import micropolisj.presentation.client.notification.Excerpt
import micropolisj.presentation.compose.TileSheets
import micropolisj.presentation.compose.drawTiles

/** The edge of a tile in the excerpt, as large as in the main map at 100 %. */
private val TILE_EDGE = 16.dp

/**
 * The part of the map [tiles] around [place], as large as the box it is in, with the tile of the
 * place in the middle, or as near to it as the edge of the map allows. No animation, no sprites.
 */
@Composable
public fun MapExcerpt(tiles: TileView, place: CityLocation) {
  val frames = remember { TileFrames.load() }
  val sheets = remember { TileSheets() }
  Canvas(Modifier.fillMaxSize().clipToBounds()) {
    val tileSize = TILE_EDGE.toPx().toInt().coerceAtLeast(1)
    val width = size.width.toInt()
    val height = size.height.toInt()
    val left = Excerpt.origin(place.x, tileSize, width, tiles.width * tileSize)
    val top = Excerpt.origin(place.y, tileSize, height, tiles.height * tileSize)
    translate(-left.toFloat(), -top.toFloat()) {
      drawTiles(
        tiles,
        frames,
        sheets,
        tileSize,
        columns = left / tileSize..(left + width) / tileSize,
        rows = top / tileSize..(top + height) / tileSize,
      )
    }
  }
}
