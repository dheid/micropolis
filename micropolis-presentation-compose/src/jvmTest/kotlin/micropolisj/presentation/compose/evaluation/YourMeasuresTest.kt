package micropolisj.presentation.compose.evaluation

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import micropolisj.presentation.client.evaluation.CityMeasure
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val LINK = "Choose What Matters to You…"

/** The section of the player's measures at the top of the evaluation. */
@OptIn(ExperimentalTestApi::class)
class YourMeasuresTest {
  private val harness = MeasuresHarness()

  @Test
  fun withNothingChosenHasNoHeading() = runComposeUiTest {
    harness.show(this)

    onNodeWithText("Your Measures", ignoreCase = true).assertDoesNotExist()
  }

  @Test
  fun offersTheChoiceWithNothingChosen() = runComposeUiTest {
    harness.show(this)

    onNodeWithText(LINK).assertExists()
  }

  @Test
  fun saysThatThereIsNoTrendYet() = runComposeUiTest {
    harness.chosen.choose(CityMeasure.TRAFFIC)
    harness.show(this)

    assertThat(measureRows()).containsExactly("Traffic 40 no trend yet")
  }

  @Test
  fun followsANewChoiceWhileShown() = runComposeUiTest {
    harness.show(this)

    harness.chosen.choose(CityMeasure.CRIME)

    assertThat(measureRows()).containsExactly("Crime 30 no trend yet")
  }

  @Test
  fun aClickOnTheLinkAsksForTheChoice() = runComposeUiTest {
    harness.show(this)

    onNodeWithText(LINK).performClick()

    assertThat(harness.chosenCalls).isEqualTo(1)
  }

  @Test
  fun theEnterKeyOnTheLinkAsksForTheChoice() = runComposeUiTest {
    harness.show(this)
    onNodeWithText(LINK).requestFocus()

    onNodeWithText(LINK).performKeyInput { pressKey(Key.Enter) }

    assertThat(harness.chosenCalls).isEqualTo(1)
  }
}
