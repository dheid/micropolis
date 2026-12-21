package micropolisj.presentation.compose.map

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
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

/**
 * The large map lets the ground drift in the modern mode, with a GPU and when it is switched on.
 */
@OptIn(ExperimentalTestApi::class)
class CityMapGroundVariationTest {
  private val state = CityMapState(builtCity().mapSource, TILE, StoppedTimer)
  private val gpu = mutableStateOf(true)

  private fun ComposeUiTest.showMap() {
    setContent {
      CompositionLocalProvider(
        LocalGuiLocale provides Locale.ENGLISH,
        LocalGpuRendering provides gpu.value,
      ) {
        CityMap(state)
      }
    }
  }

  private fun ComposeUiTest.mapPixels(): IntArray {
    waitForIdle()
    return onNodeWithTag("map").captureToImage().toPixelMap().buffer
  }

  @Test
  fun `is off at first`() {
    assertThat(state.groundVariation).isFalse()
  }

  @Test
  fun `draws the drift only when it is switched on`() = runComposeUiTest {
    showMap()
    val plain = mapPixels()

    state.groundVariation = true

    assertThat(mapPixels()).isNotEqualTo(plain)
  }

  @Test
  fun `leaves the map as it is without a GPU`() = runComposeUiTest {
    gpu.value = false
    showMap()
    val plain = mapPixels()

    state.groundVariation = true

    assertThat(mapPixels()).isEqualTo(plain)
  }
}
