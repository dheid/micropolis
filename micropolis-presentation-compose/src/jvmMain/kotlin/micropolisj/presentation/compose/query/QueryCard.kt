package micropolisj.presentation.compose.query

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import micropolisj.presentation.client.query.ZoneAnswer
import micropolisj.presentation.compose.focus.focusRing
import micropolisj.presentation.compose.guiText
import micropolisj.presentation.compose.sound.clicking
import micropolisj.presentation.compose.theme.MicropolisTheme

// wide enough for the place and its district side by side, so that the card stays low
private val CARD_WIDTH = 532.dp
private val CARD_SHAPE = RoundedCornerShape(12.dp)
private val CARD_SHADOW = 6.dp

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
  val spacing = MicropolisTheme.spacing
  Surface(
    modifier.width(CARD_WIDTH).testTag("query.card"),
    shape = CARD_SHAPE,
    color = MaterialTheme.colorScheme.surfaceContainerLowest,
    border = BorderStroke(MicropolisTheme.sizes.divider, MaterialTheme.colorScheme.outlineVariant),
    shadowElevation = CARD_SHADOW,
  ) {
    Column(
      Modifier.verticalScroll(rememberScrollState())
        .padding(start = spacing.m, end = spacing.m, top = spacing.s, bottom = spacing.m),
      verticalArrangement = Arrangement.spacedBy(spacing.s),
    ) {
      Title(answer, onClose, picture)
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
}

@Composable
private fun Title(
  answer: ZoneAnswer,
  onClose: () -> Unit,
  picture: @Composable (ZoneAnswer) -> Unit,
) {
  Row(
    horizontalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.s),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    picture(answer)
    Text(answer.title(), Modifier.weight(1f), style = MicropolisTheme.type.section)
    val close = guiText("query.close")
    IconButton(
      onClick = clicking(onClose),
      modifier =
        Modifier.size(MicropolisTheme.sizes.control)
          .focusRing(MicropolisTheme.shapes.button)
          .semantics { contentDescription = close },
    ) {
      Text("✕", color = MaterialTheme.colorScheme.onSurfaceVariant)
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
