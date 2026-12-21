package micropolisj.presentation.compose.evaluation

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import java.util.Random
import micropolisj.gameplay.City
import micropolisj.presentation.client.evaluation.EvaluationModel
import micropolisj.presentation.client.evaluation.TripShare
import micropolisj.presentation.client.text.GuiStrings
import micropolisj.presentation.compose.LocalGuiLocale
import org.junit.jupiter.api.Test

/** The line of the evaluation with the share of the trips that arrive (#1275). */
@OptIn(ExperimentalTestApi::class)
class EvaluationTripsScreenTest {
  private val city = City(Random(1))
  private var modern = true
  private val label = GuiStrings.STRINGS.getString("stats-trips")

  private fun androidx.compose.ui.test.ComposeUiTest.show() {
    val trips = TripShare(FakeTrips(87, 80), { modern })
    val model = EvaluationModel(city.evaluation, { 0 }, trips)
    setContent {
      CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
        EvaluationScreen(model, city.cityEvents)
      }
    }
  }

  @Test
  fun showsTheLabelOfTheShare() = runComposeUiTest {
    show()

    onNodeWithText(label).assertExists()
  }

  @Test
  fun showsTheShareAndItsChange() = runComposeUiTest {
    show()

    onNodeWithText("87%").assertExists()
    onNodeWithText("+7").assertExists()
  }

  @Test
  fun namesLabelValueAndChangeForScreenReaders() = runComposeUiTest {
    show()

    val change = GuiStrings.STRINGS.getString("city-score-change")
    onNode(hasContentDescription("$label 87%, $change +7")).assertExists()
  }

  @Test
  fun leavesTheLineOutInTheClassicMode() = runComposeUiTest {
    modern = false
    show()

    onNodeWithText(label).assertDoesNotExist()
  }
}
