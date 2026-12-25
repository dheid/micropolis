package micropolisj.presentation.compose.highscore

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private val OWN_WIDTH = 2.5.dp
private val BEST_WIDTH = 1.5.dp
private val DASH = 6.dp
private val DASH_GAP = 4.dp
private val OWN_DOT = 4.dp
private val BEST_RING = 7.dp

internal class ChartColors(val own: Color, val best: Color, val grid: Color)

/** One line of the chart: where its years lie and how it is drawn. */
private class ChartLine(
  val points: List<Offset>,
  val color: Color,
  val width: Dp,
  val dashed: Boolean,
)

private fun dashes(density: Density): PathEffect =
  with(density) { PathEffect.dashPathEffect(floatArrayOf(DASH.toPx(), DASH_GAP.toPx())) }

/** Draws the lines of [state] on a scale from no points to the most. */
internal fun DrawScope.drawCourses(state: HighscoreChartState, colors: ChartColors) {
  val top = BEST_RING.toPx()
  val bottom = size.height - 1.dp.toPx()
  val width = size.width - BEST_RING.toPx()
  val years = maxOf(state.own.size, state.best.size)
  // a course of nothing but zeros lies on the base line
  val most = maxOf(1, (state.own + state.best).max())
  fun place(course: List<Int>): List<Offset> = course.mapIndexed { year, points ->
    val x = if (years == 1) width else width * year / (years - 1)
    Offset(x, bottom - (bottom - top) * points / most)
  }
  drawLine(colors.grid, Offset(0f, bottom), Offset(size.width, bottom), 1.dp.toPx())
  drawCourse(ChartLine(place(state.own), colors.own, OWN_WIDTH, dashed = false))
  // the best last: its thin dashes stay visible also where both lines run together
  if (state.best.isNotEmpty()) {
    drawCourse(ChartLine(place(state.best), colors.best, BEST_WIDTH, dashed = true))
  }
}

/** A piece of the line of the best, which tells the lines apart without color. */
internal fun DrawScope.drawBestSwatch(colors: ChartColors) {
  drawLine(
    colors.best,
    Offset(0f, size.height / 2),
    Offset(size.width, size.height / 2),
    BEST_WIDTH.toPx(),
    pathEffect = dashes(this),
  )
}

private fun DrawScope.drawCourse(line: ChartLine) {
  if (line.points.size == 1) {
    // one year has no line: a dot for the result, a ring around it for the best
    if (line.dashed) {
      drawCircle(line.color, BEST_RING.toPx(), line.points.single(), style = Stroke(2.dp.toPx()))
    } else {
      drawCircle(line.color, OWN_DOT.toPx(), line.points.single())
    }
    return
  }
  val path = Path()
  line.points.forEachIndexed { index, point ->
    if (index == 0) path.moveTo(point.x, point.y) else path.lineTo(point.x, point.y)
  }
  drawPath(
    path,
    line.color,
    style =
      Stroke(
        line.width.toPx(),
        cap = StrokeCap.Butt,
        join = StrokeJoin.Round,
        pathEffect = if (line.dashed) dashes(this) else null,
      ),
  )
}
