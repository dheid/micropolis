package micropolisj.presentation.compose.map

import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import micropolisj.foundation.map.TileConstants.FIRE
import micropolisj.foundation.map.TileConstants.RUBBLE
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val SPEED = 5
private const val LATER = 200L

/** The large map lets a fire glow in the modern mode, with a GPU and when it is switched on. */
@OptIn(ExperimentalTestApi::class)
class CityMapFireLightTest {
  private val curtain = Curtain()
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
  ): IntArray =
    drawn.getOrPut(listOf(glow, gpu, running, reduced, fire, later, putOut)) {
      draw(glow, gpu, running, reduced, fire, later, putOut)
    }

  private fun draw(
    glow: Boolean,
    gpu: Boolean,
    running: Boolean,
    reduced: Boolean,
    fire: Boolean,
    later: Long,
    putOut: Boolean,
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
        SmallMap(state, gpu, speed = if (later > 0) SPEED else 1, curtain = curtain)
      }
      curtain.pass(mainClock, 100)
      if (putOut) {
        city.cityMap.setTile(3, 3, RUBBLE)
      }
      curtain.pass(mainClock, later)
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
    assertThat(pixels(later = LATER)).isNotEqualTo(pixels())
  }

  @Test
  fun `glows the same in every frame with reduced motion`() {
    assertThat(pixels(reduced = true, later = LATER)).isEqualTo(pixels(reduced = true))
  }

  @Test
  fun `stands still while the game is paused`() {
    assertThat(pixels(running = false, later = LATER)).isEqualTo(pixels(running = false))
  }

  @Test
  fun `stops glowing in the next frame when the fire is put out`() {
    assertThat(pixels(putOut = true)).isEqualTo(pixels(glow = false, fire = false))
  }

  private companion object {
    // several tests compare with the same picture, so each is drawn only once
    val drawn = mutableMapOf<List<Any>, IntArray>()
  }
}
