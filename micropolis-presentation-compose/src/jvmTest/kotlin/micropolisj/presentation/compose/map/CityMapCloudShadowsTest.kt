package micropolisj.presentation.compose.map

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toPixelMap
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

private const val DRIFT_MILLIS = 3_000L
private const val CLOUD_EDGE_COLUMN = 28
private const val CLOUD_EDGE_ROW = 3

/**
 * The large map lays the shadows of clouds over the city in the modern mode, with a GPU, when on.
 */
@OptIn(ExperimentalTestApi::class)
class CityMapCloudShadowsTest {
  private val city = builtCity()

  /** The pixels of the map with these settings, after [millis] milliseconds. */
  private fun pixels(
    clouds: Boolean = true,
    gpu: Boolean = true,
    night: Boolean = false,
    reduced: Boolean = false,
    millis: Long = 100,
  ): IntArray {
    var result = IntArray(0)
    runComposeUiTest {
      // the software renderer interprets the tile shader, so the test lets little time pass
      mainClock.autoAdvance = false
      val state = CityMapState(city.mapSource, TILE, StoppedTimer)
      state.cloudShadows = clouds
      state.setReducedMotion(reduced)
      state.particlesRunning = true
      if (night) {
        state.tint = NightTint.night()
      }
      setContent {
        CompositionLocalProvider(
          LocalGuiLocale provides Locale.ENGLISH,
          LocalGpuRendering provides gpu,
        ) {
          Box(Modifier.size(160.dp, 160.dp)) { CityMap(state) }
        }
      }
      mainClock.advanceTimeBy(100)
      // the shadow of a cloud begins in this part of the map
      state.view.scrollTo(CLOUD_EDGE_COLUMN * TILE, CLOUD_EDGE_ROW * TILE)
      mainClock.advanceTimeBy(millis)
      result = onNodeWithTag("map").captureToImage().toPixelMap().buffer
    }
    return result
  }

  @Test
  fun `draws the shadows only when they are switched on`() {
    assertThat(pixels()).isNotEqualTo(pixels(clouds = false))
  }

  @Test
  fun `leaves the map as it is without a GPU`() {
    assertThat(pixels(gpu = false)).isEqualTo(pixels(clouds = false, gpu = false))
  }

  @Test
  fun `draws no shadow by night`() {
    assertThat(pixels(night = true)).isEqualTo(pixels(clouds = false, night = true))
  }

  @Test
  fun `lets the shadows drift while the game runs`() {
    assertThat(pixels(millis = DRIFT_MILLIS)).isNotEqualTo(pixels())
  }

  @Test
  fun `lets the shadows stand still with reduced motion`() {
    assertThat(pixels(reduced = true, millis = DRIFT_MILLIS)).isEqualTo(pixels(reduced = true))
  }

  @Test
  fun `is off at first`() {
    assertThat(CityMapState(city.mapSource, TILE, StoppedTimer).cloudShadows).isFalse()
  }
}
