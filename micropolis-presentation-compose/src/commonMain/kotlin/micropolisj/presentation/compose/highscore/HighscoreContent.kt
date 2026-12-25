package micropolisj.presentation.compose.highscore

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import micropolisj.presentation.compose.theme.MicropolisTheme

/**
 * The highscores: the choices, the list they choose and what the marked row means. [onChoose] is
 * given the index of a choice and of its new option, [onSelect] the index of a row.
 */
@Composable
public fun HighscoreContent(
  state: HighscoreState,
  onChoose: (Int, Int) -> Unit,
  onSelect: (Int) -> Unit,
) {
  Column(
    Modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.m),
  ) {
    if (state.choices.isNotEmpty()) HighscoreChoices(state.choices, onChoose)
    if (state.rows.isNotEmpty()) {
      HighscoreList(state.texts, state.rows, state.selected, onSelect)
    }
    if (state.standing.isNotEmpty()) {
      // the sentences have no full stops, so each takes a line of its own
      Column { state.standing.forEach { Text(it, style = MicropolisTheme.type.body) } }
    }
    state.empty?.let { Text(it, style = MicropolisTheme.type.body) }
    state.note?.let {
      Text(
        it,
        style = MicropolisTheme.type.caption,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}
