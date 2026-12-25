package micropolisj.presentation.compose.highscore

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.unit.dp
import micropolisj.presentation.compose.dialog.FoldedPart
import micropolisj.presentation.compose.focus.focusRing
import micropolisj.presentation.compose.theme.MicropolisTheme

// the least width that has room for the list and the panel side by side
private val BESIDE_FROM = 900.dp

private val PANEL_WIDTH = 340.dp

/**
 * The highscores: the choices, the list they choose, what the marked row means and its story, which
 * stands beside the list where there is room. [onChoose] is given the index of a choice and of its
 * new option, [onSelect] the index of a row, [onRemove] removes the marked result and [onPublish]
 * opens the dialog that publishes it. [onUnpublish] removes it from the Internet and [onCopyKey]
 * copies its deletion key.
 */
@Composable
public fun HighscoreContent(
  state: HighscoreState,
  onChoose: (Int, Int) -> Unit,
  onSelect: (Int) -> Unit,
  onRemove: () -> Unit,
  onCopy: (String) -> Unit = {},
  onPublish: () -> Unit = {},
  onUnpublish: () -> Unit = {},
  onCopyKey: () -> Unit = {},
) {
  val actions = DetailsActions(onRemove, onCopy, onPublish, onUnpublish, onCopyKey)
  Column(
    Modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.m),
  ) {
    if (state.choices.isNotEmpty()) HighscoreChoices(state.choices, onChoose)
    HighscoreRulesFold(state.rules)
    BoxWithConstraints(Modifier.fillMaxWidth()) {
      val details = state.details
      if (details != null && maxWidth >= BESIDE_FROM) {
        Row(horizontalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.l)) {
          Column(Modifier.weight(1f)) { Results(state, onSelect) }
          key(state.selected) {
            HighscoreDetails(details, actions, Modifier.width(PANEL_WIDTH))
          }
        }
      } else {
        Column(verticalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.m)) {
          Results(state, onSelect)
          details?.let {
            key(state.selected) { HighscoreDetails(it, actions, Modifier.fillMaxWidth()) }
          }
        }
      }
    }
    state.empty?.let { Empty(it, state.questionsAnswered) }
    state.note?.let {
      Text(
        it,
        style = MicropolisTheme.type.caption,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

/** The link that unfolds the rules, and under it their sentences, one on each line. */
@Composable
private fun HighscoreRulesFold(rules: HighscoreRulesState) {
  FoldedPart(rules.link, rules.expanded, rules.collapsed) {
    Column(verticalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.xs)) {
      rules.sentences.forEach { Text(it, style = MicropolisTheme.type.body) }
    }
  }
}

/** The list and the sentences about its marked row. */
@Composable
private fun Results(state: HighscoreState, onSelect: (Int) -> Unit) {
  Column(verticalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.m)) {
    if (state.rows.isNotEmpty()) {
      HighscoreList(state.texts, state.rows, state.selected, state.questionsAnswered, onSelect)
    }
    if (state.standing.isNotEmpty()) {
      // the sentences have no full stops, so each takes a line of its own
      Column { state.standing.forEach { Text(it, style = MicropolisTheme.type.body) } }
    }
  }
}

/** What an empty list says; it takes the focus once the last result was removed. */
@Composable
private fun Empty(text: String, questionsAnswered: Int) {
  val focus = remember { FocusRequester() }
  LaunchedEffect(questionsAnswered) { if (questionsAnswered > 0) focus.requestFocus() }
  Text(
    text,
    Modifier.focusRequester(focus).focusRing().focusable(),
    style = MicropolisTheme.type.body,
  )
}
