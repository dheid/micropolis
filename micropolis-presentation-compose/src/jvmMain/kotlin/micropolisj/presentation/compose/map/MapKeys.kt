package micropolisj.presentation.compose.map

import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusManager
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import java.util.Locale
import java.util.ResourceBundle
import micropolisj.presentation.client.keys.Shortcut
import micropolisj.presentation.client.map.MapCursor
import micropolisj.presentation.compose.matches

private val DIRECTIONS =
  mapOf("left" to (-1 to 0), "right" to (1 to 0), "up" to (0 to -1), "down" to (0 to 1))

/** A key of the GuiStrings with what it does to the keyboard cursor. */
private class CursorKey(
  val shortcut: Shortcut,
  val appliesTool: Boolean = false,
  val action: (MapCursor) -> Unit,
)

/**
 * The keys of the large map while it has the focus, as the shortcuts of the GuiStrings name them:
 * `main.cursor_*` and `main.cursor_screen_*` move the keyboard cursor, `main.apply_tool` uses the
 * tool there. Tab applies the tool too, so Ctrl+Tab moves the focus on instead.
 */
internal class MapKeys(locale: Locale) {
  private val strings = ResourceBundle.getBundle("strings.GuiStrings", locale)
  private val keys: List<CursorKey> =
    DIRECTIONS.flatMap { (way, direction) ->
      shortcuts("main.cursor_$way").map { shortcut ->
        CursorKey(shortcut) { it.move(direction.first, direction.second) }
      } +
        shortcuts("main.cursor_screen_$way").map { shortcut ->
          CursorKey(shortcut) { it.moveByScreen(direction.first, direction.second) }
        }
    } +
      shortcuts("main.apply_tool").map { shortcut ->
        CursorKey(shortcut, appliesTool = true) { it.apply() }
      }

  /**
   * Acts on [event] if it is one of the keys; whether it was, so that it is used up. Without
   * [applies] the keys that use the tool are left alone, as in photo mode.
   */
  fun handle(
    event: KeyEvent,
    cursor: MapCursor,
    focus: FocusManager,
    applies: Boolean = true,
  ): Boolean {
    if (event.type != KeyEventType.KeyDown) {
      return false
    }
    if (event.key == Key.Tab && event.isCtrlPressed) {
      focus.moveFocus(if (event.isShiftPressed) FocusDirection.Previous else FocusDirection.Next)
      return true
    }
    val key =
      keys.firstOrNull { it.shortcut.matches(event) && (applies || !it.appliesTool) }
        ?: return false
    key.action(cursor)
    return true
  }

  private fun shortcuts(name: String): List<Shortcut> =
    Shortcut.parseAll(strings.getString("$name.shortcut"))
}
