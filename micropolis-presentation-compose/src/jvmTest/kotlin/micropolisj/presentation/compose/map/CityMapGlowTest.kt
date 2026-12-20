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

/** The large map runs the glow when it is switched on and a GPU draws. */
@OptIn(ExperimentalTestApi::class)
class CityMapGlowTest {
  private val state = CityMapState(builtCity().mapSource, TILE, StoppedTimer)

  private fun ComposeUiTest.showMap(gpu: Boolean) = setContent {
    CompositionLocalProvider(
      LocalGuiLocale provides Locale.ENGLISH,
      LocalGpuRendering provides gpu,
    ) {
      CityMap(state)
    }
  }

  private fun ComposeUiTest.mapWith(glow: Boolean, tiltShift: Boolean = false): IntArray {
    state.glow = glow
    state.tiltShift = tiltShift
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
