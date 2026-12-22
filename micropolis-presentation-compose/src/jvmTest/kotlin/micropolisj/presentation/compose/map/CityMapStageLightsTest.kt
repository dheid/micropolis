package micropolisj.presentation.compose.map

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import micropolisj.foundation.map.TileConstants.OPEN_AIR_STAGE
import micropolisj.presentation.client.maplook.NightTint
import micropolisj.presentation.compose.map.layers.LocalMapProbe
import micropolisj.presentation.compose.map.layers.MapGroup
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val CENTER = 4
private const val WIDTH = 10 * TILE
private const val ORIGIN_X = CENTER * TILE + TILE / 2

// two tiles up the middle beam, over the ground above the stage
private const val BEAM_X = ORIGIN_X + 1
private const val BEAM_Y = CENTER * TILE + TILE / 2 - 5 - 2 * TILE
private const val FAR_X = (CENTER + 4) * TILE + TILE / 2
private const val FAR_Y = CENTER * TILE + TILE / 2

private const val SETTLED = 300L
private const val LATER = 1000L

/** Colored beams sweep over the open-air stage of the large map at night, when switched on. */
@OptIn(ExperimentalTestApi::class)
class CityMapStageLightsTest {
  private val city = builtCity()

  private class Shown(val beam: Int, val far: Int, val drawn: Set<MapGroup>)

  private fun shown(
    on: Boolean = true,
    gpu: Boolean = true,
    running: Boolean = true,
    reduced: Boolean = false,
    night: Boolean = true,
    powered: Boolean = true,
    stage: Boolean = true,
    // closed while time passes for a test that looks at the picture only; null counts every frame
    curtain: Curtain? = null,
  ): Shown {
    lateinit var pixels: PixelMap
    val counter = MapDrawCounter()
    if (stage) build(powered) else city.cityMap.setTilePower(CENTER, CENTER, true)
    runComposeUiTest {
      mainClock.autoAdvance = false
      val state = CityMapState(city.mapSource, TILE, StoppedTimer)
      state.stageLights = on
      state.setReducedMotion(reduced)
      // after it, so that the reduced motion alone has to stop the sweep
      state.particlesRunning = running
      if (night) state.tint = NightTint.night()
      setContent {
        CompositionLocalProvider(LocalMapProbe provides counter) {
          SmallMap(state, gpu, width = WIDTH, curtain = curtain)
        }
      }
      if (curtain == null) {
        mainClock.advanceTimeBy(SETTLED)
        counter.forget()
        mainClock.advanceTimeBy(LATER)
      } else {
        curtain.pass(mainClock, SETTLED)
      }
      pixels = onNodeWithTag("map").captureToImage().toPixelMap()
    }
    return Shown(pixels.at(BEAM_X, BEAM_Y), pixels.at(FAR_X, FAR_Y), counter.groups)
  }

  private fun picture(on: Boolean = true, night: Boolean = true, reduced: Boolean = false): Shown =
    shown(on = on, night = night, reduced = reduced, curtain = Curtain())

  private fun PixelMap.at(x: Int, y: Int): Int = buffer[y * width + x]

  private fun build(powered: Boolean) {
    for (row in 0 until 3) {
      for (column in 0 until 3) {
        val tile = (OPEN_AIR_STAGE.code + (row - 1) * 3 + column - 1).toChar()
        city.cityMap.setTile(CENTER - 1 + column, CENTER - 1 + row, tile)
      }
    }
    city.cityMap.setTilePower(CENTER, CENTER, powered)
  }

  private fun brightness(argb: Int): Int =
    (argb shr 16 and 0xff) + (argb shr 8 and 0xff) + (argb and 0xff)

  @Test
  fun `is off at first`() {
    assertThat(CityMapState(city.mapSource, TILE, StoppedTimer).stageLights).isFalse()
  }

  @Test
  fun `lightens the map inside a beam at night`() {
    assertThat(brightness(picture().beam)).isGreaterThan(brightness(picture(on = false).beam) + 20)
  }

  @Test
  fun `leaves the map four tiles from the stage as it is`() {
    assertThat(picture().far).isEqualTo(picture(on = false).far)
  }

  @Test
  fun `shows no beam by day`() {
    assertThat(picture(night = false).beam).isEqualTo(picture(on = false, night = false).beam)
  }

  @Test
  fun `shows the beams standing with reduced motion`() {
    assertThat(brightness(picture(reduced = true).beam))
      .isGreaterThan(brightness(picture(on = false).beam) + 20)
  }

  @Test
  fun `draws frames while the beams sweep`() {
    assertThat(shown().drawn).contains(MapGroup.MOVERS)
  }

  @Test
  fun `draws no frame while the switch is off`() {
    assertThat(shown(on = false).drawn).isEmpty()
  }

  @Test
  fun `draws no frame by day`() {
    assertThat(shown(night = false).drawn).isEmpty()
  }

  @Test
  fun `draws no frame with reduced motion`() {
    assertThat(shown(reduced = true).drawn).isEmpty()
  }

  @Test
  fun `draws no frame while the game is paused`() {
    assertThat(shown(running = false).drawn).isEmpty()
  }

  @Test
  fun `draws no frame without a GPU`() {
    assertThat(shown(gpu = false).drawn).isEmpty()
  }

  @Test
  fun `draws no frame for a stage without power`() {
    assertThat(shown(powered = false).drawn).isEmpty()
  }

  @Test
  fun `draws no frame in a view without a stage`() {
    assertThat(shown(stage = false).drawn).isEmpty()
  }
}
