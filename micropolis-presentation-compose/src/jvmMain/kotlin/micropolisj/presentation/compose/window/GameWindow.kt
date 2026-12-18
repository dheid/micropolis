package micropolisj.presentation.compose.window

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.awt.ComposeWindow
import javax.swing.WindowConstants
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.client.keys.GameKeys
import micropolisj.presentation.compose.Appearance

/**
 * The main window of the game, a Compose [window] with all parts in one composition, in the colors
 * of [theme] at the interface size [zoom]. The keys that no composable uses go to the [GameKeys] of
 * the parts, then to the menu bar. Java cannot build the composable lambda that `setContent` takes,
 * so this class hosts it.
 */
public class GameWindow(theme: InterfaceTheme, zoom: Float) : Appearance {
  private var currentTheme by mutableStateOf(theme)
  private var currentZoom by mutableStateOf(zoom)
  private val menuBar = MenuBarState()

  /**
   * The window, which the game places, names, shows and closes, and which owns the dialogs; its
   * close button asks the game, which may keep it open to save the city.
   */
  public val window: ComposeWindow =
    ComposeWindow().apply { defaultCloseOperation = WindowConstants.DO_NOTHING_ON_CLOSE }

  /** Lays out the [parts], which need the window to exist before them. */
  @OptIn(ExperimentalComposeUiApi::class)
  public fun layOut(parts: GameWindowParts) {
    window.setContent(
      onKeyEvent = { parts.keys.handle(it) || menuBar.handle(it, parts.menu.menus()) }
    ) {
      GameWindowContent(parts, menuBar, currentTheme, currentZoom)
    }
  }

  override fun setAppearance(theme: InterfaceTheme, zoom: Float) {
    currentTheme = theme
    currentZoom = zoom
  }
}
