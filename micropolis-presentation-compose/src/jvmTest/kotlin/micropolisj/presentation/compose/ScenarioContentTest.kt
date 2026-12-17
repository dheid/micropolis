package micropolisj.presentation.compose

import androidx.compose.material3.Text
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.doubleClick
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.v2.runComposeUiTest
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private val ITEMS =
  listOf(
    ScenarioItem("Dullsville", "1900 · $1,000 · 30 Years", "Goal: metropolis.", "Dull briefing."),
    ScenarioItem("Bern", "1965 · $20,000 · 10 Years", "Goal: traffic.", "Bern briefing."),
    ScenarioItem("Tokyo", "1957 · $20,000 · 10 Years", "Goal: monster.", "Tokyo briefing."),
  )
private val TEXTS = ScenarioTexts("Scenarios", "Map Preview", "Start", "Cancel")

@OptIn(ExperimentalTestApi::class)
class ScenarioContentTest {
  private val started = mutableListOf<Int>()
  private val cancelled = mutableListOf<String>()

  private fun ComposeUiTest.show() = setContent {
    ScenarioContent(ITEMS, TEXTS, { started.add(it) }, { cancelled.add("cancel") }) {
      Text("map of ${ITEMS[it].title}")
    }
  }

  @Test
  fun showsTheFirstScenarioWhenItOpens() = runComposeUiTest {
    show()

    onNodeWithText("Dull briefing.").assertIsDisplayed()
  }

  @Test
  fun showsTheFactsAndTheGoalOfTheChosenScenario() = runComposeUiTest {
    show()

    onNodeWithText("1900 · $1,000 · 30 Years\nGoal: metropolis.").assertIsDisplayed()
  }

  @Test
  fun choosingAScenarioShowsItsDescriptionAndMap() = runComposeUiTest {
    show()

    onNodeWithText("Bern").performClick()

    onNodeWithText("Bern briefing.").assertIsDisplayed()
    onNodeWithText("map of Bern").assertIsDisplayed()
  }

  @Test
  fun arrowKeysMoveThroughTheList() = runComposeUiTest {
    show()

    onNodeWithContentDescription("Scenarios").performKeyInput {
      pressKey(Key.DirectionDown)
      pressKey(Key.DirectionDown)
    }

    onNodeWithText("Tokyo briefing.").assertIsDisplayed()
  }

  @Test
  fun theArrowKeysStopAtTheFirstScenario() = runComposeUiTest {
    show()

    onNodeWithContentDescription("Scenarios").performKeyInput { pressKey(Key.DirectionUp) }

    onNodeWithText("Dull briefing.").assertIsDisplayed()
  }

  @Test
  fun enterStartsTheChosenScenario() = runComposeUiTest {
    show()
    onNodeWithContentDescription("Scenarios").performKeyInput {
      pressKey(Key.DirectionDown)
      pressKey(Key.Enter)
    }

    assertThat(started).containsExactly(1)
  }

  @Test
  fun aDoubleClickStartsThatScenario() = runComposeUiTest {
    show()

    onNodeWithText("Tokyo").performTouchInput { doubleClick() }

    assertThat(started).containsExactly(2)
  }

  @Test
  fun theStartButtonStartsTheChosenScenario() = runComposeUiTest {
    show()
    onNodeWithText("Bern").performClick()

    onNodeWithText("Start").performClick()

    assertThat(started).containsExactly(1)
  }

  @Test
  fun escapeCancels() = runComposeUiTest {
    show()

    onNodeWithContentDescription("Scenarios").performKeyInput { pressKey(Key.Escape) }

    assertThat(cancelled).hasSize(1)
  }

  @Test
  fun theCancelButtonCancels() = runComposeUiTest {
    show()

    onNodeWithText("Cancel").performClick()

    assertThat(cancelled).hasSize(1)
  }

  @Test
  fun namesTheMapForScreenReaders() = runComposeUiTest {
    show()

    onNodeWithContentDescription("Map Preview").assertIsDisplayed()
  }
}
