package micropolisj.presentation.compose.query

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import micropolisj.presentation.client.query.ZoneAnswer
import micropolisj.presentation.compose.card.CardTitle
import micropolisj.presentation.compose.card.MapCard
import micropolisj.presentation.compose.theme.MicropolisTheme

// wide enough for the place and its district side by side, so that the card stays low
private val CARD_WIDTH = 532.dp

/**
 * The card of [answer]: its [picture] and the building as its title, then its levels beside the
 * averages of its district, and below them the causes of what is wrong with what to do about them
 * and what is good about the place.
 */
@Composable
internal fun QueryCard(
  answer: ZoneAnswer,
  onClose: () -> Unit,
  modifier: Modifier = Modifier,
  picture: @Composable (ZoneAnswer) -> Unit = {},
) {
  MapCard(CARD_WIDTH, modifier.testTag("query.card")) {
    CardTitle(answer.title(), onClose) { picture(answer) }
    QueryTable(answer.levels(), answer.district())
    if (answer.explanations().isNotEmpty()) {
      Explanations(answer.explanations())
    }
    if (answer.strengths().isNotEmpty()) {
      Strengths(answer.strengths())
    }
    if (answer.note().isNotEmpty()) {
      Note(answer.note())
    }
  }
}

/** What the query did besides showing the card, announced to a screen reader. */
@Composable
private fun Note(note: String) {
  Text(
    note,
    Modifier.semantics {
      liveRegion = LiveRegionMode.Polite
    },
    color = MaterialTheme.colorScheme.onSurfaceVariant,
    style = MicropolisTheme.type.caption,
  )
}
