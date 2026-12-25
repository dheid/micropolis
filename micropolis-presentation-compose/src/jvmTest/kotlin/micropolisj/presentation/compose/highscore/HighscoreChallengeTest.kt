package micropolisj.presentation.compose.highscore

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import java.util.Locale
import micropolisj.gameplay.run.RunStart
import micropolisj.presentation.client.score.RunOrigin
import micropolisj.presentation.client.score.ScoreCategory
import micropolisj.presentation.client.score.ScoreEntry
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

private const val COPIED = "Copied. Paste it into a message to your friend."
private const val BUTTON = "Challenge a Friend"

/** Passing a result of the list on to a friend. */
@OptIn(ExperimentalTestApi::class)
class HighscoreChallengeTest {
  private val copied = mutableListOf<String>()

  @BeforeEach
  fun english() {
    Locale.setDefault(Locale.US)
  }

  private fun playable(run: Long, value: Int) =
    ScoreEntry(
      run,
      board(ScoreCategory.AFTER_10_YEARS),
      value,
      LocalDate.of(2026, 12, 25),
      "City $run",
      listOf(value),
      RunOrigin(RunStart.NEW_MAP, 42L),
      null,
    )

  private fun ComposeUiTest.show(vararg results: ScoreEntry) = setContent {
    HighscoreScreen(highscores(*results), KEEPS, { copied.add(it) }) {}
  }

  private fun ComposeUiTest.challenge() = onNodeWithText(BUTTON).performScrollTo().performClick()

  @Test
  fun copiesTheCodeOfTheMarkedResult() = runComposeUiTest {
    show(playable(OWN_RUN, 700))

    challenge()

    assertThat(copied).singleElement().asString().contains("MPC1-")
  }

  @Test
  fun confirmsTheCopy() = runComposeUiTest {
    show(playable(OWN_RUN, 700))

    challenge()

    onNodeWithText(COPIED).performScrollTo().assertIsDisplayed()
  }

  @Test
  fun keepsTheConfirmationInSightWithTheButton() = runComposeUiTest {
    // too low for the story of the result, which scrolls no further than the button
    setContent {
      Box(Modifier.size(1100.dp, 360.dp)) {
        HighscoreScreen(highscores(playable(OWN_RUN, 700)), KEEPS, { copied.add(it) }) {}
      }
    }

    challenge()

    onNodeWithText(COPIED).assertIsDisplayed()
  }

  @Test
  fun keepsTheButtonInItsPlaceWhenConfirming() = runComposeUiTest {
    show(playable(OWN_RUN, 700))
    onNodeWithText(BUTTON).performScrollTo()
    val before = onNodeWithText(BUTTON).getUnclippedBoundsInRoot().top

    onNodeWithText(BUTTON).performClick()

    assertThat(onNodeWithText(BUTTON).getUnclippedBoundsInRoot().top).isEqualTo(before)
  }

  @Test
  fun comesBeforeTheButtonThatRemoves() = runComposeUiTest {
    show(playable(OWN_RUN, 700))
    onNodeWithText(BUTTON).performScrollTo().requestFocus()

    onNodeWithText(BUTTON).performKeyInput { pressKey(Key.Tab) }

    onNodeWithText("Remove From the List…").assertIsFocused()
  }

  @Test
  fun offersNoButtonForAResultOfUnknownStart() = runComposeUiTest {
    show(result(board(ScoreCategory.AFTER_10_YEARS), OWN_RUN, 700))

    onNodeWithText(BUTTON).assertDoesNotExist()
  }

  @Test
  fun forgetsTheConfirmationForAnotherResult() = runComposeUiTest {
    show(playable(OWN_RUN, 700), playable(2, 900))
    challenge()

    onNodeWithContentDescription("Place 1:", substring = true).performClick()

    onNodeWithText(COPIED).assertDoesNotExist()
  }
}
