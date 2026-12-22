package micropolisj.presentation.compose.evaluation

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import micropolisj.presentation.client.evaluation.ProblemChange
import micropolisj.presentation.client.evaluation.ProblemRow
import micropolisj.presentation.compose.theme.MicropolisTheme

private const val PERCENT = 100f
private const val ARROW_STROKES = 6f

// the share of a problem reads as a warning, the "no" votes as a faint one
private const val PROBLEM_ALPHA = 0.6f
private const val NO_ALPHA = 0.35f

private val OPINION_HEIGHT = 8.dp
private val PROBLEM_HEIGHT = 6.dp
private val PROBLEM_BAR_WIDTH = 96.dp
private val SHARE_WIDTH = 44.dp
// wide enough for "100 %" and "-100" with its arrow
private val WIDE_SHARE_WIDTH = 52.dp
private val CHANGE_WIDTH = 52.dp
private val ARROW_SIZE = 12.dp

/**
 * The share of the yes votes as a bar: the accent for yes, a faint red for no, and a neutral track
 * while nobody voted ([known] false), so that a new city does not look disliked. The numbers follow
 * as text, so the bar itself says nothing to a screen reader.
 */
@Composable
internal fun OpinionBar(yesShare: Int, known: Boolean) {
  val scheme = MaterialTheme.colorScheme
  val yes = scheme.primary
  val no = scheme.error.copy(alpha = NO_ALPHA).compositeOver(scheme.surfaceContainerLowest)
  val track = scheme.outlineVariant
  Canvas(
    Modifier.fillMaxWidth()
      .height(OPINION_HEIGHT)
      .clip(RoundedCornerShape(OPINION_HEIGHT / 2))
      .testTag(if (known) "opinion.bar" else "opinion.none")
  ) {
    if (!known) {
      drawRect(track)
      return@Canvas
    }
    val split = size.width * yesShare.coerceIn(0, PERCENT.toInt()) / PERCENT
    drawRect(no)
    drawRect(yes, size = Size(split, size.height))
  }
}

/**
 * A problem with its share of the votes as a small bar and as a number and, if known, its change
 * since last year. With a change the bar moves below the name, which then has the room to stay
 * whole.
 */
@Composable
internal fun ProblemEntry(problem: ProblemRow) {
  val scheme = MaterialTheme.colorScheme
  val changed = problem.change().text().isNotEmpty()
  Row(
    Modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
    horizontalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.s),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    val fill = scheme.error.copy(alpha = PROBLEM_ALPHA)
    if (changed) {
      Column(Modifier.weight(1f)) {
        Text(problem.name())
        ShareBar(problem.votes(), fill, scheme.outlineVariant, Modifier.fillMaxWidth())
      }
    } else {
      Text(problem.name(), Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
      ShareBar(problem.votes(), fill, scheme.outlineVariant, Modifier.width(PROBLEM_BAR_WIDTH))
    }
    Text(
      problem.votesText(),
      Modifier.width(if (changed) WIDE_SHARE_WIDTH else SHARE_WIDTH),
      style = MicropolisTheme.type.value,
      textAlign = TextAlign.End,
    )
    if (changed) {
      Change(problem.change())
    }
  }
}

/**
 * The change as a signed number with an arrow up or down, read out in words. The arrow and the sign
 * tell the direction, so both have the color of the text.
 */
@Composable
private fun Change(change: ProblemChange) {
  val direction =
    when {
      change.points() > 0 -> "up"
      change.points() < 0 -> "down"
      else -> "same"
    }
  val color = MaterialTheme.colorScheme.onSurface
  Row(
    Modifier.width(CHANGE_WIDTH).clearAndSetSemantics {
      contentDescription = change.spoken()
      testTag = "problem.change.$direction"
    },
    horizontalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.xs, Alignment.End),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(change.text(), style = MicropolisTheme.type.value, color = color)
    Canvas(Modifier.size(ARROW_SIZE)) {
      if (change.points() != 0) {
        drawArrow(color, up = change.points() > 0)
      }
    }
  }
}

private fun DrawScope.drawArrow(color: Color, up: Boolean) {
  val tip = if (up) 0f else size.height
  val tail = size.height - tip
  val middle = size.width / 2
  val head = if (up) size.height / 2 else -size.height / 2
  val stroke = size.width / ARROW_STROKES
  drawLine(color, Offset(middle, tail), Offset(middle, tip), stroke, StrokeCap.Round)
  drawLine(color, Offset(0f, tip + head), Offset(middle, tip), stroke, StrokeCap.Round)
  drawLine(color, Offset(size.width, tip + head), Offset(middle, tip), stroke, StrokeCap.Round)
}

@Composable
private fun ShareBar(share: Int, fill: Color, track: Color, modifier: Modifier) {
  Canvas(
    modifier
      .height(PROBLEM_HEIGHT)
      .clip(RoundedCornerShape(PROBLEM_HEIGHT / 2))
      .testTag("problem.bar")
  ) {
    drawRect(track)
    drawRect(
      fill,
      size = Size(size.width * share.coerceIn(0, PERCENT.toInt()) / PERCENT, size.height),
    )
  }
}
