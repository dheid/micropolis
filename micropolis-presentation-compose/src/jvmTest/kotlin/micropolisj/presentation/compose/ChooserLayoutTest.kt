package micropolisj.presentation.compose

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private val SCENARIOS = listOf(ScenarioItem("Dullsville", "1900", "Goal: metropolis.", "Dull."))
private val SAMPLES = listOf(SampleCityItem("Bruce", "Bruce description."))

/**
 * The scenario and sample city dialogs name their list with a heading and give the map the width of
 * its column, so that it never reaches past it.
 */
@OptIn(ExperimentalTestApi::class)
class ChooserLayoutTest {
  @Test
  fun namesTheListOfScenarios() = runComposeUiTest {
    setContent {
      ScenarioContent(
        SCENARIOS,
        ScenarioTexts("Scenarios", "Map Preview", "Start", "Cancel"),
        {},
        {},
      ) {}
    }

    onNodeWithText("Scenarios").assertExists()
  }

  @Test
  fun namesTheListOfSampleCities() = runComposeUiTest {
    setContent {
      SampleCityContent(
        SAMPLES,
        SampleCityTexts("Sample Cities", "Map Preview", "Open", "Cancel"),
        {},
        {},
      ) {}
    }

    onNodeWithText("Sample Cities").assertExists()
  }

  @Test
  fun givesTheScenarioMapAHeight() = runComposeUiTest {
    setContent {
      ScenarioContent(
        SCENARIOS,
        ScenarioTexts("Scenarios", "Map Preview", "Start", "Cancel"),
        {},
        {},
      ) {
        Box(Modifier.fillMaxSize())
      }
    }

    val map = onNodeWithContentDescription("Map Preview").getBoundsInRoot()

    assertThat(map.bottom - map.top).isGreaterThan(100.dp)
  }

  @Test
  fun givesTheSampleCityMapAHeight() = runComposeUiTest {
    setContent {
      SampleCityContent(
        SAMPLES,
        SampleCityTexts("Sample Cities", "Map Preview", "Open", "Cancel"),
        {},
        {},
      ) {
        Box(Modifier.fillMaxSize())
      }
    }

    val map = onNodeWithContentDescription("Map Preview").getBoundsInRoot()

    assertThat(map.bottom - map.top).isGreaterThan(100.dp)
  }
}
