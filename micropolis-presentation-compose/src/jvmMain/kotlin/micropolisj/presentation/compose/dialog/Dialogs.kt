package micropolisj.presentation.compose.dialog

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isSpecified
import androidx.compose.ui.window.DialogWindow
import androidx.compose.ui.window.FrameWindowScope
import androidx.compose.ui.window.rememberDialogState
import java.awt.EventQueue
import kotlin.math.ceil
import micropolisj.presentation.client.setting.ScreenArea
import micropolisj.presentation.compose.window.usableArea

// the title bar of the system, which the window of a dialog adds to its content
private val TITLE_BAR = 32.dp

/**
 * Draws every open dialog of [host] as a modal window of its own on top of the game. It is called
 * in the content of the game window, which so owns the dialogs, because a modal dialog without an
 * owner blocks no window. Each window cannot be resized by the player and takes the size of its
 * content, no larger than [screen], and follows it when the content grows or shrinks. [focused]
 * learns which of them have the focus. The content is drawn at the interface size by the dialog
 * itself.
 */
@Composable
public fun FrameWindowScope.Dialogs(
  host: DialogHost,
  screen: DpSize,
  focused: @Composable (key: Any) -> Unit,
) {
  host.dialogs().forEach { dialog ->
    key(dialog) {
      // unspecified: Compose packs the window to the preferred size of its content
      DialogWindow(
        onCloseRequest = dialog::closeRequested,
        state = rememberDialogState(size = DpSize.Unspecified),
        title = dialog.title,
        // the window follows its content (pack); a size the player drags it to would leave the
        // content half drawn
        resizable = false,
      ) {
        focused(dialog)
        // the window as an AWT window, because no class depends on the AWT host of Compose
        val frame: java.awt.Window = window
        var preferred by remember { mutableStateOf(IntSize.Zero) }
        val density = LocalDensity.current.density
        val fit = remember(frame) { ContentFit(frame) }
        var room by remember { mutableStateOf(IntSize.Zero) }
        // later, because Compose may be packing the window itself while the content is measured
        KeepFitted(preferred, room, density) {
          EventQueue.invokeLater { fit(preferred, density) }
        }
        // as large as the window lets it, which shows whether the title bar took a part of the room
        Box(Modifier.fillMaxSize().onSizeChanged { room = it }) {
          DialogFrame(screen, onPreferredSize = { preferred = it }) { dialog.Content() }
        }
      }
    }
  }
}

/**
 * Sizes [frame] to the measured content size, plus its borders and title bar. `Window.pack` asks
 * Compose for its intrinsic size, which counts a text that wraps in a row (the version line of the
 * About dialog) as one line, so the window came out too short and cut off its buttons.
 */
private class ContentFit(private val frame: java.awt.Window) {
  operator fun invoke(content: IntSize, density: Float) {
    if (content == IntSize.Zero) return
    // only a window that is not shown yet, because packing a visible one shows it cut off meanwhile
    if (!frame.isDisplayable) frame.pack()
    val insets = frame.insets
    frame.setSize(
      ceil(content.width / density).toInt() + insets.left + insets.right,
      ceil(content.height / density).toInt() + insets.top + insets.bottom,
    )
    keepOnScreen()
  }

  /** A window grows to the right and down, which can take its buttons off the screen. */
  private fun keepOnScreen() {
    // a window that is not shown yet has no place
    if (!frame.isShowing) return
    val now = ScreenArea(frame.x, frame.y, frame.width, frame.height)
    val shown = usableArea(frame.graphicsConfiguration).keepInside(now)
    if (shown != now) frame.setLocation(shown.x(), shown.y())
  }
}

/**
 * The content of a dialog window at the size it wants, but no larger than [screen] less the title
 * bar where the screen is known; [onPreferredSize] learns that size whenever it changes, also when
 * the window is still smaller, so that the window can follow it.
 */
@Composable
internal fun DialogFrame(
  screen: DpSize,
  onPreferredSize: (IntSize) -> Unit,
  content: @Composable () -> Unit,
) {
  val known = screen.isSpecified
  Box(
    Modifier.wrapContentSize(Alignment.TopStart, unbounded = true)
      .sizeIn(
        maxWidth = if (known) screen.width else Dp.Infinity,
        maxHeight = if (known) screen.height - TITLE_BAR else Dp.Infinity,
      )
      .onSizeChanged(onPreferredSize)
  ) {
    content()
  }
}
