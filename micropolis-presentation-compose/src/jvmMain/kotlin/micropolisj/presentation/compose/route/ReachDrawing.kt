package micropolisj.presentation.compose.route

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.IntRect
import micropolisj.foundation.map.CityLocation

// a third of a tile wide
private const val RADIUS_SHARE = 6f
// each ring is 1 pixel of the map or more
private const val RING_SHARE = 16f
// light, so that the mark reads on the dark asphalt, where the dark outline and a dark accent do
// not
private val RIM_COLOR = Color(0xFFF4F6F8)

/**
 * Marks the [roads] a station would reach with a dot of [color] and a dark outline in the middle of
 * each tile [tile] pixels large, from the origin of the scope. The dot is a shape of its own, so
 * the mark does not depend on color, and it does not move, so reduced motion needs no case. Only
 * the tiles within [shown], in tiles, are drawn.
 */
internal fun DrawScope.drawReach(
  roads: Set<CityLocation>,
  tile: Int,
  color: Color,
  shown: IntRect,
) {
  val radius = tile / RADIUS_SHARE
  val ring = (tile / RING_SHARE).coerceAtLeast(1f)
  for (road in roads) {
    if (
      road.x >= shown.left && road.x < shown.right && road.y >= shown.top && road.y < shown.bottom
    ) {
      val middle = Offset((road.x + 0.5f) * tile, (road.y + 0.5f) * tile)
      drawCircle(RIM_COLOR, radius + 2 * ring, middle)
      drawCircle(OUTLINE_COLOR, radius + ring, middle)
      drawCircle(color, radius, middle)
    }
  }
}
