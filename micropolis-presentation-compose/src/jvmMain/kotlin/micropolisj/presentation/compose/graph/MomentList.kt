package micropolisj.presentation.compose.graph

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max
import micropolisj.presentation.client.graph.GraphView
import micropolisj.presentation.client.graph.MomentLine
import micropolisj.presentation.client.graph.MomentLines
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.dialog.FormScrollbar
import micropolisj.presentation.compose.focus.focusRing
import micropolisj.presentation.compose.guiText
import micropolisj.presentation.compose.theme.MicropolisTheme

// the height of the plot and its years in the pane as the window folds it out first
private val CHART_HEIGHT = 160.dp
// one moment of the list, which shows even in the lowest pane
private val LEAST_LIST_HEIGHT = 28.dp
private val SYMBOL_DROP = 6.dp

/**
 * The plot of [view] with the list of its moments below it. The list takes the height the plot does
 * not need, at least one moment, and scrolls; without a moment the plot has all of it.
 */
@Composable
internal fun GraphChartWithMoments(
  view: GraphView,
  colors: GraphColors,
  modifier: Modifier = Modifier,
) {
  if (view.moments().isEmpty()) {
    GraphChart(view, colors, modifier)
    return
  }
  val locale = LocalGuiLocale.current
  val lines = remember(view.moments(), locale) { MomentLines.newestFirst(view.moments()) }
  BoxWithConstraints(modifier) {
    val listHeight = max(LEAST_LIST_HEIGHT, maxHeight - CHART_HEIGHT)
    val chartHeight = maxHeight - listHeight
    Column {
      GraphChart(view, colors, Modifier.fillMaxWidth().height(chartHeight))
      MomentList(lines, Modifier.height(listHeight))
    }
  }
}

/**
 * The moments, newest first. The list is one stop of the Tab key: the arrows, Home and End select a
 * moment and bring it into view.
 */
@Composable
private fun MomentList(lines: List<MomentLine>, modifier: Modifier) {
  var chosen by remember { mutableIntStateOf(0) }
  var focused by remember { mutableStateOf(false) }
  // a shorter list of another range must not leave the choice behind its end
  val selected = chosen.coerceAtMost(lines.lastIndex)
  val scroll = rememberScrollState()
  val reader = rememberTallRows(scroll)
  val name = guiText("graph.moments")
  Row(modifier.fillMaxWidth()) {
    Column(
      Modifier.weight(1f)
        .fillMaxHeight()
        .testTag("graph-moments")
        .focusRing(MicropolisTheme.shapes.control)
        .onFocusChanged { focused = it.isFocused }
        .onKeyEvent {
          reader.scrollsWithin(it, selected) ||
            onKey(it, selected, lines.lastIndex) { index -> chosen = index }
        }
        .focusable()
        .semantics { contentDescription = name }
        .verticalScroll(scroll)
    ) {
      lines.forEachIndexed { index, line ->
        MomentRow(line, index == selected, focused, Modifier.onPlaced { reader.placed(index, it) })
      }
    }
    FormScrollbar(scroll, Modifier.fillMaxHeight(), Alignment.Center)
  }
}

private fun onKey(event: KeyEvent, selected: Int, last: Int, select: (Int) -> Unit): Boolean {
  if (event.type != KeyEventType.KeyDown) {
    return false
  }
  val target =
    when (event.key) {
      Key.DirectionUp -> selected - 1
      Key.DirectionDown -> selected + 1
      Key.MoveHome -> 0
      Key.MoveEnd -> last
      else -> return false
    }
  select(target.coerceIn(0, last))
  return true
}

@Composable
private fun MomentRow(
  moment: MomentLine,
  isSelected: Boolean,
  listFocused: Boolean,
  modifier: Modifier,
) {
  val place = remember { BringIntoViewRequester() }
  val marked = isSelected && listFocused
  LaunchedEffect(marked) {
    if (marked) {
      place.bringIntoView()
    }
  }
  val background = if (marked) MaterialTheme.colorScheme.surfaceContainerHigh else Color.Transparent
  val spoken = "${guiText("graph.sort.${moment.sort().name}")}: ${moment.line().plainText()}"
  val color = MaterialTheme.colorScheme.onSurface
  Row(
    modifier
      .fillMaxWidth()
      .bringIntoViewRequester(place)
      .background(background)
      .clearAndSetSemantics {
        contentDescription = spoken
        selected = isSelected
      }
      .padding(MicropolisTheme.spacing.xs),
    horizontalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.s),
    verticalAlignment = Alignment.Top,
  ) {
    // level with the middle of the first line
    Canvas(Modifier.padding(top = SYMBOL_DROP).size(MOMENT_SYMBOL_DP.dp)) {
      drawMoment(moment.sort(), Offset(size.width / 2, size.height / 2), size.width, color)
    }
    // one text, so that its first line says something in a narrow or low pane
    Text(
      moment.line().plainText(),
      Modifier.weight(1f),
      color = color,
      style = MicropolisTheme.type.caption,
    )
  }
}
