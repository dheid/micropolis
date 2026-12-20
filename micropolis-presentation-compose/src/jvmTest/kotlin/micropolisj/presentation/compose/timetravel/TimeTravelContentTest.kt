package micropolisj.presentation.compose.timetravel

import androidx.compose.material3.Text
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.v2.runComposeUiTest
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private val ITEMS =
  listOf(
    MomentItem("Timeline A: January 1902", listOf(Comparison("Funds", "$9", "$5"))),
    MomentItem("Timeline A: January 1901", listOf(Comparison("Funds", "$7", "$5")), true),
  )
private val TEXTS = TimeTravelTexts("Moments", "Map", "Then", "Now", "Go", "Close", "Discard")

@OptIn(ExperimentalTestApi::class)
class TimeTravelContentTest {
  private val gone = mutableListOf<Int>()
  private val closed = mutableListOf<String>()
  private val discarded = mutableListOf<Int>()

  private fun ComposeUiTest.show() = setContent {
    TimeTravelContent(
      ITEMS,
      TEXTS,
      { gone.add(it) },
      { closed.add("close") },
      { discarded.add(it) },
    ) {
      Text("map $it")
    }
  }

  @Test
  fun showsTheNumbersOfTheNewestMomentFirst() = runComposeUiTest {
    show()

    onNodeWithText("$9").assertIsDisplayed()
  }

  @Test
  fun choosingAMomentShowsItsNumbersAndMap() = runComposeUiTest {
    show()

    onNodeWithText("Timeline A: January 1901").performClick()

    onNodeWithText("map 1").assertIsDisplayed()
  }

  @Test
  fun arrowKeysMoveThroughTheMoments() = runComposeUiTest {
    show()

    onNodeWithContentDescription("Moments").performKeyInput { pressKey(Key.DirectionDown) }

    onNodeWithText("$7").assertIsDisplayed()
  }

  @Test
  fun goReportsTheChosenMoment() = runComposeUiTest {
    show()
    onNodeWithText("Timeline A: January 1901").performClick()

    onNodeWithText("Go").performClick()

    assertThat(gone).containsExactly(1)
  }

  @Test
  fun thePlayedTimelineCannotBeDiscarded() = runComposeUiTest {
    show()

    onNodeWithText("Discard").assertDoesNotExist()
  }

  @Test
  fun discardReportsTheChosenMoment() = runComposeUiTest {
    show()
    onNodeWithText("Timeline A: January 1901").performClick()

    onNodeWithText("Discard").performClick()

    assertThat(discarded).containsExactly(1)
  }

  @Test
  fun closeChangesNothing() = runComposeUiTest {
    show()

    onNodeWithText("Close").performClick()

    assertThat(closed).containsExactly("close")
  }
}
