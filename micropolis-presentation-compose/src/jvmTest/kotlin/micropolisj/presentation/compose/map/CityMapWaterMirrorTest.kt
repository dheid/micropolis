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
import micropolisj.foundation.map.TileConstants.ROADS
import micropolisj.presentation.client.maplook.NightTint
import micropolisj.presentation.compose.LocalGuiLocale
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/**
 * The large map lights the night with lamps in the modern mode, with a GPU and when switched on.
 */
@OptIn(ExperimentalTestApi::class)
class CityMapWaterMirrorTest {
  private val city = builtCity()

  /** The pixels of the map with these settings. */
  private fun pixels(
    mirror: Boolean = true,
    gpu: Boolean = true,
    night: Boolean = true,
    road: Boolean = true,
  ): IntArray {
    var result = IntArray(0)
    runComposeUiTest {
      // the software renderer interprets the tile shader, so the test lets little time pass
      mainClock.autoAdvance = false
      val state = CityMapState(city.mapSource, TILE, StoppedTimer)
      state.nightLights = true
      state.waterMirror = mirror
      if (night) {
        state.tint = NightTint.night()
      }
      if (road) {
        city.cityMap.setTile(3, 3, ROADS)
        city.cityMap.setTile(3, 4, RIVER)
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
      result = onNodeWithTag("map").captureToImage().toPixelMap().buffer
    }
    return result
  }

  @Test
  fun `mirrors the lights only when it is switched on`() {
    assertThat(pixels()).isNotEqualTo(pixels(mirror = false))
  }

  @Test
  fun `mirrors nothing by day`() {
    assertThat(pixels(night = false)).isEqualTo(pixels(mirror = false, night = false))
  }

  @Test
  fun `leaves the map as it is without a GPU`() {
    assertThat(pixels(gpu = false)).isEqualTo(pixels(mirror = false, gpu = false))
  }

  @Test
  fun `mirrors nothing in a city without roads`() {
    assertThat(pixels(road = false)).isEqualTo(pixels(mirror = false, road = false))
  }

  @Test
  fun `is off at first`() {
    assertThat(CityMapState(city.mapSource, TILE, StoppedTimer).waterMirror).isFalse()
  }
}
