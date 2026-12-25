package micropolisj.presentation.compose.dialog

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.unit.Dp
import micropolisj.presentation.compose.focus.buttonFocusRing
import micropolisj.presentation.compose.focus.focusRingRoom
import micropolisj.presentation.compose.sound.clicking
import micropolisj.presentation.compose.theme.MicropolisTheme

/**
 * The body of a dialog: its [content], set in by the margin of a dialog and arranged by
 * [verticalArrangement], above the footer bar with the buttons of the dialog rules, which a divider
 * sets apart and which keeps the color of the panels. The content scrolls where the window is too
 * small for it, so it takes no weights along the vertical axis, and a part of it that scrolls
 * itself needs a maximum height. [cancel], the action that cancels, leaves or destroys, stands at
 * the far left and apart; the [secondary] actions stand next to the [primary] one at the far right.
 * The primary button is the default one: it has the focus and Enter presses it, unless the focused
 * control uses Enter itself. Escape runs [onEscape], which presses [cancel], or [primary] in a
 * dialog without it. [footerStart] holds options that hold for the whole dialog, such as check
 * boxes; they take the start of the footer, and [cancel] then stands with the other buttons. A
 * dialog of a set [width] grows beyond it where its buttons need more room.
 */
@Composable
public fun DialogButtons(
  primary: DialogAction,
  modifier: Modifier = Modifier,
  cancel: DialogAction? = null,
  secondary: List<DialogAction> = emptyList(),
  onEscape: () -> Unit = cancel?.onClick ?: primary.onClick,
  verticalArrangement: Arrangement.Vertical = Arrangement.Top,
  footerStart: (@Composable RowScope.() -> Unit)? = null,
  width: Dp = Dp.Unspecified,
  content: @Composable ColumnScope.() -> Unit,
) {
  val focus = remember { FocusRequester() }
  // the keys sound as the buttons they press
  val press = clicking(primary.onClick)
  val leave = clicking(onEscape)
  // the primary action can change while the dialog is open, so it is focused again
  LaunchedEffect(primary.label) { focus.requestFocus() }
  DialogBody(
    content = {
      ScrollingForm(verticalArrangement, LocalDialogDensity.current.margin, content)
    },
    footer = { Footer(primary, cancel, secondary, focus, footerStart) },
    width = width,
    modifier =
      modifier
        .onPreviewKeyEvent { event ->
          val escape = event.type == KeyEventType.KeyDown && event.key == Key.Escape
          if (escape) leave()
          escape
        }
        .onKeyEvent { event ->
          val enter =
            event.type == KeyEventType.KeyUp &&
              (event.key == Key.Enter || event.key == Key.NumPadEnter)
          if (enter) press()
          enter
        },
  )
}

@Composable
private fun Footer(
  primary: DialogAction,
  cancel: DialogAction?,
  secondary: List<DialogAction>,
  focus: FocusRequester,
  start: (@Composable RowScope.() -> Unit)?,
) {
  val scheme = MaterialTheme.colorScheme
  val density = LocalDialogDensity.current
  Column {
    // the color of the chrome sets the footer apart; a line does where both colors are one
    if (scheme.surfaceContainer == scheme.surface) {
      HorizontalDivider(color = scheme.outlineVariant)
    }
    Row(
      Modifier.fillMaxWidth()
        .background(scheme.surfaceContainer)
        // the buttons, not their rings, keep the margin of the dialog
        .padding(
          horizontal = density.margin - focusRingRoom(),
          vertical = density.footerPadding - focusRingRoom(),
        ),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      if (start != null) {
        // the options wrap below each other where the buttons leave them too little room
        FlowRow(
          Modifier.weight(1f).padding(start = focusRingRoom()),
          horizontalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.m),
          verticalArrangement = Arrangement.Center,
        ) {
          start()
        }
        Spacer(Modifier.width(MicropolisTheme.spacing.apart))
      } else {
        if (cancel != null) {
          SecondaryButton(cancel)
          Spacer(Modifier.width(MicropolisTheme.spacing.apart))
        }
        Spacer(Modifier.weight(1f))
      }
      val right = if (start != null && cancel != null) secondary + cancel else secondary
      right.forEach { action ->
        SecondaryButton(action)
        Spacer(Modifier.width(MicropolisTheme.spacing.s))
      }
      // the button is filled with the color of the ring, which therefore stands apart from it
      Button(
        clicking(primary.onClick),
        Modifier.buttonFocusRing().focusRequester(focus).heightIn(min = density.buttonHeight),
        shape = MicropolisTheme.shapes.button,
        colors =
          if (primary.destructive)
            ButtonDefaults.buttonColors(
              containerColor = MaterialTheme.colorScheme.error,
              contentColor = MaterialTheme.colorScheme.onError,
            )
          else ButtonDefaults.buttonColors(),
        contentPadding = density.buttonPadding,
      ) {
        Text(primary.label)
      }
    }
  }
}

/**
 * An outlined button on the card color, as in the mockups; a destructive one has the text and the
 * outline in the error color.
 */
@Composable
internal fun SecondaryButton(action: DialogAction) {
  val error = MaterialTheme.colorScheme.error
  val card = MaterialTheme.colorScheme.surfaceContainerLowest
  val density = LocalDialogDensity.current
  OutlinedButton(
    clicking(action.onClick),
    Modifier.buttonFocusRing().heightIn(min = density.buttonHeight),
    enabled = action.enabled,
    shape = MicropolisTheme.shapes.button,
    colors =
      if (action.destructive)
        ButtonDefaults.outlinedButtonColors(containerColor = card, contentColor = error)
      // the full text color, because the muted one made the button look disabled
      else
        ButtonDefaults.outlinedButtonColors(
          containerColor = card,
          contentColor = MaterialTheme.colorScheme.onSurface,
        ),
    border =
      if (action.destructive) BorderStroke(MicropolisTheme.sizes.divider, error)
      else ButtonDefaults.outlinedButtonBorder(),
    contentPadding = density.buttonPadding,
  ) {
    Text(action.label)
  }
}
