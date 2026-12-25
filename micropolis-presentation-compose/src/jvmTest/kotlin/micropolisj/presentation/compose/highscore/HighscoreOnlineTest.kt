package micropolisj.presentation.compose.highscore

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import java.util.Optional
import java.util.concurrent.CompletableFuture
import micropolisj.presentation.client.score.LocalScores
import micropolisj.presentation.client.score.ScoreCategory
import micropolisj.presentation.client.score.ScoreEntry
import micropolisj.presentation.client.score.listing.HighscoreModel
import micropolisj.presentation.client.score.listing.OnlineNote
import micropolisj.presentation.client.score.listing.OnlineResults
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

private const val PUBLISH = "Publish…"

/** What the window of the highscores says about the online lists. */
@OptIn(ExperimentalTestApi::class)
class HighscoreOnlineTest {

  private val entry = result(board(ScoreCategory.AFTER_10_YEARS), 1, 1554)

  @BeforeEach
  fun english() {
    Locale.setDefault(Locale.US)
  }

  private fun model(word: String?, note: OnlineNote?): HighscoreModel {
    val online =
      object : OnlineResults {
        override fun word(entry: ScoreEntry) = Optional.ofNullable(word)

        override fun detail(entry: ScoreEntry) = Optional.ofNullable(note)

        override fun subscribe(listener: Runnable) = Runnable {}
      }
    val scores = LocalScores()
    scores.add(entry)
    return HighscoreModel(runningCity(), Optional.empty(), online).also { it.show(scores) }
  }

  @Test
  fun showsTheStateInTheRow() = runComposeUiTest {
    setContent { HighscoreScreen(model("Being Checked", null), KEEPS) {} }

    onNodeWithContentDescription("Being Checked", substring = true).assertExists()
    onNodeWithText("Being Checked", useUnmergedTree = true).assertExists()
  }

  @Test
  fun saysWhatTheMarkedResultSays() = runComposeUiTest {
    val note = OnlineNote("It is being checked.", false)

    setContent { HighscoreScreen(model(null, note), KEEPS) {} }

    onNodeWithText("It is being checked.").assertExists()
  }

  @Test
  fun offersToPublishTheMarkedResult() = runComposeUiTest {
    val asked = mutableListOf<ScoreEntry>()
    val note = OnlineNote("Not published.", true)
    setContent {
      HighscoreScreen(
        model(null, note),
        KEEPS,
        publish = {
          asked.add(it)
          CompletableFuture.completedStage(Unit)
        },
      ) {}
    }

    onNodeWithText(PUBLISH).performScrollTo().performClick()

    assertThat(asked).containsExactly(entry)
  }

  @Test
  fun offersNoPublishingWhereItIsNotPossible() = runComposeUiTest {
    val note = OnlineNote("This result has no record.", false)

    setContent { HighscoreScreen(model(null, note), KEEPS) {} }

    onAllNodesWithText(PUBLISH).assertCountEquals(0)
  }
}
