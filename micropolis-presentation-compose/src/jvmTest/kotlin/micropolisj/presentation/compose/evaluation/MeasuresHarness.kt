package micropolisj.presentation.compose.evaluation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.unit.dp
import java.util.Locale
import java.util.Random
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.gameplay.City
import micropolisj.gameplay.simulation.SimulationTime
import micropolisj.gameplay.view.CityAverages
import micropolisj.presentation.client.evaluation.ChosenMeasures
import micropolisj.presentation.client.evaluation.EvaluationModel
import micropolisj.presentation.client.evaluation.MeasureSection
import micropolisj.presentation.client.evaluation.MeasuredCity
import micropolisj.presentation.client.setting.FakePreferenceStore
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.MicropolisTheme
import micropolisj.presentation.compose.sidepanel.SIDE_PANEL_WIDTH

private const val YEAR = 48

/** A city whose averages a test sets, evaluated a year apart, with the player's measures. */
@OptIn(ExperimentalTestApi::class)
internal class MeasuresHarness {
  val city = City(Random(1))
  val chosen = ChosenMeasures(FakePreferenceStore())
  var crime = 30
  var traffic = 40
  var chosenCalls = 0
  private var year = 0
  private val real = city.simulation.time()
  private val time =
    object : SimulationTime by real {
      override fun getCityTime() = year * YEAR
    }
  private val averages =
    object : CityAverages by city.evaluation.averages {
      override fun getCrimeAverage() = crime

      override fun getTrafficAverage() = traffic
    }
  val section: MeasureSection =
    MeasureSection.forCity(
      chosen,
      MeasuredCity(time, city.evaluation, averages, city.budget, city.cityEvents),
    )

  /** A year later the city is evaluated with these averages. */
  fun aYearLater(crimeThen: Int, trafficThen: Int) {
    year++
    crime = crimeThen
    traffic = trafficThen
    city.evaluation.cityEvaluation()
  }

  fun show(test: ComposeUiTest, theme: InterfaceTheme = InterfaceTheme.LIGHT) = test.setContent {
    MicropolisTheme(theme) {
      CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
        Box(Modifier.width(SIDE_PANEL_WIDTH.dp)) {
          EvaluationScreen(
            EvaluationModel(city.evaluation) { 1 },
            city.cityEvents,
            ShownMeasures(section) { chosenCalls++ },
          )
        }
      }
    }
  }
}

/** What each row of the chosen measures says, its parts joined by spaces. */
@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.measureRows(): List<String> =
  onAllNodesWithTag("measure.row").fetchSemanticsNodes().map { row ->
    row.config[SemanticsProperties.Text].joinToString(" ") { it.text }
  }

/** The check box of the measure called [name]. */
@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.measureBox(name: String) = onNode(isToggleable() and hasText(name))
