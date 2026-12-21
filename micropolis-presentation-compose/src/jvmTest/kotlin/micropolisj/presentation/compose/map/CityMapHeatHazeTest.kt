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

/** The large map lets the air above fires and power plants shimmer, when it is switched on. */
@OptIn(ExperimentalTestApi::class)
class CityMapHeatHazeTest {
  private val city = builtCity()

  /** What the map shows after [later] milliseconds with these settings, and its effects then. */
  private class Shown(val pixels: IntArray, val hazeEffects: Int)

  private fun shown(
    haze: Boolean = true,
    gpu: Boolean = true,
    running: Boolean = true,
    reduced: Boolean = false,
    fire: Boolean = true,
    later: Long = 0,
    putOut: Boolean = false,
  ): Shown {
    var pixels = IntArray(0)
    var effects = 0
    runComposeUiTest {
      // the software renderer interprets the shaders, so the test lets little time pass
      mainClock.autoAdvance = false
      val state = CityMapState(city.mapSource, TILE, StoppedTimer)
      state.heatHaze = haze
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
      pixels = onNodeWithTag("map").captureToImage().toPixelMap().buffer
      effects = state.postEffects.size
    }
    return Shown(pixels, effects)
  }

  @Test
  fun `is off at first`() {
    assertThat(CityMapState(city.mapSource, TILE, StoppedTimer).heatHaze).isFalse()
  }

  @Test
  fun `bends the map over a fire when it is switched on`() {
    assertThat(shown().pixels).isNotEqualTo(shown(haze = false).pixels)
  }

  @Test
  fun `puts the haze among the effects while a fire is in view`() {
    assertThat(shown().hazeEffects).isEqualTo(1)
  }

  @Test
  fun `shimmers while the game runs`() {
    assertThat(shown(later = 400).pixels).isNotEqualTo(shown().pixels)
  }

  @Test
  fun `leaves the map as it is without a GPU`() {
    assertThat(shown(gpu = false).pixels).isEqualTo(shown(haze = false, gpu = false).pixels)
  }

  @Test
  fun `has no effect in a view without a hot tile`() {
    assertThat(shown(fire = false).hazeEffects).isZero()
  }

  @Test
  fun `leaves the map as it is in a view without a hot tile`() {
    assertThat(shown(fire = false).pixels).isEqualTo(shown(haze = false, fire = false).pixels)
  }

  @Test
  fun `has no effect while the switch is off`() {
    assertThat(shown(haze = false).hazeEffects).isZero()
  }

  @Test
  fun `has no effect with reduced motion`() {
    assertThat(shown(reduced = true).hazeEffects).isZero()
  }

  @Test
  fun `leaves the map as it is with reduced motion`() {
    assertThat(shown(reduced = true).pixels).isEqualTo(shown(haze = false, reduced = true).pixels)
  }

  @Test
  fun `has no effect while the game is paused`() {
    assertThat(shown(running = false).hazeEffects).isZero()
  }

  @Test
  fun `takes the haze away when the fire is put out`() {
    assertThat(shown(putOut = true).hazeEffects).isZero()
  }

  @Test
  fun `draws the map as before when the fire is put out`() {
    // the next frame takes the haze away
    assertThat(shown(putOut = true, later = 100).pixels)
      .isEqualTo(shown(haze = false, putOut = true, later = 100).pixels)
  }
}
