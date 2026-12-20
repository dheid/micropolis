package micropolisj.presentation.compose.map

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import micropolisj.presentation.compose.LocalGuiLocale
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** The large map runs the tilt shift when it is switched on and a GPU draws. */
@OptIn(ExperimentalTestApi::class)
class CityMapTiltShiftTest {
  private val state = CityMapState(builtCity().mapSource, TILE, StoppedTimer)

  private fun ComposeUiTest.showMap(gpu: Boolean) = setContent {
    CompositionLocalProvider(
      LocalGuiLocale provides Locale.ENGLISH,
      LocalGpuRendering provides gpu,
    ) {
      CityMap(state)
    }
  }

  private fun ComposeUiTest.mapPixels(): IntArray {
    waitForIdle()
    return onNodeWithTag("map").captureToImage().toPixelMap().buffer
  }

  private fun ComposeUiTest.switched(): Pair<IntArray, IntArray> {
    val before = mapPixels()
    state.tiltShift = true
    return before to mapPixels()
  }

  @Test
  fun `changes the map with a GPU`() = runComposeUiTest {
    showMap(gpu = true)

    val (before, after) = switched()

    assertThat(after).isNotEqualTo(before)
  }

  @Test
  fun `is left out without a GPU`() = runComposeUiTest {
    showMap(gpu = false)

    val (before, after) = switched()

    assertThat(after).isEqualTo(before)
  }

  @Test
  fun `draws the map as before after it is switched off`() = runComposeUiTest {
    showMap(gpu = true)
    val before = switched().first

    state.tiltShift = false

    assertThat(mapPixels()).isEqualTo(before)
  }
}
