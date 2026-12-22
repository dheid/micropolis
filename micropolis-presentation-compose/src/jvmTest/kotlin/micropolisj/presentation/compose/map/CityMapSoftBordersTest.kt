package micropolisj.presentation.compose.map

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import micropolisj.foundation.map.TileConstants.RIVER
import micropolisj.gameplay.City
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/**
 * The large map bends the borders of natural ground in the modern mode, with a GPU and when it is
 * switched on.
 */
@OptIn(ExperimentalTestApi::class)
class CityMapSoftBordersTest {
  private val state = CityMapState(cityWithPond().mapSource, TILE, StoppedTimer)
  private val gpu = mutableStateOf(true)

  /** The corner of the map that a small view shows has the border between land and water. */
  private fun cityWithPond(): City {
    val city = builtCity()
    for (y in 2..3) {
      for (x in 2..3) {
        city.cityMap.setTile(x, y, RIVER)
      }
    }
    return city
  }

  private fun ComposeUiTest.showMap() {
    setContent {
      SmallMap(state, gpu.value)
    }
  }

  private fun ComposeUiTest.mapPixels(): IntArray {
    waitForIdle()
    return onNodeWithTag("map").captureToImage().toPixelMap().buffer
  }

  @Test
  fun `is off at first`() {
    assertThat(state.softBorders).isFalse()
  }

  @Test
  fun `bends the borders only when it is switched on`() = runComposeUiTest {
    showMap()
    val plain = mapPixels()

    state.softBorders = true

    assertThat(mapPixels()).isNotEqualTo(plain)
  }

  @Test
  fun `leaves the map as it is without a GPU`() = runComposeUiTest {
    gpu.value = false
    showMap()
    val plain = mapPixels()

    state.softBorders = true

    assertThat(mapPixels()).isEqualTo(plain)
  }
}
