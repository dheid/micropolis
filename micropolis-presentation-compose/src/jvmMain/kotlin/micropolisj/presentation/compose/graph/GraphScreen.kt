package micropolisj.presentation.compose.graph

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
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
import micropolisj.presentation.client.graph.TimePeriod
import micropolisj.presentation.compose.MicropolisTheme
import micropolisj.presentation.compose.focus.focusRing
import micropolisj.presentation.compose.focus.insideFocusRing
import micropolisj.presentation.compose.guiText
import micropolisj.presentation.compose.loadGameImage
import micropolisj.presentation.compose.rememberModelState
import micropolisj.presentation.compose.selection.SELECTION_BAR_GAP
import micropolisj.presentation.compose.selection.SelectionBar
import micropolisj.presentation.compose.theme.MicropolisTheme

private const val LEFT_MARGIN_DP = 4f
private const val RIGHT_MARGIN_DP = 4f
private const val TOP_MARGIN_DP = 2f
private const val BOTTOM_MARGIN_DP = 2f
private const val LEGEND_PADDING_DP = 6f
private val TOOLS_WIDTH = 150.dp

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
      Row(Modifier.fillMaxSize()) {
        GraphTools(board, view)
        GraphChart(view, GraphColors.forTheme(theme), Modifier.fillMaxSize())
      }
    }
  }
}

@Composable
private fun GraphTools(board: GraphBoard, view: GraphView) {
  Column(
    Modifier.width(TOOLS_WIDTH).fillMaxHeight().padding(1.dp),
    verticalArrangement = Arrangement.spacedBy(1.dp),
  ) {
    PeriodButton(TimePeriod.TEN_YEARS, "ten_years", board, view)
    PeriodButton(TimePeriod.ONETWENTY_YEARS, "onetwenty_years", board, view)
    Row {
      DataColumn(listOf(GraphData.RESPOP, GraphData.COMPOP, GraphData.INDPOP), board, view)
      DataColumn(listOf(GraphData.MONEY, GraphData.CRIME, GraphData.POLLUTION), board, view)
    }
  }
}

@Composable
private fun PeriodButton(period: TimePeriod, key: String, board: GraphBoard, view: GraphView) {
  val selected = view.period() == period
  val scheme = MaterialTheme.colorScheme
  FilterChip(
    selected = selected,
    onClick = { board.setPeriod(period) },
    label = { Text(guiText(key)) },
    leadingIcon = if (selected) ({ CheckMark() }) else null,
    colors =
      FilterChipDefaults.filterChipColors(
        selectedContainerColor = scheme.primary,
        selectedLabelColor = scheme.onPrimary,
        selectedLeadingIconColor = scheme.onPrimary,
      ),
    // the ring stands off the fill, and the chip stays as high as a control with it
    modifier =
      Modifier.focusRing()
        .insideFocusRing()
        .fillMaxWidth()
        .height(MicropolisTheme.sizes.control - (MicropolisTheme.sizes.focusRing + 1.dp) * 2),
  )
}

@Composable
private fun CheckMark() {
  val color = LocalContentColor.current
  Canvas(Modifier.size(MicropolisTheme.sizes.smallIcon)) {
    val mark =
      Path().apply {
        moveTo(size.width * 0.15f, size.height * 0.55f)
        lineTo(size.width * 0.4f, size.height * 0.8f)
        lineTo(size.width * 0.85f, size.height * 0.25f)
      }
    drawPath(mark, color, style = Stroke(2.dp.toPx()))
  }
}

@Composable
private fun DataColumn(items: List<GraphData>, board: GraphBoard, view: GraphView) {
  // a bar belongs to the button above it, so it stands off the one below
  Column(Modifier.width(TOOLS_WIDTH / 2), verticalArrangement = Arrangement.spacedBy(1.dp)) {
    for (data in items) {
      DataButton(data, view.selected().contains(data)) { board.toggle(data) }
    }
  }
}

/**
 * The button of one curve: its picture, highlighted and with a bar under it while the curve is
 * shown, named by the label of the curve for screen readers, which also hear whether it is on.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DataButton(data: GraphData, on: Boolean, onToggle: () -> Unit) {
  val plainPath = guiText("graph_button.${data.name}")
  val litPath = guiText("graph_button.${data.name}.selected")
  val plain = remember(plainPath) { loadGameImage(plainPath) }
  val lit = remember(litPath) { loadGameImage(litPath) }
  val name = guiText("graph_label.${data.name}")
  val tooltip = rememberTooltipState()
  var focused by remember { mutableStateOf(false) }
  // the tip also shows for the player who uses the keyboard
  LaunchedEffect(focused) { if (focused) tooltip.show() else tooltip.dismiss() }
  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(SELECTION_BAR_GAP),
  ) {
    TooltipBox(
      positionProvider =
        TooltipDefaults.rememberTooltipPositionProvider(TooltipAnchorPosition.Above),
      tooltip = { PlainTooltip { Text(name) } },
      state = tooltip,
    ) {
      Image(
        bitmap = if (on) lit else plain,
        contentDescription = null,
        filterQuality = FilterQuality.None,
        modifier =
          Modifier.focusRing()
            .onFocusChanged { focused = it.isFocused }
            .size(MicropolisTheme.sizes.control)
            .toggleable(value = on, role = Role.Switch, onValueChange = { onToggle() })
            .semantics { contentDescription = name },
      )
    }
    // the two pictures of a button differ too little in their frames alone
    SelectionBar(on, MicropolisTheme.sizes.icon)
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
