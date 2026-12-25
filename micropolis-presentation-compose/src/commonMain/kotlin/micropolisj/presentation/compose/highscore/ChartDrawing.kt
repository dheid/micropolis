package micropolisj.presentation.compose.highscore

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.drawText
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private val OWN_WIDTH = 3.5.dp
private val BEST_WIDTH = 1.5.dp
private val DASH = 6.dp
private val DASH_GAP = 4.dp
private val OWN_DOT = 4.dp
private val BEST_RING = 7.dp
private val SWATCH = 20.dp
private val LABEL_GAP = 6.dp

internal class ChartColors(val own: Color, val best: Color, val grid: Color)

/** The measured texts of the chart; there is no [best] for a chart with one line. */
internal class ChartLabels(
  val own: TextLayoutResult,
  val best: TextLayoutResult?,
  val top: TextLayoutResult,
) {
  /** The room right of the lines that their names take, in pixels. */
  fun gutter(density: Density): Float =
    with(density) {
      maxOf(own.size.width, best?.size?.width ?: 0) + (SWATCH + LABEL_GAP * 2).toPx()
    }
}

/** One line of the chart: where its years lie and how it is drawn. */
private class ChartLine(
  val points: List<Offset>,
  val name: TextLayoutResult,
  val color: Color,
  val width: Dp,
  val dashed: Boolean,
) {
  fun effect(density: Density): PathEffect? =
    if (dashed) {
      with(density) {
        PathEffect.dashPathEffect(floatArrayOf(DASH.toPx(), DASH_GAP.toPx()))
      }
    } else {
      null
    }
}

/** Draws the lines of [state] with their names, on a scale from no points to the most. */
internal fun DrawScope.drawCourses(
  state: HighscoreChartState,
  labels: ChartLabels,
  colors: ChartColors,
) {
  val top = labels.top.size.height + BEST_RING.toPx()
  val bottom = size.height - labels.own.size.height / 2f
  val width = size.width - labels.gutter(this)
  val years = maxOf(state.own.size, state.best.size)
  // a course of nothing but zeros lies on the base line
  val most = maxOf(1, (state.own + state.best).max())
  fun place(course: List<Int>): List<Offset> = course.mapIndexed { year, points ->
    val x = if (years == 1) width else width * year / (years - 1)
    Offset(x, bottom - (bottom - top) * points / most)
  }
  listOf(top, bottom).forEach { y ->
    drawLine(colors.grid, Offset(0f, y), Offset(width, y), 1.dp.toPx())
  }
  val best =
    labels.best?.let {
      ChartLine(place(state.best), it, colors.best, BEST_WIDTH, dashed = true)
    }
  val own = ChartLine(place(state.own), labels.own, colors.own, OWN_WIDTH, dashed = false)
  // the best last: its thin dashes stay visible also where both lines run together
  drawCourse(own)
  best?.let { drawCourse(it) }
  val lines = listOfNotNull(best, own)
  // all names right of the chart, so that none covers a line, also where one ends early
  val places =
    namePlaces(lines.map { Offset(width, it.points.last().y) }, lines.map { it.name.size.height })
  lines.zip(places).forEach { (line, place) -> drawName(line, place) }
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
        pathEffect = line.effect(this),
      ),
  )
}

/**
 * Where the names begin: right of the chart at the height where their line ends, moved apart where
 * they would cover each other, and within the chart. [ends] holds the line of the best first, if
 * there is one.
 */
private fun DrawScope.namePlaces(ends: List<Offset>, heights: List<Int>): List<Offset> {
  val gap = LABEL_GAP.toPx()
  val places = ends.mapIndexed { index, end -> Offset(end.x + gap, end.y - heights[index] / 2f) }
  if (places.size < 2)
    return places.map { it.copy(y = it.y.coerceIn(0f, size.height - heights[0])) }
  val height = heights.max().toFloat()
  val (best, own) = places
  val meet = kotlin.math.abs(best.y - own.y) < height
  var bestY = best.y
  var ownY = own.y
  if (meet) {
    // the best has at least as many points, so its name stands above
    val middle = (best.y + own.y) / 2
    bestY = middle - height / 2
    ownY = middle + height / 2
  }
  val lowest = size.height - height
  if (maxOf(bestY, ownY) > lowest) {
    val over = maxOf(bestY, ownY) - lowest
    bestY -= if (meet || bestY > lowest) over else 0f
    ownY -= if (meet || ownY > lowest) over else 0f
  }
  return listOf(best.copy(y = maxOf(0f, bestY)), own.copy(y = maxOf(0f, ownY)))
}

/** The name of a line behind a piece of it, which tells the lines apart without color. */
private fun DrawScope.drawName(line: ChartLine, place: Offset) {
  val height = line.name.size.height.toFloat()
  val swatch = SWATCH.toPx()
  val gap = LABEL_GAP.toPx()
  val middle = place.y + height / 2
  drawLine(
    line.color,
    Offset(place.x, middle),
    Offset(place.x + swatch, middle),
    line.width.toPx(),
    pathEffect = line.effect(this),
  )
  drawText(line.name, topLeft = place.copy(x = place.x + swatch + gap))
}
