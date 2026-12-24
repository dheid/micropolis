package micropolisj.presentation.compose.graph

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import micropolisj.presentation.client.graph.GraphBoard
import micropolisj.presentation.client.graph.GraphData
import micropolisj.presentation.client.graph.GraphView
import micropolisj.presentation.compose.focus.focusRing
import micropolisj.presentation.compose.guiText
import micropolisj.presentation.compose.loadGameImage
import micropolisj.presentation.compose.sound.toggling
import micropolisj.presentation.compose.theme.MicropolisTheme

// the zones in the first column, the measures of the city in the second, what only the modern mode
// measures in the third; a column without an offered curve is left out
private val COLUMNS =
  listOf(
    listOf(GraphData.RESPOP, GraphData.COMPOP, GraphData.INDPOP),
    listOf(GraphData.MONEY, GraphData.CRIME, GraphData.POLLUTION),
    listOf(GraphData.TRAFFIC, GraphData.POWER),
  )

/**
 * The range above the legend of the curves the city offers (six, and the traffic and the power use
 * in the modern mode) in columns: each a check box with the classic picture of the curve, its name
 * and a swatch of its line, so that color is not the only cue.
 */
@Composable
internal fun GraphTools(board: GraphBoard, view: GraphView, colors: GraphColors) {
  Row(horizontalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.m)) {
    for (column in COLUMNS.filter { it.any(view.available()::contains) }) {
      Column(verticalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.xs)) {
        for (data in column) {
          CurveCheckBox(data, view.selected().contains(data), colors) { board.toggle(data) }
        }
      }
    }
  }
}

/** The range and, where the pane is too low for the list of the moments, their button beside it. */
@Composable
internal fun GraphRange(board: GraphBoard, view: GraphView, offersMoments: Boolean) {
  BesideOrBelow(MicropolisTheme.spacing.s) {
    RangeControl(view.period(), board::setPeriod)
    if (offersMoments && view.moments().isNotEmpty()) {
      MomentButton(view)
    }
  }
}

/**
 * The second part of [content] beside the first while its longest word fits there, so that its text
 * wraps instead of taking a line of the low pane, else below it.
 */
@Composable
private fun BesideOrBelow(gap: Dp, content: @Composable () -> Unit) {
  Layout(content) { parts, constraints ->
    val loose = constraints.copy(minWidth = 0, minHeight = 0)
    val first = parts.first().measure(loose)
    val space = gap.roundToPx()
    val left = constraints.maxWidth - first.width - space
    val second = parts.getOrNull(1)
    val beside = second != null && second.minIntrinsicWidth(constraints.maxHeight) <= left
    val other = second?.measure(if (beside) loose.copy(maxWidth = left) else loose)
    val height =
      when {
        other == null -> first.height
        beside -> maxOf(first.height, other.height)
        else -> first.height + space + other.height
      }
    val width =
      when {
        other == null -> first.width
        beside -> first.width + space + other.width
        else -> maxOf(first.width, other.width)
      }
    layout(width, height) {
      first.place(0, if (beside) (height - first.height) / 2 else 0)
      other?.place(
        if (beside) first.width + space else 0,
        if (beside) (height - other.height) / 2 else first.height + space,
      )
    }
  }
}

/**
 * The check box of one curve with its picture, name and line. The whole row is the target and is
 * named by the name of the curve.
 */
@Composable
private fun CurveCheckBox(data: GraphData, on: Boolean, colors: GraphColors, onToggle: () -> Unit) {
  val path = guiText(if (on) "graph_button.${data.name}.selected" else "graph_button.${data.name}")
  val picture = remember(path) { loadGameImage(path) }
  Row(
    Modifier.width(IntrinsicSize.Max)
      .focusRing()
      .toggleable(value = on, role = Role.Checkbox, onValueChange = toggling { _ -> onToggle() }),
    horizontalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.s),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Checkbox(on, null)
    Image(
      bitmap = picture,
      contentDescription = null,
      filterQuality = FilterQuality.None,
      modifier = Modifier.size(MicropolisTheme.sizes.control),
    )
    Column(verticalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.xs)) {
      Text(guiText("graph_label.${data.name}"), maxLines = 1)
      CurveSwatch(data, colors.curves.getValue(data))
    }
  }
}
