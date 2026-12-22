package micropolisj.presentation.compose.graph

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import micropolisj.presentation.client.graph.GraphView
import micropolisj.presentation.client.graph.MomentSort
import micropolisj.presentation.client.graph.MomentSymbols
import micropolisj.presentation.client.graph.PlotArea

/** The width of the symbol of a moment in dp. */
internal const val MOMENT_SYMBOL_DP = 10f

/** The room in dp above the plot for the symbols. */
internal const val MOMENT_BAND_DP = MOMENT_SYMBOL_DP + 2f

private const val LINE_ALPHA = 0.5f
private const val LINE_WIDTH_DP = 1f
// a square of the full width looks larger than the circle and the triangle
private const val SQUARE_SHARE = 0.85f

/** The color of the line of a moment in the plot: muted, but still a 3 : 1 line in every theme. */
internal fun momentLineColor(colors: GraphColors): Color = colors.axis.copy(alpha = LINE_ALPHA)

/** A thin line through the plot [area] at each moment of [view]; the curves are drawn over them. */
internal fun DrawScope.drawMomentLines(view: GraphView, colors: GraphColors, area: PlotArea) {
  for (moment in view.moments()) {
    val x = area.xBetween(moment.step()).toFloat()
    drawLine(
      momentLineColor(colors),
      Offset(x, area.top().toFloat()),
      Offset(x, area.bottom().toFloat()),
      LINE_WIDTH_DP * density,
    )
  }
}

/** The symbols of the moments of [view] above the plot [area]. */
internal fun DrawScope.drawMomentSymbols(view: GraphView, colors: GraphColors, area: PlotArea) {
  val size = MOMENT_SYMBOL_DP * density
  val y = area.top().toFloat() - (MOMENT_BAND_DP * density) / 2
  for (symbol in MomentSymbols.over(view.moments(), area, size.toDouble())) {
    drawMoment(symbol.sort(), Offset(symbol.x().toFloat(), y), size, colors.foreground)
  }
}

/**
 * The symbol of [sort] around [center], [size] pixels wide: a triangle for a disaster, a square for
 * a decision and a circle for a milestone, so that the sorts differ without color.
 */
internal fun DrawScope.drawMoment(sort: MomentSort, center: Offset, size: Float, color: Color) {
  val half = size / 2
  when (sort) {
    MomentSort.DISASTER -> {
      val triangle = Path()
      triangle.moveTo(center.x, center.y - half)
      triangle.lineTo(center.x + half, center.y + half)
      triangle.lineTo(center.x - half, center.y + half)
      triangle.close()
      drawPath(triangle, color)
    }
    MomentSort.DECISION -> {
      val side = size * SQUARE_SHARE
      drawRect(color, center - Offset(side / 2, side / 2), Size(side, side))
    }
    MomentSort.MILESTONE -> drawCircle(color, half, center)
  }
}
