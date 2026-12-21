package micropolisj.presentation.compose.effect

import androidx.compose.runtime.State
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val SECOND = 1000L

/** The clock of the glitter asks for frames only by day with water in view, and not often. */
@OptIn(ExperimentalTestApi::class)
class GlitterClockTest {
  private fun clockAfter(
    millis: Long,
    lit: Boolean = true,
    isOn: Boolean = true,
    isReduced: Boolean = false,
  ): Int {
    var result = -1
    runComposeUiTest {
      mainClock.autoAdvance = false
      lateinit var clock: State<Int>
      setContent { clock = rememberGlitterClock({ lit }, isOn, isReduced) }
      mainClock.advanceTimeBy(millis)
      result = clock.value
    }
    return result
  }

  @Test
  fun `runs while water is in view by day`() {
    assertThat(clockAfter(SECOND)).isPositive()
  }

  @Test
  fun `asks for no frame at night or without water`() {
    assertThat(clockAfter(SECOND, lit = false)).isZero()
  }

  @Test
  fun `stands still while the game is paused`() {
    assertThat(clockAfter(SECOND, isOn = false)).isZero()
  }

  @Test
  fun `stands at the same time with reduced motion`() {
    assertThat(clockAfter(SECOND, isReduced = true)).isZero()
  }
}
