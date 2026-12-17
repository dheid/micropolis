package micropolisj.presentation.compose

import androidx.compose.ui.awt.ComposePanel

/**
 * A Swing panel that draws the [GameTitle]. Java cannot build the composable lambda that
 * `setContent` takes, so this function creates the panel for the Swing windows.
 */
public fun gameTitlePanel(text: String): ComposePanel {
  val panel = ComposePanel()
  panel.setContent { GameTitle(text) }
  forwardShortcuts(panel)
  return panel
}
