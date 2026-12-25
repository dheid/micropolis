package micropolisj.presentation.compose.settings

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.v2.runComposeUiTest
import java.nio.file.Path
import java.time.Clock
import java.time.LocalDate
import java.util.Locale
import java.util.concurrent.CompletableFuture
import java.util.concurrent.CompletionStage
import micropolisj.gameplay.setting.GameMode
import micropolisj.presentation.client.score.ScoreBoard
import micropolisj.presentation.client.score.ScoreCategory
import micropolisj.presentation.client.score.Submission
import micropolisj.presentation.client.score.SubmissionState
import micropolisj.presentation.client.score.keeping.KeptScores
import micropolisj.presentation.client.score.online.Platform
import micropolisj.presentation.client.score.profile.ScoreProfile
import micropolisj.presentation.client.score.publishing.CheckState
import micropolisj.presentation.client.score.publishing.RunCheck
import micropolisj.presentation.client.score.publishing.ScoreParcel
import micropolisj.presentation.client.score.publishing.ScoreService
import micropolisj.presentation.client.score.publishing.Sender
import micropolisj.presentation.client.score.publishing.ServerAnswer
import micropolisj.presentation.client.score.sharing.SharedResults
import micropolisj.presentation.client.setting.FakePreferenceStore
import micropolisj.presentation.client.setting.GameOptions
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

private const val BUTTON = "Remove All My Published Results…"

/** The button of the settings that removes all published results. */
@OptIn(ExperimentalTestApi::class)
class SettingsPublishedTest {

  @TempDir lateinit var folder: Path

  @BeforeEach
  fun english() {
    Locale.setDefault(Locale.US)
  }

  private fun model(
    published: Boolean
  ): micropolisj.presentation.client.score.sharing.RemoveAllModel {
    val scores = KeptScores(folder, Clock.systemUTC(), Runnable::run)
    if (published) {
      val board = ScoreBoard(ScoreCategory.AFTER_10_YEARS, "", GameMode.MODERN, 1, false)
      scores
        .list()
        .submissions
        .keep(
          Submission(
            1,
            board,
            100,
            "11111111-2222-3333-4444-000000000001",
            "a".repeat(64),
            SubmissionState.LISTED,
            LocalDate.of(2026, 12, 25),
            null,
          )
        )
    }
    val profile = ScoreProfile(FakePreferenceStore(), java.util.Random(1))
    val service =
      object : ScoreService {
        override fun submit(parcel: ScoreParcel): CompletionStage<ServerAnswer> =
          CompletableFuture.completedStage(ServerAnswer.TAKEN)

        override fun delete(id: String, deletionKey: String): CompletionStage<ServerAnswer> =
          CompletableFuture.completedStage(ServerAnswer.TAKEN)

        override fun status(id: String): CompletionStage<RunCheck> =
          CompletableFuture.completedStage(RunCheck(CheckState.BEING_CHECKED, null))
      }
    val shared =
      SharedResults.create(
        scores,
        service,
        profile,
        Sender(profile, "3.1.0", Platform.DESKTOP),
        Clock.systemUTC(),
        Runnable::run,
      )
    return shared.unpublishing.removalOfAll { CompletableFuture.completedStage(0) }
  }

  @Test
  fun offersToRemoveAll() = runComposeUiTest {
    val removeAll = model(published = true)
    setContent {
      SettingsContent(GameOptions.defaults(), {}, {}, removeAll = removeAll)
    }

    onNodeWithText(BUTTON).assertExists()
  }

  @Test
  fun offersNothingWithoutAPublication() = runComposeUiTest {
    val removeAll = model(published = false)
    setContent {
      SettingsContent(GameOptions.defaults(), {}, {}, removeAll = removeAll)
    }

    onAllNodesWithText(BUTTON).assertCountEquals(0)
  }

  @Test
  fun saysWhatCameOfIt() = runComposeUiTest {
    val removeAll = model(published = true)
    setContent {
      SettingsContent(GameOptions.defaults(), {}, {}, removeAll = removeAll)
    }

    onNodeWithText(BUTTON).performScrollTo().performClick()

    onNodeWithText("Your published result is being removed.", substring = true).assertExists()
  }

  @Test
  fun offersTheSwitchOfTheOnlineListsBesideIt() = runComposeUiTest {
    val removeAll = model(published = false)
    setContent {
      SettingsContent(GameOptions.defaults(), {}, {}, removeAll = removeAll)
    }

    onNodeWithText("Online Highscore Lists").assertExists()
  }

  @Test
  fun offersNoSwitchInAGameWithoutOnlineLists() = runComposeUiTest {
    setContent { SettingsContent(GameOptions.defaults(), {}, {}) }

    onAllNodesWithText("Online Highscore Lists").assertCountEquals(0)
  }
}
