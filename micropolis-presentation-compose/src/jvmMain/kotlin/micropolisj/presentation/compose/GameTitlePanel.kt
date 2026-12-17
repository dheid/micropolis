package micropolisj.presentation.compose

import androidx.compose.ui.awt.ComposePanel
import micropolisj.foundation.setting.InterfaceTheme

/**
 * A Swing panel that draws the [GameTitle] in the colors of [theme] ([MicropolisTheme]). Java
 * cannot build the composable lambda that `setContent` takes, so this function creates the panel
 * for the Swing windows. [zoom] is the interface size on top of the display scale (see
 * [InterfaceScale]).
 */
public fun gameTitlePanel(text: String, theme: InterfaceTheme, zoom: Float): ComposePanel {
  val panel = ComposePanel()
  panel.setContent { InterfaceScale(zoom) { MicropolisTheme(theme) { GameTitle(text) } } }
  forwardShortcuts(panel)
  return panel
}
