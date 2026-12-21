package micropolisj.presentation.compose.map

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.IntOffset
import java.awt.image.BufferedImage
import java.util.Locale
import micropolisj.foundation.map.TileConstants.WOODS
import micropolisj.gameplay.City
import micropolisj.presentation.compose.LocalGuiLocale
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val VIEW = 200
private const val LARGE_TILE = 64
private const val BELOW_THRESHOLD = 23
private val TOWN = IntOffset(28 * LARGE_TILE, 22 * LARGE_TILE)

private fun forested(city: City): City {
  for (y in 0 until city.cityMap.height) {
    for (x in 0 until city.cityMap.width) {
      city.cityMap.setTile(x, y, WOODS)
    }
  }
  return city
}

/**
 * The smooth pixel art of the large map: it acts only on tiles of 24 screen pixels and more, with a
 * GPU, when it is switched on, and leaves the woods as they are.
 */
@OptIn(ExperimentalTestApi::class)
class CityMapSmoothPixelArtTest {
  private val city = builtCity()
  private val layer = layerOf(city)
  private val gpu = mutableStateOf(true)

  private fun view(
    tile: Int,
    smooth: Boolean,
    origin: IntOffset = IntOffset.Zero,
    shown: MapLayer = layer,
  ): BufferedImage =
    rendered(
      sceneOf(
        shown,
        origin,
        tile,
        scaling = MapScaling.SMOOTH,
        sprites = emptyArray(),
        tilesByShader = true,
        smoothPixelArt = smooth,
      ),
      VIEW,
      VIEW,
    )

  @Test
  fun `draws tiles below twenty-four pixels exactly as without the switch`() {
    val origin = IntOffset(28 * BELOW_THRESHOLD, 22 * BELOW_THRESHOLD)

    assertThat(view(BELOW_THRESHOLD, true, origin).allPixels())
      .isEqualTo(view(BELOW_THRESHOLD, false, origin).allPixels())
  }

  @Test
  fun `redraws large tiles of the town with the switch on`() {
    assertThat(view(LARGE_TILE, true, TOWN).allPixels())
      .isNotEqualTo(view(LARGE_TILE, false, TOWN).allPixels())
  }

  @Test
  fun `leaves large tiles of woods as without the switch`() {
    val woods = layerOf(forested(builtCity()))

    assertThat(view(LARGE_TILE, true, shown = woods).allPixels())
      .isEqualTo(view(LARGE_TILE, false, shown = woods).allPixels())
  }

  private fun ComposeUiTest.showMap(state: CityMapState) {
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

  private fun largeState() = CityMapState(city.mapSource, LARGE_TILE, StoppedTimer)

  @Test
  fun `is off at first`() {
    assertThat(largeState().smoothPixelArt).isFalse()
  }

  @Test
  fun `redraws the zoomed-in map only when it is switched on`() = runComposeUiTest {
    val state = largeState()
    showMap(state)
    val plain = mapPixels()

    state.smoothPixelArt = true

    assertThat(mapPixels()).isNotEqualTo(plain)
  }

  @Test
  fun `leaves the map as it is without a GPU`() = runComposeUiTest {
    gpu.value = false
    val state = largeState()
    showMap(state)
    val plain = mapPixels()

    state.smoothPixelArt = true

    assertThat(mapPixels()).isEqualTo(plain)
  }
}
