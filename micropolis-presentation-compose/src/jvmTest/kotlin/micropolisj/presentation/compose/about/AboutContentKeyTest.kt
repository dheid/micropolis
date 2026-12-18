package micropolisj.presentation.compose.about

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.v2.runComposeUiTest
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** The About dialog takes keys as soon as it opens. */
@OptIn(ExperimentalTestApi::class)
class AboutContentKeyTest {
  @Test
  fun escapeClosesTheDialogJustOpened() = runComposeUiTest {
    var closed = false
    setContent {
      AboutContent(SAMPLE_TEXTS, "report", { true }, {}, onClose = { closed = true })
    }

    onRoot().performKeyInput { pressKey(Key.Escape) }

    assertThat(closed).isTrue()
  }
}
