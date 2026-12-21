package micropolisj.presentation.compose.effect

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.State
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val FRAMES_PER_SECOND = 4
private const val PERIOD_MILLIS = 60_000
private const val SPEED = 10
private const val RUN_MILLIS = 600L

/** The effects of the map run as many times faster as the speed says. */
@OptIn(ExperimentalTestApi::class)
class EffectSpeedTest {
  private fun clockAt(speed: Int, isOn: Boolean = true, isReduced: Boolean = false): Int {
    var result = -1
    runComposeUiTest {
      mainClock.autoAdvance = false
      lateinit var clock: State<Int>
      setContent {
        CompositionLocalProvider(LocalEffectSpeed provides speed) {
          clock = rememberLoopClock({ true }, isOn, isReduced, FRAMES_PER_SECOND, PERIOD_MILLIS)
        }
      }
      mainClock.advanceTimeBy(RUN_MILLIS)
      result = clock.value
    }
    return result
  }

  private fun advancesAt(speed: Int): Int {
    val source = FadingSource(settlesAfterAdvances = Int.MAX_VALUE)
    runComposeUiTest {
      mainClock.autoAdvance = false
      setContent {
        CompositionLocalProvider(LocalEffectSpeed provides speed) {
          ParticleLayer(source, true, 16)
        }
      }
      mainClock.advanceTimeBy(RUN_MILLIS)
    }
    return source.advances
  }

  @Test
  fun `lets the clock of an effect run faster`() {
    assertThat(clockAt(SPEED)).isEqualTo(SPEED * clockAt(1))
  }

  @Test
  fun `leaves a clock that is off alone`() {
    assertThat(clockAt(SPEED, isOn = false)).isZero()
  }

  @Test
  fun `leaves a clock with reduced motion alone`() {
    assertThat(clockAt(SPEED, isReduced = true)).isZero()
  }

  @Test
  fun `moves the particles in more steps of the same length`() {
    assertThat(advancesAt(SPEED)).isEqualTo(SPEED * advancesAt(1))
  }
}
