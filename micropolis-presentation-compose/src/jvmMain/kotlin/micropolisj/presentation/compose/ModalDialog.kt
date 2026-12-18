package micropolisj.presentation.compose

import androidx.compose.runtime.Composable
import androidx.compose.ui.awt.ComposeDialog
import java.awt.Component
import java.awt.Dialog
import java.awt.Dimension
import java.awt.Window
import java.awt.event.WindowAdapter
import java.awt.event.WindowEvent
import javax.swing.WindowConstants

/** The window that holds [component] (or is it), or `null` for one outside any window. */
internal fun windowOf(component: Component): Window? =
  generateSequence(component) { it.parent }.filterIsInstance<Window>().firstOrNull()

/**
 * A modal dialog of [owner] titled [title] that shows [content] at the size [size], centered on
 * [owner], not yet visible. Closing the window calls [onClosing] instead of hiding it, so that a
 * dialog decides itself whether it may close; [content] gets the dialog to close it.
 */
internal fun modalDialog(
  owner: Window?,
  title: String,
  size: Dimension,
  onClosing: (ComposeDialog) -> Unit = ComposeDialog::dispose,
  content: @Composable (ComposeDialog) -> Unit,
): ComposeDialog {
  val dialog = ComposeDialog(owner, Dialog.ModalityType.APPLICATION_MODAL)
  dialog.title = title
  dialog.defaultCloseOperation = WindowConstants.DO_NOTHING_ON_CLOSE
  dialog.addWindowListener(
    object : WindowAdapter() {
      override fun windowClosing(event: WindowEvent) {
        onClosing(dialog)
      }
    }
  )
  dialog.setContent { content(dialog) }
  dialog.contentPane.preferredSize = size
  dialog.pack()
  dialog.setLocationRelativeTo(owner)
  return dialog
}

/** The size [width] x [height] in dp at the interface size [zoom], in pixels. */
internal fun scaledSize(width: Int, height: Int, zoom: Float): Dimension =
  Dimension((width * zoom).toInt(), (height * zoom).toInt())
