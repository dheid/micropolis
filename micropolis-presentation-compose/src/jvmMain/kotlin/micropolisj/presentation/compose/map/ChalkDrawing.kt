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

/** The dark rim on either side of the chalk, in units of chalk, and its color. */
private const val RIM_WIDTH = 1f
private val RIM = Color(0xFF22223A)

/**
 * Draws the [lines] of chalk in white over a map of tiles [tile] pixels large. A [rimmed] line has
 * a dark rim, because white alone hardly shows on the light meadow of the modern pictures.
 */
internal fun DrawScope.drawChalk(lines: List<ChalkLine>, tile: Int, rimmed: Boolean) {
  if (rimmed) {
    drawChalk(lines, tile, RIM, 2 * RIM_WIDTH)
  }
  drawChalk(lines, tile, Color.White, 0f)
}

// [wider] is what the lines and the dots gain in width, in units of chalk
private fun DrawScope.drawChalk(lines: List<ChalkLine>, tile: Int, color: Color, wider: Float) {
  val scale = tile.toFloat() / ChalkPoint.UNITS_PER_TILE
  for (line in lines) {
    val places = line.points().map { Offset(it.x() * scale, it.y() * scale) }
    if (places.size == 1) {
      drawCircle(color, (DOT_DIAMETER + wider) / 2 * scale, places.first())
    } else {
      val path = Path().apply { moveTo(places.first().x, places.first().y) }
      places.drop(1).forEach { path.lineTo(it.x, it.y) }
      drawPath(
        path,
        color,
        style = Stroke((LINE_WIDTH + wider) * scale, cap = StrokeCap.Butt, join = StrokeJoin.Bevel),
      )
    }
  }
}
