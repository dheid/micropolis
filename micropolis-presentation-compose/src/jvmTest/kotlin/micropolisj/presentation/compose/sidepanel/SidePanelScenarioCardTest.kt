package micropolisj.presentation.compose.sidepanel

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Optional
import micropolisj.gameplay.scenario.CityStanding
import micropolisj.gameplay.setting.GameMode
import org.junit.jupiter.api.Test

/** The card of the running scenario in the side panel. */
@OptIn(ExperimentalTestApi::class)
class SidePanelScenarioCardTest {
  private val harness = ScenarioCardHarness()

  @Test
  fun showsTheValueOfToday() = runComposeUiTest {
    harness.show(this)

    onNodeWithText("Average Crime: 120", substring = true).assertExists()
  }

  @Test
  fun showsTheTimeLeft() = runComposeUiTest {
    harness.show(this)

    onNodeWithText("3 years left", substring = true).assertExists()
  }

  @Test
  fun hasNoCardInFreePlay() = runComposeUiTest {
    harness.scenario = Optional.empty()
    harness.show(this)

    onNodeWithTag("fold.side.scenario").assertDoesNotExist()
  }

  @Test
  fun losesTheCardAsSoonAsTheCityBecomesClassic() = runComposeUiTest {
    harness.show(this)
    runOnIdle { harness.city.settings.setMode(GameMode.CLASSIC) }

    onNodeWithTag("fold.side.scenario").assertDoesNotExist()
  }

  @Test
  fun showsTheCardInTheClassicModeAsSoonAsThePlayerAsksForTheGoal() = runComposeUiTest {
    harness.city.settings.setMode(GameMode.CLASSIC)
    harness.show(this)
    runOnIdle { harness.display.showInClassic(true) }

    onNodeWithTag("fold.side.scenario").assertExists()
  }

  @Test
  fun readsTheCardAsOneSentence() = runComposeUiTest {
    harness.show(this)

    onNodeWithTag("scenario")
      .assertContentDescriptionEquals(
        "Goal: bring the crime under control, Average Crime: 120, Needed: fewer than 60," +
          " 3 years left."
      )
  }

  @Test
  fun saysInWordsThatTheGoalIsReachedToday() = runComposeUiTest {
    harness.standing = CityStanding(2, 400, 10, 50)
    harness.show(this)

    onNodeWithText("Goal reached today", substring = true).assertExists()
  }

  @Test
  fun foldsTheCardAway() = runComposeUiTest {
    harness.show(this)
    onNodeWithTag("fold.side.scenario").performScrollTo().performClick()

    onNodeWithTag("scenario").assertDoesNotExist()
  }
}
