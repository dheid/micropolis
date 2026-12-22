package micropolisj.presentation.compose.map

import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

// as small as holds the bright parts of the power plant
private const val PLANT_COLUMN = 18
private const val PLANT_ROW = 22
private const val PLANT_PIXELS = 128

/** The large map runs the glow when it is switched on and a GPU draws. */
@OptIn(ExperimentalTestApi::class)
class CityMapGlowTest {
  private val state = CityMapState(builtCity().mapSource, TILE, StoppedTimer)

  private fun ComposeUiTest.showMap(gpu: Boolean) = setContent {
    SmallMap(state, gpu, PLANT_PIXELS)
  }

  private fun ComposeUiTest.mapWith(glow: Boolean, tiltShift: Boolean = false): IntArray {
    state.glow = glow
    state.tiltShift = tiltShift
    waitForIdle()
    state.view.scrollTo(PLANT_COLUMN * TILE, PLANT_ROW * TILE)
    waitForIdle()
    return onNodeWithTag("map").captureToImage().toPixelMap().buffer
  }

  @Test
  fun `changes the map with a GPU`() = runComposeUiTest {
    showMap(gpu = true)

    assertThat(mapWith(glow = true)).isNotEqualTo(mapWith(glow = false))
  }

  @Test
  fun `is left out without a GPU`() = runComposeUiTest {
    showMap(gpu = false)

    assertThat(mapWith(glow = true)).isEqualTo(mapWith(glow = false))
  }

  @Test
  fun `draws the map as before after it is switched off`() = runComposeUiTest {
    showMap(gpu = true)
    val before = mapWith(glow = false)
    mapWith(glow = true)

    assertThat(mapWith(glow = false)).isEqualTo(before)
  }

  @Test
  fun `shows together with the tilt shift`() = runComposeUiTest {
    showMap(gpu = true)
    val glow = mapWith(glow = true)
    val tilted = mapWith(glow = false, tiltShift = true)

    assertThat(mapWith(glow = true, tiltShift = true)).isNotEqualTo(glow).isNotEqualTo(tilted)
  }
}
