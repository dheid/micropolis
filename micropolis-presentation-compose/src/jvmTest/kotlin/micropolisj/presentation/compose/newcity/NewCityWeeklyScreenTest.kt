package micropolisj.presentation.compose.newcity

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Random
import java.util.concurrent.CompletableFuture
import micropolisj.gameplay.City
import micropolisj.gameplay.setting.GameMode
import micropolisj.presentation.client.newcity.GeneratedMaps
import micropolisj.presentation.client.newcity.NewCityActions
import micropolisj.presentation.client.newcity.NewCityChooser
import org.junit.jupiter.api.Test

private const val WEEK = "Week 3 of 2027"
private const val WAIT = 10_000L

/** Choosing the map of the week in the "new city" dialog and leaving it again. */
@OptIn(ExperimentalTestApi::class)
class NewCityWeeklyScreenTest {
  private fun ComposeUiTest.open() {
    val chooser =
      NewCityChooser(
        GeneratedMaps({ City(Random(1)) }, { GameMode.MODERN }, { _, _ -> }, { 1L }),
        0,
        true,
      ) {}
    val done = CompletableFuture.completedFuture(true)
    val parts =
      NewCityParts(
        chooser,
        true,
        NewCityActions({}, {}, {}, { done }, {}),
        NewCityTutorial(false, emptyList(), 0),
        emptyList(),
        { done },
        { false },
        weeklyOffer(),
        challengeOffer(),
      ) {
        0
      }
    setContent { NewCityScreen(parts) }
  }

  private fun ComposeUiTest.press(label: String) =
    onNode(hasText(label) and hasClickAction()).performClick()

  private fun ComposeUiTest.chooseTheWeek() {
    press("Map of the Week")
    waitUntil(timeoutMillis = WAIT) {
      onAllNodes(hasText(WEEK, substring = true)).fetchSemanticsNodes().isNotEmpty()
    }
  }

  @Test
  fun showsTheSentenceOfTheWeek() = runComposeUiTest {
    open()

    chooseTheWeek()

    onNodeWithText(WEEK, substring = true).assertExists()
  }

  @Test
  fun keepsTheFocusOnTheButtonThatLeadsBack() = runComposeUiTest {
    open()

    chooseTheWeek()

    onNode(hasText("Back to New Maps") and hasClickAction()).assertIsFocused()
  }

  @Test
  fun bringsBackTheMapShownBefore() = runComposeUiTest {
    open()
    chooseTheWeek()

    press("Back to New Maps")

    onNodeWithText("Map 1").assertExists()
  }

  @Test
  fun bringsBackTheDifficultyShownBefore() = runComposeUiTest {
    open()
    chooseTheWeek()

    press("Back to New Maps")

    onNodeWithText("Easy").assertIsSelected()
  }

  @Test
  fun leavesTheWeekWhenTheNewMapIsChosenInTheList() = runComposeUiTest {
    open()
    chooseTheWeek()

    press("New Map")
    mainClock.advanceTimeBy(DOUBLE_CLICK_WAIT)

    onNodeWithText("Map 1").assertExists()
  }
}
