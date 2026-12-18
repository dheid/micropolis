package micropolisj.presentation.compose

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import micropolisj.presentation.compose.dialog.DialogAction
import micropolisj.presentation.compose.dialog.DialogButtons
import micropolisj.presentation.compose.dialog.ScrollingForm
import micropolisj.presentation.compose.focus.focusRing
import micropolisj.presentation.compose.theme.MicropolisTheme

private val DETAILS_HEIGHT = 240.dp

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
  val actions = buttons.mapIndexed { index, label -> DialogAction(label) { onAnswer(index) } }
  DialogButtons(
    primary = actions[defaultButton],
    modifier = Modifier.padding(MicropolisTheme.spacing.m),
    cancel = actions.first().takeIf { defaultButton > 0 },
    secondary = actions.filterIndexed { index, _ -> index > 0 && index != defaultButton },
    onEscape = { onAnswer(cancelButton) },
    verticalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.s),
  ) {
    ScrollingForm(Arrangement.spacedBy(MicropolisTheme.spacing.s)) {
      Text(message)
      if (details.isNotEmpty()) {
        DetailsToggle(details, showDetailsLabel, expandedState, collapsedState)
      }
    }
  }
}

@Composable
private fun DetailsToggle(details: String, label: String, expanded: String, collapsed: String) {
  var shown by remember { mutableStateOf(false) }
  OutlinedButton(
    onClick = { shown = !shown },
    // the desktop hands no state description to screen readers
    Modifier.focusRing().semantics {
      contentDescription = "$label, ${if (shown) expanded else collapsed}"
    },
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
