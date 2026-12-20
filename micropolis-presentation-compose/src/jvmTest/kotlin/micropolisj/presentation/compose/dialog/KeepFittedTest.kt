package micropolisj.presentation.compose.dialog

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.IntSize
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** A dialog window is fitted again when the system reports its title bar only after the fit. */
@OptIn(ExperimentalTestApi::class)
class KeepFittedTest {
  private var fits = 0

  @Test
  fun fitsAgainWhenTheBordersArriveLate() = runComposeUiTest {
    var borders = false
    mainClock.autoAdvance = false
    setContent { KeepFitted(IntSize(1, 1), { borders }) { fits++.also { borders = false } } }
    mainClock.advanceTimeByFrame()

    borders = true
    mainClock.advanceTimeBy(LONG_AFTER)

    assertThat(fits).isEqualTo(2)
  }

  @Test
  fun fitsOnceWhenTheBordersStay() = runComposeUiTest {
    setContent { KeepFitted(IntSize(1, 1), { false }) { fits++ } }
    mainClock.advanceTimeBy(LONG_AFTER)

    assertThat(fits).isEqualTo(1)
  }

  private companion object {
    const val LONG_AFTER = 5000L
  }
}
