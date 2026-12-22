package micropolisj.presentation.compose.graph

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import org.junit.jupiter.api.Test

private const val BUTTON = "Marked Moments (2)"
private const val LIST = "graph-moments"

/** The popup with the list of the moments of a low pane, with the keyboard. */
@OptIn(ExperimentalTestApi::class)
class MomentPopupTest {
  private fun ComposeUiTest.press(key: Key) {
    onNodeWithText(BUTTON).requestFocus()
    onNodeWithText(BUTTON).performKeyInput { pressKey(key) }
  }

  @Test
  fun opensTheListByAClick() = runComposeUiTest {
    showPane(twoMoments())

    onNodeWithText(BUTTON).performClick()

    onNodeWithTag(LIST).assertExists()
  }

  @Test
  fun putsTheFocusIntoTheListOpenedByEnter() = runComposeUiTest {
    showPane(twoMoments())

    press(Key.Enter)

    onNodeWithTag(LIST).assertIsFocused()
  }

  @Test
  fun opensTheListWithTheSpaceBar() = runComposeUiTest {
    showPane(twoMoments())

    press(Key.Spacebar)

    onNodeWithTag(LIST).assertExists()
  }

  @Test
  fun movesInTheOpenListWithTheArrowKeys() = runComposeUiTest {
    showPane(twoMoments())
    press(Key.Enter)

    onNodeWithTag(LIST).performKeyInput { pressKey(Key.DirectionDown) }

    onNodeWithContentDescription("Disaster: ", substring = true).assertIsSelected()
  }

  @Test
  fun tellsAScreenReaderThatTheButtonIsExpanded() = runComposeUiTest {
    showPane(twoMoments())

    onNodeWithText(BUTTON).performClick()

    onNodeWithContentDescription("$BUTTON, Expanded").assertExists()
  }

  @Test
  fun closesByEscape() = runComposeUiTest {
    showPane(twoMoments())
    press(Key.Enter)

    onNodeWithTag(LIST).performKeyInput { pressKey(Key.Escape) }

    onNodeWithTag(LIST).assertDoesNotExist()
  }

  @Test
  fun returnsTheFocusToTheButtonAfterEscape() = runComposeUiTest {
    showPane(twoMoments())
    press(Key.Enter)

    onNodeWithTag(LIST).performKeyInput { pressKey(Key.Escape) }

    onNodeWithText(BUTTON).assertIsFocused()
  }
}
