package micropolisj.presentation.compose.minimap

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
import micropolisj.presentation.client.minimap.MiniMapModel

private val DIRECTIONS =
  mapOf("left" to (-1 to 0), "right" to (1 to 0), "up" to (0 to -1), "down" to (0 to 1))

/** A key of the map that moves its view: a step or a screen in a direction. */
private class PanKey(
  val stroke: KeyStroke,
  val directionX: Int,
  val directionY: Int,
  val screen: Boolean,
) {
  fun matches(event: KeyEvent): Boolean =
    event.key == Key(stroke.keyCode) &&
      event.isShiftPressed == has(InputEvent.SHIFT_DOWN_MASK) &&
      event.isCtrlPressed == has(InputEvent.CTRL_DOWN_MASK) &&
      event.isAltPressed == has(InputEvent.ALT_DOWN_MASK) &&
      event.isMetaPressed == has(InputEvent.META_DOWN_MASK)

  private fun has(mask: Int): Boolean = stroke.modifiers and mask != 0
}

/**
 * The keys that move the view of the main map while the small map has the focus, the same as for
 * the main map: the shortcuts of `main.pan_*` and `main.pan_screen_*` in the GuiStrings.
 */
internal class PanKeys(locale: Locale) {
  private val keys: List<PanKey> = DIRECTIONS.flatMap { (way, direction) ->
    listOf(false, true).flatMap { screen ->
      val name = if (screen) "main.pan_screen_$way" else "main.pan_$way"
      ResourceBundle.getBundle("strings.GuiStrings", locale)
        .getString("$name.shortcut")
        .split(',')
        .map {
          PanKey(KeyStroke.getKeyStroke(it.trim()), direction.first, direction.second, screen)
        }
    }
  }

  /** Moves the view of [model] if [event] is one of the keys; whether it was, so it is used up. */
  fun handle(event: KeyEvent, model: MiniMapModel): Boolean {
    val key = keys.firstOrNull { event.type == KeyEventType.KeyDown && it.matches(event) }
    key?.let { model.pan(it.directionX, it.directionY, it.screen) }
    return key != null
  }
}
