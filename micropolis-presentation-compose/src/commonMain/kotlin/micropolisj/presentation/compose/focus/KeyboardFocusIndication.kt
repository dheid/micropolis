package micropolisj.presentation.compose.focus

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput

/** Whether the focus ring shows; true where no [KeyboardFocusIndication] decides it. */
public val LocalShowsFocusRing: ProvidableCompositionLocal<Boolean> = compositionLocalOf { true }

/**
 * Shows the focus rings of [content] only while the keyboard is used: from a key press to the next
 * press of a mouse button or a touch, so that a window that just opened or a click leaves no ring,
 * while keyboard users always see where the focus is (WCAG 2.2, 2.4.7). Compose's own input mode
 * cannot tell this, because it starts as keyboard in every new window.
 */
@Composable
public fun KeyboardFocusIndication(content: @Composable () -> Unit) {
  var keyboard by remember { mutableStateOf(false) }
  Box(
    Modifier.onPreviewKeyEvent {
        keyboard = true
        false
      }
      .pointerInput(Unit) {
        awaitPointerEventScope {
          while (true) {
            if (awaitPointerEvent(PointerEventPass.Initial).type == PointerEventType.Press) {
              keyboard = false
            }
          }
        }
      },
    propagateMinConstraints = true,
  ) {
    CompositionLocalProvider(LocalShowsFocusRing provides keyboard, content = content)
  }
}
