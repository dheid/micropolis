package micropolisj.presentation.compose.graph

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import micropolisj.presentation.client.graph.GraphBoard
import micropolisj.presentation.client.graph.GraphData
import micropolisj.presentation.client.graph.GraphView
import micropolisj.presentation.compose.focus.focusRing
import micropolisj.presentation.compose.guiText
import micropolisj.presentation.compose.loadGameImage
import micropolisj.presentation.compose.selection.SELECTION_BAR_GAP
import micropolisj.presentation.compose.selection.SELECTION_BAR_SPACE
import micropolisj.presentation.compose.selection.SelectionBar
import micropolisj.presentation.compose.theme.MicropolisTheme

private val GAP = 1.dp

private val ZONES = listOf(GraphData.RESPOP, GraphData.COMPOP, GraphData.INDPOP)
private val OTHERS = listOf(GraphData.MONEY, GraphData.CRIME, GraphData.POLLUTION)

/**
 * The range and the curve buttons left of the plot: one column of six curves while the pane is
 * [height] enough for it, else two columns of three.
 */
@Composable
internal fun GraphTools(
  board: GraphBoard,
  view: GraphView,
  colors: GraphColors,
  height: Dp,
) {
  val sizes = MicropolisTheme.sizes
  val rows = ZONES.size + OTHERS.size
  val oneColumn =
    height >= sizes.control + (sizes.control + SELECTION_BAR_SPACE + GAP) * rows + GAP * 2
  Column(
    Modifier.width(IntrinsicSize.Max).fillMaxHeight().padding(GAP),
    verticalArrangement = Arrangement.spacedBy(GAP),
  ) {
    RangeControl(view.period(), board::setPeriod)
    if (oneColumn) {
      CurveColumn(ZONES + OTHERS, board, view, colors, Modifier.fillMaxWidth())
    } else {
      Row(horizontalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.s)) {
        CurveColumn(ZONES, board, view, colors, Modifier)
        CurveColumn(OTHERS, board, view, colors, Modifier)
      }
    }
  }
}

@Composable
private fun CurveColumn(
  items: List<GraphData>,
  board: GraphBoard,
  view: GraphView,
  colors: GraphColors,
  modifier: Modifier,
) {
  Column(modifier.width(IntrinsicSize.Max), verticalArrangement = Arrangement.spacedBy(GAP)) {
    for (data in items) {
      CurveButton(data, view.selected().contains(data), colors) { board.toggle(data) }
    }
  }
}

/**
 * The button of one curve: its picture with a bar under it while the curve is shown, its name and a
 * swatch of its line. The whole row is the target.
 */
@Composable
private fun CurveButton(
  data: GraphData,
  on: Boolean,
  colors: GraphColors,
  onToggle: () -> Unit,
) {
  val plainPath = guiText("graph_button.${data.name}")
  val litPath = guiText("graph_button.${data.name}.selected")
  val plain = remember(plainPath) { loadGameImage(plainPath) }
  val lit = remember(litPath) { loadGameImage(litPath) }
  val name = guiText("graph_label.${data.name}")
  val off = MaterialTheme.colorScheme.onSurfaceVariant
  Row(
    Modifier.fillMaxWidth()
      .focusRing()
      .toggleable(value = on, role = Role.Switch, onValueChange = { onToggle() })
      .semantics { contentDescription = name }
      .padding(horizontal = MicropolisTheme.spacing.xs),
    horizontalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.xs),
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(SELECTION_BAR_GAP),
    ) {
      Image(
        bitmap = if (on) lit else plain,
        contentDescription = null,
        filterQuality = FilterQuality.None,
        modifier = Modifier.size(MicropolisTheme.sizes.control),
      )
      // the two pictures of a button differ too little in their frames alone
      SelectionBar(on, MicropolisTheme.sizes.icon)
    }
    Column {
      Text(
        name,
        style = MicropolisTheme.type.body,
        color = if (on) MaterialTheme.colorScheme.onSurface else off,
        maxLines = 1,
      )
      CurveSwatch(data, if (on) colors.curves.getValue(data) else off)
    }
  }
}
