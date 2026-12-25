package micropolisj.presentation.compose.highscore

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import micropolisj.presentation.client.score.ScoreCategory
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

@OptIn(ExperimentalTestApi::class)
class HighscoreKeyboardTest {
  private val tenYears = board(ScoreCategory.AFTER_10_YEARS)
  private val closed = mutableListOf<String>()

  @BeforeEach
  fun english() {
    Locale.setDefault(Locale.US)
  }

  private fun ComposeUiTest.showTwoRows() = setContent {
    val model =
      highscores(
        result(tenYears, OWN_RUN, 900),
        result(tenYears, 2, 700),
        result(board(ScoreCategory.RACE_TO_10_000), 3, 90, "Racetown"),
      )
    HighscoreScreen(model, KEEPS) { closed.add("close") }
  }

  // the focus of an open menu lies above that of the button that opened it
  private fun ComposeUiTest.press(key: Key) {
    onAllNodes(isFocused()).onLast().performKeyInput { pressKey(key) }
    waitForIdle()
  }

  private fun ComposeUiTest.row(place: Int) =
    onNodeWithContentDescription("Place $place:", substring = true)

  @Test
  fun arrowKeysMoveTheFocusThroughTheRows() = runComposeUiTest {
    showTwoRows()
    row(1).requestFocus()

    press(Key.DirectionDown)

    row(2).assertIsFocused()
  }

  @Test
  fun tellsWhereTheRowStandsThatTheArrowsReach() = runComposeUiTest {
    showTwoRows()
    row(1).requestFocus()

    press(Key.DirectionDown)

    onNodeWithText("Place 2 of 2", substring = true).assertIsDisplayed()
  }

  @Test
  fun choosesACategoryWithTheKeyboard() = runComposeUiTest {
    showTwoRows()
    onNodeWithContentDescription("Category: After 10 Years").requestFocus()

    press(Key.Enter)
    press(Key.DirectionDown)
    press(Key.Enter)

    onNodeWithContentDescription("Racetown", substring = true).assertIsDisplayed()
  }

  @Test
  fun escapeCloses() = runComposeUiTest {
    showTwoRows()

    press(Key.Escape)

    assertThat(closed).containsExactly("close")
  }
}
