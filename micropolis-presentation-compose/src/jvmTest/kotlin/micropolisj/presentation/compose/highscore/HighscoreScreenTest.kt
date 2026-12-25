package micropolisj.presentation.compose.highscore

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import java.util.Optional
import micropolisj.presentation.client.score.ScoreCategory
import micropolisj.presentation.client.score.listing.HighscoreModel
import micropolisj.presentation.client.score.listing.RunningCity
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

@OptIn(ExperimentalTestApi::class)
class HighscoreScreenTest {
  private val tenYears = board(ScoreCategory.AFTER_10_YEARS)
  private val race = board(ScoreCategory.RACE_TO_10_000)

  @BeforeEach
  fun english() {
    Locale.setDefault(Locale.US)
  }

  private fun ComposeUiTest.show(model: HighscoreModel) = setContent {
    HighscoreScreen(model, KEEPS) {}
  }

  private fun twoBoards() =
    highscores(result(tenYears, OWN_RUN, 700), result(race, 2, 90, "Racetown"))

  @Test
  fun saysWhichRowIsThisCity() = runComposeUiTest {
    show(highscores(result(tenYears, OWN_RUN, 700), result(tenYears, 2, 900)))

    onNodeWithText("This city", useUnmergedTree = true).assertIsDisplayed()
  }

  @Test
  fun readsARowAsOneSentence() = runComposeUiTest {
    show(twoBoards())

    onNodeWithContentDescription("Place 1: 700 points, City 5, Dec 25, 2026, this city")
      .assertIsDisplayed()
  }

  @Test
  fun showsTheRowsOfAnotherCategoryOnceChosen() = runComposeUiTest {
    show(twoBoards())

    onNodeWithContentDescription("Category: After 10 Years").performClick()
    onNodeWithText("Race to 10,000 Residents").performClick()

    onNodeWithContentDescription("Racetown", substring = true).assertIsDisplayed()
  }

  @Test
  fun tellsHowAResultGetsIntoAnEmptyList() = runComposeUiTest {
    show(highscores())

    onNodeWithText("Results appear here", substring = true).assertIsDisplayed()
  }

  @Test
  fun showsNoTableForAnEmptyList() = runComposeUiTest {
    show(highscores())

    onNodeWithText("Rank").assertDoesNotExist()
  }

  @Test
  fun saysNothingOfAnEmptyListWhileItIsRead() = runComposeUiTest {
    show(HighscoreModel(runningCity(), Optional.empty()))

    onNodeWithText("Results appear here", substring = true).assertDoesNotExist()
  }

  @Test
  fun saysThatACityWithoutRunEntersNoList() = runComposeUiTest {
    show(highscores(city = RunningCity(Optional.empty(), Optional.empty())))

    onNodeWithText("enters no list", substring = true).assertIsDisplayed()
  }

  @Test
  fun scrollsToTheRowOfThisCity() = runComposeUiTest {
    show(highscores(*manyResults()))

    onNodeWithText("This city", useUnmergedTree = true).assertIsDisplayed()
  }

  @Test
  fun offersNoControlForAChoiceWithOneOption() = runComposeUiTest {
    show(twoBoards())

    onNodeWithContentDescription("Difficulty: Medium").assertHasNoClickAction()
  }

  @Test
  fun startsWithTheFocusOnClose() = runComposeUiTest {
    show(twoBoards())

    onNode(isFocused()).assert(hasText("Close"))
  }
}
