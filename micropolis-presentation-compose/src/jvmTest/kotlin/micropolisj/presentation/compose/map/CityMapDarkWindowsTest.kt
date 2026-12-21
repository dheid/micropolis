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
import micropolisj.foundation.map.TileConstants.CZB
import micropolisj.presentation.client.maplook.NightTint
import micropolisj.presentation.compose.LocalGuiLocale
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val CENTER = 4
private const val ZONE_TILES = 3

/** The large map darkens the windows of a zone without power at night, with a GPU and when on. */
@OptIn(ExperimentalTestApi::class)
class CityMapDarkWindowsTest {
  private val city = builtCity()

  /** The pixels of the map with these settings. */
  private fun pixels(
    dark: Boolean = true,
    gpu: Boolean = true,
    night: Boolean = true,
    paused: Boolean = false,
  ): IntArray {
    var result = IntArray(0)
    runComposeUiTest {
      // the software renderer interprets the tile shader, so the test lets little time pass
      mainClock.autoAdvance = false
      val state = CityMapState(city.mapSource, TILE, StoppedTimer)
      state.darkWithoutPower = dark
      state.particlesRunning = !paused
      if (night) {
        state.tint = NightTint.night()
      }
      for (row in 0 until ZONE_TILES) {
        for (column in 0 until ZONE_TILES) {
          city.cityMap.setTile(
            CENTER - 1 + column,
            CENTER - 1 + row,
            CZB - ZONE_TILES - 1 + row * ZONE_TILES + column,
          )
        }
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
  fun `darkens the windows only when the effect is switched on`() {
    assertThat(pixels()).isNotEqualTo(pixels(dark = false))
  }

  @Test
  fun `darkens no windows by day`() {
    assertThat(pixels(night = false)).isEqualTo(pixels(dark = false, night = false))
  }

  @Test
  fun `leaves the map as it is without a GPU`() {
    assertThat(pixels(gpu = false)).isEqualTo(pixels(dark = false, gpu = false))
  }

  @Test
  fun `keeps the blackout while the game is paused`() {
    assertThat(pixels(paused = true)).isNotEqualTo(pixels(dark = false, paused = true))
  }
}
