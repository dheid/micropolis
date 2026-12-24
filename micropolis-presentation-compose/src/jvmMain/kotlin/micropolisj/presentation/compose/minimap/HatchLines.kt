package micropolisj.presentation.compose.minimap

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PointMode
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import micropolisj.presentation.client.minimap.MiniMapScene
import micropolisj.presentation.client.minimap.MiniMapShade

private const val TILE = MiniMapScene.TILE_SIZE
// in pixels of the map, so that the lines grow with the picture
private const val LINE = 1.2f

/**
 * The ends of the diagonal lines over the hatched [shades], in pixels of the map, two for each
 * line. The lines of neighboring sections join into stripes.
 */
internal fun hatchLines(shades: List<MiniMapShade>): List<Offset> = buildList {
  for (shade in shades) {
    if (shade.hatched()) {
      val left = (shade.x() * TILE).toFloat()
      val top = (shade.y() * TILE).toFloat()
      val edge = shade.size() * TILE
      add(Offset(left, top + edge))
      add(Offset(left + edge, top))
    }
  }
}

/** Draws the [lines] of [hatchLines] on a picture in which a pixel of the map is [factor] wide. */
internal fun DrawScope.hatch(lines: List<Offset>, factor: Float) {
  if (lines.isNotEmpty()) {
    scale(factor, pivot = Offset.Zero) {
      drawPoints(lines, PointMode.Lines, Color.Black, strokeWidth = LINE)
    }
  }
}
