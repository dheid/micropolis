package micropolisj.presentation.compose.dialog

import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** Options of a dialog that hold for the whole dialog stand at the start of its footer. */
@OptIn(ExperimentalTestApi::class)
class DialogFooterStartTest {
  private fun ComposeUiTest.show() = setContent {
    DialogButtons(
      primary = DialogAction("Save") {},
      modifier = Modifier.width(600.dp),
      cancel = DialogAction("Cancel") {},
      footerStart = { Text("Option") },
    ) {
      Text("Content")
    }
  }

  private fun ComposeUiTest.left(label: String) =
    onNodeWithText(label).fetchSemanticsNode().boundsInRoot.left

  @Test
  fun setsTheOptionsInByTheDialogMargin() = runComposeUiTest {
    show()

    assertThat(left("Option")).isEqualTo(with(density) { 24.dp.toPx() })
  }

  @Test
  fun movesCancelToTheOtherButtons() = runComposeUiTest {
    show()

    assertThat(left("Cancel")).isGreaterThan(with(density) { 300.dp.toPx() })
  }
}
