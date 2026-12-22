package micropolisj.presentation.compose.graph

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.LocalScrollbarStyle
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import micropolisj.presentation.client.graph.GraphView
import micropolisj.presentation.client.graph.MomentLine
import micropolisj.presentation.client.graph.MomentLines
import micropolisj.presentation.client.text.HousingWording
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.dialog.FormScrollbar
import micropolisj.presentation.compose.focus.focusRing
import micropolisj.presentation.compose.guiText
import micropolisj.presentation.compose.theme.MicropolisTheme

// the height of the plot and its years in the pane as the window folds it out first
private val CHART_HEIGHT = 160.dp
// three moments of one line each, the least a list is of use with
private val LEAST_LIST_HEIGHT = 84.dp
private val SYMBOL_DROP = 6.dp

/** The lines about the moments of [view], in the language and the words of its city. */
@Composable
internal fun rememberMomentLines(view: GraphView): List<MomentLine> {
  val locale = LocalGuiLocale.current
  return remember(view.moments(), view.housingShortage(), locale) {
    MomentLines.newestFirst(view.moments(), HousingWording.shortageIf { view.housingShortage() })
  }
}

/** Whether a pane of this [height] has room for the list of the moments below the plot. */
internal fun momentListFits(height: Dp): Boolean = height - CHART_HEIGHT >= LEAST_LIST_HEIGHT

/**
 * The plot of [view] with the list of its moments below it. The list takes the height the plot does
 * not need and scrolls; without a moment, or in a pane too low for a list, the plot has all of it,
 * and [MomentButton] opens the list.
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
  val lines = rememberMomentLines(view)
  BoxWithConstraints(modifier) {
    val height = maxHeight
    if (momentListFits(height)) {
      Column {
        GraphChart(view, colors, Modifier.fillMaxWidth().height(CHART_HEIGHT))
        MomentList(lines, Modifier.height(height - CHART_HEIGHT))
      }
    } else {
      GraphChart(view, colors, Modifier.fillMaxSize())
    }
  }
}

/**
 * The moments, newest first. The list is one stop of the Tab key: the arrows, Home and End select a
 * moment and bring it into view.
 */
@Composable
internal fun MomentList(lines: List<MomentLine>, modifier: Modifier) {
  var chosen by remember { mutableIntStateOf(0) }
  var focused by remember { mutableStateOf(false) }
  // a shorter list of another range must not leave the choice behind its end
  val selected = chosen.coerceAtMost(lines.lastIndex)
  val scroll = rememberScrollState()
  val reader = rememberTallRows(scroll)
  val name = guiText("graph.moments")
  // the list decides the height where it is not given, and the scroll bar follows it
  Box(modifier.fillMaxWidth(), propagateMinConstraints = true) {
    Column(
      Modifier.padding(end = LocalScrollbarStyle.current.thickness)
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
    FormScrollbar(scroll, Modifier.matchParentSize(), Alignment.CenterEnd)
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
