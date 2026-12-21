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
import micropolisj.foundation.map.TileConstants.RIVER
import micropolisj.presentation.client.maplook.NightTint
import micropolisj.presentation.compose.LocalGuiLocale
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** The large map shades the depth of the water in the modern mode, with a GPU and a switch. */
@OptIn(ExperimentalTestApi::class)
class CityMapWaterDepthTest {
  private val city = builtCity()
  private val state = CityMapState(city.mapSource, TILE, StoppedTimer)

  /** The pixels of the map with these settings. */
  private fun pixels(depth: Boolean = true, gpu: Boolean = true): IntArray {
    var result = IntArray(0)
    runComposeUiTest {
      // the software renderer interprets the shaders, so the test lets little time pass
      mainClock.autoAdvance = false
      val shown = CityMapState(city.mapSource, TILE, StoppedTimer)
      shown.waterDepth = depth
      setContent {
        CompositionLocalProvider(
          LocalGuiLocale provides Locale.ENGLISH,
          LocalGpuRendering provides gpu,
        ) {
          Box(Modifier.size(160.dp, 160.dp)) { CityMap(shown) }
        }
      }
      mainClock.advanceTimeBy(100)
      result = onNodeWithTag("map").captureToImage().toPixelMap().buffer
    }
    return result
  }

  private fun lakeBuilt() {
    for (y in 2..7) {
      for (x in 2..7) {
        city.cityMap.setTile(x, y, RIVER)
      }
    }
  }

  @Test
  fun `shades the water only when it is switched on`() {
    lakeBuilt()

    assertThat(pixels()).isNotEqualTo(pixels(depth = false))
  }

  @Test
  fun `leaves the map as it is without a GPU`() {
    lakeBuilt()

    assertThat(pixels(gpu = false)).isEqualTo(pixels(depth = false, gpu = false))
  }

  @Test
  fun `shades nothing in a city without water`() {
    assertThat(pixels()).isEqualTo(pixels(depth = false))
  }

  @Test
  fun `is off at first`() {
    assertThat(state.waterDepth).isFalse()
  }

  @Test
  fun `lets the sun glitter by day`() {
    assertThat(state.glitterLevel(true)).isEqualTo(1f)
  }

  @Test
  fun `lets the sun glitter at night not at all`() {
    state.tint = NightTint.night()

    assertThat(state.glitterLevel(true)).isZero()
  }

  @Test
  fun `lets the sun glitter without a GPU not at all`() {
    assertThat(state.glitterLevel(false)).isZero()
  }

  @Test
  fun `lets the sun glitter with reduced motion not at all`() {
    state.setReducedMotion(true)

    assertThat(state.glitterLevel(true)).isZero()
  }
}
