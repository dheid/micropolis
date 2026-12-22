package micropolisj.presentation.compose.map

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import micropolisj.foundation.map.TileConstants.SOLAR_PLANT
import micropolisj.presentation.client.maplook.NightTint
import micropolisj.presentation.client.maplook.PanelGlint
import micropolisj.presentation.compose.map.layers.LocalMapProbe
import micropolisj.presentation.compose.map.layers.MapGroup
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val CENTER = 3
private const val CORNER = (CENTER - 1) * TILE

// pixels of the picture of the plant where the band is in the middle of its run
private const val PANEL_X = CORNER + 18
private const val PANEL_Y = CORNER + 27
private const val GROUND_X = CORNER + 10
private const val GROUND_Y = CORNER + 34
private const val OUTSIDE = TILE / 2

private const val SETTLED = 300L
// when the plant of these tests glints for the first time
private val GLINT_AT = PanelGlint.millisUntilGlint(CENTER, CENTER, 0).toLong()
// by then the band is over these pixels
private val IN_THE_GLINT = GLINT_AT + 420 - SETTLED
private val IN_THE_PAUSE = GLINT_AT - 600 - SETTLED
private val AFTER_THE_GLINT = GLINT_AT + PanelGlint.GLINT_MILLIS + 300 - SETTLED

/** The sun glints on the panels of the solar power plants of the large map, when switched on. */
@OptIn(ExperimentalTestApi::class)
class CityMapPanelGlintTest {
  private val city = builtCity()

  private class Shown(val panel: Int, val ground: Int, val outside: Int, val drawn: Set<MapGroup>)

  private fun shown(
    later: Long,
    on: Boolean = true,
    gpu: Boolean = true,
    running: Boolean = true,
    reduced: Boolean = false,
    night: Boolean = false,
    powered: Boolean = true,
    plant: Boolean = true,
    // closed while time passes for a test that looks at the picture only; null counts every frame
    curtain: Curtain? = null,
  ): Shown {
    lateinit var pixels: PixelMap
    val counter = MapDrawCounter()
    if (plant) build(powered)
    // a powered tile of another kind, which must not glint
    else city.cityMap.setTilePower(CENTER, CENTER, true)
    runComposeUiTest {
      mainClock.autoAdvance = false
      val state = CityMapState(city.mapSource, TILE, StoppedTimer)
      state.panelGlints = on
      state.setReducedMotion(reduced)
      // after it, so that the reduced motion alone has to stop the glint
      state.particlesRunning = running
      if (night) state.tint = NightTint.night()
      setContent {
        CompositionLocalProvider(LocalMapProbe provides counter) {
          SmallMap(state, gpu, curtain = curtain)
        }
      }
      if (curtain == null) {
        mainClock.advanceTimeBy(SETTLED)
        counter.forget()
        mainClock.advanceTimeBy(later)
      } else {
        curtain.pass(mainClock, SETTLED + later)
      }
      pixels = onNodeWithTag("map").captureToImage().toPixelMap()
    }
    return Shown(
      pixels.at(PANEL_X, PANEL_Y),
      pixels.at(GROUND_X, GROUND_Y),
      pixels.at(OUTSIDE, OUTSIDE),
      counter.groups,
    )
  }

  private fun picture(later: Long): Shown = shown(later, curtain = Curtain())

  private fun PixelMap.at(x: Int, y: Int): Int = buffer[y * width + x]

  private fun build(powered: Boolean) {
    for (row in 0 until 3) {
      for (column in 0 until 3) {
        val tile = (SOLAR_PLANT.code + (row - 1) * 3 + column - 1).toChar()
        city.cityMap.setTile(CENTER - 1 + column, CENTER - 1 + row, tile)
      }
    }
    city.cityMap.setTilePower(CENTER, CENTER, powered)
  }

  private fun red(argb: Int): Int = argb shr 16 and 0xff

  @Test
  fun `is off at first`() {
    assertThat(CityMapState(city.mapSource, TILE, StoppedTimer).panelGlints).isFalse()
  }

  @Test
  fun `lightens the panels during a glint`() {
    assertThat(red(picture(IN_THE_GLINT).panel)).isGreaterThan(red(picture(0).panel) + 30)
  }

  @Test
  fun `leaves the ground of the plant as it is`() {
    assertThat(picture(IN_THE_GLINT).ground).isEqualTo(picture(0).ground)
  }

  @Test
  fun `leaves the ground beside the plant as it is`() {
    assertThat(picture(IN_THE_GLINT).outside).isEqualTo(picture(0).outside)
  }

  @Test
  fun `shows the panels as before after the glint`() {
    assertThat(picture(AFTER_THE_GLINT).panel).isEqualTo(picture(0).panel)
  }

  @Test
  fun `draws frames during a glint`() {
    assertThat(shown(IN_THE_GLINT).drawn).contains(MapGroup.MOVERS)
  }

  @Test
  fun `draws no frame between two glints`() {
    assertThat(shown(IN_THE_PAUSE).drawn).isEmpty()
  }

  @Test
  fun `draws no frame while the switch is off`() {
    assertThat(shown(IN_THE_GLINT, on = false).drawn).isEmpty()
  }

  @Test
  fun `draws no frame with reduced motion`() {
    assertThat(shown(IN_THE_GLINT, reduced = true).drawn).isEmpty()
  }

  @Test
  fun `draws no frame while the game is paused`() {
    assertThat(shown(IN_THE_GLINT, running = false).drawn).isEmpty()
  }

  @Test
  fun `draws no frame at night`() {
    assertThat(shown(IN_THE_GLINT, night = true).drawn).isEmpty()
  }

  @Test
  fun `draws no frame without a GPU`() {
    assertThat(shown(IN_THE_GLINT, gpu = false).drawn).isEmpty()
  }

  @Test
  fun `draws no frame for a plant without power`() {
    assertThat(shown(IN_THE_GLINT, powered = false).drawn).isEmpty()
  }

  @Test
  fun `draws no frame in a view without a plant`() {
    assertThat(shown(IN_THE_GLINT, plant = false).drawn).isEmpty()
  }
}
