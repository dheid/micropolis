package micropolisj.presentation.compose.highscore

import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import micropolisj.presentation.compose.dialog.DialogAction
import micropolisj.presentation.compose.dialog.FoldedPart
import micropolisj.presentation.compose.dialog.SecondaryButton
import micropolisj.presentation.compose.publish.CountryPicker
import micropolisj.presentation.compose.theme.MicropolisTheme

// the least width that has room for the list and the facts side by side
private val BESIDE_FROM = 900.dp

private val FACTS_WIDTH = 340.dp

/**
 * The online lists of all players: before the player allows loading them, what that means and the
 * button that does; then the choices, where the own result stands, how old the list is and the
 * rows, with the facts of the marked one. [onChoose] is given the index of a choice and of its new
 * option, and [onGroup] opens the group of friends.
 */
@Composable
public fun OnlineContent(
  state: OnlineListsState,
  onSwitchOn: () -> Unit,
  onChoose: (Int, Int) -> Unit,
  onChooseCountry: (String) -> Unit,
  onSelect: (Int) -> Unit,
  onGroup: () -> Unit = {},
) {
  val choices = remember { FocusRequester() }
  var switched by remember { mutableStateOf(false) }
  // the button is gone once it was pressed, so the keyboard goes on with the first choice
  LaunchedEffect(state.on) { if (switched && state.on) choices.requestFocus() }
  Column(
    Modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.m),
  ) {
    if (!state.on) {
      state.invitation.forEach { Text(it, style = MicropolisTheme.type.body) }
      SecondaryButton(
        DialogAction(state.switchOn) {
          switched = true
          onSwitchOn()
        }
      )
      MyGroup(state.myGroup, onGroup)
    } else {
      Box(Modifier.focusRequester(choices).focusGroup()) {
        HighscoreChoices(state.choices, onChoose)
      }
      state.country?.let { Country(it, onChooseCountry) }
      MyGroup(state.myGroup, onGroup)
      state.aidsNote?.let { Text(it, style = MicropolisTheme.type.body) }
      Sentences(state)
      BoxWithConstraints(Modifier.fillMaxWidth()) {
        if (maxWidth >= BESIDE_FROM) {
          Row(horizontalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.l)) {
            Column(Modifier.weight(1f)) { Rows(state, onSelect) }
            state.details?.let { Story(it, Modifier.width(FACTS_WIDTH)) }
          }
        } else {
          Column(verticalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.m)) {
            Rows(state, onSelect)
            state.details?.let { Story(it, Modifier.fillMaxWidth()) }
          }
        }
      }
    }
  }
}

/** Starting a group sends nothing, so it is offered before the lists are allowed too. */
@Composable
private fun MyGroup(label: String?, onGroup: () -> Unit) {
  label?.let { SecondaryButton(DialogAction(it, onGroup)) }
}

@Composable
private fun Country(state: OnlineCountryState, onChoose: (String) -> Unit) {
  FoldedPart(state.label, state.expanded, state.collapsed, unfolded = state.chosen.isEmpty()) {
    CountryPicker(
      state.countries,
      state.matching,
      state.chosen,
      state.search,
      state.noMatch,
      onChoose = onChoose,
    )
  }
}

/** There with no text too, so that a screen reader reads out a list that arrives later. */
@Composable
private fun Sentences(state: OnlineListsState) {
  val polite = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
  Column {
    Text(state.summary.joinToString("\n"), polite, style = MicropolisTheme.type.body)
    Text(
      state.status.joinToString("\n"),
      polite,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      style = MicropolisTheme.type.caption,
    )
  }
}

@Composable
private fun Rows(state: OnlineListsState, onSelect: (Int) -> Unit) {
  // a list that arrives must not scroll the window away from the choice that asked for it, so it
  // follows the marked row only once the player moved the mark
  var moved by remember(state.choices.map { it.chosen }) { mutableStateOf(false) }
  if (state.rows.isNotEmpty()) {
    HighscoreList(
      state.texts,
      state.rows,
      state.selected,
      questionsAnswered = 0,
      onSelect = {
        moved = true
        onSelect(it)
      },
      follows = moved,
    )
  }
}

@Composable
private fun Story(state: OnlineDetailsState, modifier: Modifier) {
  DetailsCard(state.title, modifier) { Facts(state.rows) }
}
