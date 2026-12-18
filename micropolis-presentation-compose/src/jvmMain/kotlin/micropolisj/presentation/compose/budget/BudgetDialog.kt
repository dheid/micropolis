package micropolisj.presentation.compose.budget

import androidx.compose.ui.awt.ComposeDialog
import java.awt.Window
import java.util.Locale
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.client.budget.BudgetForm
import micropolisj.presentation.compose.InterfaceScale
import micropolisj.presentation.compose.MicropolisTheme
import micropolisj.presentation.compose.formatGuiText
import micropolisj.presentation.compose.modalDialog
import micropolisj.presentation.compose.scaledSize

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
  val title = formatGuiText(Locale.getDefault(), "budgetdlg.title", emptyArray())
  val size = scaledSize(DIALOG_WIDTH, DIALOG_HEIGHT, zoom)
  val closing = { dialog: ComposeDialog ->
    form.model.cancel()
    dialog.dispose()
  }
  modalDialog(owner, title, size, closing) { dialog ->
      InterfaceScale(zoom) {
        MicropolisTheme(theme) {
          BudgetScreen(form.model, form.options, form.balance, onClose = dialog::dispose)
        }
      }
    }
    .isVisible = true
}
