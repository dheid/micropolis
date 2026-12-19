package micropolisj.presentation.compose.prompt

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import micropolisj.presentation.compose.dialog.DialogAction
import micropolisj.presentation.compose.dialog.DialogButtons
import micropolisj.presentation.compose.focus.focusRing
import micropolisj.presentation.compose.theme.MicropolisTheme

// low enough that the buttons stay in view on a small screen at a large interface size
private val DETAILS_HEIGHT = 140.dp
private val DETAILS_SHAPE = RoundedCornerShape(6.dp)
private const val EXPANDED = "  ▾"
private const val COLLAPSED = "  ▸"

/**
 * The contents of a prompt: the [icon] of its kind beside the [message], whose question is bold and
 * whose explanation is muted, [details] that unfold on request (none if empty) and [buttons] from
 * left to right. The button at [defaultButton] is the primary one and has the focus, Enter chooses
 * it and Escape chooses the one at [cancelButton]; [onAnswer] gets the index of the chosen button.
 * The first of several buttons is set apart from the others, because it cancels, leaves or
 * destroys; the one at [destructiveButton], if any, is drawn in the error color.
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
  icon: PromptIcon = PromptIcon.INFORMATION,
  destructiveButton: Int = -1,
) {
  val actions = buttons.mapIndexed { index, label ->
    DialogAction(label, index == destructiveButton) { onAnswer(index) }
  }
  DialogButtons(
    primary = actions[defaultButton],
    cancel = actions.first().takeIf { defaultButton > 0 },
    secondary = actions.filterIndexed { index, _ -> index > 0 && index != defaultButton },
    onEscape = { onAnswer(cancelButton) },
    verticalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.s),
  ) {
    Message(icon, promptMessageOf(message))
    if (details.isNotEmpty()) {
      DetailsToggle(details, showDetailsLabel, expandedState, collapsedState)
    }
  }
}

@Composable
private fun Message(icon: PromptIcon, message: PromptMessage) {
  Row(horizontalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.m)) {
    PromptIconImage(icon)
    Column(verticalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.xs)) {
      Text(message.question, style = MicropolisTheme.type.body, fontWeight = FontWeight.Bold)
      if (message.explanation.isNotEmpty()) {
        Text(message.explanation, style = MicropolisTheme.type.caption)
      }
    }
  }
}

@Composable
private fun DetailsToggle(details: String, label: String, expanded: String, collapsed: String) {
  var shown by remember { mutableStateOf(false) }
  TextButton(
    onClick = { shown = !shown },
    // the desktop hands no state description to screen readers
    Modifier.focusRing().semantics {
      contentDescription = "$label, ${if (shown) expanded else collapsed}"
    },
  ) {
    Text(label)
    // the state is in the description already
    Text(if (shown) EXPANDED else COLLAPSED, Modifier.clearAndSetSemantics {})
  }
  if (shown) {
    SelectionContainer(
      Modifier.fillMaxWidth()
        .heightIn(max = DETAILS_HEIGHT)
        .background(MaterialTheme.colorScheme.surfaceContainerLowest, DETAILS_SHAPE)
        .border(
          MicropolisTheme.sizes.divider,
          MaterialTheme.colorScheme.outlineVariant,
          DETAILS_SHAPE,
        )
    ) {
      // a stack trace reads as a terminal shows it: in fixed-width letters, a line for each frame
      Text(
        details,
        Modifier.verticalScroll(rememberScrollState())
          .horizontalScroll(rememberScrollState())
          .padding(MicropolisTheme.spacing.s),
        style =
          MicropolisTheme.type.caption.copy(
            color = MaterialTheme.colorScheme.onSurface,
            fontFamily = FontFamily.Monospace,
          ),
        softWrap = false,
      )
    }
  }
}
