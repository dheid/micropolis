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
import kotlin.math.abs
import micropolisj.foundation.map.TileConstants.WOODS
import micropolisj.gameplay.City
import micropolisj.presentation.compose.LocalGuiLocale
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val VIEW = 300
private const val SMALL_TILE = 6

// woods everywhere: a fine pattern of dark and light pixels in every tile, as a forest seen from
// far away
private fun forested(city: City): City {
  for (y in 0 until city.cityMap.height) {
    for (x in 0 until city.cityMap.width) {
      city.cityMap.setTile(x, y, WOODS)
    }
  }
  return city
}

/**
 * The calm zoom-out of the large map: it acts only when the tiles are smaller than 16 screen
 * pixels, with a GPU and when it is switched on.
 */
@OptIn(ExperimentalTestApi::class)
class CityMapCalmZoomOutTest {
  private val city = forested(builtCity())
  private val layer = layerOf(city)
  private val gpu = mutableStateOf(true)

  private fun view(tile: Int, origin: IntOffset, calm: Boolean): BufferedImage =
    rendered(
      sceneOf(
        layer,
        origin,
        tile,
        sprites = emptyArray(),
        tilesByShader = true,
        calmZoomOut = calm,
      ),
      VIEW,
      VIEW,
    )

  // how much the pictures of two neighboring scroll positions differ, per channel and pixel
  private fun scrollJitter(tile: Int, calm: Boolean): Double {
    val here = view(tile, IntOffset.Zero, calm)
    val next = view(tile, IntOffset(1, 0), calm)
    val total =
      (0 until VIEW).sumOf { y ->
        (0 until VIEW).sumOf { x ->
          here.channels(x, y).zip(next.channels(x, y)).sumOf { (a, b) -> abs(a - b) }
        }
      }
    return total.toDouble() / (VIEW * VIEW)
  }

  @Test
  fun `draws tiles of sixteen pixels exactly as without the switch`() {
    assertThat(view(TILE, IntOffset.Zero, true).allPixels())
      .isEqualTo(view(TILE, IntOffset.Zero, false).allPixels())
  }

  @Test
  fun `draws tiles of twenty pixels exactly as without the switch`() {
    assertThat(view(20, IntOffset(3, 5), true).allPixels())
      .isEqualTo(view(20, IntOffset(3, 5), false).allPixels())
  }

  @Test
  fun `changes the picture of small tiles`() {
    assertThat(view(SMALL_TILE, IntOffset.Zero, true).allPixels())
      .isNotEqualTo(view(SMALL_TILE, IntOffset.Zero, false).allPixels())
  }

  @Test
  fun `shows small tiles steadier between two scroll positions than the nearest pixels`() {
    assertThat(scrollJitter(SMALL_TILE, true)).isLessThan(scrollJitter(SMALL_TILE, false))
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

  private fun smallState() = CityMapState(city.mapSource, SMALL_TILE, StoppedTimer)

  @Test
  fun `is off at first`() {
    assertThat(smallState().calmZoomOut).isFalse()
  }

  @Test
  fun `calms the zoomed-out map only when it is switched on`() = runComposeUiTest {
    val state = smallState()
    showMap(state)
    val plain = mapPixels()

    state.calmZoomOut = true

    assertThat(mapPixels()).isNotEqualTo(plain)
  }

  @Test
  fun `leaves the map as it is without a GPU`() = runComposeUiTest {
    gpu.value = false
    val state = smallState()
    showMap(state)
    val plain = mapPixels()

    state.calmZoomOut = true

    assertThat(mapPixels()).isEqualTo(plain)
  }
}
