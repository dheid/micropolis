package micropolisj.presentation.compose.budget

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import java.util.Random
import micropolisj.gameplay.City
import micropolisj.gameplay.setting.GameMode
import micropolisj.presentation.client.budget.BudgetForm
import micropolisj.presentation.compose.LocalGuiLocale
import org.junit.jupiter.api.Test

private const val NEUTRAL = "Taxes and Growth: Neutral"

@OptIn(ExperimentalTestApi::class)
class BudgetTaxGrowthTest {
  private fun ComposeUiTest.show(mode: GameMode) {
    val city = City(Random(5L))
    city.settings.setMode(mode)
    city.settings.setGameLevel(0)
    city.budget.chooseCityTax(7)
    val form = BudgetForm.from(city.budget, city.budgetNumbers, city.settings)
    setContent {
      CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
        BudgetScreen(form.model, form.options, form.loan, onClose = {})
      }
    }
  }

  @Test
  fun followsTheTaxSlider() = runComposeUiTest {
    show(GameMode.MODERN)

    onNodeWithContentDescription("Tax Rate").performSemanticsAction(SemanticsActions.SetProgress) {
      it(12f)
    }

    onNodeWithText("Taxes and Growth: Hold Back Strongly").assertIsDisplayed()
  }

  @Test
  fun followsAnArrowKeyOnTheTaxSlider() = runComposeUiTest {
    show(GameMode.MODERN)
    onNodeWithContentDescription("Tax Rate").performSemanticsAction(SemanticsActions.RequestFocus)

    onNodeWithContentDescription("Tax Rate").performKeyInput { pressKey(Key.DirectionLeft) }

    onNodeWithText("Taxes and Growth: Draw Newcomers").assertIsDisplayed()
  }

  @Test
  fun isAnnouncedToScreenReaders() = runComposeUiTest {
    show(GameMode.MODERN)

    onNodeWithText(NEUTRAL)
      .assert(SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite))
  }

  @Test
  fun isLeftOutInTheClassicMode() = runComposeUiTest {
    show(GameMode.CLASSIC)

    onAllNodesWithText("Taxes and Growth", substring = true).assertCountEquals(0)
  }
}
