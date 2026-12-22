package micropolisj.presentation.compose.map

import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import micropolisj.presentation.client.maplook.NightTint
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val DRIFT_MILLIS = 300L
private const val SPEED = 10
private const val CLOUD_EDGE_COLUMN = 28
private const val CLOUD_EDGE_ROW = 3

/**
 * The large map lays the shadows of clouds over the city in the modern mode, with a GPU, when on.
 */
@OptIn(ExperimentalTestApi::class)
class CityMapCloudShadowsTest {
  private val curtain = Curtain()
  private val city = builtCity()

  /** The pixels of the map with these settings, after [millis] milliseconds. */
  private fun pixels(
    clouds: Boolean = true,
    gpu: Boolean = true,
    night: Boolean = false,
    reduced: Boolean = false,
    millis: Long = 32,
  ): IntArray =
    drawn.getOrPut(listOf(clouds, gpu, night, reduced, millis)) {
      draw(clouds, gpu, night, reduced, millis)
    }

  private fun draw(
    clouds: Boolean,
    gpu: Boolean,
    night: Boolean,
    reduced: Boolean,
    millis: Long,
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
        SmallMap(state, gpu, speed = SPEED, curtain = curtain)
      }
      curtain.pass(mainClock, 100)
      // the shadow of a cloud begins in this part of the map
      state.view.scrollTo(CLOUD_EDGE_COLUMN * TILE, CLOUD_EDGE_ROW * TILE)
      curtain.pass(mainClock, millis)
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

  private companion object {
    // several tests compare with the same picture, so each is drawn only once
    val drawn = mutableMapOf<List<Any>, IntArray>()
  }
}
