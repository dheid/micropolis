package micropolisj.presentation.compose.map

import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusManager
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isAltPressed
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import java.awt.event.InputEvent
import java.util.Locale
import java.util.ResourceBundle
import javax.swing.KeyStroke
import micropolisj.presentation.client.map.MapCursor

private val DIRECTIONS =
  mapOf("left" to (-1 to 0), "right" to (1 to 0), "up" to (0 to -1), "down" to (0 to 1))

/** A key of the GuiStrings with what it does to the keyboard cursor. */
private class CursorKey(val stroke: KeyStroke, val action: (MapCursor) -> Unit) {
  fun matches(event: KeyEvent): Boolean =
    event.key == Key(stroke.keyCode) &&
      event.isShiftPressed == has(InputEvent.SHIFT_DOWN_MASK) &&
      event.isCtrlPressed == has(InputEvent.CTRL_DOWN_MASK) &&
      event.isAltPressed == has(InputEvent.ALT_DOWN_MASK) &&
      event.isMetaPressed == has(InputEvent.META_DOWN_MASK)

  private fun has(mask: Int): Boolean = stroke.modifiers and mask != 0
}

/**
 * The keys of the large map while it has the focus, as the shortcuts of the GuiStrings name them:
 * `main.cursor_*` and `main.cursor_screen_*` move the keyboard cursor, `main.apply_tool` uses the
 * tool there. Tab applies the tool too, so Ctrl+Tab moves the focus on instead.
 */
internal class MapKeys(locale: Locale) {
  private val strings = ResourceBundle.getBundle("strings.GuiStrings", locale)
  private val keys: List<CursorKey> =
    DIRECTIONS.flatMap { (way, direction) ->
      strokes("main.cursor_$way").map { stroke ->
        CursorKey(stroke) { it.move(direction.first, direction.second) }
      } +
        strokes("main.cursor_screen_$way").map { stroke ->
          CursorKey(stroke) { it.moveByScreen(direction.first, direction.second) }
        }
    } + strokes("main.apply_tool").map { stroke -> CursorKey(stroke) { it.apply() } }

  /** Acts on [event] if it is one of the keys; whether it was, so that it is used up. */
  fun handle(event: KeyEvent, cursor: MapCursor, focus: FocusManager): Boolean {
    if (event.type != KeyEventType.KeyDown) {
      return false
    }
    if (event.key == Key.Tab && event.isCtrlPressed) {
      focus.moveFocus(if (event.isShiftPressed) FocusDirection.Previous else FocusDirection.Next)
      return true
    }
    val key = keys.firstOrNull { it.matches(event) } ?: return false
    key.action(cursor)
    return true
  }

  private fun strokes(name: String): List<KeyStroke> =
    strings.getString("$name.shortcut").split(',').map { KeyStroke.getKeyStroke(it.trim()) }
}
