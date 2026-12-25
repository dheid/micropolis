package micropolisj.presentation.compose.highscore

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import micropolisj.presentation.compose.dialog.MenuButton
import micropolisj.presentation.compose.dialog.MenuEntry
import micropolisj.presentation.compose.theme.MicropolisTheme

/**
 * The choices above the list as menus in one row, as far as there is room, and [others] behind
 * them. Each shows what is chosen; its name is said to a screen reader. [onMore] is called for the
 * last entry of a menu that offers more than its options.
 */
@Composable
internal fun HighscoreChoices(
  choices: List<HighscoreChoiceState>,
  onChoose: (Int, Int) -> Unit,
  onMore: () -> Unit = {},
  others: @Composable () -> Unit = {},
) {
  FlowRow(
    Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.s),
    verticalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.s),
  ) {
    choices.forEachIndexed { index, choice ->
      if (choice.options.size == 1 && choice.more == null) {
        OnlyOption(choice)
      } else {
        MenuButton(choice.options[choice.chosen], choice.spoken()) { close ->
          MenuOptions(
            choice,
            onChoose = {
              close()
              onChoose(index, it)
            },
            onMore = {
              close()
              onMore()
            },
          )
        }
      }
    }
    others()
  }
}

private fun HighscoreChoiceState.spoken() = "$label: ${options[chosen]}"

/** What a choice with one option shows: its value as text, for there is nothing to choose. */
@Composable
private fun OnlyOption(choice: HighscoreChoiceState) {
  Box(
    Modifier.heightIn(min = MicropolisTheme.sizes.control)
      .padding(horizontal = MicropolisTheme.spacing.s)
      .clearAndSetSemantics { contentDescription = choice.spoken() },
    contentAlignment = Alignment.CenterStart,
  ) {
    Text(choice.options.single(), style = MicropolisTheme.type.body)
  }
}

/** The entries of the open menu; the arrow keys move the focus through them. */
@Composable
private fun MenuOptions(
  choice: HighscoreChoiceState,
  onChoose: (Int) -> Unit,
  onMore: () -> Unit,
) {
  val entries = choice.options + listOfNotNull(choice.more)
  val requesters = remember(entries.size) { List(entries.size) { FocusRequester() } }
  var focused by remember { mutableStateOf(choice.chosen) }
  // the menu opens at the chosen option, once that has its place
  var placed by remember { mutableStateOf(false) }
  LaunchedEffect(placed) { if (placed) requesters[choice.chosen].requestFocus() }
  entries.forEachIndexed { index, entry ->
    val isMore = index == choice.options.size
    if (isMore) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    MenuEntry(
      entry,
      Modifier.focusRequester(requesters[index])
        .onPlaced { if (index == choice.chosen) placed = true }
        .onFocusChanged { if (it.isFocused) focused = index }
        .onPreviewKeyEvent { event ->
          val step =
            when (event.key) {
              Key.DirectionUp -> -1
              Key.DirectionDown -> 1
              else -> 0
            }
          if (step != 0 && event.type == KeyEventType.KeyDown) {
            requesters[(focused + step).coerceIn(requesters.indices)].requestFocus()
          }
          step != 0
        },
    ) {
      if (isMore) onMore() else onChoose(index)
    }
  }
}
