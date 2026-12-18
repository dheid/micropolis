package micropolisj.presentation.compose.budget

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.compose.Themed
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** The budget form fits the window of its dialog. */
@OptIn(ExperimentalTestApi::class)
class BudgetContentSizeTest {
  @Test
  fun fitsItsDialog() = runComposeUiTest {
    val rows = List(BALANCE_ROWS) { "Row $it" }
    setContent {
      Themed(InterfaceTheme.LIGHT, 1f) {
        Box(Modifier.size(DIALOG_SIZE.width.dp, TALL.dp)) {
          BudgetContent(
            texts = TEXTS,
            taxRate = 7,
            taxRevenue = "§1,234",
            onTaxRate = {},
            funds = List(FUNDS) { FundItem("Fund $it", 100, "§1", "§1") },
            onFund = { _, _ -> },
            balance = listOf(BalanceColumnItem("Period Ending", rows)),
            autoBudget = false,
            onAutoBudget = {},
            paused = false,
            onPaused = {},
            onReset = {},
            onApply = {},
            onCancel = {},
          )
        }
      }
    }

    assertThat(onNodeWithText("Apply").getUnclippedBoundsInRoot().bottom)
      .isLessThanOrEqualTo(DIALOG_SIZE.height.dp)
  }

  private companion object {
    const val FUNDS = 3
    const val BALANCE_ROWS = 5
    const val TALL = 700
  }
}
