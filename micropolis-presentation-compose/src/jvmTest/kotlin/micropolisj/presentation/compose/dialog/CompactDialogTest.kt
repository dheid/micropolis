package micropolisj.presentation.compose.dialog

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.compose.MicropolisTheme
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** A compact dialog needs less room for its margin and its buttons than any other. */
@OptIn(ExperimentalTestApi::class)
class CompactDialogTest {
  @Composable
  private fun Example() {
    DialogButtons(DialogAction("Save") {}) { Text("Text") }
  }

  private fun ComposeUiTest.show(content: @Composable () -> Unit) = setContent {
    MicropolisTheme(InterfaceTheme.LIGHT) { content() }
  }

  @Test
  fun setsItsContentInByTheMarginOfTheControls() = runComposeUiTest {
    show { CompactDialog { Example() } }

    assertThat(onNodeWithText("Text").getUnclippedBoundsInRoot().left).isEqualTo(16.dp)
  }

  @Test
  fun hasButtonsAsHighAsTheOtherControls() = runComposeUiTest {
    show { CompactDialog { Example() } }

    assertThat(onNodeWithText("Save").getUnclippedBoundsInRoot().height).isEqualTo(32.dp)
  }

  @Test
  fun leavesTheOtherDialogsAsTheyAre() = runComposeUiTest {
    show { Example() }

    assertThat(onNodeWithText("Text").getUnclippedBoundsInRoot().left).isEqualTo(24.dp)
  }
}
