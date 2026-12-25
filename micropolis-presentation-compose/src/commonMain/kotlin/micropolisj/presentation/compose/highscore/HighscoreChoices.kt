package micropolisj.presentation.compose.highscore

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.semantics.semantics
import micropolisj.presentation.compose.choice.SegmentedChoice
import micropolisj.presentation.compose.focus.focusRing
import micropolisj.presentation.compose.sound.clicking
import micropolisj.presentation.compose.sound.clickingWith
import micropolisj.presentation.compose.theme.MicropolisTheme

/** The choices above the list, each below its name, side by side as far as there is room. */
@Composable
internal fun HighscoreChoices(choices: List<HighscoreChoiceState>, onChoose: (Int, Int) -> Unit) {
  FlowRow(
    Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.m),
    verticalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.s),
  ) {
    choices.forEachIndexed { index, choice ->
      Column(verticalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.xs)) {
        // each control names itself to a screen reader
        Text(
          choice.label,
          Modifier.clearAndSetSemantics {},
          style = MicropolisTheme.type.label,
        )
        if (choice.options.size == 1) {
          OnlyOption(choice)
        } else if (choice.inMenu) {
          MenuChoice(choice) { onChoose(index, it) }
        } else {
          SegmentedChoice(
            choice.options.indices.toList(),
            choice.chosen,
            { choice.options[it] },
            choice.label,
          ) {
            onChoose(index, it)
          }
        }
      }
    }
  }
}

/** What a choice with one option shows: its value as text, for there is nothing to choose. */
@Composable
private fun OnlyOption(choice: HighscoreChoiceState) {
  val value = choice.options.single()
  Box(
    Modifier.heightIn(min = MicropolisTheme.sizes.control).clearAndSetSemantics {
      contentDescription = "${choice.label}: $value"
    },
    contentAlignment = Alignment.CenterStart,
  ) {
    Text(value, style = MicropolisTheme.type.body)
  }
}

/** A button that shows the chosen option and opens the menu of all. */
@Composable
private fun MenuChoice(choice: HighscoreChoiceState, onChoose: (Int) -> Unit) {
  var expanded by remember { mutableStateOf(false) }
  val chosen = choice.options[choice.chosen]
  Box {
    OutlinedButton(
      onClick = clicking { expanded = true },
      Modifier.heightIn(min = MicropolisTheme.sizes.control).focusRing().semantics {
        contentDescription = "${choice.label}: $chosen"
      },
      shape = MicropolisTheme.shapes.control,
    ) {
      Text(chosen, style = MicropolisTheme.type.label)
      Spacer(Modifier.width(MicropolisTheme.spacing.s))
      // a downward triangle, which shows that a menu opens
      Text("▾", Modifier.clearAndSetSemantics {}, style = MicropolisTheme.type.label)
    }
    DropdownMenu(expanded, onDismissRequest = { expanded = false }) {
      MenuOptions(choice) { index ->
        expanded = false
        onChoose(index)
      }
    }
  }
}

/** The options of the open menu; the arrow keys move the focus through them. */
@Composable
private fun MenuOptions(choice: HighscoreChoiceState, onChoose: (Int) -> Unit) {
  val requesters = remember(choice.options.size) { List(choice.options.size) { FocusRequester() } }
  var focused by remember { mutableStateOf(choice.chosen) }
  // the menu opens at the chosen option, once that has its place
  var placed by remember { mutableStateOf(false) }
  LaunchedEffect(placed) { if (placed) requesters[choice.chosen].requestFocus() }
  val choose = clickingWith(onChoose)
  choice.options.forEachIndexed { index, option ->
    DropdownMenuItem(
      text = { Text(option) },
      onClick = { choose(index) },
      modifier =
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
    )
  }
}
