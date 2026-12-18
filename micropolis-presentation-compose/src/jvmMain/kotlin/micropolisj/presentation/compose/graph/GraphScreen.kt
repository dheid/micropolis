package micropolisj.presentation.compose.graph

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toSize
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.client.graph.GraphBoard
import micropolisj.presentation.client.graph.GraphData
import micropolisj.presentation.client.graph.GraphView
import micropolisj.presentation.client.graph.LegendLayout
import micropolisj.presentation.client.graph.PlotArea
import micropolisj.presentation.compose.MicropolisTheme
import micropolisj.presentation.compose.guiText
import micropolisj.presentation.compose.rememberModelState
import micropolisj.presentation.compose.theme.MicropolisTheme

private const val LEFT_MARGIN_DP = 4f
private const val RIGHT_MARGIN_DP = 4f
private const val TOP_MARGIN_DP = 2f
private const val BOTTOM_MARGIN_DP = 2f
private const val LEGEND_PADDING_DP = 6f

/**
 * The graphs of the city history: the buttons for the range and the curves, and the plot. It
 * follows [board] while it is in the composition, so that it shows the census as it comes in.
 */
@Composable
public fun GraphScreen(board: GraphBoard, theme: InterfaceTheme) {
  val view: GraphView by
    rememberModelState(
      board,
      read = { it.view() },
      attach = { model, changed ->
        val detach = model.subscribe(changed)
        val undo: () -> Unit = { detach.run() }
        undo
      },
    )
  MicropolisTheme(theme) {
    // compact buttons: the pane is a strip below the map
    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides 0.dp) {
      val colors = GraphColors.forTheme(theme)
      BoxWithConstraints(Modifier.fillMaxSize()) {
        val height = maxHeight
        Row(Modifier.fillMaxSize()) {
          GraphTools(board, view, colors, height)
          GraphChart(view, colors, Modifier.fillMaxSize())
        }
      }
    }
  }
}

/** The plot with the years above it and the labels of the curves right of it. */
@Composable
internal fun GraphChart(view: GraphView, colors: GraphColors, modifier: Modifier = Modifier) {
  val measurer = rememberTextMeasurer()
  val labelStyle = MicropolisTheme.type.caption
  val names = GraphData.entries.associateWith { guiText("graph_label.${it.name}") }
  val summary = guiText("main.graphs")
  val shown = view.curves().joinToString(", ") { names.getValue(it.data()) }
  val empty = guiText("graph.empty")
  val description = if (view.historyTooShort()) "$summary: $shown. $empty" else "$summary: $shown"
  Canvas(
    modifier.border(1.dp, MaterialTheme.colorScheme.outline).semantics {
      // the desktop hands no state description to screen readers
      contentDescription = description
    }
  ) {
    val style = labelStyle.copy(color = colors.foreground)
    val sample = measurer.measure("0", style)
    val widest = names.values.maxOf { measurer.measure(it, style).size.width }
    val area =
      PlotArea(
        (LEFT_MARGIN_DP * density).toDouble(),
        ((TOP_MARGIN_DP * density) + sample.size.height * 2).toDouble(),
        (size.width - (RIGHT_MARGIN_DP + LEGEND_PADDING_DP) * density - widest).toDouble(),
        (size.height - BOTTOM_MARGIN_DP * density).toDouble(),
      )
    drawPlot(view, colors, area)
    drawYears(view, measurer, style, area, sample.size.height)
    drawLegend(view, measurer, style, colors, area, names)
    if (view.historyTooShort()) {
      drawHint(empty, measurer, labelStyle, area, colors.background)
    }
  }
}

/** The [hint] in the middle of the plot [area], wrapped to its width, on the [background]. */
private fun DrawScope.drawHint(
  hint: String,
  measurer: TextMeasurer,
  style: TextStyle,
  area: PlotArea,
  background: Color,
) {
  val width = (area.right() - area.left()).toInt().coerceAtLeast(0)
  val text =
    measurer.measure(
      hint,
      style.copy(textAlign = TextAlign.Center),
      constraints = Constraints(maxWidth = width),
    )
  val top = (area.top() + area.bottom() - text.size.height) / 2
  val left = (area.left() + area.right() - text.size.width) / 2
  val topLeft = Offset(left.toFloat(), top.toFloat())
  // the year lines would strike through the words
  drawRect(background, topLeft, text.size.toSize())
  drawText(text, topLeft = topLeft)
}

private fun DrawScope.drawYears(
  view: GraphView,
  measurer: TextMeasurer,
  style: TextStyle,
  area: PlotArea,
  lineHeight: Int,
) {
  for (mark in view.years()) {
    val top = TOP_MARGIN_DP * density + if (mark.row() == 1) lineHeight else 0
    drawText(
      measurer,
      mark.year().toString(),
      Offset(area.xOf(mark.step()).toFloat(), top),
      style,
    )
  }
}

private fun DrawScope.drawLegend(
  view: GraphView,
  measurer: TextMeasurer,
  style: TextStyle,
  colors: GraphColors,
  area: PlotArea,
  names: Map<GraphData, String>,
) {
  val ascent = measurer.measure("0", style).firstBaseline.toInt()
  val ends = view.curves().map { area.yOf(it.latest()) }
  val baselines = LegendLayout.baselines(ends, ascent, area.bottom().toInt())
  val x = area.right().toFloat() + LEGEND_PADDING_DP * density
  view.curves().zip(baselines).forEach { (curve, baseline) ->
    val label = names.getValue(curve.data())
    val top = (baseline - ascent).toFloat()
    val outline = style.copy(color = colors.curves.getValue(curve.data()))
    // the label is lined with its curve color, which is no help alone: it also names the curve
    drawText(measurer, label, Offset(x - 1, top), outline)
    drawText(measurer, label, Offset(x, top - 1), outline)
    drawText(measurer, label, Offset(x, top), style)
  }
}
