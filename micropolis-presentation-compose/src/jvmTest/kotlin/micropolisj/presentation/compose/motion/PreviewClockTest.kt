package micropolisj.presentation.compose.motion

import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val SECOND = 1000L

/** The clock of the pulse of the preview asks for frames only while a preview is shown. */
@OptIn(ExperimentalTestApi::class)
class PreviewClockTest {
  /** The time the clock shows after [millis] passed. */
  private fun clockAfter(
    millis: Long,
    shown: Boolean = true,
    isOn: Boolean = true,
    isReduced: Boolean = false,
  ): Int {
    var result = -1
    runComposeUiTest {
      mainClock.autoAdvance = false
      lateinit var clock: State<Int>
      setContent { clock = rememberPreviewClock({ shown }, isOn, isReduced) }
      mainClock.advanceTimeBy(millis)
      result = clock.value
    }
    return result
  }

  @Test
  fun `runs while a preview is shown`() {
    assertThat(clockAfter(SECOND)).isPositive()
  }

  @Test
  fun `asks for no frame without a preview`() {
    assertThat(clockAfter(SECOND, shown = false)).isZero()
  }

  @Test
  fun `stands still while the game is paused`() {
    assertThat(clockAfter(SECOND, isOn = false)).isZero()
  }

  @Test
  fun `stays at full strength with reduced motion`() {
    assertThat(clockAfter(SECOND, isReduced = true)).isZero()
  }

  @Test
  fun `stops asking for frames when the preview goes away`() {
    var later = -1
    var stopped = -2
    runComposeUiTest {
      mainClock.autoAdvance = false
      var shown by mutableStateOf(true)
      lateinit var clock: State<Int>
      setContent { clock = rememberPreviewClock({ shown }, isOn = true, isReduced = false) }
      mainClock.advanceTimeBy(SECOND)
      shown = false
      mainClock.advanceTimeBy(SECOND)
      stopped = clock.value
      mainClock.advanceTimeBy(SECOND)
      later = clock.value
    }

    assertThat(later).isEqualTo(stopped)
  }
}
