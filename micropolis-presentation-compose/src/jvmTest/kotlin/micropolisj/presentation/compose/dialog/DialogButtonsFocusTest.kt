package micropolisj.presentation.compose.dialog

import androidx.compose.material3.Text
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import micropolisj.presentation.compose.showsFocusRingAround
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/**
 * Every button of a dialog shows where the focus is (WCAG 2.2, 2.4.7 and 1.4.11), by a ring that
 * stands apart from it, whether it is filled or outlined.
 */
@OptIn(ExperimentalTestApi::class)
class DialogButtonsFocusTest {
  private fun ComposeUiTest.show() = setContent {
    DialogButtons(
      primary = DialogAction("Apply") {},
      cancel = DialogAction("Cancel") {},
      secondary = listOf(DialogAction("Reset") {}),
    ) {
      Text("Question?")
    }
  }

  @Test
  fun ringsTheCancelButton() = runComposeUiTest {
    show()

    assertThat(showsFocusRingAround(onNodeWithText("Cancel"))).isTrue()
  }

  @Test
  fun ringsASecondaryButton() = runComposeUiTest {
    show()

    assertThat(showsFocusRingAround(onNodeWithText("Reset"))).isTrue()
  }

  @Test
  fun ringsThePrimaryButton() = runComposeUiTest {
    show()

    assertThat(showsFocusRingAround(onNodeWithText("Apply"))).isTrue()
  }
}
