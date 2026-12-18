package micropolisj.presentation.compose.about

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.IntSize
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** The tabs of the About dialog: credits as roles and names, the licenses with their notice. */
@OptIn(ExperimentalTestApi::class)
class AboutTabsTest {
  private var size = IntSize.Zero

  private fun ComposeUiTest.show() = setContent {
    Box(Modifier.wrapContentSize(Alignment.TopStart).onSizeChanged { size = it }) {
      AboutContent(SAMPLE_TEXTS, "report", { true }, {}, {})
    }
  }

  @Test
  fun showsTheRoleApartFromTheNames() = runComposeUiTest {
    show()

    onNodeWithText("Credits").performClick()

    onNodeWithText("Maintainer").assertExists()
  }

  @Test
  fun showsTheTrademarkBelowTheCredits() = runComposeUiTest {
    show()

    onNodeWithText("Credits").performClick()

    onNodeWithText("A trademark note.").assertExists()
  }

  @Test
  fun showsTheLicenseNotice() = runComposeUiTest {
    show()

    onNodeWithText("Licenses").performClick()

    onNodeWithText("Free software.").assertExists()
  }

  @Test
  fun keepsItsSizeWhenAnotherTabIsChosen() = runComposeUiTest {
    show()
    waitForIdle()
    val info = size

    onNodeWithText("Licenses").performClick()
    waitForIdle()

    assertThat(size).isEqualTo(info)
  }
}
