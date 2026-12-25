package micropolisj.presentation.compose.highscore

import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import micropolisj.presentation.compose.dialog.Facts
import micropolisj.presentation.compose.dialog.LiveText
import micropolisj.presentation.compose.publish.CountryMenu
import micropolisj.presentation.compose.theme.MicropolisTheme

// with the line below the list about as high as the buttons that only the own results have, so that
// the window keeps its size between both views
private const val VISIBLE_ROWS = 6

private const val FACT_COLUMNS = 3

private const val SEPARATOR = " · "

/**
 * The online lists of all players: before the player allows loading them, what that means; then the
 * choices, the rows, where the own result stands and how old the list is, and the facts of the
 * marked row. [onChoose] is given the index of a choice and of its new option, and [onGroup] opens
 * the group of friends. The choices have the focus from the start if they are [focused].
 */
@Composable
public fun OnlineContent(
  state: OnlineListsState,
  onChoose: (Int, Int) -> Unit,
  onChooseCountry: (String) -> Unit,
  onSelect: (Int) -> Unit,
  onGroup: () -> Unit = {},
  focused: Boolean = false,
) {
  Column(
    Modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.s),
  ) {
    if (state.invitation != null) {
      Text(state.invitation, style = MicropolisTheme.type.body)
    } else {
      Choices(state, onChoose, onChooseCountry, onGroup, focused)
      state.aidsNote?.let { Text(it, style = MicropolisTheme.type.body) }
      Rows(state, onSelect)
      Sentences(state)
      state.details?.let {
        DetailsCard(it.title, it.about) { Facts(it.facts, FACT_COLUMNS) }
      }
    }
  }
}

@Composable
private fun Choices(
  state: OnlineListsState,
  onChoose: (Int, Int) -> Unit,
  onChooseCountry: (String) -> Unit,
  onGroup: () -> Unit,
  focused: Boolean,
) {
  val focus = remember { FocusRequester() }
  LaunchedEffect(Unit) { if (focused) focus.requestFocus() }
  Box(Modifier.focusRequester(focus).focusGroup()) {
    HighscoreChoices(state.choices, onChoose, onGroup) {
      state.country?.let { country ->
        CountryMenu(
          country.countries,
          country.matching,
          country.chosen,
          country.search,
          country.noMatch,
          country.label,
          // without a country there is nothing to show yet
          opened = country.chosen.isEmpty(),
          onChoose = onChooseCountry,
        )
      }
    }
  }
}

/** Where the own result stands at the left, and how old the list is at the right. */
@Composable
private fun Sentences(state: OnlineListsState) {
  FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
    LiveText(state.summary.joinToString(SEPARATOR), Modifier.alignByBaseline())
    LiveText(
      state.status.joinToString(" "),
      Modifier.alignByBaseline(),
      style = MicropolisTheme.type.caption,
    )
  }
}

@Composable
private fun Rows(state: OnlineListsState, onSelect: (Int) -> Unit) {
  if (state.rows.isEmpty()) return
  // a list that arrives must not scroll the window away from the choice that asked for it, so it
  // follows the marked row only once the player moved the mark
  var moved by remember(state.choices.map { it.chosen }) { mutableStateOf(false) }
  HighscoreList(
    state.texts,
    state.rows,
    state.selected,
    questionsAnswered = 0,
    onSelect = {
      moved = true
      onSelect(it)
    },
    VISIBLE_ROWS,
    follows = moved,
  )
}
