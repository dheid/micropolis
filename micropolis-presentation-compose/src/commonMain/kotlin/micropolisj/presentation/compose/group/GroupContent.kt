package micropolisj.presentation.compose.group

import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import micropolisj.presentation.compose.dialog.DialogAction
import micropolisj.presentation.compose.dialog.DialogButtons
import micropolisj.presentation.compose.dialog.SecondaryButton
import micropolisj.presentation.compose.theme.MicropolisTheme

private val WIDTH = 560.dp

/**
 * The group of friends of the player: how to start or join one, or its code and how to leave it.
 * Leaving is asked about first, with staying as the default.
 */
@Composable
public fun GroupContent(
  state: GroupState,
  onClose: () -> Unit,
  onStart: () -> Unit,
  onJoin: (String) -> Unit,
  onCopy: (String) -> Unit,
  onAskToLeave: () -> Unit,
  onLeave: () -> Unit,
  onStay: () -> Unit,
) {
  val texts = state.texts
  val copy = remember { FocusRequester() }
  var acted by remember { mutableStateOf(false) }
  var copied by remember(state.code) { mutableStateOf(false) }
  // the button that was pressed is gone, so the keyboard goes on with the one that passes it on
  LaunchedEffect(state.code) { if (acted && state.code != null) copy.requestFocus() }
  val copyButton: @Composable (String) -> Unit = { code ->
    Box(Modifier.focusRequester(copy).focusGroup()) {
      SecondaryButton(
        DialogAction(texts.copy) {
          copied = true
          onCopy(code)
        }
      )
    }
    Text(
      if (copied) texts.copied else "",
      Modifier.semantics { liveRegion = LiveRegionMode.Polite },
      style = MicropolisTheme.type.body,
    )
  }
  DialogButtons(
    if (state.leaving) DialogAction(texts.stay, onClick = onStay)
    else DialogAction(texts.close, onClick = onClose),
    cancel = if (state.leaving) DialogAction(texts.confirm, true, onClick = onLeave) else null,
    onEscape = if (state.leaving) onStay else onClose,
    verticalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.m),
    width = WIDTH,
  ) {
    val code = state.code
    when {
      code == null ->
        Joining(
          state,
          onStart = {
            acted = true
            onStart()
          },
          onJoin = {
            acted = true
            onJoin(it)
          },
        )
      state.leaving -> {
        Text(texts.question, style = MicropolisTheme.type.body)
        Code(texts.code, code)
        copyButton(code)
      }
      else -> {
        Code(texts.code, code)
        copyButton(code)
        Explanation(texts)
        SecondaryButton(DialogAction(texts.leave, onAskToLeave))
      }
    }
  }
}

@Composable
private fun Explanation(texts: GroupTexts) {
  Text(texts.intro, style = MicropolisTheme.type.body)
  texts.notes.forEach { Text(it, style = MicropolisTheme.type.body) }
}

@Composable
private fun Code(heading: String, code: String) {
  Text(heading, Modifier.semantics { heading() }, style = MicropolisTheme.type.heading)
  Text(code, style = MicropolisTheme.type.value)
}

@Composable
private fun Joining(state: GroupState, onStart: () -> Unit, onJoin: (String) -> Unit) {
  val texts = state.texts
  var typed by remember { mutableStateOf("") }
  Explanation(texts)
  SecondaryButton(DialogAction(texts.start, onStart))
  OutlinedTextField(
    typed,
    { typed = it },
    // Enter joins here; it must not reach the default button, which closes the dialog
    Modifier.fillMaxWidth().onPreviewKeyEvent { event ->
      val enter = event.key == Key.Enter || event.key == Key.NumPadEnter
      if (enter && event.type == KeyEventType.KeyUp) onJoin(typed)
      enter
    },
    label = { Text(texts.enter) },
    isError = state.problem != null,
    singleLine = true,
  )
  // there with no text too, so that a screen reader reads out a problem that arrives
  Text(
    state.problem.orEmpty(),
    Modifier.semantics { liveRegion = LiveRegionMode.Polite },
    color = MaterialTheme.colorScheme.error,
    style = MicropolisTheme.type.body,
  )
  SecondaryButton(DialogAction(texts.join) { onJoin(typed) })
}
