package micropolisj.presentation.compose.budget

import androidx.compose.ui.awt.ComposePanel
import java.awt.Dimension
import java.awt.Window
import java.awt.event.WindowAdapter
import java.awt.event.WindowEvent
import java.util.Locale
import javax.swing.JDialog
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.client.budget.BudgetForm
import micropolisj.presentation.compose.InterfaceScale
import micropolisj.presentation.compose.MicropolisTheme
import micropolisj.presentation.compose.formatGuiText
import micropolisj.presentation.compose.forwardShortcuts

private const val DIALOG_WIDTH = 680
private const val DIALOG_HEIGHT = 520

/**
 * Shows the modal budget dialog of [owner] in the colors of [theme] at the interface size [zoom].
 * Closing the window leaves like Escape: the changes of the rates are taken back.
 */
public fun showBudgetDialog(
  owner: Window,
  form: BudgetForm,
  theme: InterfaceTheme,
  zoom: Float,
) {
  val dialog = JDialog(owner)
  dialog.title = formatGuiText(Locale.getDefault(), "budgetdlg.title", emptyArray())
  dialog.isModal = true
  val panel = ComposePanel()
  panel.setContent {
    InterfaceScale(zoom) {
      MicropolisTheme(theme) {
        BudgetScreen(form.model, form.options, form.balance, onClose = dialog::dispose)
      }
    }
  }
  forwardShortcuts(panel)
  panel.preferredSize = Dimension((DIALOG_WIDTH * zoom).toInt(), (DIALOG_HEIGHT * zoom).toInt())
  dialog.contentPane.add(panel)
  dialog.pack()
  dialog.setLocationRelativeTo(owner)
  dialog.defaultCloseOperation = JDialog.DO_NOTHING_ON_CLOSE
  dialog.addWindowListener(
    object : WindowAdapter() {
      override fun windowClosing(event: WindowEvent) {
        form.model.cancel()
        dialog.dispose()
      }
    }
  )
  dialog.isVisible = true
}
