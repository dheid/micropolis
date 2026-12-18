package micropolisj.presentation.compose.window

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.awt.ComposeWindow
import androidx.compose.ui.awt.awtEventOrNull
import androidx.compose.ui.input.key.KeyEvent
import javax.swing.SwingUtilities
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.compose.Appearance

/**
 * The main window of the game, a Compose [window] with all parts in one composition, in the colors
 * of [theme] at the interface size [zoom]. The keys that no composable uses reach the key bindings
 * and the menu of the window ([passToSwing]). Java cannot build the composable lambda that
 * `setContent` takes, so this class hosts it.
 */
public class GameWindow(theme: InterfaceTheme, zoom: Float) : Appearance {
  private var currentTheme by mutableStateOf(theme)
  private var currentZoom by mutableStateOf(zoom)

  /** The window, which the game places, names, shows and closes, and which owns the dialogs. */
  public val window: ComposeWindow = ComposeWindow()

  /** Lays out the [parts], which need the window to exist before them. */
  @OptIn(ExperimentalComposeUiApi::class)
  public fun layOut(parts: GameWindowParts) {
    window.setContent(onKeyEvent = ::passToSwing) {
      GameWindowContent(parts, currentTheme, currentZoom)
    }
  }

  override fun setAppearance(theme: InterfaceTheme, zoom: Float) {
    currentTheme = theme
    currentZoom = zoom
  }
}

/**
 * Lets a key that no composable used reach the key bindings and the menu of the window, plain keys
 * too, such as zooming with Plus and Minus; whether one of them used it.
 */
private fun passToSwing(event: KeyEvent): Boolean =
  event.awtEventOrNull?.let { SwingUtilities.processKeyBindings(it) } ?: false
