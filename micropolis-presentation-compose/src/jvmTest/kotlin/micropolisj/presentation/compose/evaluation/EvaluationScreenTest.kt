package micropolisj.presentation.compose.evaluation

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import java.util.Random
import micropolisj.gameplay.City
import micropolisj.presentation.client.evaluation.CityMeasure
import micropolisj.presentation.client.evaluation.EvaluationModel
import micropolisj.presentation.client.text.GuiStrings
import micropolisj.presentation.compose.LocalGuiLocale
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

@OptIn(ExperimentalTestApi::class)
class EvaluationScreenTest {
  private val city = City(Random(1))
  private val model = EvaluationModel(city.evaluation) { city.settings.options.gameLevel() }

  private fun androidx.compose.ui.test.ComposeUiTest.show() {
    setContent {
      CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
        EvaluationScreen(model, city.cityEvents)
      }
    }
  }

  @Test
  fun showsThePublicOpinionHeading() = runComposeUiTest {
    show()

    onNodeWithText(GuiStrings.STRINGS.getString("public-opinion")).assertExists()
  }

  @Test
  fun showsTheStatisticsHeading() = runComposeUiTest {
    show()

    onNodeWithText(GuiStrings.STRINGS.getString("statistics-head")).assertExists()
  }

  @Test
  fun showsThePopulationOfTheCity() = runComposeUiTest {
    show()

    assertThat(onAllNodesWithText(model.populationText).fetchSemanticsNodes()).isNotEmpty()
  }

  @Test
  fun leavesTheGameLevelToTheStatusBar() = runComposeUiTest {
    show()

    onNodeWithText(GuiStrings.STRINGS.getString("stats-game-level")).assertDoesNotExist()
  }

  @Test
  fun showsEachChosenMeasureWithItsTrendWord() = runComposeUiTest {
    val harness = MeasuresHarness()
    harness.chosen.choose(CityMeasure.CRIME)
    harness.chosen.choose(CityMeasure.TRAFFIC)
    harness.aYearLater(crimeThen = 30, trafficThen = 40)
    harness.aYearLater(crimeThen = 35, trafficThen = 20)
    harness.show(this)

    assertThat(measureRows()).containsExactly("Crime 35 worse", "Traffic 20 better")
  }
}
