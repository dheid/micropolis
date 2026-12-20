package micropolisj.presentation.compose.motion

import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import micropolisj.presentation.client.maplook.motion.RadiationGlow
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val SECOND = 1000L

/** The clock of the glow asks for frames only while a tile glows, and not often. */
@OptIn(ExperimentalTestApi::class)
class RadiationClockTest {
  /** The time the clock shows after [action] changed what it follows and [millis] passed. */
  private fun clockAfter(
    millis: Long,
    glowing: Boolean = true,
    isOn: Boolean = true,
    isReduced: Boolean = false,
  ): Int {
    var result = -1
    runComposeUiTest {
      mainClock.autoAdvance = false
      var glows by mutableStateOf(glowing)
      lateinit var clock: State<Int>
      setContent { clock = rememberRadiationClock({ glows }, isOn, isReduced) }
      mainClock.advanceTimeBy(millis)
      result = clock.value
    }
    return result
  }

  @Test
  fun `runs while a tile glows`() {
    assertThat(clockAfter(SECOND)).isPositive()
  }

  @Test
  fun `stops asking for frames when the waste is cleaned`() {
    var later = -1
    var stopped = -2
    runComposeUiTest {
      mainClock.autoAdvance = false
      var glows by mutableStateOf(true)
      lateinit var clock: State<Int>
      setContent { clock = rememberRadiationClock({ glows }, isOn = true, isReduced = false) }
      mainClock.advanceTimeBy(SECOND)
      glows = false
      mainClock.advanceTimeBy(SECOND)
      stopped = clock.value
      mainClock.advanceTimeBy(SECOND)
      later = clock.value
    }

    assertThat(later).isEqualTo(stopped)
  }

  @Test
  fun `asks for no frame in a city without radiation`() {
    assertThat(clockAfter(SECOND, glowing = false)).isZero()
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
  fun `changes no more often than the frame rate`() {
    var changes = 0
    runComposeUiTest {
      mainClock.autoAdvance = false
      lateinit var clock: State<Int>
      setContent { clock = rememberRadiationClock({ true }, isOn = true, isReduced = false) }
      var last = clock.value
      repeat(SECOND.toInt() / STEP) {
        mainClock.advanceTimeBy(STEP.toLong())
        if (clock.value != last) {
          changes++
          last = clock.value
        }
      }
    }

    assertThat(changes).isLessThanOrEqualTo(RadiationGlow.GLOW_FRAMES_PER_SECOND + 1)
  }

  private companion object {
    // the test clock advances by whole frames of this many milliseconds
    const val STEP = 16
  }
}
