package micropolisj.presentation.compose.graph

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import micropolisj.foundation.setting.InterfaceColors
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.client.graph.GraphData
import micropolisj.presentation.client.graph.GraphView
import micropolisj.presentation.client.graph.PlotArea

private const val OPAQUE = 0xFF000000.toInt()
private const val CURVE_WIDTH_DP = 2f
// the power curve is heavier besides its long dashes, so that it shows in grayscale
private const val POWER_WIDTH_DP = 3.5f
private const val QUARTERS = 4
private const val GRID_ALPHA = 0.12f
private const val FRAME_ALPHA = 0.3f

/** The colors of a graph, from the [InterfaceColors] of a theme. */
internal data class GraphColors(
  val background: Color,
  val foreground: Color,
  val axis: Color,
  val curves: Map<GraphData, Color>,
) {
  companion object {
    fun forTheme(theme: InterfaceTheme): GraphColors {
      val colors = InterfaceColors.forTheme(theme)

      fun color(key: String): Color = Color(OPAQUE or colors.getValue(key))
      return GraphColors(
        background = color("Micropolis.graph.background"),
        foreground = color("Micropolis.graph.foreground"),
        axis = color("Micropolis.graph.axis"),
        curves = GraphData.entries.associateWith { color("Micropolis.graph.${it.name}") },
      )
    }
  }
}

/**
 * The line style of each curve in dp (on, off, ...), null for a solid line: the curves differ by
 * more than their color (AGENTS.md 6.4), and each is named by its label as well.
 */
internal fun dashOf(data: GraphData): List<Float>? =
  when (data) {
    GraphData.RESPOP -> null
    GraphData.COMPOP -> listOf(8f, 4f)
    GraphData.INDPOP -> listOf(2f, 3f)
    GraphData.MONEY -> listOf(12f, 3f, 2f, 3f)
    GraphData.CRIME -> listOf(5f, 2f)
    GraphData.POLLUTION -> listOf(1f, 2f)
    GraphData.TRAFFIC -> listOf(6f, 2f, 1f, 2f, 1f, 2f)
    GraphData.POWER -> listOf(18f, 6f)
  }

private fun widthOf(data: GraphData): Float =
  if (data == GraphData.POWER) POWER_WIDTH_DP else CURVE_WIDTH_DP

/**
 * Draws the frame, the year and quarter lines and the curves of [view] in [area], without any text:
 * the part of the graph that does not depend on the fonts of the system. The lines are faint shades
 * of the axis color, so that the curves stand out.
 */
internal fun DrawScope.drawPlot(view: GraphView, colors: GraphColors, area: PlotArea) {
  val left = area.left().toFloat()
  val right = area.right().toFloat()
  val top = area.top().toFloat()
  val bottom = area.bottom().toFloat()
  val plotSize = Size(right - left, bottom - top)
  drawRect(colors.background, Offset(left, top), plotSize)
  val grid = colors.axis.copy(alpha = GRID_ALPHA)
  for (quarter in 1 until QUARTERS) {
    val y = area.yOf(quarter / QUARTERS.toDouble()).toFloat()
    drawLine(grid, Offset(left, y), Offset(right, y))
  }
  for (mark in view.years()) {
    val x = area.xOf(mark.step()).toFloat()
    drawLine(grid, Offset(x, top), Offset(x, bottom))
  }
  drawMomentLines(view, colors, area)
  drawRect(colors.axis.copy(alpha = FRAME_ALPHA), Offset(left, top), plotSize, style = Stroke(1f))
  // money below zero would run into the years below the plot
  clipRect(left, top, right, bottom) { drawCurves(view, colors, area) }
  drawMomentSymbols(view, colors, area)
}

private fun DrawScope.drawCurves(view: GraphView, colors: GraphColors, area: PlotArea) {
  for (curve in view.curves()) {
    val path = Path()
    curve.heights().forEachIndexed { step, height ->
      val point = Offset(area.xOf(step).toFloat(), area.yOf(height).toFloat())
      if (step == 0) path.moveTo(point.x, point.y) else path.lineTo(point.x, point.y)
    }
    val dash = dashOf(curve.data())?.map { it * density }?.toFloatArray()
    drawPath(
      path,
      colors.curves.getValue(curve.data()),
      style =
        Stroke(
          widthOf(curve.data()) * density,
          pathEffect = dash?.let { PathEffect.dashPathEffect(it) },
        ),
    )
  }
}

/** The plot of [view] in a fixed [area], for the pictures of the tests. */
@Composable
internal fun GraphPlotPicture(
  view: GraphView,
  colors: GraphColors,
  area: PlotArea,
  modifier: Modifier = Modifier.fillMaxSize(),
) {
  Canvas(modifier) { drawPlot(view, colors, area) }
}
