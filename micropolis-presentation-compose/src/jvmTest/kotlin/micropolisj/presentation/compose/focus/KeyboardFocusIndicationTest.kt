package micropolisj.presentation.compose.focus

import androidx.compose.material3.Text
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.v2.runComposeUiTest
import micropolisj.presentation.compose.dialog.DialogAction
import micropolisj.presentation.compose.dialog.DialogButtons
import micropolisj.presentation.compose.hasFocusRingAround
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/**
 * The focus ring shows where the keyboard is (WCAG 2.2, 2.4.7), but not on a dialog that just
 * opened or after a click.
 */
@OptIn(ExperimentalTestApi::class)
class KeyboardFocusIndicationTest {
  private fun ComposeUiTest.show() = setContent {
    KeyboardFocusIndication {
      DialogButtons(primary = DialogAction("Apply") {}, cancel = DialogAction("Cancel") {}) {
        Text("Question?")
      }
    }
  }

  private fun ComposeUiTest.tabAround() {
    // from the primary button to the cancel button and back to the primary one
    onNodeWithText("Apply").performKeyInput { pressKey(Key.Tab) }
    onNodeWithText("Cancel").performKeyInput { pressKey(Key.Tab) }
    waitForIdle()
  }

  @Test
  fun showsNoRingWhenTheDialogOpens() = runComposeUiTest {
    show()
    waitForIdle()

    assertThat(hasFocusRingAround(onNodeWithText("Apply"))).isFalse()
  }

  @Test
  fun showsTheRingOnceTheFocusMovesByKeyboard() = runComposeUiTest {
    show()
    tabAround()

    assertThat(hasFocusRingAround(onNodeWithText("Apply"))).isTrue()
  }

  @Test
  fun hidesTheRingAfterAClick() = runComposeUiTest {
    show()
    tabAround()
    onNodeWithText("Question?").performMouseInput { click() }
    waitForIdle()

    assertThat(hasFocusRingAround(onNodeWithText("Apply"))).isFalse()
  }
}
