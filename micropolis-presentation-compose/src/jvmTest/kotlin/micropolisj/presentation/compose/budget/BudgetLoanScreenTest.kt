package micropolisj.presentation.compose.budget

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import java.util.Random
import micropolisj.gameplay.City
import micropolisj.gameplay.setting.CityRule
import micropolisj.gameplay.setting.GameMode
import micropolisj.presentation.client.budget.BudgetForm
import micropolisj.presentation.client.text.GuiStrings
import micropolisj.presentation.compose.LocalGuiLocale
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val SEED = 5L

/** The loan section of the budget window on a real city: it appears, borrows and repays. */
@OptIn(ExperimentalTestApi::class)
class BudgetLoanScreenTest {
  private val city = City(Random(SEED))

  private fun modern(ruleOn: Boolean) {
    city.settings.setMode(GameMode.MODERN)
    city.settings.switchRule(CityRule.MUNICIPAL_LOAN, ruleOn)
  }

  private fun ComposeUiTest.show() = setContent {
    val form = BudgetForm.from(city.budget, city.budgetNumbers, city.settings)
    CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
      BudgetScreen(form.model, form.options, form.loan, onClose = {})
    }
  }

  private fun text(key: String): String = GuiStrings.STRINGS.getString(key)

  @Test
  fun appearsInAModernCityWithTheRuleOn() = runComposeUiTest {
    modern(ruleOn = true)
    show()

    onNodeWithText(text("budgetdlg.loan_section")).assertExists()
  }

  @Test
  fun staysAwayInAClassicCity() = runComposeUiTest {
    city.settings.setMode(GameMode.CLASSIC)
    show()

    onNodeWithText(text("budgetdlg.loan_section")).assertDoesNotExist()
  }

  @Test
  fun borrowsOneStepAtOnce() = runComposeUiTest {
    modern(ruleOn = true)
    show()

    onNodeWithText("Borrow $1,000").performClick()

    assertThat(city.budget.loan.debt).isEqualTo(1_000)
  }

  @Test
  fun enablesRepayingOnceThereIsDebt() = runComposeUiTest {
    modern(ruleOn = true)
    show()
    onNodeWithText("Repay $1,000").assertIsNotEnabled()

    onNodeWithText("Borrow $1,000").performClick()

    onNodeWithText("Repay $1,000").assertIsEnabled()
  }

  @Test
  fun repaysOneStep() = runComposeUiTest {
    modern(ruleOn = true)
    city.budget.loan.borrow(3_000)
    show()

    onNodeWithText("Repay $1,000").performClick()

    assertThat(city.budget.loan.debt).isEqualTo(2_000)
  }

  @Test
  fun keepsTheDebtWhenTheRatesAreReset() = runComposeUiTest {
    modern(ruleOn = true)
    show()
    onNodeWithText("Borrow $1,000").performClick()

    onNodeWithText(text("budgetdlg.reset")).performClick()

    assertThat(city.budget.loan.debt).isEqualTo(1_000)
  }

  @Test
  fun disablesBorrowingWithTheRuleOff() = runComposeUiTest {
    modern(ruleOn = true)
    city.budget.loan.borrow(2_000)
    modern(ruleOn = false)
    show()

    onNodeWithText("Borrow $1,000").assertIsNotEnabled()
  }
}
