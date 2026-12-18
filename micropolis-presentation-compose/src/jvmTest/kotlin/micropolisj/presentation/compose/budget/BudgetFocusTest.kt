package micropolisj.presentation.compose.budget

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import micropolisj.presentation.compose.showsFocusRing
import micropolisj.presentation.compose.showsFocusRingAbove
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** The sliders and check boxes of the budget show where the focus is. */
@OptIn(ExperimentalTestApi::class)
class BudgetFocusTest {
  private fun ComposeUiTest.show() = setContent {
    BudgetContent(
      texts = TEXTS,
      taxRate = 7,
      taxRevenue = "§1,234",
      onTaxRate = {},
      funds = listOf(FundItem("Transport Fund", 50, "§100", "§90")),
      onFund = { _, _ -> },
      balance = emptyList(),
      autoBudget = false,
      onAutoBudget = {},
      paused = false,
      onPaused = {},
      onReset = {},
      onApply = {},
      onCancel = {},
    )
  }

  @Test
  fun ringsTheTaxRateSlider() = runComposeUiTest {
    show()

    assertThat(showsFocusRingAbove(onNodeWithContentDescription("Tax Rate"))).isTrue()
  }

  @Test
  fun ringsAFundingSlider() = runComposeUiTest {
    show()

    assertThat(showsFocusRingAbove(onNodeWithContentDescription("Transport Fund"))).isTrue()
  }

  @Test
  fun ringsACheckBox() = runComposeUiTest {
    show()

    assertThat(onNodeWithText("Auto Budget").showsFocusRing()).isTrue()
  }
}
