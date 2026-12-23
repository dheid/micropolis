package micropolisj.presentation.compose.map

import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import micropolisj.foundation.map.TileConstants.SOLAR_PLANT
import micropolisj.foundation.map.TileConstants.WIND_PLANT
import micropolisj.presentation.client.maplook.PanelGlint
import micropolisj.presentation.client.maplook.RotorSpin
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val CENTER = 3
private const val CORNER = (CENTER - 1) * TILE

/** The time after which the map is drawn, long before the first glint. */
private const val SETTLED = 300

/** The time after the start of a glint when its band is over pixels whose place adds up to 45. */
private const val IN_THE_BAND = 420

// a panel in the picture of the set, whose upper left quarter is gray ground, and one far from the
// band, both in sixteenths of a tile
private const val PANEL_X = 10
private const val PANEL_Y = 34
private const val BESIDE = 40

/** The color of the blades in the test set, which are a full square. */
private const val BLADES = 0xFFFF00FF.toInt()

/** The turning blades and the glints of the panels come from the graphics set of the map too. */
@OptIn(ExperimentalTestApi::class)
class FinePlantsRenderingTest {
  private val city = builtCity()

  private fun shown(tile: Int, millis: Long, switch: CityMapState.() -> Unit): PixelMap {
    lateinit var pixels: PixelMap
    val curtain = Curtain()
    runComposeUiTest {
      mainClock.autoAdvance = false
      val state = CityMapState(city.mapSource, tile, StoppedTimer)
      state.graphics = fineSet
      state.particlesRunning = true
      state.setReducedMotion(false)
      state.switch()
      setContent { SmallMap(state, curtain = curtain) }
      curtain.pass(mainClock, millis)
      pixels = onNodeWithTag("map").captureToImage().toPixelMap()
    }
    return pixels
  }

  private fun glint(millis: Int): PixelMap {
    for (row in 0 until PanelGlint.PLANT_TILES) {
      for (column in 0 until PanelGlint.PLANT_TILES) {
        val tile = (SOLAR_PLANT.code + (row - 1) * PanelGlint.PLANT_TILES + column - 1).toChar()
        city.cityMap.setTile(CENTER - 1 + column, CENTER - 1 + row, tile)
      }
    }
    city.cityMap.setTilePower(CENTER, CENTER, true)
    return shown(TILE, millis.toLong()) { panelGlints = true }
  }

  private fun PixelMap.at(x: Int, y: Int): Int = buffer[y * width + x]

  @Test
  fun `the blades are those of the set`() {
    city.cityMap.setTile(1, 1, WIND_PLANT)
    city.cityMap.setTilePower(1, 1, true)
    val pixels = shown(FINE_TILE, 1000) { turningRotors = true }
    val hubX = FINE_TILE + RotorSpin.HUB_X * FINE_TILE / RotorSpin.PICTURE_PIXELS
    val hubY = FINE_TILE + RotorSpin.HUB_Y * FINE_TILE / RotorSpin.PICTURE_PIXELS

    assertThat(pixels.at(hubX, hubY)).isEqualTo(BLADES)
  }

  @Test
  fun `a glint lies on the panels of the picture of the set`() {
    val before = glint(SETTLED).at(CORNER + PANEL_X, CORNER + PANEL_Y)
    val at = PanelGlint.millisUntilGlint(CENTER, CENTER, 0) + IN_THE_BAND

    assertThat(glint(at).at(CORNER + PANEL_X, CORNER + PANEL_Y)).isNotEqualTo(before)
  }

  @Test
  fun `a glint leaves the panels beside its band as they are`() {
    val before = glint(SETTLED).at(CORNER + BESIDE, CORNER + BESIDE)
    val at = PanelGlint.millisUntilGlint(CENTER, CENTER, 0) + IN_THE_BAND

    assertThat(glint(at).at(CORNER + BESIDE, CORNER + BESIDE)).isEqualTo(before)
  }
}
