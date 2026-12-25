package micropolisj.presentation.compose.highscore

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import java.util.concurrent.CompletableFuture
import micropolisj.gameplay.run.RunAid
import micropolisj.presentation.client.score.ScoreEntry
import micropolisj.presentation.client.score.listing.ResultRemoval
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

/** The panel with the story of the marked result. */
@OptIn(ExperimentalTestApi::class)
class HighscoreDetailsTest {
  private val asked = mutableListOf<ScoreEntry>()
  private val records = ResultRemoval {
    asked.add(it)
    CompletableFuture.completedStage(false)
  }

  @BeforeEach
  fun english() {
    Locale.setDefault(Locale.US)
  }

  private fun ComposeUiTest.show(vararg results: ScoreEntry) = setContent {
    HighscoreScreen(highscores(*results), records) {}
  }

  private fun ComposeUiTest.shown(text: String) =
    onNodeWithText(text, useUnmergedTree = true).performScrollTo().assertIsDisplayed()

  // the lines of the chart, as a screen reader hears them
  private fun ComposeUiTest.says(text: String) =
    onNodeWithContentDescription(text, substring = true).performScrollTo().assertIsDisplayed()

  @Test
  fun showsAFactWithItsValue() = runComposeUiTest {
    show(told(OWN_RUN, 700, listOf(10, 700)))

    shown("12,000")
  }

  @Test
  fun listsTheAids() = runComposeUiTest {
    show(told(OWN_RUN, 700, listOf(700), setOf(RunAid.WENT_BACK)))

    shown("Went Back in Time")
  }

  @Test
  fun saysTheCourseInWords() = runComposeUiTest {
    show(told(OWN_RUN, 700, listOf(10, 700)))

    says("Best: 10 points in year 1, 700 points in year 2.")
  }

  @Test
  fun asksToRemoveTheMarkedResult() = runComposeUiTest {
    val own = told(OWN_RUN, 700, listOf(700))
    show(own, told(2, 900, listOf(900)))

    onNodeWithText("Remove From the List…").performScrollTo().performClick()

    assertThat(asked).containsExactly(own)
  }

  @Test
  fun followsTheMarkedRow() = runComposeUiTest {
    show(told(OWN_RUN, 700, listOf(700)), told(2, 900, listOf(900)))

    onNodeWithContentDescription("Place 1:", substring = true).performClick()

    says("Best: 900 points in year 1.")
  }
}
