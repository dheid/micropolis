package micropolisj.presentation.compose.newcity

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Optional
import java.util.Random
import java.util.concurrent.CompletableFuture
import micropolisj.gameplay.City
import micropolisj.gameplay.setting.GameMode
import micropolisj.presentation.client.newcity.GeneratedMaps
import micropolisj.presentation.client.newcity.NewCityActions
import micropolisj.presentation.client.newcity.NewCityChooser
import micropolisj.presentation.client.score.ScoreCategory
import micropolisj.presentation.client.score.challenge.ChallengeCode
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val TARGET = "at least 9,000 points"
private const val ENTER = "Enter a Challenge Code…"
private const val BACK = "Back to New Maps"
private const val WAIT = 10_000L

/** Taking up a challenge in the "new city" dialog and leaving it again. */
@OptIn(ExperimentalTestApi::class)
class NewCityChallengeScreenTest {
  private val played = mutableListOf<String>()

  private fun ComposeUiTest.open(
    answer: Optional<ChallengeCode> =
      Optional.of(ChallengeCode(7L, 1, GameMode.MODERN, ScoreCategory.AFTER_10_YEARS, 9000))
  ) {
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
        challengeOffer(onPlay = { played.add("challenge") }),
      ) {
        0
      }
    setContent { NewCityScreen(parts, askCode = { CompletableFuture.completedStage(answer) }) }
  }

  private fun ComposeUiTest.press(label: String) =
    onNode(hasText(label) and hasClickAction()).performClick()

  private fun ComposeUiTest.accept() {
    press(ENTER)
    waitUntil(timeoutMillis = WAIT) {
      onAllNodes(hasText(TARGET, substring = true)).fetchSemanticsNodes().isNotEmpty()
    }
  }

  @Test
  fun showsWhatIsToBeat() = runComposeUiTest {
    open()

    accept()

    onNodeWithText(TARGET, substring = true).assertExists()
  }

  @Test
  fun namesTheMapAsTheChallengeOfAFriend() = runComposeUiTest {
    open()

    accept()

    onNodeWithText("A Friend’s Challenge").assertExists()
  }

  @Test
  fun keepsTheFocusOnTheButtonThatLeadsBack() = runComposeUiTest {
    open()

    accept()

    onNode(hasText(BACK) and hasClickAction()).assertIsFocused()
  }

  @Test
  fun bringsBackTheMapShownBefore() = runComposeUiTest {
    open()
    accept()

    press(BACK)

    onNodeWithText("Map 1").assertExists()
  }

  @Test
  fun givesWayToTheMapOfTheWeek() = runComposeUiTest {
    open()
    accept()

    press("Map of the Week")
    waitUntil(timeoutMillis = WAIT) {
      onAllNodes(hasText("Week 3 of 2027", substring = true)).fetchSemanticsNodes().isNotEmpty()
    }

    onNodeWithText(TARGET, substring = true).assertDoesNotExist()
  }

  @Test
  fun keepsTheNewMapWhenNoCodeIsEntered() = runComposeUiTest {
    open(Optional.empty())

    press(ENTER)

    onNodeWithText("Map 1").assertExists()
  }

  @Test
  fun foundsTheCityOfTheChallenge() = runComposeUiTest {
    open()
    accept()

    press("Found City on This Map")

    assertThat(played).containsExactly("challenge")
  }
}
