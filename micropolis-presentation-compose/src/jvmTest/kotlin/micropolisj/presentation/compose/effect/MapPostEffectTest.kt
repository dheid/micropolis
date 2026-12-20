package micropolisj.presentation.compose.effect

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import micropolisj.foundation.map.CityRect
import micropolisj.gameplay.tool.MicropolisTool
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.map.CityMap
import micropolisj.presentation.compose.map.CityMapState
import micropolisj.presentation.compose.map.IDENTITY_EFFECT
import micropolisj.presentation.compose.map.LocalGpuRendering
import micropolisj.presentation.compose.map.StoppedTimer
import micropolisj.presentation.compose.map.TILE
import micropolisj.presentation.compose.map.builtCity
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val SWAP_RED_AND_BLUE =
  """
  uniform shader content;

  half4 main(float2 position) {
    return content.eval(position).bgra;
  }
  """

// a pixel of bare ground, and one of the colored frame of a cursor at tile 10, 10
private const val GROUND = 5
private const val FRAME_X = 170
private const val FRAME_Y = 10 * TILE - 2

/** A post effect changes the picture of tiles and sprites, but nothing drawn above it. */
@OptIn(ExperimentalTestApi::class)
class MapPostEffectTest {
  private val state =
    CityMapState(builtCity().mapSource, TILE, StoppedTimer).apply {
      tools.showCursor(CityRect(10, 10, 2, 2), MicropolisTool.COMMERCIAL, setOf())
    }

  private fun ComposeUiTest.show(gpu: Boolean) = setContent {
    CompositionLocalProvider(
      LocalGuiLocale provides Locale.ENGLISH,
      LocalGpuRendering provides gpu,
    ) {
      CityMap(state)
    }
  }

  private fun ComposeUiTest.mapPixels(): PixelMap {
    waitForIdle()
    return onNodeWithTag("map").captureToImage().toPixelMap()
  }

  // the map without the effect and then with it; the pixel at the place in both
  private fun ComposeUiTest.beforeAndAfter(effect: String, x: Int, y: Int): Pair<Color, Color> {
    val before = mapPixels()[x, y]
    state.postEffects = listOf(MapPostEffect(effect))
    return before to mapPixels()[x, y]
  }

  @Test
  fun `shows the same pixels with an effect that keeps them`() = runComposeUiTest {
    show(gpu = true)
    val plain = mapPixels().buffer

    state.postEffects = listOf(MapPostEffect(IDENTITY_EFFECT))

    assertThat(mapPixels().buffer).isEqualTo(plain)
  }

  @Test
  fun `changes the tiles`() = runComposeUiTest {
    show(gpu = true)

    val (before, after) = beforeAndAfter(SWAP_RED_AND_BLUE, GROUND, GROUND)

    assertThat(after).isNotEqualTo(before)
  }

  @Test
  fun `leaves the cursor above it`() = runComposeUiTest {
    show(gpu = true)

    val (before, after) = beforeAndAfter(SWAP_RED_AND_BLUE, FRAME_X, FRAME_Y)

    assertThat(after).isEqualTo(before)
  }

  @Test
  fun `is left out without a GPU`() = runComposeUiTest {
    show(gpu = false)

    val (before, after) = beforeAndAfter(SWAP_RED_AND_BLUE, GROUND, GROUND)

    assertThat(after).isEqualTo(before)
  }
}
