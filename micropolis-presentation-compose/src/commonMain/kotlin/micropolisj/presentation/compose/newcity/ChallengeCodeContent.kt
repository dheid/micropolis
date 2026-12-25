package micropolisj.presentation.compose.newcity

import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.unit.dp
import micropolisj.presentation.compose.dialog.CompactDialog
import micropolisj.presentation.compose.dialog.CompactField
import micropolisj.presentation.compose.dialog.DialogAction
import micropolisj.presentation.compose.dialog.DialogButtons
import micropolisj.presentation.compose.dialog.LiveText

private val WIDTH = 440.dp

// a whole message of a friend fits; anything longer is not one
private const val MAX_LENGTH = 2000

/**
 * The texts of the window that asks for a challenge code.
 *
 * @property label the name of the field
 * @property show the label of the button that takes the code
 * @property cancel the label of the button that leaves
 */
public data class ChallengeCodeTexts(val label: String, val show: String, val cancel: String)

/**
 * Asks for the code of a challenge in one field, which takes a pasted message too. [onShow] is
 * given what was entered and answers why it is refused, or nothing once it is taken. [onCancel]
 * leaves, also on Escape.
 */
@Composable
public fun ChallengeCodeContent(
  texts: ChallengeCodeTexts,
  onShow: (String) -> String,
  onCancel: () -> Unit,
) {
  val entered = rememberTextFieldState()
  val text = entered.text.toString()
  // the text that was refused, with the reason; a changed one is not refused yet
  var refused by remember { mutableStateOf("" to "") }
  val refusal = if (refused.first == text) refused.second else ""
  val field = remember { FocusRequester() }
  CompactDialog {
    DialogButtons(
      primary =
        DialogAction(texts.show) {
          refused = text to onShow(text)
          if (refused.second.isNotEmpty()) field.requestFocus()
        },
      cancel = DialogAction(texts.cancel, onCancel),
      width = WIDTH,
    ) {
      CompactField(
        texts.label,
        entered,
        Modifier.focusRequester(field),
        problem = refusal,
        input = { if (length > MAX_LENGTH) replace(MAX_LENGTH, length, "") },
      )
      LiveText(refusal, color = MaterialTheme.colorScheme.error)
      // after the dialog has focused its button
      LaunchedEffect(Unit) { field.requestFocus() }
    }
  }
}
