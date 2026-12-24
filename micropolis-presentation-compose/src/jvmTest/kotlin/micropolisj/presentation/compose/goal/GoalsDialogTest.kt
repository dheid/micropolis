package micropolisj.presentation.compose.goal

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import micropolisj.gameplay.goal.CityGoal
import micropolisj.gameplay.goal.GoalProgress
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** The dialog of the goals, with the side panel beside it that shows what was chosen. */
@OptIn(ExperimentalTestApi::class)
class GoalsDialogTest {
  private val harness = GoalsHarness()

  @Test
  fun checkingAGoalAddsItsRowToTheSidePanel() = runComposeUiTest {
    harness.show(this)
    checkBox("Big City").performClick()

    cardRow("Big City").assertExists()
  }

  @Test
  fun uncheckingTheLastGoalRemovesTheCard() = runComposeUiTest {
    harness.goals.choose(CityGoal.BIG_CITY)
    harness.show(this)
    checkBox("Big City").performClick()

    onNodeWithTag("fold.side.goals").assertDoesNotExist()
  }

  @Test
  fun ticksAChosenGoal() = runComposeUiTest {
    harness.goals.choose(CityGoal.RECOVERY)
    harness.show(this)

    checkBox("Comeback").assertIsOn()
  }

  @Test
  fun readsWhatAGoalTakesWithItsName() = runComposeUiTest {
    harness.show(this)

    checkBox("Full Treasury").assert(hasText("The city has at least $100,000 and no debt."))
  }

  @Test
  fun warnsThatAnUncheckedGoalForgetsItsProgress() = runComposeUiTest {
    harness.show(this)

    onNodeWithText("forgets its progress", substring = true).assertExists()
  }

  @Test
  fun theSpaceBarChecksAGoal() = runComposeUiTest {
    harness.show(this)
    checkBox("Big City").requestFocus()
    checkBox("Big City").performKeyInput { pressKey(Key.Spacebar) }

    assertThat(harness.goals.progress()).containsExactly(GoalProgress.begin(CityGoal.BIG_CITY))
  }

  @Test
  fun escapeCloses() = runComposeUiTest {
    harness.show(this)
    onRoot().performKeyInput { pressKey(Key.Escape) }

    assertThat(harness.closed).isEqualTo(1)
  }
}
