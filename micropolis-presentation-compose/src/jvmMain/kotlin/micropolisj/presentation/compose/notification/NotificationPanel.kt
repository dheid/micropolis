package micropolisj.presentation.compose.notification

import androidx.compose.ui.awt.ComposePanel
import java.util.function.Supplier
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.client.notification.NotificationBoard
import micropolisj.presentation.compose.InterfaceScale
import micropolisj.presentation.compose.forwardShortcuts

/**
 * A Swing panel with the [NotificationScreen] of [board], for the side panel. [theme] is asked
 * whenever a notification opens; [zoom] is the interface size (see `InterfaceScale`). Java cannot
 * build the composable lambda that `setContent` takes, so this function hosts it.
 */
public fun notificationPanel(
  board: NotificationBoard,
  theme: Supplier<InterfaceTheme>,
  zoom: Float,
): ComposePanel {
  val panel = ComposePanel()
  panel.setContent { InterfaceScale(zoom) { NotificationScreen(board) { theme.get() } } }
  forwardShortcuts(panel)
  return panel
}
