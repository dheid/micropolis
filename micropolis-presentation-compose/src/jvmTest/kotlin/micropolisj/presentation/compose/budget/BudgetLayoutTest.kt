package micropolisj.presentation.compose.budget

import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.v2.runComposeUiTest
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.compose.MicropolisTheme
import micropolisj.presentation.compose.micropolisColorScheme
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** The sections of the budget are set apart evenly, and the check boxes from their labels. */
@OptIn(ExperimentalTestApi::class)
class BudgetLayoutTest {
  private fun ComposeUiTest.show() = setContent {
    MicropolisTheme(InterfaceTheme.LIGHT) {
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
        paused = true,
        onPaused = {},
        onReset = {},
        onApply = {},
        onCancel = {},
      )
    }
  }

  private fun ComposeUiTest.bounds(text: String, unmerged: Boolean = false) =
    onNodeWithText(text, useUnmergedTree = unmerged).fetchSemanticsNode().boundsInRoot

  /** The room between the heading [heading] and the first line [below] it. */
  private fun ComposeUiTest.gap(heading: String, below: String) =
    bounds(below).top - bounds(heading).bottom

  @Test
  fun keepsTheSameRoomBelowEveryHeading() = runComposeUiTest {
    show()

    assertThat(
        listOf(
            gap("Taxes", "Annual Receipts"),
            gap("Funding", "Department"),
            gap("Cash Flow", "Period Ending"),
          )
          .distinct()
      )
      .hasSize(1)
  }

  @Test
  fun setsTheClosingCashOnABandOfItsOwn() = runComposeUiTest {
    show()

    val name = bounds("Closing Cash")
    val pixel =
      onRoot().captureToImage().toPixelMap()[(name.left - 2).toInt(), name.center.y.toInt()]
    assertThat(pixel).isEqualTo(micropolisColorScheme(InterfaceTheme.LIGHT).surfaceContainer)
  }

  @Test
  fun keepsRoomBetweenACheckBoxAndItsLabel() = runComposeUiTest {
    show()

    // the box takes 24 dp with its own margin; 8 dp of room follow it
    val label = bounds("Auto Budget", unmerged = true).left - bounds("Auto Budget").left
    assertThat(label).isGreaterThanOrEqualTo(32 * density.density)
  }
}
