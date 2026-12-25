package micropolisj.presentation.compose.highscore

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import java.time.LocalDate
import java.util.Locale
import java.util.Optional
import java.util.concurrent.CompletableFuture
import micropolisj.gameplay.run.RunStart
import micropolisj.presentation.client.score.LocalScores
import micropolisj.presentation.client.score.RunFacts
import micropolisj.presentation.client.score.RunOrigin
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

private const val WIDTH = 720

// about seven tenths of a small screen
private const val HEIGHT = 580

/** The window of the highscores stays small at an interface size of 100 %. */
@OptIn(ExperimentalTestApi::class)
class HighscoreSizeTest {
  private val withdrawal =
    ConfirmedWithdrawal(
      { CompletableFuture.completedStage(0) },
      object : PublishedResults {
        override fun isPublished(entry: ScoreEntry) = entry.runId() == 100L

        override fun remove(entry: ScoreEntry) = CompletableFuture.completedStage(true)

        override fun keyLine(entry: ScoreEntry) = Optional.of("key")
      },
    )

  @BeforeEach
  fun english() {
    Locale.setDefault(Locale.US)
  }

  private fun played(run: Long, value: Int, city: String): ScoreEntry =
    ScoreEntry(
      run,
      board(ScoreCategory.AFTER_50_YEARS),
      value,
      LocalDate.of(2026, 12, 25),
      city,
      List(50) { value * it * it / (49 * 49) },
      RunOrigin(RunStart.NEW_MAP, 42L),
      RunFacts(184_320, 712, 68, 24_500, 0, 7, 4, true, "TRAFFIC", emptySet(), "3.12.0"),
    )

  private fun model(own: Long): HighscoreModel {
    val online =
      object : OnlineResults {
        override fun word(entry: ScoreEntry) =
          if (entry.runId() == 100L) Optional.of("Published") else Optional.empty()

        override fun detail(entry: ScoreEntry) =
          Optional.of(
            if (entry.runId() == 100L) {
              OnlineNote("This result is in the public lists.", false, true, false)
            } else OnlineNote("", true)
          )

        override fun subscribe(listener: Runnable) = Runnable {}
      }
    val scores = LocalScores()
    scores.add(played(100, 131_236, "Springfield"))
    scores.add(played(OWN_RUN, 98_412, "Port Haven"))
    (1..5).forEach { scores.add(played(10L + it, 90_000 - it * 9_000, "City $it")) }
    return HighscoreModel(runningCity(), Optional.empty(), online).also {
      it.show(scores)
      it.select(if (own == OWN_RUN) 1 else 0)
    }
  }

  private fun mine(name: String, own: Long) =
    sizeOfDialog(
      name,
      {
        HighscoreScreen(model(own), KEEPS, withdrawal = withdrawal, online = AllPlayers().model) {}
      },
    )

  private fun everyone(name: String, players: AllPlayers, act: ComposeUiTest.() -> Unit = {}) =
    sizeOfDialog(
      name,
      { HighscoreScreen(model(OWN_RUN), KEEPS, online = players.model) {} },
    ) {
      onNodeWithText("All Players").performClick()
      act()
    }

  @Test
  fun showsMyResultsWithTheirStoryInASmallWindow() {
    val size = mine("mine", OWN_RUN)

    assertThat(size.width to size.height).satisfies({ isSmall(it) })
  }

  @Test
  fun showsAPublishedResultInASmallWindow() {
    val size = mine("published", 100)

    assertThat(size.width to size.height).satisfies({ isSmall(it) })
  }

  @Test
  fun showsAllPlayersInASmallWindow() {
    val players = AllPlayers()

    val size =
      everyone("everyone", players) {
        runOnIdle { players.lists.answer(withOwnRow()) }
      }

    assertThat(size.width to size.height).satisfies({ isSmall(it) })
  }

  @Test
  fun asksToLoadTheListsInALowWindow() {
    val size = everyone("invitation", AllPlayers(on = false))

    assertThat(size.height).isLessThan(220)
  }

  private fun isSmall(size: Pair<Int, Int>) {
    assertThat(size.first <= WIDTH && size.second <= HEIGHT)
      .withFailMessage("The window is ${size.first} x ${size.second}.")
      .isTrue()
  }
}
