package micropolisj.presentation.compose.map

import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import micropolisj.foundation.map.TileConstants.RADTILE
import micropolisj.foundation.timing.WindDirection
import micropolisj.foundation.view.MapSource
import micropolisj.foundation.view.SpriteKind
import micropolisj.foundation.view.SpriteView
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val WASTE_COLUMN = 4
private const val WASTE_ROW = 4
private const val SPEED = 5

/** The large map draws the debris of a tornado and the glow of radioactive tiles. */
@OptIn(ExperimentalTestApi::class)
class CityMapDisasterScreenTest {
  private val curtain = Curtain()

  private fun cityWith(waste: Boolean, shown: Array<SpriteView>): MapSource {
    val built = builtCity()
    if (waste) {
      built.cityMap.setTile(WASTE_COLUMN, WASTE_ROW, RADTILE)
    }
    val city = built.mapSource
    return MapSource(
      city.tiles(),
      city.overlays(),
      { shown },
      RecordedEvents(),
      { WindDirection.EAST },
    )
  }

  /** The pixels of the map [millis] after it was shown, with these settings. */
  private fun pixels(
    shown: List<SpriteView> = emptyList(),
    waste: Boolean = false,
    on: Boolean = true,
    running: Boolean = true,
    reduced: Boolean = false,
    gpu: Boolean = true,
    millis: Long = 100,
  ): IntArray =
    drawn.getOrPut(listOf(shown, waste, on, running, reduced, gpu, millis)) {
      draw(shown, waste, on, running, reduced, gpu, millis)
    }

  private fun draw(
    shown: List<SpriteView>,
    waste: Boolean,
    on: Boolean,
    running: Boolean,
    reduced: Boolean,
    gpu: Boolean,
    millis: Long,
  ): IntArray {
    var result = IntArray(0)
    runComposeUiTest {
      mainClock.autoAdvance = false
      val state = CityMapState(cityWith(waste, shown.toTypedArray()), TILE, StoppedTimer)
      state.disasterEffects = on
      state.particlesRunning = running
      state.setReducedMotion(reduced)
      setContent {
        SmallMap(state, gpu, speed = SPEED, curtain = curtain)
      }
      curtain.pass(mainClock, millis)
      result = onNodeWithTag("map").captureToImage().toPixelMap().buffer
    }
    return result
  }

  @Test
  fun `draws debris around the tornado`() {
    assertThat(pixels(listOf(tornado))).isNotEqualTo(pixels(listOf(tornado), on = false))
  }

  @Test
  fun `lets the debris stand still while the game is paused`() {
    assertThat(pixels(listOf(tornado), running = false, millis = 60))
      .isEqualTo(pixels(listOf(tornado), running = false, millis = 300))
  }

  @Test
  fun `lets the debris move while the game runs`() {
    assertThat(pixels(listOf(tornado), millis = 60))
      .isNotEqualTo(pixels(listOf(tornado), millis = 300))
  }

  @Test
  fun `draws no debris with reduced motion`() {
    assertThat(pixels(listOf(tornado), reduced = true))
      .isEqualTo(pixels(listOf(tornado), on = false, reduced = true))
  }

  @Test
  fun `draws no debris without a GPU`() {
    assertThat(pixels(listOf(tornado), gpu = false))
      .isEqualTo(pixels(listOf(tornado), on = false, gpu = false))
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
    assertThat(pixels(waste = true, millis = 150)).isNotEqualTo(pixels(waste = true, millis = 350))
  }

  @Test
  fun `glows steadily with reduced motion`() {
    assertThat(pixels(waste = true, reduced = true, millis = 150))
      .isEqualTo(pixels(waste = true, reduced = true, millis = 350))
  }

  @Test
  fun `still glows with reduced motion`() {
    assertThat(pixels(waste = true, reduced = true))
      .isNotEqualTo(pixels(waste = true, on = false, reduced = true))
  }

  private companion object {
    val tornado = DisasterSprite(SpriteKind.TOR, 64, 64)

    // several tests compare with the same picture, so each is drawn only once
    val drawn = mutableMapOf<List<Any>, IntArray>()
  }
}
