package micropolisj.presentation.compose.map

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val DRIFT_MILLIS = 600L
private const val SPEED = 10

/** The large map lets the clouds drift with the wind of its city while they show. */
@OptIn(ExperimentalTestApi::class)
class CityMapCloudCourseTest {
  private val curtain = Curtain()
  private val city = builtCity()

  private fun shiftAfter(running: Boolean): Float {
    var result = 0f
    runComposeUiTest {
      mainClock.autoAdvance = false
      val state = CityMapState(city.mapSource, TILE, StoppedTimer)
      state.cloudShadows = true
      state.particlesRunning = running
      setContent { SmallMap(state, true, speed = SPEED, curtain = curtain) }
      curtain.pass(mainClock, DRIFT_MILLIS)
      result = state.clouds.shiftX + state.clouds.shiftY
    }
    return result
  }

  @Test
  fun `moves the clouds while the game runs`() {
    assertThat(shiftAfter(running = true)).isPositive()
  }

  @Test
  fun `leaves the clouds where they are while the game is paused`() {
    assertThat(shiftAfter(running = false)).isZero()
  }
}
