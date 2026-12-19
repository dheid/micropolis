package micropolisj.presentation.compose.dialog

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** A dialog window takes the size of its content, but no more than the screen. */
@OptIn(ExperimentalTestApi::class)
class DialogsTest {
  private fun ComposeUiTest.frameOf(content: DpSize, screen: DpSize): IntSize {
    var size = IntSize.Zero
    setContent {
      DialogFrame(screen, onPreferredSize = { size = it }) {
        Box(Modifier.size(content))
      }
    }
    waitForIdle()
    return size
  }

  @Test
  fun `the window takes the size of its content`() = runComposeUiTest {
    assertThat(frameOf(DpSize(100.dp, 50.dp), DpSize(1200.dp, 900.dp))).isEqualTo(IntSize(100, 50))
  }

  @Test
  fun `the window is no larger than the screen less the title bar`() = runComposeUiTest {
    assertThat(frameOf(DpSize(2000.dp, 2000.dp), DpSize(1200.dp, 900.dp)))
      .isEqualTo(IntSize(1200, 868))
  }

  @Test
  fun `the window is as large as its content where the screen is unknown`() = runComposeUiTest {
    assertThat(frameOf(DpSize(2000.dp, 2000.dp), DpSize.Unspecified)).isEqualTo(IntSize(2000, 2000))
  }
}
