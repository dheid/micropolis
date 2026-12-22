package micropolisj.presentation.compose.route

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import kotlin.math.atan2

// the widths in pixels of the map, which are dp at the usual scale of the interface (3 dp, #1279)
private const val LINE_WIDTH = 3f
private const val OUTLINE_WIDTH = 7f
private const val ARROW_LENGTH = 12f
private const val HALF_TURN = 180f

// dark, so that the line reads on water, grass and the pale roads alike, and in grayscale
internal val OUTLINE_COLOR = Color(0xE6101418)

/**
 * Draws the route [path] over a map of tiles [tile] pixels large, from the origin of the scope: a
 * line of [color] with a dark outline, ending in an arrow head. It does not move, so reduced motion
 * needs no case.
 */
internal fun DrawScope.drawRoute(path: RoutePath, tile: Int, color: Color) {
  val size = tile.toFloat()
  scale(size, pivot = Offset.Zero) {
    drawPath(path.line, OUTLINE_COLOR, style = stroke(OUTLINE_WIDTH / size))
    drawPath(path.line, color, style = stroke(LINE_WIDTH / size))
  }
  val tip = path.tip() ?: return
  val angle = atan2(path.route.arrowDy().toFloat(), path.route.arrowDx().toFloat())
  translate(tip.first * size, tip.second * size) {
    rotate(angle * HALF_TURN / Math.PI.toFloat(), pivot = Offset.Zero) {
      scale(ARROW_LENGTH, pivot = Offset.Zero) {
        drawPath(
          path.arrow,
          OUTLINE_COLOR,
          style = stroke((OUTLINE_WIDTH - LINE_WIDTH) / ARROW_LENGTH),
        )
        drawPath(path.arrow, color)
      }
    }
  }
}

private fun stroke(width: Float): Stroke =
  Stroke(width, cap = StrokeCap.Round, join = StrokeJoin.Round)
