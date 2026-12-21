package micropolisj.presentation.compose.light

import androidx.compose.runtime.State
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val SECOND = 1000L

/**
 * The clock of the drift of the clouds asks for frames only while the sun shines and the game runs.
 */
@OptIn(ExperimentalTestApi::class)
class CloudShadowClockTest {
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
      setContent { clock = rememberCloudClock({ lit }, isOn, isReduced) }
      mainClock.advanceTimeBy(millis)
      result = clock.value
    }
    return result
  }

  @Test
  fun `runs while the sun shines`() {
    assertThat(clockAfter(SECOND)).isPositive()
  }

  @Test
  fun `asks for no frame without sun`() {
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
