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

private val PICTURE_HEIGHT = 120.dp

private const val FIELD_LINES = 2

/**
 * The form that reports a problem: what [texts] say, three fields, a reply address, the [picture]
 * of the game window that can be left out (none if null), the choice to add the city and, below,
 * what [preview] says is sent for the input. [onSend] gets the input, unless [acceptsReply] refuses
 * the reply address, which the field then tells; [onForm] gets it for the public form, which takes
 * no reply address. [onCancel] closes the form, also on Escape. Enter starts a new line in a field
 * of several lines and Tab leaves it.
 */
@Composable
public fun ReportContent(
  texts: ReportTexts,
  picture: ImageBitmap?,
  preview: (ReportInput) -> String,
  acceptsReply: (String) -> Boolean,
  onSend: (ReportInput) -> Unit,
  onForm: (ReportInput) -> Unit,
  onCancel: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var input by remember { mutableStateOf(ReportInput(withPicture = picture != null)) }
  var refused by remember { mutableStateOf(false) }
  val first = remember { FocusRequester() }
  val replyField = remember { FocusRequester() }
  DialogButtons(
    primary =
      DialogAction(texts.send) {
        refused = !acceptsReply(input.reply)
        if (refused) replyField.requestFocus() else onSend(input)
      },
    secondary = listOf(DialogAction(texts.form) { onForm(input) }),
    cancel = DialogAction(texts.cancel, onCancel),
    modifier = modifier,
    verticalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.s),
  ) {
    Text(texts.notice, style = MicropolisTheme.type.body)
    Field(texts.happened, input.happened, Modifier.focusRequester(first)) {
      input = input.copy(happened = it)
    }
    Field(texts.expected, input.expected) { input = input.copy(expected = it) }
    Field(texts.steps, input.steps) { input = input.copy(steps = it) }
    OutlinedTextField(
      input.reply,
      {
        input = input.copy(reply = it)
        refused = false
      },
      Modifier.fillMaxWidth().focusRequester(replyField),
      label = { Text(texts.reply) },
      isError = refused,
      supportingText = if (refused) ({ Text(texts.replyInvalid) }) else null,
      singleLine = true,
    )
    if (picture != null) {
      Choice(texts.picture, input.withPicture) { input = input.copy(withPicture = it) }
      if (input.withPicture) {
        Image(
          picture,
          texts.pictureDescription,
          Modifier.fillMaxWidth().heightIn(max = PICTURE_HEIGHT),
          contentScale = ContentScale.Fit,
        )
      }
    }
    Choice(texts.city, input.withCity) { input = input.copy(withCity = it) }
    Text(texts.preview, style = MicropolisTheme.type.label)
    SentPreview(preview(input))
    Text(texts.formNotice, style = MicropolisTheme.type.caption)
  }
  // after the button of the dialog took the focus
  LaunchedEffect(Unit) { first.requestFocus() }
}

/** A field of several lines. */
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
