package micropolisj.presentation.compose.window

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.awt.ComposeWindow
import androidx.compose.ui.awt.awtEventOrNull
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.window.FrameWindowScope
import javax.swing.SwingUtilities
import javax.swing.WindowConstants
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.client.keys.GameKeys
import micropolisj.presentation.compose.Appearance

/**
 * The main window of the game, a Compose [window] with all parts in one composition, in the colors
 * of [theme] at the interface size [zoom]. The keys that no composable uses go to the [GameKeys] of
 * the parts, then to the key bindings of the window ([passToSwing]). Java cannot build the
 * composable lambda that `setContent` takes, so this class hosts it.
 */
public class GameWindow(theme: InterfaceTheme, zoom: Float) : Appearance {
  private var currentTheme by mutableStateOf(theme)
  private var currentZoom by mutableStateOf(zoom)

  /**
   * The window, which the game places, names, shows and closes, and which owns the dialogs; its
   * close button asks the game, which may keep it open to save the city.
   */
  public val window: ComposeWindow =
    ComposeWindow().apply { defaultCloseOperation = WindowConstants.DO_NOTHING_ON_CLOSE }

  private val scope =
    object : FrameWindowScope {
      override val window: ComposeWindow
        get() = this@GameWindow.window
    }

  /** Lays out the [parts], which need the window to exist before them. */
  @OptIn(ExperimentalComposeUiApi::class)
  public fun layOut(parts: GameWindowParts) {
    window.setContent(onKeyEvent = { parts.keys.handle(it) || passToSwing(it) }) {
      scope.GameMenuBar(parts.menu)
      GameWindowContent(parts, currentTheme, currentZoom)
    }
  }

  override fun setAppearance(theme: InterfaceTheme, zoom: Float) {
    currentTheme = theme
    currentZoom = zoom
  }
}

/**
 * Lets a key that no composable used reach the key bindings and the menu of the window; whether one
 * of them used it.
 */
private fun passToSwing(event: KeyEvent): Boolean =
  event.awtEventOrNull?.let { SwingUtilities.processKeyBindings(it) } ?: false
