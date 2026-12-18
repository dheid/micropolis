package micropolisj.presentation.compose.graph

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import micropolisj.foundation.setting.InterfaceColors
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.client.graph.GraphData
import micropolisj.presentation.client.graph.GraphView
import micropolisj.presentation.client.graph.PlotArea

private const val OPAQUE = 0xFF000000.toInt()
private const val CURVE_WIDTH_DP = 2f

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
  }

/**
 * Draws the axes, the year lines and the curves of [view] in [area], without any text: the part of
 * the graph that does not depend on the fonts of the system.
 */
internal fun DrawScope.drawPlot(view: GraphView, colors: GraphColors, area: PlotArea) {
  drawRect(colors.background)
  val left = area.left().toFloat()
  val right = area.right().toFloat()
  drawLine(colors.axis, Offset(left, area.top().toFloat()), Offset(right, area.top().toFloat()))
  drawLine(
    colors.axis,
    Offset(left, area.bottom().toFloat()),
    Offset(right, area.bottom().toFloat()),
  )
  for (mark in view.years()) {
    val x = area.xOf(mark.step()).toFloat()
    drawLine(colors.axis, Offset(x, area.top().toFloat()), Offset(x, area.bottom().toFloat()))
  }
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
        Stroke(CURVE_WIDTH_DP * density, pathEffect = dash?.let { PathEffect.dashPathEffect(it) }),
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
