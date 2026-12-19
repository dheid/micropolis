package micropolisj.presentation.compose

import androidx.compose.material3.Text
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import micropolisj.presentation.compose.about.AboutContent
import micropolisj.presentation.compose.about.SAMPLE_TEXTS
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** The lists, tabs and buttons of the dialogs show where the focus is. */
@OptIn(ExperimentalTestApi::class)
class ContentFocusTest {
  private fun ComposeUiTest.showCities() = setContent {
    SampleCityContent(
      listOf(SampleCityItem("Bruce", "Bruce description.")),
      SampleCityTexts("Sample cities", "Map Preview", "Open", "Cancel"),
      {},
      {},
    ) {
      Text("map")
    }
  }

  private fun ComposeUiTest.showScenarios() = setContent {
    ScenarioContent(
      listOf(ScenarioItem("Bern", "1965", "Goal: traffic.", "Bern briefing.")),
      ScenarioTexts("Scenarios", "Map Preview", "Start", "Cancel"),
      {},
      {},
    ) {
      Text("map")
    }
  }

  private fun ComposeUiTest.showAbout() = setContent {
    AboutContent(SAMPLE_TEXTS, "report", { true }, {}, {})
  }

  @Test
  fun ringsTheListOfSampleCities() = runComposeUiTest {
    showCities()

    assertThat(onNodeWithContentDescription("Sample cities").showsFocusRing()).isTrue()
  }

  @Test
  fun ringsTheListOfScenarios() = runComposeUiTest {
    showScenarios()

    assertThat(onNodeWithContentDescription("Scenarios").showsFocusRing()).isTrue()
  }

  @Test
  fun ringsATab() = runComposeUiTest {
    showAbout()

    assertThat(onNodeWithText("Credits").showsFocusRing()).isTrue()
  }

  @Test
  fun ringsALink() = runComposeUiTest {
    showAbout()

    assertThat(onNodeWithContentDescription("Manual (Opens in Browser)").showsFocusRing()).isTrue()
  }

  @Test
  fun ringsTheCopyButton() = runComposeUiTest {
    showAbout()

    assertThat(showsFocusRingAround(onNodeWithText("Copy Version Info"))).isTrue()
  }
}
