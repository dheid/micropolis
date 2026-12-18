package micropolisj.presentation.compose.status

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.gameplay.economy.BudgetView
import micropolisj.presentation.client.status.StatusBarModel
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.MicropolisTheme
import org.junit.jupiter.api.Test

private fun budget(change: Int): BudgetView =
  object : BudgetView {
    override fun getCityTax() = 0

    override fun getRoadEffect() = 0

    override fun getPoliceEffect() = 0

    override fun getFireEffect() = 0

    override fun getTotalFunds() = 0

    override fun getCashFlow() = change

    override fun getRoadPercent() = 0.0

    override fun getFirePercent() = 0.0

    override fun getPolicePercent() = 0.0
  }

@OptIn(ExperimentalTestApi::class)
class StatusBarCashFlowTest {
  private fun ComposeUiTest.show(change: Int) {
    val before = Locale.getDefault()
    Locale.setDefault(Locale.US)
    val model = StatusBarModel()
    model.showFunds(budget(change))
    Locale.setDefault(before)
    setContent {
      CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
        MicropolisTheme(InterfaceTheme.LIGHT) { StatusBarScreen(model, {}, {}) }
      }
    }
  }

  @Test
  fun marksAGainWithAnArrowUpAndSaysIt() = runComposeUiTest {
    show(100)

    onNodeWithContentDescription("Gain of the Funds in the Last Year: +$100")
      .assertTextEquals("Last year", "▲ +$100")
  }

  @Test
  fun marksALossWithAnArrowDownAndSaysIt() = runComposeUiTest {
    show(-100)

    onNodeWithContentDescription("Loss of the Funds in the Last Year: −$100")
      .assertTextEquals("Last year", "▼ −$100")
  }
}
