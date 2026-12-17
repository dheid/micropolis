package micropolisj.presentation.compose

import androidx.compose.ui.awt.ComposePanel
import micropolisj.foundation.setting.InterfaceTheme

/**
 * A Swing panel that draws the [GameTitle] in the colors of [theme] ([MicropolisTheme]). Java
 * cannot build the composable lambda that `setContent` takes, so this function creates the panel
 * for the Swing windows.
 */
public fun gameTitlePanel(text: String, theme: InterfaceTheme): ComposePanel {
  val panel = ComposePanel()
  panel.setContent { MicropolisTheme(theme) { GameTitle(text) } }
  forwardShortcuts(panel)
  return panel
}
