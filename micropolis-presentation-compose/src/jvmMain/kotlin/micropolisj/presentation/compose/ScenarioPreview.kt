package micropolisj.presentation.compose

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.platform.LocalDensity
import micropolisj.foundation.map.TileFrames
import micropolisj.foundation.map.TileView

/** The edge of a tile in the map preview, in pixels, as in the small map of the main window. */
private const val PREVIEW_TILE = 3

/**
 * The map [tiles] as the small map shows a city: every tile [PREVIEW_TILE] pixels wide, without
 * animation or sprites.
 */
@Composable
public fun MapPreview(tiles: TileView) {
  val frames = remember { TileFrames.load() }
  val sheets = remember { TileSheets() }
  val width = with(LocalDensity.current) { (tiles.width * PREVIEW_TILE).toDp() }
  val height = with(LocalDensity.current) { (tiles.height * PREVIEW_TILE).toDp() }
  Canvas(Modifier.size(width, height)) {
    drawTiles(tiles, frames, sheets, PREVIEW_TILE, 0 until tiles.width, 0 until tiles.height)
  }
}

/** The room [MapPreview] takes for [tiles], empty, for a map that is still being read. */
@Composable
public fun MapPreviewRoom(tiles: TileView) {
  val width = with(LocalDensity.current) { (tiles.width * PREVIEW_TILE).toDp() }
  val height = with(LocalDensity.current) { (tiles.height * PREVIEW_TILE).toDp() }
  Spacer(Modifier.size(width, height))
}

/** The map [tiles] scaled down to the room it is given, for a thumbnail. */
@Composable
public fun MapThumbnail(tiles: TileView) {
  val frames = remember { TileFrames.load() }
  val sheets = remember { TileSheets() }
  Canvas(Modifier.fillMaxSize()) {
    val scaleX = size.width / (tiles.width * PREVIEW_TILE)
    val scaleY = size.height / (tiles.height * PREVIEW_TILE)
    scale(scaleX, scaleY, pivot = Offset.Zero) {
      drawTiles(tiles, frames, sheets, PREVIEW_TILE, 0 until tiles.width, 0 until tiles.height)
    }
  }
}
