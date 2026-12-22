package micropolisj.presentation.compose

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.platform.LocalDensity
import kotlin.math.roundToInt
import micropolisj.foundation.map.TileView
import micropolisj.presentation.client.maplook.GraphicsSet

/**
 * The map [tiles] in the size of the small map, every tile [OVERVIEW_TILE] pixels wide, without
 * animation or sprites, with the pictures of [graphics].
 */
@Composable
public fun MapPreview(tiles: TileView, graphics: GraphicsSet) {
  val picture = remember(tiles, graphics) { mapOverview(tiles, graphics).toImageBitmap() }
  Canvas(previewSize(tiles)) { drawImage(picture) }
}

/** The room [MapPreview] takes for [tiles], empty, for a map that is still being read. */
@Composable
public fun MapPreviewRoom(tiles: TileView) {
  Spacer(previewSize(tiles))
}

/**
 * The map [tiles] with the pictures of [graphics], scaled down to the room it is given, for a
 * thumbnail.
 */
@Composable
public fun MapThumbnail(tiles: TileView, graphics: GraphicsSet) {
  val overview = remember(tiles, graphics) { mapOverview(tiles, graphics) }
  Spacer(
    Modifier.fillMaxSize().drawWithCache {
      val width = size.width.roundToInt().coerceAtLeast(1)
      val height = size.height.roundToInt().coerceAtLeast(1)
      val picture = overview.scaledTo(width, height).toImageBitmap()
      onDrawBehind { drawImage(picture) }
    }
  )
}

@Composable
private fun previewSize(tiles: TileView): Modifier =
  with(LocalDensity.current) {
    Modifier.size((tiles.width * OVERVIEW_TILE).toDp(), (tiles.height * OVERVIEW_TILE).toDp())
  }
