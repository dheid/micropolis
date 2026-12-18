package micropolisj.presentation.compose.dialog

import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.coerceAtMost
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogWindow
import androidx.compose.ui.window.rememberDialogState

// the title bar of the system, which the size of a dialog window includes
private const val TITLE_BAR = 32

/**
 * Draws every open dialog of [host] as a modal window of its own on top of the game, at the
 * interface size [zoom] and no larger than [screen]; [focused] learns which of them have the focus.
 */
@Composable
public fun Dialogs(
  host: DialogHost,
  zoom: Float,
  screen: DpSize,
  focused: @Composable (key: Any) -> Unit,
) {
  host.dialogs().forEach { dialog ->
    key(dialog) {
      DialogWindow(
        onCloseRequest = dialog::closeRequested,
        state = rememberDialogState(size = windowSize(dialog.size, zoom, screen)),
        title = dialog.title,
      ) {
        focused(dialog)
        dialog.Content()
      }
    }
  }
}

/**
 * The size of the window of a dialog whose content is [size] large at the interface size [zoom],
 * with the title bar, but no larger than [screen] where it is known.
 */
internal fun windowSize(size: DialogSize, zoom: Float, screen: DpSize): DpSize {
  val width = (size.width * zoom).dp
  val height = (size.height * zoom + TITLE_BAR).dp
  if (screen == DpSize.Unspecified) {
    return DpSize(width, height)
  }
  return DpSize(width.coerceAtMost(screen.width), height.coerceAtMost(screen.height))
}
