package micropolisj.presentation.compose.report

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Checkbox
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import micropolisj.presentation.compose.dialog.DialogAction
import micropolisj.presentation.compose.dialog.DialogButtons
import micropolisj.presentation.compose.focus.focusRing
import micropolisj.presentation.compose.theme.MicropolisTheme

private val PICTURE_HEIGHT = 160.dp

private const val FIELD_LINES = 2

/**
 * The form that reports a problem: what [texts] say, three fields, the [picture] of the game window
 * that can be left out (none if null), the choice to save the city and, below, what [preview] says
 * is sent for what happened, what was expected and the steps. [onSend] gets the input, [onCancel]
 * closes the form, also on Escape. Enter starts a new line in a field and Tab leaves it.
 */
@Composable
public fun ReportContent(
  texts: ReportTexts,
  picture: ImageBitmap?,
  preview: (String, String, String) -> String,
  onSend: (ReportInput) -> Unit,
  onCancel: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var happened by remember { mutableStateOf("") }
  var expected by remember { mutableStateOf("") }
  var steps by remember { mutableStateOf("") }
  var withPicture by remember { mutableStateOf(picture != null) }
  var withCity by remember { mutableStateOf(false) }
  val first = remember { FocusRequester() }
  DialogButtons(
    primary =
      DialogAction(texts.open) {
        onSend(ReportInput(happened, expected, steps, withPicture, withCity))
      },
    cancel = DialogAction(texts.cancel, onCancel),
    modifier = modifier,
    verticalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.s),
  ) {
    Text(texts.notice, style = MicropolisTheme.type.body)
    Field(texts.happened, happened, Modifier.focusRequester(first)) { happened = it }
    Field(texts.expected, expected) { expected = it }
    Field(texts.steps, steps) { steps = it }
    if (picture != null) {
      Choice(texts.picture, withPicture) { withPicture = it }
      if (withPicture) {
        Image(
          picture,
          texts.pictureDescription,
          Modifier.fillMaxWidth().heightIn(max = PICTURE_HEIGHT),
          contentScale = ContentScale.Fit,
        )
      }
    }
    Choice(texts.city, withCity) { withCity = it }
    Text(texts.preview, style = MicropolisTheme.type.label)
    SentPreview(preview(happened, expected, steps))
    Text(texts.security, style = MicropolisTheme.type.caption)
  }
  // after the button of the dialog took the focus
  LaunchedEffect(Unit) { first.requestFocus() }
}

@Composable
private fun Field(
  label: String,
  value: String,
  modifier: Modifier = Modifier,
  onChange: (String) -> Unit,
) {
  val focus = LocalFocusManager.current
  OutlinedTextField(
    value,
    onChange,
    modifier
      .fillMaxWidth()
      // a text field would type the Tab, so that the keyboard could not leave it
      .onPreviewKeyEvent { event ->
        val tab = event.key == Key.Tab
        if (tab && event.type == KeyEventType.KeyDown) {
          focus.moveFocus(
            if (event.isShiftPressed) FocusDirection.Previous else FocusDirection.Next
          )
        }
        tab
      }
      // the Enter that starts a new line must not press the button of the dialog
      .onKeyEvent { it.key == Key.Enter || it.key == Key.NumPadEnter },
    label = { Text(label) },
    minLines = FIELD_LINES,
    maxLines = FIELD_LINES,
  )
}

@Composable
private fun Choice(label: String, chosen: Boolean, onChange: (Boolean) -> Unit) {
  Row(
    Modifier.focusRing()
      .toggleable(value = chosen, role = Role.Checkbox, onValueChange = onChange)
      .heightIn(min = MicropolisTheme.sizes.control),
    horizontalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.s),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Checkbox(chosen, onCheckedChange = null)
    Text(label)
  }
}
