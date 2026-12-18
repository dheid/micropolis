package micropolisj.presentation.compose.window

import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isAltPressed
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.key.utf16CodePoint
import micropolisj.presentation.client.keys.GameKeys
import micropolisj.presentation.client.keys.Shortcut
import micropolisj.presentation.compose.keyName

/**
 * Hands a key of the window that no composable used to the [GameKeys]; whether they used it. Keys
 * with the Meta key held down belong to the system.
 */
internal fun GameKeys.handle(event: KeyEvent): Boolean {
  if (event.isMetaPressed) {
    return false
  }
  val name = keyName(event.key) ?: return false
  return when (event.type) {
    KeyEventType.KeyDown -> {
      typedCharacter(event)?.let { typed(it) }
      pressed(Shortcut(name, event.isCtrlPressed, event.isShiftPressed, event.isAltPressed))
    }
    KeyEventType.KeyUp -> released(name)
    else -> false
  }
}

private fun typedCharacter(event: KeyEvent): Char? {
  val character = event.utf16CodePoint
  val typed = !event.isCtrlPressed && !event.isAltPressed && Character.isDefined(character)
  return if (typed && !Character.isISOControl(character)) character.toChar() else null
}
