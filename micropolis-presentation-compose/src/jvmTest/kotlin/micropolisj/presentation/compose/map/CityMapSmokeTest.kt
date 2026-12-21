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
import micropolisj.foundation.view.MapSource
import micropolisj.presentation.compose.LocalGuiLocale
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** The large map lets smoke rise from the chimneys of a working coal power plant. */
@OptIn(ExperimentalTestApi::class)
class CityMapSmokeTest {
  /** The first column and row of the part of the map that shows the coal power plant. */
  private val plantColumn = 16
  private val plantRow = 20

  private val city: MapSource = builtCity().mapSource

  /** The pixels of the map after the smoke had time to rise, with these settings. */
  private fun pixels(
    smoke: Boolean = true,
    running: Boolean = true,
    reduced: Boolean = false,
    gpu: Boolean = true,
  ): IntArray {
    var result = IntArray(0)
    runComposeUiTest {
      // the software renderer interprets the tile shader, so the test lets little time pass
      mainClock.autoAdvance = false
      val state = CityMapState(city, TILE, StoppedTimer)
      state.chimneySmoke = smoke
      state.particlesRunning = running
      state.setReducedMotion(reduced)
      setContent {
        CompositionLocalProvider(
          LocalGuiLocale provides Locale.ENGLISH,
          LocalGpuRendering provides gpu,
        ) {
          Box(Modifier.size(160.dp, 160.dp)) { CityMap(state) }
        }
      }
      mainClock.advanceTimeBy(100)
      state.view.scrollTo(plantColumn * TILE, plantRow * TILE)
      mainClock.advanceTimeBy(1500)
      result = onNodeWithTag("map").captureToImage().toPixelMap().buffer
    }
    return result
  }

  private val withoutSmoke: IntArray by lazy { pixels(smoke = false) }

  @Test
  fun `draws smoke over a working coal power plant`() {
    assertThat(pixels()).isNotEqualTo(withoutSmoke)
  }

  @Test
  fun `draws no smoke while the game is paused`() {
    assertThat(pixels(running = false)).isEqualTo(withoutSmoke)
  }

  @Test
  fun `draws no smoke with reduced motion`() {
    assertThat(pixels(reduced = true)).isEqualTo(pixels(smoke = false, reduced = true))
  }

  @Test
  fun `draws no smoke without a GPU`() {
    assertThat(pixels(gpu = false)).isEqualTo(pixels(smoke = false, gpu = false))
  }
}
