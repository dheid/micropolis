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
import micropolisj.foundation.map.TileConstants.RADTILE
import micropolisj.foundation.view.MapSource
import micropolisj.foundation.view.SpriteKind
import micropolisj.foundation.view.SpriteView
import micropolisj.presentation.compose.LocalGuiLocale
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val WASTE_COLUMN = 4
private const val WASTE_ROW = 4

/** The large map draws the debris of a tornado and the glow of radioactive tiles. */
@OptIn(ExperimentalTestApi::class)
class CityMapDisasterScreenTest {
  private val tornado = DisasterSprite(SpriteKind.TOR, 64, 64)

  private fun cityWith(waste: Boolean, shown: Array<SpriteView>): MapSource {
    val built = builtCity()
    if (waste) {
      built.cityMap.setTile(WASTE_COLUMN, WASTE_ROW, RADTILE)
    }
    val city = built.mapSource
    return MapSource(city.tiles(), city.overlays(), { shown }, RecordedEvents())
  }

  /** The pixels of the map [millis] after it was shown, with these settings. */
  private fun pixels(
    shown: Array<SpriteView> = emptyArray(),
    waste: Boolean = false,
    on: Boolean = true,
    running: Boolean = true,
    reduced: Boolean = false,
    gpu: Boolean = true,
    millis: Long = 500,
  ): IntArray {
    var result = IntArray(0)
    runComposeUiTest {
      mainClock.autoAdvance = false
      val state = CityMapState(cityWith(waste, shown), TILE, StoppedTimer)
      state.disasterEffects = on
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
      mainClock.advanceTimeBy(millis)
      result = onNodeWithTag("map").captureToImage().toPixelMap().buffer
    }
    return result
  }

  @Test
  fun `draws debris around the tornado`() {
    assertThat(pixels(arrayOf(tornado))).isNotEqualTo(pixels(arrayOf(tornado), on = false))
  }

  @Test
  fun `lets the debris stand still while the game is paused`() {
    assertThat(pixels(arrayOf(tornado), running = false, millis = 300))
      .isEqualTo(pixels(arrayOf(tornado), running = false, millis = 1500))
  }

  @Test
  fun `lets the debris move while the game runs`() {
    assertThat(pixels(arrayOf(tornado), millis = 300))
      .isNotEqualTo(pixels(arrayOf(tornado), millis = 1500))
  }

  @Test
  fun `draws no debris with reduced motion`() {
    assertThat(pixels(arrayOf(tornado), reduced = true))
      .isEqualTo(pixels(arrayOf(tornado), on = false, reduced = true))
  }

  @Test
  fun `draws no debris without a GPU`() {
    assertThat(pixels(arrayOf(tornado), gpu = false))
      .isEqualTo(pixels(arrayOf(tornado), on = false, gpu = false))
  }

  @Test
  fun `glows over radioactive tiles`() {
    assertThat(pixels(waste = true)).isNotEqualTo(pixels(waste = true, on = false))
  }

  @Test
  fun `glows no more in a city without radiation`() {
    assertThat(pixels()).isEqualTo(pixels(on = false))
  }

  @Test
  fun `glows not without a GPU`() {
    assertThat(pixels(waste = true, gpu = false))
      .isEqualTo(pixels(waste = true, on = false, gpu = false))
  }

  @Test
  fun `pulses while the game runs`() {
    assertThat(pixels(waste = true, millis = 600)).isNotEqualTo(pixels(waste = true, millis = 1800))
  }

  @Test
  fun `glows steadily with reduced motion`() {
    assertThat(pixels(waste = true, reduced = true, millis = 600))
      .isEqualTo(pixels(waste = true, reduced = true, millis = 1800))
  }

  @Test
  fun `still glows with reduced motion`() {
    assertThat(pixels(waste = true, reduced = true))
      .isNotEqualTo(pixels(waste = true, on = false, reduced = true))
  }
}
