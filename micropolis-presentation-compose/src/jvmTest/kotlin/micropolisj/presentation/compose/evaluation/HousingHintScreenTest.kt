package micropolisj.presentation.compose.evaluation

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import java.util.Random
import micropolisj.gameplay.City
import micropolisj.gameplay.evaluation.CityProblem
import micropolisj.gameplay.evaluation.EvaluationView
import micropolisj.gameplay.setting.CityRule
import micropolisj.gameplay.setting.GameMode
import micropolisj.presentation.client.evaluation.EvaluationModel
import micropolisj.presentation.compose.LocalGuiLocale
import org.junit.jupiter.api.Test

private const val HINT = "Many people want to live here. Zone more residential land."

/** The hint of the housing shortage follows the rule while the evaluation is open. */
@OptIn(ExperimentalTestApi::class)
class HousingHintScreenTest {
  private val city = City(Random(1)).also { it.settings.setMode(GameMode.MODERN) }
  private val view =
    object : EvaluationView by city.evaluation {
      override fun getProblemOrder() = arrayOf(CityProblem.HOUSING)

      override fun getProblemVotes() = mapOf(CityProblem.HOUSING to 30)
    }
  private val model = EvaluationModel.create(view, city.settings, city.census)

  private fun switchRule(on: Boolean) = city.settings.switchRule(CityRule.HOUSING_FROM_DEMAND, on)

  private fun ComposeUiTest.show() = setContent {
    CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
      EvaluationScreen(model, city.cityEvents)
    }
  }

  @Test
  fun showsTheHintOnceTheRuleIsSwitchedOn() = runComposeUiTest {
    switchRule(on = false)
    show()

    switchRule(on = true)

    onNodeWithText(HINT).assertExists()
  }

  @Test
  fun dropsTheHintOnceTheRuleIsSwitchedOff() = runComposeUiTest {
    switchRule(on = true)
    show()

    switchRule(on = false)

    onNodeWithText(HINT).assertDoesNotExist()
  }
}
