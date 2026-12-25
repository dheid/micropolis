package micropolisj.presentation.compose.highscore

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import micropolisj.presentation.compose.dialog.DialogAction
import micropolisj.presentation.compose.dialog.SecondaryButton
import micropolisj.presentation.compose.theme.MicropolisTheme

/** A card with a heading, which the story of a row stands on. */
@Composable
internal fun DetailsCard(
  title: String,
  modifier: Modifier = Modifier,
  content: @Composable ColumnScope.() -> Unit,
) {
  val scheme = MaterialTheme.colorScheme
  val shape = MicropolisTheme.shapes.surface
  Column(
    modifier
      .background(scheme.surfaceContainerLowest, shape)
      .border(MicropolisTheme.sizes.divider, scheme.outlineVariant, shape)
      .padding(MicropolisTheme.spacing.m),
    verticalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.m),
  ) {
    Text(title, Modifier.semantics { heading() }, style = MicropolisTheme.type.heading)
    content()
  }
}

/** The story of the marked result on a card: its facts, aids, course and what can be done. */
@Composable
internal fun HighscoreDetails(
  state: HighscoreDetailsState,
  actions: DetailsActions,
  modifier: Modifier = Modifier,
) {
  DetailsCard(state.city, modifier) {
    Facts(state.rows)
    Column {
      Text(state.aidsHeading, style = MicropolisTheme.type.section)
      state.aids.forEach { Text(it, style = MicropolisTheme.type.body) }
    }
    state.chart?.let { HighscoreChart(it) }
    // there with no text too, so that a screen reader reads out a state that arrives later
    Text(
      state.online,
      Modifier.semantics { liveRegion = LiveRegionMode.Polite },
      style = MicropolisTheme.type.body,
    )
    DetailsButtons(state, actions)
  }
}

/** The confirmation of a copy, what the key is for and the buttons. */
@Composable
private fun DetailsButtons(state: HighscoreDetailsState, actions: DetailsActions) {
  // the confirmation belongs to what was copied, so another result starts without it
  var copied by remember(state.challenge?.text) { mutableStateOf("") }
  Column(verticalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.m)) {
    state.published?.let { Text(it.keyUse, style = MicropolisTheme.type.caption) }
    // above the buttons, so that it is in sight where the list ends with them; there with no text
    // too, because a screen reader only reads out changes of a region it knows
    if (state.challenge != null || state.published != null) {
      Text(
        copied,
        Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        style = MicropolisTheme.type.caption,
        // room for the whole line from the start, so that the button stays under the pointer
        minLines = 2,
      )
    }
    // wraps, so that another button finds room beside this one
    FlowRow(horizontalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.s)) {
      state.challenge?.let { challenge ->
        SecondaryButton(
          DialogAction(challenge.button) {
            actions.onCopy(challenge.text)
            copied = challenge.copied
          }
        )
      }
      state.publish?.let {
        SecondaryButton(DialogAction(it, false, !state.busy, actions.onPublish))
      }
      state.published?.let { published ->
        SecondaryButton(
          DialogAction(published.copyKey) {
            actions.onCopyKey()
            copied = published.copied
          }
        )
        SecondaryButton(DialogAction(published.remove, true, !state.busy, actions.onUnpublish))
      }
      // the destructive button comes last
      SecondaryButton(DialogAction(state.remove, true, !state.busy, actions.onRemove))
    }
  }
}

/** One line for each fact, which a screen reader reads as one. */
@Composable
internal fun Facts(rows: List<HighscoreDetailState>) {
  Column {
    rows.forEach { row ->
      Row(
        Modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.s),
      ) {
        Text(
          row.label,
          Modifier.weight(1f),
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          style = MicropolisTheme.type.body,
        )
        Text(row.value, textAlign = TextAlign.End, style = MicropolisTheme.type.value)
      }
    }
  }
}
