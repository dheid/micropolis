package micropolisj.presentation.compose.map

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import micropolisj.presentation.client.chalk.ChalkLine
import micropolisj.presentation.client.chalk.ChalkPoint

/** The width of a line of chalk and the diameter of a dot, in units of chalk as in the original. */
private const val LINE_WIDTH = 3f
private const val DOT_DIAMETER = 6f

/** Draws the [lines] of chalk in white over a map of tiles [tile] pixels large. */
internal fun DrawScope.drawChalk(lines: List<ChalkLine>, tile: Int) {
  val scale = tile.toFloat() / ChalkPoint.UNITS_PER_TILE
  for (line in lines) {
    val places = line.points().map { Offset(it.x() * scale, it.y() * scale) }
    if (places.size == 1) {
      drawCircle(Color.White, DOT_DIAMETER / 2 * scale, places.first())
    } else {
      val path = Path().apply { moveTo(places.first().x, places.first().y) }
      places.drop(1).forEach { path.lineTo(it.x, it.y) }
      drawPath(
        path,
        Color.White,
        style = Stroke(LINE_WIDTH * scale, cap = StrokeCap.Butt, join = StrokeJoin.Bevel),
      )
    }
  }
}
