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
import micropolisj.foundation.map.CityRect
import micropolisj.presentation.compose.LocalGuiLocale
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/**
 * The large map lets the preview of a tool glow in the modern mode, with a GPU and when it is
 * switched on.
 */
@OptIn(ExperimentalTestApi::class)
class CityMapPreviewGlowTest {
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

  private fun showCursor() = state.tools.showCursor(CityRect(2, 2, 3, 3), null, emptySet())

  @Test
  fun `is off at first`() {
    assertThat(state.glowingPreview).isFalse()
  }

  @Test
  fun `lets the cursor glow only when it is switched on`() = runComposeUiTest {
    showMap()
    showCursor()
    val plain = mapPixels()

    state.glowingPreview = true

    assertThat(mapPixels()).isNotEqualTo(plain)
  }

  @Test
  fun `leaves the map as it is without a GPU`() = runComposeUiTest {
    gpu.value = false
    showMap()
    showCursor()
    val plain = mapPixels()

    state.glowingPreview = true

    assertThat(mapPixels()).isEqualTo(plain)
  }

  @Test
  fun `leaves the map as it is without a cursor`() = runComposeUiTest {
    showMap()
    val plain = mapPixels()

    state.glowingPreview = true

    assertThat(mapPixels()).isEqualTo(plain)
  }
}
