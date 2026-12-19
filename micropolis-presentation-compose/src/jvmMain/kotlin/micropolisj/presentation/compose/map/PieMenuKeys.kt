package micropolisj.presentation.compose.map

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import java.util.Locale
import java.util.ResourceBundle
import micropolisj.presentation.client.keys.Shortcut
import micropolisj.presentation.client.map.MapView
import micropolisj.presentation.client.pie.PieKeys
import micropolisj.presentation.client.pie.PieMenu
import micropolisj.presentation.compose.matches

/**
 * The keys of the pie menu on the map: the menu key (or Shift+F10) opens it in the middle, the
 * arrow keys walk around it, Enter or Space take the highlighted entry and Escape closes it.
 */
internal class PieMenuKeys(locale: Locale, private val menu: PieMenu) {
  private val openers: List<Shortcut> =
    Shortcut.parseAll(
      ResourceBundle.getBundle("strings.GuiStrings", locale).getString("main.pie_menu.shortcut")
    )
  private val keys = PieKeys(menu)

  fun handle(event: KeyEvent, view: MapView): Boolean {
    if (event.type != KeyEventType.KeyDown) {
      return false
    }
    if (menu.view().isPresent) {
      return walk(event.key)
    }
    if (openers.none { it.matches(event) }) {
      return false
    }
    keys.open(view.width / 2, view.height / 2)
    return true
  }

  private fun walk(key: Key): Boolean {
    when (key) {
      Key.DirectionLeft,
      Key.DirectionUp -> keys.turn(1)
      Key.DirectionRight,
      Key.DirectionDown -> keys.turn(-1)
      Key.Enter,
      Key.NumPadEnter,
      Key.Spacebar -> keys.take()
      Key.Escape -> menu.cancel()
      else -> return false
    }
    return true
  }
}
