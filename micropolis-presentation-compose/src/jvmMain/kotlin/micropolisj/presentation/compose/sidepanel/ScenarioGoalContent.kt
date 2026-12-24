package micropolisj.presentation.compose.sidepanel

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import micropolisj.presentation.client.scenario.GoalDirection
import micropolisj.presentation.client.scenario.ScenarioCardRow
import micropolisj.presentation.compose.theme.MicropolisTheme

private val BAR_HEIGHT = 10.dp
private val TRACK_EDGE = 1.dp
private val MARK_OVERHANG = 4.dp
private val MARK_WIDTH = 3.dp
private val RANGE_GAP = 3.dp
private val RANGE_WIDTH = 2.dp
private val BAR_CANVAS_HEIGHT = BAR_HEIGHT + MARK_OVERHANG * 2 + RANGE_GAP + RANGE_WIDTH * 2

/** What the card of the running scenario says, and its bar; a screen reader reads it as one. */
@Composable
internal fun ScenarioGoalContent(row: ScenarioCardRow) {
  Column(
    Modifier.fillMaxWidth()
      .testTag("scenario")
      .semantics(mergeDescendants = true) { contentDescription = row.spoken() }
      .padding(MicropolisTheme.spacing.xs),
    verticalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.xs),
  ) {
    Text(row.goal())
    Text(row.value(), style = MicropolisTheme.type.value)
    TargetBar(row)
    Text(row.needed())
    Text(row.time(), color = MaterialTheme.colorScheme.onSurfaceVariant)
    if (row.verdict().isNotEmpty()) {
      Text(row.verdict(), fontWeight = FontWeight.Bold)
    }
  }
}

/**
 * The value of today as a bar with the target as a mark across it. Below, a bracket spans the side
 * of the mark on which the bar has to end, so that a full bar does not pass for success where less
 * is wanted. The texts say the same, so the bar says nothing to a screen reader.
 */
@Composable
private fun TargetBar(row: ScenarioCardRow) {
  val scheme = MaterialTheme.colorScheme
  val fill = scheme.primary
  val track = scheme.outline
  val ink = scheme.onSurface
  Canvas(Modifier.fillMaxWidth().height(BAR_CANVAS_HEIGHT).testTag("scenario.bar")) {
    val top = MARK_OVERHANG.toPx()
    val height = BAR_HEIGHT.toPx()
    val round = CornerRadius(height / 2)
    val mark = size.width * row.mark()
    // only an outline, so that the empty part stands apart from the fill in every theme
    val edge = TRACK_EDGE.toPx()
    drawRoundRect(
      track,
      Offset(edge / 2, top + edge / 2),
      Size(size.width - edge, height - edge),
      round,
      style = Stroke(edge),
    )
    drawRoundRect(fill, Offset(0f, top), Size(size.width * row.share(), height), round)
    drawRect(
      ink,
      Offset(mark - MARK_WIDTH.toPx() / 2, 0f),
      Size(MARK_WIDTH.toPx(), height + top * 2),
    )
    val line = RANGE_WIDTH.toPx()
    val below = height + top * 2 + RANGE_GAP.toPx() + line
    val fewer = row.direction() == GoalDirection.FEWER_THAN
    val start = if (fewer) 0f else mark
    val end = if (fewer) mark else size.width
    drawLine(ink, Offset(start, below), Offset(end, below), line)
    drawLine(ink, Offset(start + line / 2, below - line * 2), Offset(start + line / 2, below), line)
    drawLine(ink, Offset(end - line / 2, below - line * 2), Offset(end - line / 2, below), line)
  }
}
