package micropolisj.presentation.compose.highscore

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import java.util.Optional
import java.util.concurrent.CompletableFuture
import java.util.concurrent.CompletionStage
import micropolisj.presentation.client.score.LocalScores
import micropolisj.presentation.client.score.ScoreCategory
import micropolisj.presentation.client.score.ScoreEntry
import micropolisj.presentation.client.score.listing.ConfirmedWithdrawal
import micropolisj.presentation.client.score.listing.HighscoreModel
import micropolisj.presentation.client.score.listing.OnlineNote
import micropolisj.presentation.client.score.listing.OnlineResults
import micropolisj.presentation.client.score.listing.PublishedResults
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

private const val REMOVE = "Remove From the Internet…"
private const val COPY = "Copy the Key"
private const val LINE = "entry 1, key 2"

/** The menu of the details with what takes a published result back. */
@OptIn(ExperimentalTestApi::class)
class HighscoreUnpublishTest {

  private val entry = result(board(ScoreCategory.AFTER_10_YEARS), 1, 1554)

  private val removed = mutableListOf<ScoreEntry>()

  private val withdrawal =
    ConfirmedWithdrawal(
      { CompletableFuture.completedStage(0) },
      object : PublishedResults {
        override fun isPublished(entry: ScoreEntry) = true

        override fun remove(entry: ScoreEntry): CompletionStage<Boolean> {
          removed.add(entry)
          return CompletableFuture.completedStage(true)
        }

        override fun keyLine(entry: ScoreEntry) = Optional.of(LINE)
      },
    )

  @BeforeEach
  fun english() {
    Locale.setDefault(Locale.US)
  }

  private fun model(busy: Boolean = false): HighscoreModel {
    val note = OnlineNote("Published.", false, true, busy)
    val online =
      object : OnlineResults {
        override fun word(entry: ScoreEntry) = Optional.empty<String>()

        override fun detail(entry: ScoreEntry) = Optional.of(note)

        override fun subscribe(listener: Runnable) = Runnable {}
      }
    val scores = LocalScores()
    scores.add(entry)
    return HighscoreModel(runningCity(), Optional.empty(), online).also { it.show(scores) }
  }

  /** An entry of the menu, which is opened for it. */
  private fun ComposeUiTest.more(entry: String): SemanticsNodeInteraction {
    onNodeWithText("More").performScrollTo().performClick()
    return onNodeWithText(entry)
  }

  @Test
  fun removesTheMarkedResultFromTheInternet() = runComposeUiTest {
    setContent { HighscoreScreen(model(), KEEPS, withdrawal = withdrawal) {} }

    more(REMOVE).performClick()

    assertThat(removed).containsExactly(entry)
  }

  @Test
  fun copiesTheKeyLine() = runComposeUiTest {
    val copied = mutableListOf<String>()
    setContent { HighscoreScreen(model(), KEEPS, { copied.add(it) }, withdrawal = withdrawal) {} }

    more(COPY).performClick()

    assertThat(copied).containsExactly(LINE)
  }

  @Test
  fun confirmsTheCopy() = runComposeUiTest {
    setContent { HighscoreScreen(model(), KEEPS, {}, withdrawal = withdrawal) {} }

    more(COPY).performClick()

    onNodeWithText("Copied.", substring = true).assertExists()
  }

  @Test
  fun neverShowsTheKey() = runComposeUiTest {
    setContent { HighscoreScreen(model(), KEEPS, {}, withdrawal = withdrawal) {} }

    more(COPY).performClick()

    onAllNodesWithText(LINE, substring = true).assertCountEquals(0)
  }

  @Test
  fun saysWhatTheKeyIsForOnceItIsCopied() = runComposeUiTest {
    setContent { HighscoreScreen(model(), KEEPS, {}, withdrawal = withdrawal) {} }

    more(COPY).performClick()

    onNodeWithText("privacy policy", substring = true).assertExists()
  }

  @Test
  fun switchesTheButtonOffWhileARequestRuns() = runComposeUiTest {
    setContent { HighscoreScreen(model(busy = true), KEEPS, withdrawal = withdrawal) {} }

    more(REMOVE).assertIsNotEnabled()
  }
}
