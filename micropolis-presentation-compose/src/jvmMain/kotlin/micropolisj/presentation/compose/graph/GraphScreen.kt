package micropolisj.presentation.compose.graph

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.HorizontalScrollbar
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.rememberScrollbarAdapter
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toSize
import java.util.Locale
import kotlin.math.ceil
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.client.graph.GraphBoard
import micropolisj.presentation.client.graph.GraphCurve
import micropolisj.presentation.client.graph.GraphData
import micropolisj.presentation.client.graph.GraphView
import micropolisj.presentation.client.graph.PlotArea
import micropolisj.presentation.client.text.LocalizedNumbers
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.MicropolisTheme
import micropolisj.presentation.compose.formatGuiText
import micropolisj.presentation.compose.guiText
import micropolisj.presentation.compose.rememberModelState
import micropolisj.presentation.compose.theme.MicropolisTheme

// room between the plot and the row of years below it
private const val YEARS_GAP_DP = 4f
// the least room between two written years
private const val YEAR_GAP_DP = 8f
private const val PERCENT = 100.0
// what the plot keeps beside a legend that is wider than the pane
private val PLOT_MINIMUM_WIDTH = 140.dp
// what the legend keeps in the narrowest pane, for the range
private val LEGEND_MINIMUM_WIDTH = 200.dp

/**
 * The graphs of the city history: the range and the legend of the curves left of the plot. It
 * follows [board] while it is in the composition, so that it shows the census as it comes in. The
 * margin on top keeps the content clear of the fold arrow of the divider above the pane.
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
    // compact controls: the pane is a strip below the map
    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides 0.dp) {
      val colors = GraphColors.forTheme(theme)
      BoxWithConstraints(
        Modifier.fillMaxSize()
          .padding(horizontal = MicropolisTheme.spacing.m, vertical = MicropolisTheme.spacing.s)
      ) {
        val legendWidth =
          (maxWidth - PLOT_MINIMUM_WIDTH - MicropolisTheme.spacing.m).coerceAtLeast(
            LEGEND_MINIMUM_WIDTH
          )
        val offersMoments = !momentListFits(maxHeight)
        Row(horizontalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.m)) {
          ScrollingLegend(
            Modifier.widthIn(max = legendWidth),
            header = { GraphRange(board, view, offersMoments) },
          ) {
            GraphTools(board, view, colors)
          }
          GraphChartWithMoments(view, colors, Modifier.weight(1f).fillMaxHeight())
        }
      }
    }
  }
}

/**
 * The [header] above the [legend], which is scrolled sideways where it is wider than it may be, as
 * with large text in a narrow window: the plot keeps its room, and the focus brings a curve into
 * view.
 */
@Composable
private fun ScrollingLegend(
  modifier: Modifier,
  header: @Composable () -> Unit,
  legend: @Composable () -> Unit,
) {
  val scroll = rememberScrollState()
  Column(
    modifier.fillMaxHeight(),
    verticalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.xs),
  ) {
    header()
    Box(Modifier.weight(1f)) {
      // down too, where the button of the moments takes a line of its own
      Box(Modifier.horizontalScroll(scroll).verticalScroll(rememberScrollState())) { legend() }
      // unknown (the largest number) until the first layout
      if (scroll.maxValue in 1 until Int.MAX_VALUE) {
        HorizontalScrollbar(
          rememberScrollbarAdapter(scroll),
          Modifier.matchParentSize().wrapContentHeight(Alignment.Bottom),
        )
      }
    }
  }
}

/** The plot with the years in one row below it. */
@Composable
internal fun GraphChart(view: GraphView, colors: GraphColors, modifier: Modifier = Modifier) {
  val measurer = rememberTextMeasurer()
  val labelStyle = MicropolisTheme.type.caption
  val names = GraphData.entries.associateWith { guiText("graph_label.${it.name}") }
  val summary = guiText("main.graphs")
  val locale = LocalGuiLocale.current
  val shown =
    view.curves().joinToString("; ") { describedCurve(it, names.getValue(it.data()), locale) }
  val empty = guiText("graph.empty")
  val description = if (view.historyTooShort()) "$summary: $shown. $empty" else "$summary: $shown"
  Canvas(
    modifier.semantics {
      // the desktop hands no state description to screen readers
      role = Role.Image
      contentDescription = description
    }
  ) {
    val style = labelStyle
    val yearHeight = measurer.measure("0", style).size.height
    // the symbols of the moments stand above the plot
    val band = if (view.moments().isEmpty()) 0f else MOMENT_BAND_DP * density
    val area =
      PlotArea(
        0.0,
        band.toDouble(),
        size.width.toDouble(),
        (size.height - yearHeight - YEARS_GAP_DP * density).toDouble(),
      )
    drawPlot(view, colors, area)
    drawYears(view, measurer, style, area)
    if (view.historyTooShort()) {
      drawHint(empty, measurer, labelStyle, area, colors.background)
    }
  }
}

/** The curve with its newest value and its course over the range, as a screen reader says it. */
private fun describedCurve(curve: GraphCurve, name: String, locale: Locale): String {
  val value =
    when (curve.data()) {
      GraphData.MONEY -> LocalizedNumbers.money(curve.latestValue(), locale)
      GraphData.POWER -> LocalizedNumbers.percent(curve.latestValue() / PERCENT, locale)
      else -> LocalizedNumbers.number(curve.latestValue().toLong(), locale)
    }
  val course =
    when {
      curve.change() > 0 -> "legend.rising"
      curve.change() < 0 -> "legend.falling"
      else -> "graph.steady"
    }
  return formatGuiText(
    locale,
    "graph.curve",
    arrayOf<Any>(name, value, formatGuiText(locale, course, emptyArray())),
  )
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

/**
 * The years of [view] in one row below the plot [area], each centered on its line but kept inside
 * the plot; where the lines stand too close for the labels, only every so many years is written.
 */
private fun DrawScope.drawYears(
  view: GraphView,
  measurer: TextMeasurer,
  style: TextStyle,
  area: PlotArea,
) {
  val marks = view.years()
  if (marks.isEmpty()) return
  val labels = marks.map { measurer.measure(it.year().toString(), style) }
  val widest = labels.maxOf { it.size.width }
  val spacing = if (marks.size > 1) area.xOf(marks[1].step()) - area.xOf(marks[0].step()) else 0.0
  val every = yearLabelStep(spacing, widest + YEAR_GAP_DP * density)
  val top = (area.bottom() + YEARS_GAP_DP * density).toFloat()
  // from the newest year back, so that the latest is always written
  var free = area.right()
  for (index in marks.indices.reversed()) {
    val label = labels[index]
    val center = area.xOf(marks[index].step())
    // a plot narrower than the label keeps the label at its left edge
    val rightmost = (area.right() - label.size.width).coerceAtLeast(area.left())
    val left = (center - label.size.width / 2.0).coerceIn(area.left(), rightmost)
    val fits = left + label.size.width <= free
    if ((marks.size - 1 - index) % every == 0 && fits) {
      drawText(label, topLeft = Offset(left.toFloat(), top))
      free = left - YEAR_GAP_DP * density
    }
  }
}

/**
 * How many year lines lie between two written years: 1 while a label of [labelWidth] (its gap
 * included) fits between lines [spacing] apart, else the fewest lines that make room.
 */
internal fun yearLabelStep(spacing: Double, labelWidth: Float): Int =
  if (spacing <= 0.0) 1 else ceil(labelWidth / spacing).toInt().coerceAtLeast(1)
