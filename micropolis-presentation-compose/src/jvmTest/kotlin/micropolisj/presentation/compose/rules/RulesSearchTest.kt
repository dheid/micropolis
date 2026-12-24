package micropolisj.presentation.compose.rules

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.isSelected
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.v2.runComposeUiTest
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** The search over the titles and hints of all groups. */
@OptIn(ExperimentalTestApi::class)
class RulesSearchTest {
  @Test
  fun countsTheHitsInAllGroups() = runComposeUiTest {
    showRules()

    onNodeWithContentDescription("Search All Rules").performTextInput("fire")

    onNodeWithText("8 Rules Found").assertExists()
  }

  @Test
  fun countsASingleHitInTheSingular() = runComposeUiTest {
    showRules()

    onNodeWithContentDescription("Search All Rules").performTextInput("woods")

    onNodeWithText("1 Rule Found").assertExists()
  }

  @Test
  fun saysThatNothingWasFound() = runComposeUiTest {
    showRules()

    onNodeWithContentDescription("Search All Rules").performTextInput("xyzzy")

    onNodeWithText("No Rules Found").assertExists()
  }

  @Test
  fun showsTheHitsUnderTheNameOfTheirGroup() = runComposeUiTest {
    showRules()

    onNodeWithContentDescription("Search All Rules").performTextInput("fire")

    onAllNodesWithText("Disasters").assertCountEquals(2)
  }

  @Test
  fun choosesNoGroupWhileSearching() = runComposeUiTest {
    showRules()

    onNodeWithContentDescription("Search All Rules").performTextInput("fire")

    onAllNodes(isSelectable() and isSelected()).assertCountEquals(0)
  }

  @Test
  fun choosingAGroupClearsTheSearch() = runComposeUiTest {
    showRules()
    onNodeWithContentDescription("Search All Rules").performTextInput("fire")

    onNode(hasText("Growth") and isSelectable()).performClick()

    onNodeWithText("8 Rules Found").assertDoesNotExist()
  }

  @Test
  fun escapeClearsTheSearchFirst() = runComposeUiTest {
    val outcome = RulesOutcome()
    showRules(outcome)
    onNodeWithContentDescription("Search All Rules").performTextInput("fire")

    onNode(hasSetTextAction()).performKeyInput { pressKey(Key.Escape) }

    onNodeWithText("8 Rules Found").assertDoesNotExist()
  }

  @Test
  fun escapeDoesNotCancelWhileSearching() = runComposeUiTest {
    val outcome = RulesOutcome()
    showRules(outcome)
    onNodeWithContentDescription("Search All Rules").performTextInput("fire")

    onNode(hasSetTextAction()).performKeyInput { pressKey(Key.Escape) }

    assertThat(outcome.cancelled).isZero()
  }

  @Test
  fun escapeCancelsOnceTheSearchIsClear() = runComposeUiTest {
    val outcome = RulesOutcome()
    showRules(outcome)
    onNode(hasSetTextAction()).performKeyInput { pressKey(Key.Escape) }

    assertThat(outcome.cancelled).isEqualTo(1)
  }
}
