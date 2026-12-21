package micropolisj.presentation.compose.budget

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private fun loan(canBorrow: Boolean = true, canRepay: Boolean = true) =
  LoanItems(
    "Loan",
    listOf(
      LoanLine("Debt", "§2,000"),
      LoanLine("Available credit", "§8,000"),
      LoanLine("Interest this year (10% a year)", "§35"),
    ),
    "Borrow §1,000",
    "Repay §1,000",
    canBorrow,
    canRepay,
  )

@OptIn(ExperimentalTestApi::class)
class BudgetLoanTest {
  private val events = mutableListOf<String>()

  private fun ComposeUiTest.show(loan: LoanItems?) = setContent {
    BudgetContent(
      texts = TEXTS,
      taxRate = 7,
      taxRevenue = "§1,234",
      onTaxRate = {},
      funds = listOf(FundItem("Transport Fund", 50, "§100", "§90")),
      onFund = { _, _ -> },
      balance = BALANCE,
      autoBudget = false,
      onAutoBudget = {},
      paused = false,
      onPaused = {},
      onReset = {},
      onApply = {},
      onCancel = {},
      loan = loan,
      onBorrow = { events.add("borrow") },
      onRepay = { events.add("repay") },
    )
  }

  @Test
  fun showsTheTitleAndTheThreeLines() = runComposeUiTest {
    show(loan())

    listOf("Loan", "Debt", "§2,000", "Available credit", "§8,000", "§35").forEach {
      onNodeWithText(it).assertIsDisplayed()
    }
  }

  @Test
  fun showsNoSectionWithoutALoan() = runComposeUiTest {
    show(null)

    onNodeWithText("Loan").assertDoesNotExist()
  }

  @Test
  fun borrowingCallsTheAction() = runComposeUiTest {
    show(loan())

    onNodeWithText("Borrow §1,000").performClick()

    assertThat(events).containsExactly("borrow")
  }

  @Test
  fun repayingCallsTheAction() = runComposeUiTest {
    show(loan())

    onNodeWithText("Repay §1,000").performClick()

    assertThat(events).containsExactly("repay")
  }

  @Test
  fun bothButtonsWorkWhileTheyCan() = runComposeUiTest {
    show(loan())

    onNodeWithText("Borrow §1,000").assertIsEnabled()
    onNodeWithText("Repay §1,000").assertIsEnabled()
  }

  @Test
  fun borrowingIsDisabledWithoutCredit() = runComposeUiTest {
    show(loan(canBorrow = false))

    onNodeWithText("Borrow §1,000").assertIsNotEnabled()
  }

  @Test
  fun repayingIsDisabledWithoutDebtOrFunds() = runComposeUiTest {
    show(loan(canRepay = false))

    onNodeWithText("Repay §1,000").assertIsNotEnabled()
  }
}
