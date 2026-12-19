package micropolisj.presentation.compose.evaluation

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import micropolisj.presentation.client.evaluation.ProblemRow
import micropolisj.presentation.compose.theme.MicropolisTheme

private const val PERCENT = 100f

// the share of a problem reads as a warning, the "no" votes as a faint one
private const val PROBLEM_ALPHA = 0.6f
private const val NO_ALPHA = 0.35f

private val OPINION_HEIGHT = 8.dp
private val PROBLEM_HEIGHT = 6.dp
private val PROBLEM_BAR_WIDTH = 96.dp
private val SHARE_WIDTH = 44.dp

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

/** A problem with its share of the votes as a small bar and as a number. */
@Composable
internal fun ProblemEntry(problem: ProblemRow) {
  val scheme = MaterialTheme.colorScheme
  Row(
    Modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
    horizontalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.s),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      problem.name(),
      Modifier.weight(1f),
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
    ShareBar(problem.votes(), scheme.error.copy(alpha = PROBLEM_ALPHA), scheme.outlineVariant)
    Text(
      problem.votesText(),
      Modifier.width(SHARE_WIDTH),
      style = MicropolisTheme.type.value,
      textAlign = TextAlign.End,
    )
  }
}

@Composable
private fun ShareBar(share: Int, fill: Color, track: Color) {
  Canvas(
    Modifier.width(PROBLEM_BAR_WIDTH)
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
