package micropolisj.presentation.compose.map

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import java.util.Locale
import micropolisj.presentation.client.maplook.NightTint
import micropolisj.presentation.compose.LocalGuiLocale
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val HEADLIGHT = 0xFFFFF4B0.toInt()
private const val DENSE = 240

/** The large map drives small cars on the roads in place of the classic traffic tiles. */
@OptIn(ExperimentalTestApi::class)
class CityMapCarsTest {
  private val state = CityMapState(roadCity(DENSE), TILE, StoppedTimer)

  // the software renderer interprets the tile shader, so the test lets little time pass

  private fun ComposeUiTest.map(cars: Boolean, gpu: Boolean = true): IntArray {
    mainClock.autoAdvance = false
    state.drivingCars = cars
    setContent {
      CompositionLocalProvider(
        LocalGuiLocale provides Locale.ENGLISH,
        LocalGpuRendering provides gpu,
      ) {
        Box(Modifier.size(320.dp, 160.dp)) { CityMap(state) }
      }
    }
    mainClock.advanceTimeBy(600)
    return onNodeWithTag("map").captureToImage().toPixelMap().buffer
  }

  @Test
  fun `lights the cars at night`() = runComposeUiTest {
    state.particlesRunning = true
    state.tint = NightTint.night()

    assertThat(map(cars = true)).contains(HEADLIGHT)
  }

  @Test
  fun `has no car while the game is paused`() = runComposeUiTest {
    state.tint = NightTint.night()

    assertThat(map(cars = true)).doesNotContain(HEADLIGHT)
  }

  @Test
  fun `has no car with reduced motion`() = runComposeUiTest {
    state.setReducedMotion(true)
    state.particlesRunning = true
    state.tint = NightTint.night()

    assertThat(map(cars = true)).doesNotContain(HEADLIGHT)
  }

  @Test
  fun `has no car without a GPU`() = runComposeUiTest {
    state.particlesRunning = true
    state.tint = NightTint.night()

    assertThat(map(cars = true, gpu = false)).doesNotContain(HEADLIGHT)
  }

  @Test
  fun `has no car with the switch off`() = runComposeUiTest {
    state.particlesRunning = true
    state.tint = NightTint.night()

    assertThat(map(cars = false)).doesNotContain(HEADLIGHT)
  }
}
