package micropolisj.presentation.compose.budget

import java.util.concurrent.CompletionStage
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.client.budget.BudgetForm
import micropolisj.presentation.compose.Themed
import micropolisj.presentation.compose.dialog.DialogHost
import micropolisj.presentation.compose.dialog.DialogSize
import micropolisj.presentation.compose.dialogTitle

internal val DIALOG_SIZE = DialogSize(680, 600)

/**
 * Shows the budget dialog of [host] in the colors of [theme] at the interface size [zoom]. Closing
 * the window leaves like Escape: the changes of the rates are taken back. Completes once the dialog
 * is closed.
 */
public fun showBudgetDialog(
  host: DialogHost,
  form: BudgetForm,
  theme: InterfaceTheme,
  zoom: Float,
): CompletionStage<Unit> =
  host
    .open<Unit>(
      dialogTitle("budgetdlg.title"),
      DIALOG_SIZE,
      closing = {
        form.model.cancel()
        answer(Unit)
      },
    ) { answer ->
      Themed(theme, zoom) {
        BudgetScreen(form.model, form.options, form.balance, onClose = { answer(Unit) })
      }
    }
    .answered
