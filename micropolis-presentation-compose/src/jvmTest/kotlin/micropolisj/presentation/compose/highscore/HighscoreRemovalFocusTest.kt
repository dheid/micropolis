package micropolisj.presentation.compose.highscore

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import java.util.concurrent.CompletableFuture
import micropolisj.presentation.client.score.ScoreEntry
import micropolisj.presentation.client.score.listing.ResultRemoval
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

/** Where the keyboard is after the question whether to remove a result. */
@OptIn(ExperimentalTestApi::class)
class HighscoreRemovalFocusTest {
  private val closed = mutableListOf<String>()

  @BeforeEach
  fun english() {
    Locale.setDefault(Locale.US)
  }

  /** Shows the window and presses the button that removes, with the keyboard. */
  private fun ComposeUiTest.remove(answer: Boolean, vararg results: ScoreEntry) {
    val removal = ResultRemoval { CompletableFuture.completedStage(answer) }
    setContent { HighscoreScreen(highscores(*results), removal) { closed.add("close") } }
    onNodeWithText("Remove From the List…").performScrollTo().requestFocus()
    press(Key.Enter)
  }

  private fun ComposeUiTest.press(key: Key) {
    onAllNodes(isFocused()).onLast().performKeyInput { pressKey(key) }
    waitForIdle()
  }

  @Test
  fun returnsToTheMarkedRowWhenTheResultStays() = runComposeUiTest {
    remove(false, told(OWN_RUN, 700, listOf(700)), told(2, 900, listOf(900)))

    onNodeWithContentDescription("Place 2:", substring = true).assertIsFocused()
  }

  @Test
  fun movesToTheRowThatIsLeft() = runComposeUiTest {
    remove(true, told(OWN_RUN, 700, listOf(700)), told(2, 900, listOf(900)))

    onNodeWithContentDescription("Place 1:", substring = true).assertIsFocused()
  }

  @Test
  fun doesNotCloseTheWindowWithTheKeyThatPressesTheButton() = runComposeUiTest {
    remove(false, told(OWN_RUN, 700, listOf(700)))

    assertThat(closed).isEmpty()
  }

  @Test
  fun canStillBeLeftWithEscapeAfterTheLastResult() = runComposeUiTest {
    remove(true, told(OWN_RUN, 700, listOf(700)))

    press(Key.Escape)

    assertThat(closed).containsExactly("close")
  }
}
