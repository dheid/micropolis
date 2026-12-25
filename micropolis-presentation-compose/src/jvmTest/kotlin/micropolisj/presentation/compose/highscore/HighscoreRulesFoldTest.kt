package micropolisj.presentation.compose.highscore

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import micropolisj.presentation.client.score.ScoreCategory
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

/** The link "How is this counted?" unfolds the rules of the highscores below it. */
@OptIn(ExperimentalTestApi::class)
class HighscoreRulesFoldTest {
  private val tenYears = board(ScoreCategory.AFTER_10_YEARS)

  @BeforeEach
  fun english() {
    Locale.setDefault(Locale.US)
  }

  @Test
  fun unfoldsTheRulesOnClick() = runComposeUiTest {
    setContent { HighscoreScreen(highscores(result(tenYears, OWN_RUN, 700)), KEEPS) {} }

    onNodeWithText("How is this counted?").performClick()

    onNodeWithText("These count as aids", substring = true).assertIsDisplayed()
  }

  @Test
  fun saysCollapsedWhileFolded() = runComposeUiTest {
    setContent { HighscoreScreen(highscores(result(tenYears, OWN_RUN, 700)), KEEPS) {} }

    onNodeWithContentDescription("How is this counted?, collapsed").assertIsDisplayed()
  }

  @Test
  fun saysExpandedWhileUnfolded() = runComposeUiTest {
    setContent { HighscoreScreen(highscores(result(tenYears, OWN_RUN, 700)), KEEPS) {} }

    onNodeWithText("How is this counted?").performClick()

    onNodeWithContentDescription("How is this counted?, expanded").assertIsDisplayed()
  }
}
