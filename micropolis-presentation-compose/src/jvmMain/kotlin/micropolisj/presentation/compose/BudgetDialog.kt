package micropolisj.presentation.compose

import androidx.compose.ui.awt.ComposePanel
import java.awt.Dimension
import java.awt.Window
import java.awt.event.WindowAdapter
import java.awt.event.WindowEvent
import java.util.Locale
import javax.swing.JDialog
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.client.budget.BalanceTable
import micropolisj.presentation.client.budget.BudgetModel
import micropolisj.presentation.client.budget.BudgetOptionsModel

private const val DIALOG_WIDTH = 680
private const val DIALOG_HEIGHT = 520

/**
 * The modal budget dialog of [owner] in the colors of [theme] at the interface size [zoom]. Closing
 * the window leaves like Escape: the changes of the rates are taken back.
 */
public fun budgetDialog(
  owner: Window,
  model: BudgetModel,
  options: BudgetOptionsModel,
  balance: BalanceTable,
  theme: InterfaceTheme,
  zoom: Float,
): JDialog {
  val dialog = JDialog(owner)
  dialog.title = formatGuiText(Locale.getDefault(), "budgetdlg.title", emptyArray())
  dialog.isModal = true
  val panel = ComposePanel()
  panel.setContent {
    InterfaceScale(zoom) {
      MicropolisTheme(theme) { BudgetScreen(model, options, balance, onClose = dialog::dispose) }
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
        model.cancel()
        dialog.dispose()
      }
    }
  )
  return dialog
}
