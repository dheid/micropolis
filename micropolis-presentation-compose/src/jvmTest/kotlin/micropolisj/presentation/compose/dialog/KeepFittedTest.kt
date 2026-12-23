package micropolisj.presentation.compose.dialog

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.IntSize
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** A dialog window is fitted again whenever its content does not get the room it wants. */
@OptIn(ExperimentalTestApi::class)
class KeepFittedTest {
  private var fits = 0
  private var room by mutableStateOf(IntSize.Zero)

  private fun ComposeUiTest.keepFitted(fit: () -> Unit = {}) {
    setContent {
      KeepFitted(CONTENT, room, density = 1f) {
        fits++
        fit()
      }
    }
    waitForIdle()
  }

  @Test
  fun fitsAgainWhenTheTitleBarTakesRoomFromTheContent() = runComposeUiTest {
    keepFitted()
    room = CONTENT
    waitForIdle()

    room = WITHOUT_TITLE_BAR
    waitForIdle()

    assertThat(fits).isEqualTo(2)
  }

  @Test
  fun fitsAgainWhenTheWindowIsTooLarge() = runComposeUiTest {
    keepFitted()

    room = IntSize(CONTENT.width, CONTENT.height + TITLE_BAR)
    waitForIdle()

    assertThat(fits).isEqualTo(2)
  }

  @Test
  fun fitsOnceWhenTheContentHasItsRoom() = runComposeUiTest {
    keepFitted()

    room = CONTENT
    waitForIdle()

    assertThat(fits).isEqualTo(1)
  }

  @Test
  fun leavesARoundedWindowAsItIs() = runComposeUiTest {
    keepFitted()

    room = IntSize(CONTENT.width + 1, CONTENT.height + 1)
    waitForIdle()

    assertThat(fits).isEqualTo(1)
  }

  @Test
  fun givesUpWhenTheSystemInsistsOnItsOwnSize() = runComposeUiTest {
    keepFitted { room = if (fits % 2 == 0) CONTENT else WITHOUT_TITLE_BAR }

    repeat(50) {
      room = WITHOUT_TITLE_BAR
      waitForIdle()
      room = CONTENT
      waitForIdle()
    }

    assertThat(fits).isLessThan(20)
  }

  private companion object {
    const val TITLE_BAR = 37
    val CONTENT = IntSize(700, 372)
    val WITHOUT_TITLE_BAR = IntSize(700, 372 - TITLE_BAR)
  }
}
