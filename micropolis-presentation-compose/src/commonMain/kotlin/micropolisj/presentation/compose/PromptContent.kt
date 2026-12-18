package micropolisj.presentation.compose

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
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
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

private val DETAILS_HEIGHT = 240.dp
private val SET_APART = 32.dp
private val RELATED = 8.dp
private val PADDING = 16.dp

/**
 * The contents of a prompt: [message], [details] that unfold on request (none if empty) and
 * [buttons] from left to right. The button at [defaultButton] is the primary one and has the focus,
 * Enter chooses it and Escape chooses the one at [cancelButton]; [onAnswer] gets the index of the
 * chosen button. The first of several buttons is set apart from the others, because it cancels,
 * leaves or destroys.
 */
@Composable
public fun PromptContent(
  message: String,
  details: String,
  showDetailsLabel: String,
  expandedState: String,
  collapsedState: String,
  buttons: List<String>,
  defaultButton: Int,
  cancelButton: Int,
  onAnswer: (Int) -> Unit,
) {
  val focus = remember { FocusRequester() }
  LaunchedEffect(Unit) { focus.requestFocus() }
  Column(
    Modifier.padding(PADDING).onPreviewKeyEvent { event ->
      val isEscape = event.type == KeyEventType.KeyDown && event.key == Key.Escape
      if (isEscape) onAnswer(cancelButton)
      isEscape
    },
    verticalArrangement = Arrangement.spacedBy(RELATED),
  ) {
    Text(message)
    if (details.isNotEmpty()) {
      DetailsToggle(details, showDetailsLabel, expandedState, collapsedState)
    }
    ButtonRow(buttons, defaultButton, focus, onAnswer)
  }
}

@Composable
private fun DetailsToggle(details: String, label: String, expanded: String, collapsed: String) {
  var shown by remember { mutableStateOf(false) }
  OutlinedButton(
    onClick = { shown = !shown },
    // the desktop hands no state description to screen readers
    Modifier.semantics { contentDescription = "$label, ${if (shown) expanded else collapsed}" },
  ) {
    Text(label)
  }
  if (shown) {
    SelectionContainer {
      Text(
        details,
        Modifier.fillMaxWidth()
          .heightIn(max = DETAILS_HEIGHT)
          .verticalScroll(rememberScrollState()),
      )
    }
  }
}

@Composable
private fun ButtonRow(
  buttons: List<String>,
  defaultButton: Int,
  focus: FocusRequester,
  onAnswer: (Int) -> Unit,
) {
  Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
    buttons.forEachIndexed { index, label ->
      if (index > 0) Spacer(Modifier.width(if (index == 1) SET_APART else RELATED))
      if (index == defaultButton) {
        Button(onClick = { onAnswer(index) }, Modifier.focusRequester(focus)) { Text(label) }
      } else {
        OutlinedButton(onClick = { onAnswer(index) }) { Text(label) }
      }
    }
  }
}
