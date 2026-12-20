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
import micropolisj.foundation.view.SpriteView
import micropolisj.presentation.compose.LocalGuiLocale
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** The large map lets an airplane in flight leave a white trail. */
@OptIn(ExperimentalTestApi::class)
class CityMapSpriteTrailsTest {
  private val airplane = GlidingSprite(64, 80)

  private fun flyingCity(shown: Array<SpriteView>): MapSource {
    val city = builtCity().mapSource
    return MapSource(city.tiles(), city.overlays(), { shown }, RecordedEvents())
  }

  /** The pixels of the map after the trail had time to fade a little, with these settings. */
  private fun pixels(
    trails: Boolean = true,
    running: Boolean = true,
    reduced: Boolean = false,
    gpu: Boolean = true,
  ): IntArray {
    var result = IntArray(0)
    runComposeUiTest {
      mainClock.autoAdvance = false
      val state = CityMapState(flyingCity(arrayOf(airplane)), TILE, StoppedTimer)
      state.spriteTrails = trails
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
      mainClock.advanceTimeBy(500)
      result = onNodeWithTag("map").captureToImage().toPixelMap().buffer
    }
    return result
  }

  private val withoutTrail: IntArray by lazy { pixels(trails = false) }

  @Test
  fun `draws a trail behind the airplane`() {
    assertThat(pixels()).isNotEqualTo(withoutTrail)
  }

  @Test
  fun `draws no trail while the game is paused`() {
    assertThat(pixels(running = false)).isEqualTo(withoutTrail)
  }

  @Test
  fun `draws no trail with reduced motion`() {
    assertThat(pixels(reduced = true)).isEqualTo(pixels(trails = false, reduced = true))
  }

  @Test
  fun `draws no trail without a GPU`() {
    assertThat(pixels(gpu = false)).isEqualTo(pixels(trails = false, gpu = false))
  }

  @Test
  fun `asks for frames while an airplane flies`() {
    val state = CityMapState(flyingCity(arrayOf(airplane)), TILE, StoppedTimer)
    state.spriteTrails = true

    assertThat(state.spritesLeaveTraces()).isTrue()
  }

  @Test
  fun `asks for no frame without a sprite`() {
    val state = CityMapState(flyingCity(emptyArray()), TILE, StoppedTimer)
    state.spriteTrails = true

    assertThat(state.spritesLeaveTraces()).isFalse()
  }

  @Test
  fun `asks for no frame with the switch off`() {
    val state = CityMapState(flyingCity(arrayOf(airplane)), TILE, StoppedTimer)

    assertThat(state.spritesLeaveTraces()).isFalse()
  }
}
