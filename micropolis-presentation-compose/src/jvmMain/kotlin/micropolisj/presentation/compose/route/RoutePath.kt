package micropolisj.presentation.compose.route

import androidx.compose.ui.graphics.Path
import micropolisj.presentation.client.maplook.RouteLine

/**
 * The route of the trips of a queried zone (#1279) as paths in units of tiles, built once when the
 * answer changes, so that a frame of the map only draws them: the [line] through the centers of the
 * tiles, and the [arrow] head at its end pointing along the last segment.
 */
internal class RoutePath(val route: RouteLine) {
  val line: Path = Path()

  /** The head of the arrow, a unit triangle that points east, its tip at the origin. */
  val arrow: Path = Path()

  init {
    route.corners().forEachIndexed { index, corner ->
      val x = corner.x + CENTER
      val y = corner.y + CENTER
      if (index == 0) line.moveTo(x, y) else line.lineTo(x, y)
    }
    arrow.moveTo(0f, 0f)
    arrow.lineTo(-1f, -HALF_WIDTH)
    arrow.lineTo(-1f, HALF_WIDTH)
    arrow.close()
  }

  /** The tile where the arrow head ends, in tiles, or null where the route has no direction. */
  fun tip(): Pair<Float, Float>? {
    if (!route.hasArrow()) return null
    val end = route.corners().last()
    return Pair(end.x + CENTER, end.y + CENTER)
  }

  private companion object {
    const val CENTER = 0.5f
    const val HALF_WIDTH = 0.5f
  }
}
