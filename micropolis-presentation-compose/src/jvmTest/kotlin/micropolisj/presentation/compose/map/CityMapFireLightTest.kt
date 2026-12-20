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
import micropolisj.foundation.map.TileConstants.FIRE
import micropolisj.foundation.map.TileConstants.RUBBLE
import micropolisj.presentation.compose.LocalGuiLocale
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** The large map lets a fire glow in the modern mode, with a GPU and when it is switched on. */
@OptIn(ExperimentalTestApi::class)
class CityMapFireLightTest {
  private val city = builtCity()

  /** The pixels of the map at the start, and after [later] milliseconds, with these settings. */
  private fun pixels(
    glow: Boolean = true,
    gpu: Boolean = true,
    running: Boolean = true,
    reduced: Boolean = false,
    fire: Boolean = true,
    later: Long = 0,
    putOut: Boolean = false,
  ): IntArray {
    var result = IntArray(0)
    runComposeUiTest {
      // the software renderer interprets the tile shader, so the test lets little time pass
      mainClock.autoAdvance = false
      val state = CityMapState(city.mapSource, TILE, StoppedTimer)
      state.fireLight = glow
      state.particlesRunning = running
      state.setReducedMotion(reduced)
      city.cityMap.setTile(3, 3, if (fire) FIRE else RUBBLE)
      setContent {
        CompositionLocalProvider(
          LocalGuiLocale provides Locale.ENGLISH,
          LocalGpuRendering provides gpu,
        ) {
          Box(Modifier.size(160.dp, 160.dp)) { CityMap(state) }
        }
      }
      mainClock.advanceTimeBy(100)
      if (putOut) {
        city.cityMap.setTile(3, 3, RUBBLE)
      }
      mainClock.advanceTimeBy(later)
      result = onNodeWithTag("map").captureToImage().toPixelMap().buffer
    }
    return result
  }

  @Test
  fun `is off at first`() {
    assertThat(CityMapState(city.mapSource, TILE, StoppedTimer).fireLight).isFalse()
  }

  @Test
  fun `draws the glow only when it is switched on`() {
    assertThat(pixels()).isNotEqualTo(pixels(glow = false))
  }

  @Test
  fun `leaves the map as it is without a GPU`() {
    assertThat(pixels(gpu = false)).isEqualTo(pixels(glow = false, gpu = false))
  }

  @Test
  fun `draws nothing more in a city without fire`() {
    assertThat(pixels(fire = false)).isEqualTo(pixels(glow = false, fire = false))
  }

  @Test
  fun `flickers while the game runs`() {
    assertThat(pixels(later = 700)).isNotEqualTo(pixels())
  }

  @Test
  fun `glows the same in every frame with reduced motion`() {
    assertThat(pixels(reduced = true, later = 700)).isEqualTo(pixels(reduced = true))
  }

  @Test
  fun `stands still while the game is paused`() {
    assertThat(pixels(running = false, later = 700)).isEqualTo(pixels(running = false))
  }

  @Test
  fun `stops glowing in the next frame when the fire is put out`() {
    assertThat(pixels(putOut = true)).isEqualTo(pixels(glow = false, fire = false))
  }
}
