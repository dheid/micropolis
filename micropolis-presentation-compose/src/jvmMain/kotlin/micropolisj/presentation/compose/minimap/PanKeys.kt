package micropolisj.presentation.compose.minimap

import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.type
import java.util.Locale
import java.util.ResourceBundle
import micropolisj.presentation.client.keys.Shortcut
import micropolisj.presentation.client.minimap.MiniMapModel
import micropolisj.presentation.compose.matches

private val DIRECTIONS =
  mapOf("left" to (-1 to 0), "right" to (1 to 0), "up" to (0 to -1), "down" to (0 to 1))

/** A key of the map that moves its view: a step or a screen in a direction. */
private class PanKey(
  val shortcut: Shortcut,
  val directionX: Int,
  val directionY: Int,
  val screen: Boolean,
)

/**
 * The keys that move the view of the main map while the small map has the focus, the same as for
 * the main map: the shortcuts of `main.pan_*` and `main.pan_screen_*` in the GuiStrings.
 */
internal class PanKeys(locale: Locale) {
  private val keys: List<PanKey> = DIRECTIONS.flatMap { (way, direction) ->
    listOf(false, true).flatMap { screen ->
      val name = if (screen) "main.pan_screen_$way" else "main.pan_$way"
      Shortcut.parseAll(
          ResourceBundle.getBundle("strings.GuiStrings", locale).getString("$name.shortcut")
        )
        .map { PanKey(it, direction.first, direction.second, screen) }
    }
  }

  /** Moves the view of [model] if [event] is one of the keys; whether it was, so it is used up. */
  fun handle(event: KeyEvent, model: MiniMapModel): Boolean {
    val key = keys.firstOrNull { event.type == KeyEventType.KeyDown && it.shortcut.matches(event) }
    key?.let { model.pan(it.directionX, it.directionY, it.screen) }
    return key != null
  }
}
