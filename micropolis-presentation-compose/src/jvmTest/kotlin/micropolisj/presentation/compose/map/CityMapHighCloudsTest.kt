package micropolisj.presentation.compose.map

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import java.util.Locale
import micropolisj.presentation.compose.LocalGuiLocale
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val DRIFT_MILLIS = 6_000L
private const val FAR_OUT = 0.25f
private const val NEAR = 1f
private const val BOX = 640

/** The large map lays haze and clouds over the city when zoomed far out, with a GPU, when on. */
@OptIn(ExperimentalTestApi::class)
class CityMapHighCloudsTest {
  private val city = builtCity()

  /** The pixels of the map with these settings, after [millis] milliseconds. */
  private fun pixels(
    clouds: Boolean = true,
    gpu: Boolean = true,
    density: Float = FAR_OUT,
    reduced: Boolean = false,
    running: Boolean = true,
    millis: Long = 100,
  ): IntArray {
    var result = IntArray(0)
    runComposeUiTest {
      // the software renderer interprets the tile shader, so the test lets little time pass
      mainClock.autoAdvance = false
      val state = CityMapState(city.mapSource, TILE, StoppedTimer)
      state.highClouds = clouds
      state.setReducedMotion(reduced)
      state.particlesRunning = running
      setContent {
        CompositionLocalProvider(
          LocalGuiLocale provides Locale.ENGLISH,
          LocalGpuRendering provides gpu,
          LocalDensity provides Density(density),
        ) {
          Box(Modifier.size(BOX.dp, BOX.dp)) { CityMap(state) }
        }
      }
      mainClock.advanceTimeBy(100)
      mainClock.advanceTimeBy(millis)
      result = onNodeWithTag("map").captureToImage().toPixelMap().buffer
    }
    return result
  }

  @Test
  fun `draws haze and clouds when zoomed far out`() {
    assertThat(pixels()).isNotEqualTo(pixels(clouds = false))
  }

  @Test
  fun `leaves the map as it is at tiles of sixteen pixels`() {
    assertThat(pixels(density = NEAR)).isEqualTo(pixels(clouds = false, density = NEAR))
  }

  @Test
  fun `leaves the map as it is without a GPU`() {
    assertThat(pixels(gpu = false)).isEqualTo(pixels(clouds = false, gpu = false))
  }

  @Test
  fun `lets the clouds drift while the game runs`() {
    assertThat(pixels(millis = DRIFT_MILLIS)).isNotEqualTo(pixels())
  }

  @Test
  fun `lets the clouds stand still with reduced motion`() {
    assertThat(pixels(reduced = true, millis = DRIFT_MILLIS)).isEqualTo(pixels(reduced = true))
  }

  @Test
  fun `lets the clouds stand still while the game is paused`() {
    assertThat(pixels(running = false, millis = DRIFT_MILLIS)).isEqualTo(pixels(running = false))
  }

  @Test
  fun `is off at first`() {
    assertThat(CityMapState(city.mapSource, TILE, StoppedTimer).highClouds).isFalse()
  }
}
