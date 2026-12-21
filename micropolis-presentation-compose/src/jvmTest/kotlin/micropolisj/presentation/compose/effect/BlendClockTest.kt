package micropolisj.presentation.compose.effect

import androidx.compose.runtime.State
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val SECOND = 1000L

/** The clock of the blend asks for frames only while a tile that blends is in view. */
@OptIn(ExperimentalTestApi::class)
class BlendClockTest {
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
      setContent { clock = rememberBlendClock({ lit }, isOn, isReduced) }
      mainClock.advanceTimeBy(millis)
      result = clock.value
    }
    return result
  }

  @Test
  fun `runs while a tile that blends is in view`() {
    assertThat(clockAfter(SECOND)).isPositive()
  }

  @Test
  fun `asks for no frame without a tile that blends in view`() {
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

  @Test
  fun `draws about twenty frames a second`() {
    assertThat(clockAfter(SECOND)).isBetween(SECOND.toInt() - 100, SECOND.toInt())
  }
}
