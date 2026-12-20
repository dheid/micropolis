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

/** The map looks the same whether it draws its tiles with the shader of a GPU or from chunks. */
@OptIn(ExperimentalTestApi::class)
class CityMapShaderChoiceTest {
  private val state = CityMapState(builtCity().mapSource, TILE, StoppedTimer)

  private fun ComposeUiTest.mapPixels(): IntArray {
    waitForIdle()
    return onNodeWithTag("map").captureToImage().toPixelMap().buffer
  }

  @Test
  fun `shows the same pixels when a GPU draws`() = runComposeUiTest {
    val gpu = mutableStateOf(false)
    setContent {
      CompositionLocalProvider(
        LocalGuiLocale provides Locale.ENGLISH,
        LocalGpuRendering provides gpu.value,
      ) {
        CityMap(state)
      }
    }
    val fromChunks = mapPixels()

    gpu.value = true

    assertThat(mapPixels()).isEqualTo(fromChunks)
  }
}
