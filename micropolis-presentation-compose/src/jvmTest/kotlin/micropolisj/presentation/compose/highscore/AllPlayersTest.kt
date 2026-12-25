package micropolisj.presentation.compose.highscore

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import java.util.Locale
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

/** The view of all players in the window of the highscores. */
@OptIn(ExperimentalTestApi::class)
class AllPlayersTest {
  private val players = AllPlayers()

  @BeforeEach
  fun english() {
    Locale.setDefault(Locale.US)
  }

  @Test
  fun isNotThereInAGameWithoutOnlineLists() = runComposeUiTest {
    setContent { HighscoreScreen(highscores(), KEEPS) {} }

    onNodeWithText("All Players").assertDoesNotExist()
  }

  @Test
  fun asksNothingWhileMyResultsAreShown() = runComposeUiTest {
    showBothViews(players)
    waitForIdle()

    assertThat(players.lists.requests).isEmpty()
  }

  @Test
  fun staysAtItsChoicesWhenAListArrivesInASmallWindow() =
    runDesktopComposeUiTest(width = 700, height = 300) {
      showAllPlayers(players, withOwnRow())

      onNodeWithText("All Players").assertIsDisplayed()
    }

  @Test
  fun saysWhatIsSentBeforeTheOptIn() = runComposeUiTest {
    players.on = false

    showAllPlayers(players)

    onNodeWithText("Nothing else about you is sent", substring = true).assertIsDisplayed()
  }

  @Test
  fun asksAfterTheButtonOfTheOptIn() = runComposeUiTest {
    players.on = false
    showAllPlayers(players)

    onNodeWithText("Show Online Lists").performClick()
    waitForIdle()

    assertThat(players.lists.requests).hasSize(1)
  }

  @Test
  fun showsTheOwnRowAmongItsNeighbors() = runComposeUiTest {
    showAllPlayers(players, withOwnRow())

    onNodeWithContentDescription("Place 812: You, 500", substring = true)
      .performScrollTo()
      .assertIsDisplayed()
  }

  @Test
  fun showsAResultThatIsNotPublished() = runComposeUiTest {
    showAllPlayers(players, withoutPublication())

    onNodeWithContentDescription("You (not published), 500", substring = true).assertExists()
  }

  @Test
  fun saysThatNobodyIsInTheList() = runComposeUiTest {
    showAllPlayers(players, nobody())

    onNodeWithText("Nobody is in this list yet.").assertIsDisplayed()
  }

  @Test
  fun saysWhatIsShownWithoutAConnection() = runComposeUiTest {
    showAllPlayers(players, offline())

    onNodeWithText("The server could not be reached.", substring = true).assertIsDisplayed()
  }

  @Test
  fun letsGoOfTheListsWithTheWindow() = runComposeUiTest {
    var shown by mutableStateOf(true)
    setContent {
      if (shown) HighscoreScreen(highscores(), KEEPS, online = players.model) {}
    }
    waitForIdle()

    shown = false
    waitForIdle()

    assertThat(players.lists.ends).containsExactly("close")
  }
}
