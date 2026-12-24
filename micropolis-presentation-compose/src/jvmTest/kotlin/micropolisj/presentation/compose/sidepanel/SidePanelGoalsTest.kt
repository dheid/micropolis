package micropolisj.presentation.compose.sidepanel

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.v2.runComposeUiTest
import micropolisj.gameplay.goal.CityGoal
import micropolisj.gameplay.goal.GoalProgress
import micropolisj.gameplay.setting.GameMode
import micropolisj.presentation.compose.goal.GoalsHarness
import micropolisj.presentation.compose.goal.cardRow
import org.junit.jupiter.api.Test

/** The card of the chosen goals in the side panel. */
@OptIn(ExperimentalTestApi::class)
class SidePanelGoalsTest {
  private val harness = GoalsHarness()

  @Test
  fun hasNoCardWithoutAGoal() = runComposeUiTest {
    harness.show(this)

    onNodeWithTag("fold.side.goals").assertDoesNotExist()
  }

  @Test
  fun readsTheNameAndTheStateOfAGoalAsOne() = runComposeUiTest {
    harness.goals.restore(listOf(GoalProgress(CityGoal.BALANCED_BUDGET, 3, false, 0, false)))
    harness.show(this)

    cardRow("Balanced Budget").assert(hasText("3 of 10 years"))
  }

  @Test
  fun losesTheCardInTheClassicMode() = runComposeUiTest {
    harness.goals.choose(CityGoal.BIG_CITY)
    harness.show(this)
    runOnIdle { harness.city.settings.setMode(GameMode.CLASSIC) }

    onNodeWithTag("fold.side.goals").assertDoesNotExist()
  }

  @Test
  fun foldsTheGoalsAway() = runComposeUiTest {
    harness.goals.choose(CityGoal.BIG_CITY)
    harness.show(this)
    onNodeWithTag("fold.side.goals").performScrollTo().performClick()

    onNodeWithTag("goals").assertDoesNotExist()
  }
}
