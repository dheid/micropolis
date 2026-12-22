package micropolisj.presentation.compose.roadsign

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import micropolisj.foundation.map.CityLocation
import micropolisj.presentation.compose.route.OUTLINE_COLOR

// all measures are parts of the edge of a tile
private const val MIDDLE = 0.5f
private const val DISC_RADIUS = 0.4f
private const val STRIP_LEFT = 0.3125f
private const val STRIP_TOP = 0.125f
private const val STRIP_WIDTH = 0.375f
private const val STRIP_HEIGHT = 0.75f
private const val DASH_LEFT = 0.4375f
private const val DASH_WIDTH = 0.125f
private const val DASH_HEIGHT = 0.1875f
private const val UPPER_DASH_TOP = 0.1875f
private const val LOWER_DASH_TOP = 0.625f
private const val BAR_START = 0.1875f
private const val BAR_END = 0.8125f
private const val BAR_WIDTH = 0.15625f

private val ROAD_COLOR = Color(0xFF30363D)
private val BAR_COLOR = Color(0xFFD32F2F)

/**
 * Draws the sign "no road" on the tile [at] of a map of tiles [tile] pixels large, from the origin
 * of the scope: a white disc with a dark rim, a piece of road on it and a red bar across. The strip
 * and the bar read without color. It does not move, so reduced motion needs no case.
 */
internal fun DrawScope.drawRoadSign(at: CityLocation, tile: Int) {
  translate((at.x * tile).toFloat(), (at.y * tile).toFloat()) {
    scale(tile.toFloat(), pivot = Offset.Zero) {
      val middle = Offset(MIDDLE, MIDDLE)
      drawCircle(OUTLINE_COLOR, MIDDLE, middle)
      drawCircle(Color.White, DISC_RADIUS, middle)
      drawRect(ROAD_COLOR, Offset(STRIP_LEFT, STRIP_TOP), Size(STRIP_WIDTH, STRIP_HEIGHT))
      val dash = Size(DASH_WIDTH, DASH_HEIGHT)
      drawRect(Color.White, Offset(DASH_LEFT, UPPER_DASH_TOP), dash)
      drawRect(Color.White, Offset(DASH_LEFT, LOWER_DASH_TOP), dash)
      drawLine(BAR_COLOR, Offset(BAR_START, BAR_START), Offset(BAR_END, BAR_END), BAR_WIDTH)
    }
  }
}
