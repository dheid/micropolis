package micropolisj.presentation.compose.newcity

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import micropolisj.presentation.compose.dialog.DialogButtons
import micropolisj.presentation.compose.theme.MicropolisTheme

private val WIDTH = 480.dp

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
  var entered by remember { mutableStateOf("") }
  var refusal by remember { mutableStateOf("") }
  val field = remember { FocusRequester() }
  DialogButtons(
    primary =
      DialogAction(texts.show) {
        refusal = onShow(entered)
        if (refusal.isNotEmpty()) field.requestFocus()
      },
    cancel = DialogAction(texts.cancel, onCancel),
    width = WIDTH,
  ) {
    OutlinedTextField(
      entered,
      {
        entered = it.take(MAX_LENGTH)
        refusal = ""
      },
      Modifier.fillMaxWidth().focusRequester(field),
      label = { Text(texts.label) },
      isError = refusal.isNotEmpty(),
      singleLine = true,
    )
    // there with no text too, because a screen reader only reads out changes of a region it knows
    Text(
      refusal,
      Modifier.semantics { liveRegion = LiveRegionMode.Polite },
      color = MaterialTheme.colorScheme.error,
      style = MicropolisTheme.type.body,
    )
    // after the dialog has focused its button
    LaunchedEffect(Unit) { field.requestFocus() }
  }
}
