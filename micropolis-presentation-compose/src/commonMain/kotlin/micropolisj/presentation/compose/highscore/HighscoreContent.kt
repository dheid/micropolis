package micropolisj.presentation.compose.highscore

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import micropolisj.presentation.compose.focus.focusRing
import micropolisj.presentation.compose.theme.MicropolisTheme

// so that the card of the marked result below the list stays in view
private const val VISIBLE_ROWS = 5

/**
 * The highscores: the choices, the list they choose and the story of the marked row below it.
 * [onChoose] is given the index of a choice and of its new option, [onSelect] the index of a row,
 * [onRemove] removes the marked result and [onPublish] opens the dialog that publishes it.
 * [onUnpublish] removes it from the Internet and [onCopyKey] copies its deletion key.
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
    verticalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.s),
  ) {
    if (state.choices.isNotEmpty()) HighscoreChoices(state.choices, onChoose)
    if (state.rows.isNotEmpty()) {
      HighscoreList(
        state.texts,
        state.rows,
        state.selected,
        state.questionsAnswered,
        onSelect,
        VISIBLE_ROWS,
      )
    }
    state.details?.let { key(state.selected) { HighscoreDetails(it, actions) } }
    state.empty?.let { Empty(it, state.questionsAnswered) }
    state.note?.let { Text(it, style = MicropolisTheme.type.caption) }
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
