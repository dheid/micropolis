package micropolisj.presentation.compose.budget

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.v2.runComposeUiTest
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

internal val TEXTS =
  BudgetTexts(
    taxRateHeader = "Tax Rate",
    annualReceiptsHeader = "Annual Receipts",
    taxRevenue = "Tax Revenue",
    fundingLevelHeader = "Funding Level",
    requestedHeader = "Requested",
    allocationHeader = "Paid",
    reset = "Reset",
    apply = "Apply",
    cancel = "Cancel",
    autoBudget = "Auto Budget",
    pauseGame = "Pause Game",
  )

@OptIn(ExperimentalTestApi::class)
class BudgetContentTest {
  private val events = mutableListOf<String>()

  private fun ComposeUiTest.show() = setContent {
    BudgetContent(
      texts = TEXTS,
      taxRate = 7,
      taxRevenue = "§1,234",
      onTaxRate = { events.add("tax $it") },
      funds =
        listOf(
          FundItem("Transport Fund", 50, "§100", "§90"),
          FundItem("Police Fund", 100, "§200", "§200"),
        ),
      onFund = { index, percent -> events.add("fund $index $percent") },
      balance =
        listOf(
          BalanceColumnItem("Period Ending", listOf("Opening Cash", "Closing Cash")),
          BalanceColumnItem("Dec 1900", listOf("§5,000", "§6,000")),
        ),
      autoBudget = false,
      onAutoBudget = { events.add("auto $it") },
      paused = true,
      onPaused = { events.add("pause $it") },
      onReset = { events.add("reset") },
      onApply = { events.add("apply") },
      onCancel = { events.add("cancel") },
    )
  }

  private fun ComposeUiTest.setProgress(name: String, value: Float) {
    onNodeWithContentDescription(name).performSemanticsAction(SemanticsActions.SetProgress) {
      it(value)
    }
  }

  private fun ComposeUiTest.pressOnSlider(name: String, key: Key) {
    onNodeWithContentDescription(name).performSemanticsAction(SemanticsActions.RequestFocus)
    onNodeWithContentDescription(name).performKeyInput { pressKey(key) }
  }

  @Test
  fun reportsAChangedTaxRate() = runComposeUiTest {
    show()

    setProgress("Tax Rate", 12f)

    assertThat(events).containsExactly("tax 12")
  }

  @Test
  fun reportsAChangedFundingLevelWithItsService() = runComposeUiTest {
    show()

    setProgress("Police Fund", 40f)

    assertThat(events).containsExactly("fund 1 40")
  }

  @Test
  fun roundsTheFundingLevelToWholePercent() = runComposeUiTest {
    show()

    setProgress("Transport Fund", 40.6f)

    assertThat(events).containsExactly("fund 0 41")
  }

  @Test
  fun anArrowKeyStepsAFundingLevelByOnePercent() = runComposeUiTest {
    show()

    pressOnSlider("Transport Fund", Key.DirectionRight)

    assertThat(events).containsExactly("fund 0 51")
  }

  @Test
  fun anArrowKeyStepsTheTaxRateByOne() = runComposeUiTest {
    show()

    pressOnSlider("Tax Rate", Key.DirectionRight)

    assertThat(events).containsExactly("tax 8")
  }

  @Test
  fun showsTheValueOfAFundingLevelAsText() = runComposeUiTest {
    show()

    onNodeWithText("50%").assertIsDisplayed()
  }

  @Test
  fun showsTheRequestedAndPaidAmounts() = runComposeUiTest {
    show()

    onNodeWithText("§90").assertIsDisplayed()
  }

  @Test
  fun showsTheCellsOfTheBalanceTable() = runComposeUiTest {
    show()

    onNodeWithText("§6,000").assertIsDisplayed()
  }

  @Test
  fun applyReportsTheClick() = runComposeUiTest {
    show()

    onNodeWithText("Apply").performClick()

    assertThat(events).containsExactly("apply")
  }

  @Test
  fun focusesApply() = runComposeUiTest {
    show()

    onNodeWithText("Apply").assertIsFocused()
  }

  @Test
  fun enterAppliesFromASlider() = runComposeUiTest {
    show()

    pressOnSlider("Tax Rate", Key.Enter)

    assertThat(events).containsExactly("apply")
  }

  @Test
  fun escapeCancels() = runComposeUiTest {
    show()

    onNodeWithText("Apply").performKeyInput { pressKey(Key.Escape) }

    assertThat(events).containsExactly("cancel")
  }

  @Test
  fun cancelReportsTheClick() = runComposeUiTest {
    show()

    onNodeWithText("Cancel").performClick()

    assertThat(events).containsExactly("cancel")
  }

  @Test
  fun resetReportsTheClick() = runComposeUiTest {
    show()

    onNodeWithText("Reset").performClick()

    assertThat(events).containsExactly("reset")
  }

  @Test
  fun theLabelOfAnOptionSwitchesIt() = runComposeUiTest {
    show()

    onNodeWithText("Auto Budget").performClick()

    assertThat(events).containsExactly("auto true")
  }

  @Test
  fun showsAPausedGameAsSelected() = runComposeUiTest {
    show()

    onNodeWithText("Pause Game").performClick()

    assertThat(events).containsExactly("pause false")
  }
}
