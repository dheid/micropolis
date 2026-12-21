package micropolisj.presentation.compose.map

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import java.util.Locale
import micropolisj.presentation.compose.LocalGuiLocale
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/**
 * The large map bends the borders of natural ground in the modern mode, with a GPU and when it is
 * switched on.
 */
@OptIn(ExperimentalTestApi::class)
class CityMapSoftBordersTest {
  private val state = CityMapState(builtCity().mapSource, TILE, StoppedTimer)
  private val gpu = mutableStateOf(true)

  private fun ComposeUiTest.showMap() {
    setContent {
      CompositionLocalProvider(
        LocalGuiLocale provides Locale.ENGLISH,
        LocalGpuRendering provides gpu.value,
      ) {
        // as small as holds the power plant, because the shader runs for each pixel in software
        Box(Modifier.size(480.dp)) { CityMap(state) }
      }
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
