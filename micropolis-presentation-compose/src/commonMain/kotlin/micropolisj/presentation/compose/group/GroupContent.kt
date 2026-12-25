package micropolisj.presentation.compose.group

import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.unit.dp
import micropolisj.presentation.compose.dialog.CompactDialog
import micropolisj.presentation.compose.dialog.CompactField
import micropolisj.presentation.compose.dialog.DialogAction
import micropolisj.presentation.compose.dialog.DialogButtons
import micropolisj.presentation.compose.dialog.FixedField
import micropolisj.presentation.compose.dialog.FoldedPart
import micropolisj.presentation.compose.dialog.LiveText
import micropolisj.presentation.compose.dialog.SecondaryButton
import micropolisj.presentation.compose.focus.focusRingRoom
import micropolisj.presentation.compose.theme.MicropolisTheme

private val WIDTH = 440.dp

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
  var acted by remember { mutableStateOf(false) }
  val leave =
    when {
      state.leaving -> DialogAction(texts.confirm, true, onClick = onLeave)
      state.code != null -> DialogAction(texts.leave, true, onClick = onAskToLeave)
      else -> null
    }
  CompactDialog {
    DialogButtons(
      if (state.leaving) DialogAction(texts.stay, onClick = onStay)
      else DialogAction(texts.close, onClick = onClose),
      cancel = leave,
      onEscape = if (state.leaving) onStay else onClose,
      verticalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.s),
      width = WIDTH,
    ) {
      if (state.leaving) Text(texts.question, style = MicropolisTheme.type.body)
      val code = state.code
      if (code == null) {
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
      } else {
        // the button that was pressed is gone, so the keyboard goes on with the one that passes
        // the code on
        Code(texts, code, focused = acted, onCopy)
      }
      if (!state.leaving) Notes(texts)
    }
  }
}

/** The code of the own group with the button that copies it beside it. */
@Composable
private fun Code(texts: GroupTexts, code: String, focused: Boolean, onCopy: (String) -> Unit) {
  val copy = remember { FocusRequester() }
  var copied by remember(code) { mutableStateOf(false) }
  LaunchedEffect(code) { if (focused) copy.requestFocus() }
  Column {
    FixedField(texts.code, code) {
      Box(Modifier.focusRequester(copy).focusGroup()) {
        SecondaryButton(
          DialogAction(texts.copy) {
            copied = true
            onCopy(code)
          }
        )
      }
    }
    LiveText(if (copied) texts.copied else "")
  }
}

@Composable
private fun Notes(texts: GroupTexts) {
  FoldedPart(texts.fold, texts.expanded, texts.collapsed) {
    texts.notes.forEach { Text(it, style = MicropolisTheme.type.body) }
  }
}

@Composable
private fun Joining(state: GroupState, onStart: () -> Unit, onJoin: (String) -> Unit) {
  val texts = state.texts
  val typed = rememberTextFieldState()
  val join = { onJoin(typed.text.toString()) }
  Text(texts.intro, style = MicropolisTheme.type.body)
  Column {
    CompactField(
      texts.enter,
      typed,
      // Enter joins here; it must not reach the default button, which closes the dialog
      Modifier.onPreviewKeyEvent { event ->
        val enter = event.key == Key.Enter || event.key == Key.NumPadEnter
        if (enter && event.type == KeyEventType.KeyUp) join()
        enter
      },
      problem = state.problem.orEmpty(),
    ) {
      SecondaryButton(DialogAction(texts.join, join))
    }
    LiveText(state.problem.orEmpty(), color = MaterialTheme.colorScheme.error)
  }
  // the button, not its ring, stands at the margin
  Box(Modifier.offset(x = -focusRingRoom())) {
    SecondaryButton(DialogAction(texts.start, onStart))
  }
}
