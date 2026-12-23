package micropolisj.presentation.compose.choice

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.compose.MicropolisTheme
import org.junit.jupiter.api.Test

private val CHOICES = listOf("Easy", "Medium", "Hard")

@OptIn(ExperimentalTestApi::class)
class SegmentedChoiceTest {
  private fun ComposeUiTest.show(first: String = "Medium", enabled: Boolean = true) = setContent {
    MicropolisTheme(InterfaceTheme.LIGHT) {
      var chosen by remember { mutableStateOf(first) }
      SegmentedChoice(CHOICES, chosen, { it }, label = "Difficulty", enabled = enabled) {
        chosen = it
      }
    }
  }

  @Test
  fun selectsTheChosenSegment() = runComposeUiTest {
    show()

    onNodeWithText("Medium").assertIsSelected()
  }

  @Test
  fun leavesTheOtherSegmentsUnselected() = runComposeUiTest {
    show()

    onNodeWithText("Easy").assertIsNotSelected()
  }

  @Test
  fun choosesTheClickedSegment() = runComposeUiTest {
    show()

    onNodeWithText("Hard").performClick()

    onNodeWithText("Hard").assertIsSelected()
  }

  @Test
  fun theRightArrowChoosesTheNextSegment() = runComposeUiTest {
    show()

    onNodeWithText("Medium").requestFocus().performKeyInput { pressKey(Key.DirectionRight) }

    onNodeWithText("Hard").assertIsSelected()
  }

  @Test
  fun tellsThatItIsDisabled() = runComposeUiTest {
    show(enabled = false)

    onNodeWithText("Hard").assertIsNotEnabled()
  }

  @Test
  fun keepsTheChoiceWhileItIsDisabled() = runComposeUiTest {
    show(enabled = false)

    onNodeWithText("Hard").performClick()

    onNodeWithText("Medium").assertIsSelected()
  }

  @Test
  fun theLeftArrowStopsAtTheFirstSegment() = runComposeUiTest {
    show("Easy")

    onNodeWithText("Easy").requestFocus().performKeyInput { pressKey(Key.DirectionLeft) }

    onNodeWithText("Easy").assertIsSelected()
  }
}
