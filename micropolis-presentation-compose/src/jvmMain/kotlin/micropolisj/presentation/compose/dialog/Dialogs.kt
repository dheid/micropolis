package micropolisj.presentation.compose.dialog

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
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
import java.awt.Insets
import java.awt.event.ComponentAdapter
import java.awt.event.ComponentEvent
import kotlin.math.ceil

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
        // later, because Compose may be packing the window itself while the content is measured
        LaunchedEffect(preferred, density) { EventQueue.invokeLater { fit(preferred, density) } }
        // the system adds its title bar only after the window is shown, so it is fitted again then
        DisposableEffect(fit) {
          val refit =
            object : ComponentAdapter() {
              override fun componentResized(event: ComponentEvent) {
                if (fit.bordersChanged()) EventQueue.invokeLater { fit(preferred, density) }
              }
            }
          frame.addComponentListener(refit)
          onDispose { frame.removeComponentListener(refit) }
        }
        DialogFrame(screen, onPreferredSize = { preferred = it }) { dialog.Content() }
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
  private var fittedInsets: Insets? = null

  /** Whether the borders of the window are no longer those it was last sized for. */
  fun bordersChanged(): Boolean = fittedInsets != null && fittedInsets != frame.insets

  operator fun invoke(content: IntSize, density: Float) {
    if (content == IntSize.Zero) return
    frame.pack()
    val insets = frame.insets
    fittedInsets = insets
    frame.setSize(
      ceil(content.width / density).toInt() + insets.left + insets.right,
      ceil(content.height / density).toInt() + insets.top + insets.bottom,
    )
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
