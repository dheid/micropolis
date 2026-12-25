package micropolisj.presentation.compose.highscore

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import micropolisj.presentation.compose.dialog.DialogAction
import micropolisj.presentation.compose.dialog.Fact
import micropolisj.presentation.compose.dialog.Facts
import micropolisj.presentation.compose.dialog.LiveText
import micropolisj.presentation.compose.dialog.MenuButton
import micropolisj.presentation.compose.dialog.MenuEntry
import micropolisj.presentation.compose.dialog.SecondaryButton
import micropolisj.presentation.compose.focus.focusRingRoom
import micropolisj.presentation.compose.theme.MicropolisTheme

private const val SEPARATOR = " · "

private const val FACT_COLUMNS = 2

// what two columns of facts leave in which each fact takes one line
private val CHART_WIDTH = 188.dp

// the least width that has room for the chart beside two columns of facts
private val CHART_BESIDE_FROM = 540.dp

/** A card with the [title] and, more quietly in the same line, what is [about] it. */
@Composable
internal fun DetailsCard(
  title: String,
  about: List<String>,
  content: @Composable ColumnScope.() -> Unit,
) {
  val scheme = MaterialTheme.colorScheme
  val shape = MicropolisTheme.shapes.surface
  Column(
    Modifier.fillMaxWidth()
      .background(scheme.surfaceContainerLowest, shape)
      .border(MicropolisTheme.sizes.divider, scheme.outlineVariant, shape)
      .padding(MicropolisTheme.spacing.s + MicropolisTheme.spacing.xs),
    verticalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.xs),
  ) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.s)) {
      Text(
        title,
        Modifier.alignByBaseline().semantics { heading() },
        style = MicropolisTheme.type.heading,
      )
      Text(
        about.joinToString(SEPARATOR),
        Modifier.alignByBaseline(),
        style = MicropolisTheme.type.caption,
      )
    }
    content()
  }
}

/** The story of the marked result on a card: its facts, course, aids and what can be done. */
@Composable
internal fun HighscoreDetails(state: HighscoreDetailsState, actions: DetailsActions) {
  // the confirmation belongs to what was copied, so another result starts without it
  var copied by remember(state.challenge?.text) { mutableStateOf("") }
  DetailsCard(state.city, state.about) {
    FactsAndChart(state)
    // in one part each, because an empty text must leave no gap either
    Column {
      state.aids?.let { Aids(it) }
      LiveText(state.online)
    }
    Column {
      DetailsButtons(state, actions) { copied = it }
      Confirmation(copied)
    }
  }
}

@Composable
private fun FactsAndChart(state: HighscoreDetailsState) {
  val chart = state.chart
  if (chart == null) {
    Facts(state.facts, FACT_COLUMNS)
    return
  }
  BoxWithConstraints(Modifier.fillMaxWidth()) {
    if (maxWidth >= CHART_BESIDE_FROM && state.facts.isNotEmpty()) {
      Row(horizontalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.m)) {
        Facts(state.facts, FACT_COLUMNS, Modifier.weight(1f))
        HighscoreChart(chart, Modifier.width(CHART_WIDTH))
      }
    } else {
      Column(verticalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.s)) {
        Facts(state.facts, FACT_COLUMNS)
        HighscoreChart(chart, Modifier.fillMaxWidth())
      }
    }
  }
}

@Composable
private fun Aids(aids: Fact) {
  Row(
    Modifier.semantics(mergeDescendants = true) {},
    horizontalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.s),
  ) {
    Text(
      aids.label,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      style = MicropolisTheme.type.body,
    )
    Text(aids.value, style = MicropolisTheme.type.body)
  }
}

/**
 * That something was copied, below the buttons, so that they stay under the pointer when it
 * appears; it comes into sight where the window is too low for the whole card.
 */
@Composable
private fun Confirmation(copied: String) {
  val view = remember { BringIntoViewRequester() }
  LaunchedEffect(copied) { if (copied.isNotEmpty()) view.bringIntoView() }
  LiveText(
    copied,
    Modifier.bringIntoViewRequester(view),
    style = MicropolisTheme.type.caption,
  )
}

/** What is done often at the left; what removes something at the right, apart from it. */
@Composable
private fun DetailsButtons(
  state: HighscoreDetailsState,
  actions: DetailsActions,
  onCopied: (String) -> Unit,
) {
  // the buttons, not their rings, stand at the edges of the card
  val ring = focusRingRoom()
  FlowRow(
    Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    itemVerticalAlignment = Alignment.CenterVertically,
  ) {
    FlowRow(Modifier.offset(x = -ring)) {
      state.publish?.let {
        SecondaryButton(DialogAction(it, false, !state.busy, actions.onPublish))
      }
      state.challenge?.let { challenge ->
        SecondaryButton(
          DialogAction(challenge.button) {
            actions.onCopy(challenge.text)
            onCopied(challenge.copied)
          }
        )
      }
    }
    val published = state.published
    if (published == null) {
      Row(Modifier.offset(x = ring)) {
        SecondaryButton(DialogAction(state.remove, true, !state.busy, actions.onRemove))
      }
    } else {
      MoreMenu(state, published, actions, onCopied)
    }
  }
}

/** The menu of a published result; what destroys something comes last. */
@Composable
private fun MoreMenu(
  state: HighscoreDetailsState,
  published: HighscorePublishedState,
  actions: DetailsActions,
  onCopied: (String) -> Unit,
) {
  MenuButton(published.menu) { close ->
    MenuEntry(published.copyKey) {
      close()
      actions.onCopyKey()
      onCopied(published.copied)
    }
    MenuEntry(published.remove, destructive = true, enabled = !state.busy) {
      close()
      actions.onUnpublish()
    }
    MenuEntry(state.remove, destructive = true, enabled = !state.busy) {
      close()
      actions.onRemove()
    }
  }
}
