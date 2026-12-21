package micropolisj.presentation.compose.map

import androidx.compose.runtime.CompositionLocalProvider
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

/** In photo mode the map is only framed: it draws no tool cursor. */
@OptIn(ExperimentalTestApi::class)
class CityMapFramingTest {
  private val state = CityMapState(builtCity().mapSource, TILE, StoppedTimer)

  private fun ComposeUiTest.showMap() {
    setContent {
      CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) { CityMap(state) }
    }
  }

  private fun ComposeUiTest.mapPixels(): IntArray {
    waitForIdle()
    return onNodeWithTag("map").captureToImage().toPixelMap().buffer
  }

  private fun showCursor() = state.tools.showCursor(CityRect(2, 2, 3, 3), null, emptySet())

  @Test
  fun `draws the tool cursor while it is not framed`() = runComposeUiTest {
    showMap()
    val plain = mapPixels()

    showCursor()

    assertThat(mapPixels()).isNotEqualTo(plain)
  }

  @Test
  fun `draws no tool cursor while it is framed`() = runComposeUiTest {
    showMap()
    val plain = mapPixels()

    state.framing = true
    showCursor()

    assertThat(mapPixels()).isEqualTo(plain)
  }
}
