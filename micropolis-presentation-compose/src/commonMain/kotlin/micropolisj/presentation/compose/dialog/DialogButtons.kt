package micropolisj.presentation.compose.dialog

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import micropolisj.presentation.compose.focus.focusRing
import micropolisj.presentation.compose.focus.insideFocusRing
import micropolisj.presentation.compose.theme.MicropolisTheme

/**
 * The body of a dialog: its [content], set in by the margin of a dialog and arranged by
 * [verticalArrangement], above the footer bar with the buttons of the dialog rules, which a divider
 * sets apart and which keeps the color of the panels. [cancel], the action that cancels, leaves or
 * destroys, stands at the far left and apart; the [secondary] actions stand next to the [primary]
 * one at the far right. The primary button is the default one: it has the focus and Enter presses
 * it, unless the focused control uses Enter itself. Escape runs [onEscape], which presses [cancel],
 * or [primary] in a dialog without it.
 */
@Composable
public fun DialogButtons(
  primary: DialogAction,
  modifier: Modifier = Modifier,
  cancel: DialogAction? = null,
  secondary: List<DialogAction> = emptyList(),
  onEscape: () -> Unit = cancel?.onClick ?: primary.onClick,
  verticalArrangement: Arrangement.Vertical = Arrangement.Top,
  content: @Composable ColumnScope.() -> Unit,
) {
  val focus = remember { FocusRequester() }
  // the primary action can change while the dialog is open, so it is focused again
  LaunchedEffect(primary.label) { focus.requestFocus() }
  Column(
    modifier
      .onPreviewKeyEvent { event ->
        val escape = event.type == KeyEventType.KeyDown && event.key == Key.Escape
        if (escape) onEscape()
        escape
      }
      .onKeyEvent { event ->
        val enter =
          event.type == KeyEventType.KeyUp &&
            (event.key == Key.Enter || event.key == Key.NumPadEnter)
        if (enter) primary.onClick()
        enter
      }
  ) {
    // the content takes what the buttons leave, so that they stay in view
    Column(
      Modifier.weight(1f, fill = false).padding(MicropolisTheme.spacing.l),
      verticalArrangement,
      content = content,
    )
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    Row(
      Modifier.fillMaxWidth()
        .background(MaterialTheme.colorScheme.surface)
        .padding(horizontal = MicropolisTheme.spacing.l, vertical = MicropolisTheme.spacing.m),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      if (cancel != null) {
        OutlinedButton(cancel.onClick, Modifier.focusRing()) { Text(cancel.label) }
        Spacer(Modifier.width(MicropolisTheme.spacing.apart))
      }
      Spacer(Modifier.weight(1f))
      secondary.forEach { action ->
        OutlinedButton(action.onClick, Modifier.focusRing()) { Text(action.label) }
        Spacer(Modifier.width(MicropolisTheme.spacing.s))
      }
      // the button is filled with the color of the ring, which therefore stands apart from it
      Button(primary.onClick, Modifier.focusRing().insideFocusRing().focusRequester(focus)) {
        Text(primary.label)
      }
    }
  }
}
